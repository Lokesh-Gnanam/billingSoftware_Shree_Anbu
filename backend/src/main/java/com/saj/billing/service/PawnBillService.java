package com.saj.billing.service;

import com.saj.billing.dto.CreateBillRequest;
import com.saj.billing.dto.PawnItemDto;
import com.saj.billing.exception.DuplicateIdentifierException;
import com.saj.billing.exception.EntityNotFoundException;
import com.saj.billing.model.AuditLog;
import com.saj.billing.model.Customer;
import com.saj.billing.model.PawnBill;
import com.saj.billing.model.PawnItem;
import com.saj.billing.repository.AuditLogRepository;
import com.saj.billing.repository.PawnBillRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class PawnBillService {

    private final PawnBillRepository pawnBillRepository;
    private final SequenceGeneratorService sequenceGeneratorService;
    private final CustomerService customerService;
    private final TamilNumberToWordsConverter tamilWordsConverter;
    private final StorageService storageService;
    private final AuditLogRepository auditLogRepository;

    public PawnBillService(PawnBillRepository pawnBillRepository,
                           SequenceGeneratorService sequenceGeneratorService,
                           CustomerService customerService,
                           TamilNumberToWordsConverter tamilWordsConverter,
                           StorageService storageService,
                           AuditLogRepository auditLogRepository) {
        this.pawnBillRepository = pawnBillRepository;
        this.sequenceGeneratorService = sequenceGeneratorService;
        this.customerService = customerService;
        this.tamilWordsConverter = tamilWordsConverter;
        this.storageService = storageService;
        this.auditLogRepository = auditLogRepository;
    }

    /**
     * Creates a new pawn bill within an atomic database transaction.
     * Updates daily bill counter and continuous pawn counter atomically.
     * If any failure occurs, the entire transaction rolls back.
     */
    @Transactional(rollbackFor = Exception.class)
    public PawnBill createPawnBill(CreateBillRequest request) throws IOException {
        LocalDate pawnDate = request.getPawnDate() != null ? request.getPawnDate() : LocalDate.now();

        // 1. Atomically generate Bill ID and Pawn Number in this transaction
        String billId = sequenceGeneratorService.generateNextBillId(pawnDate);
        String pawnNumber = sequenceGeneratorService.generateNextPawnNumber();

        // 2. Prevent duplicate identifier
        if (pawnBillRepository.existsByBillId(billId)) {
            throw new DuplicateIdentifierException("Bill ID already exists: " + billId);
        }
        if (pawnBillRepository.existsByPawnNumber(pawnNumber)) {
            throw new DuplicateIdentifierException("Pawn Number already exists: " + pawnNumber);
        }

        // 3. Create or update customer
        Customer customer = customerService.getOrCreateCustomer(
                request.getCustomerName(),
                request.getCustomerPhone(),
                request.getCustomerAddress(),
                request.getVillage(),
                request.getPinCode(),
                request.getCustomerPhotoData()
        );

        // 4. Tamil words representation for pawn amount
        String tamilWords = tamilWordsConverter.convertToTamilWords(request.getPawnAmount());

        // 5. Aggregate weights and item counts
        BigDecimal totalGrossWeight = BigDecimal.ZERO;
        BigDecimal totalNetWeight = BigDecimal.ZERO;
        int totalItemCount = 0;

        for (PawnItemDto itemDto : request.getItems()) {
            totalGrossWeight = totalGrossWeight.add(itemDto.getGrossWeight());
            totalNetWeight = totalNetWeight.add(itemDto.getNetWeight());
            totalItemCount += itemDto.getItemCount();
        }

        // 6. Build PawnBill entity
        PawnBill bill = new PawnBill();
        bill.setId(UUID.randomUUID().toString());
        bill.setBillId(billId);
        bill.setPawnNumber(pawnNumber);
        bill.setCustomer(customer);
        bill.setPawnDate(pawnDate);
        bill.setPawnAmount(request.getPawnAmount());
        bill.setPawnAmountWordsTamil(tamilWords);
        bill.setGrossWeightGrams(totalGrossWeight);
        bill.setNetWeightGrams(totalNetWeight);
        bill.setTotalItemCount(totalItemCount);
        bill.setValuation(request.getValuation());
        bill.setStatus("ACTIVE");
        bill.setIsDuplicate(false);
        bill.setCreatedAt(LocalDateTime.now());
        bill.setUpdatedAt(LocalDateTime.now());

        // 7. Add items
        for (PawnItemDto itemDto : request.getItems()) {
            PawnItem item = new PawnItem(
                    UUID.randomUUID().toString(),
                    itemDto.getItemType(),
                    itemDto.getDescription(),
                    itemDto.getPurity(),
                    itemDto.getItemCount(),
                    itemDto.getGrossWeight(),
                    itemDto.getNetWeight()
            );
            bill.addItem(item);
        }

        // 8. Generate and save bill document
        String documentContent = generateBillHtml(bill, false);
        String savedDocPath = storageService.saveBillDocument(billId, documentContent, false);
        bill.setPdfPath(savedDocPath);

        PawnBill savedBill = pawnBillRepository.save(bill);

        // 9. Audit Log
        AuditLog log = new AuditLog(
                UUID.randomUUID().toString(),
                "BILL_CREATED",
                "PAWN_BILL",
                savedBill.getBillId(),
                "Created bill " + billId + " (Pawn No: " + pawnNumber + ") for customer " + customer.getName() + " with amount Rs. " + request.getPawnAmount()
        );
        auditLogRepository.save(log);

        return savedBill;
    }

    @Transactional(readOnly = true)
    public PawnBill findByBillId(String billId) {
        return pawnBillRepository.findByBillId(billId)
                .orElseThrow(() -> new EntityNotFoundException("Pawn bill not found with Bill ID: " + billId));
    }

    @Transactional(readOnly = true)
    public PawnBill findByPawnNumber(String pawnNumber) {
        return pawnBillRepository.findByPawnNumber(pawnNumber)
                .orElseThrow(() -> new EntityNotFoundException("Pawn bill not found with Pawn Number (அடகு எண்): " + pawnNumber));
    }

    @Transactional(readOnly = true)
    public List<PawnBill> findRecentBills() {
        return pawnBillRepository.findTop50ByOrderByCreatedAtDesc();
    }

    @Transactional(readOnly = true)
    public List<PawnBill> findByDate(LocalDate date) {
        return pawnBillRepository.findByPawnDate(date);
    }

    /**
     * Mark reprint and produce DUPLICATE version.
     */
    @Transactional
    public PawnBill markReprintAsDuplicate(String billId) throws IOException {
        PawnBill bill = findByBillId(billId);
        bill.setIsDuplicate(true);
        bill.setUpdatedAt(LocalDateTime.now());

        String duplicateContent = generateBillHtml(bill, true);
        String docPath = storageService.saveBillDocument(billId, duplicateContent, true);
        bill.setPdfPath(docPath);

        AuditLog log = new AuditLog(
                UUID.randomUUID().toString(),
                "BILL_REPRINTED",
                "PAWN_BILL",
                bill.getBillId(),
                "Bill " + billId + " reprinted as DUPLICATE copy"
        );
        auditLogRepository.save(log);

        return pawnBillRepository.save(bill);
    }

    /**
     * Void a bill (Never delete silently).
     */
    @Transactional
    public PawnBill voidBill(String billId, String reason) {
        PawnBill bill = findByBillId(billId);
        bill.setStatus("VOIDED");
        bill.setUpdatedAt(LocalDateTime.now());

        AuditLog log = new AuditLog(
                UUID.randomUUID().toString(),
                "BILL_VOIDED",
                "PAWN_BILL",
                bill.getBillId(),
                "Bill " + billId + " marked as VOIDED. Reason: " + reason
        );
        auditLogRepository.save(log);

        return pawnBillRepository.save(bill);
    }

    private String generateBillHtml(PawnBill bill, boolean isDuplicate) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html><head><meta charset='UTF-8'><style>")
          .append("body { font-family: 'Segoe UI', Tahoma, Arial, sans-serif; margin: 20px; color: #1e293b; }")
          .append(".header { text-align: center; border-bottom: 2px solid #b45309; padding-bottom: 10px; }")
          .append(".title { font-size: 24px; font-weight: bold; color: #b45309; margin: 0; }")
          .append(".subtitle { font-size: 14px; color: #64748b; margin: 4px 0; }")
          .append(".duplicate-badge { background: #dc2626; color: white; padding: 4px 12px; font-weight: bold; display: inline-block; border-radius: 4px; margin-top: 5px; }")
          .append(".bill-meta { display: flex; justify-content: space-between; margin-top: 15px; border-bottom: 1px dashed #cbd5e1; padding-bottom: 10px; }")
          .append(".meta-col { flex: 1; }")
          .append(".items-table { width: 100%; border-collapse: collapse; margin-top: 15px; }")
          .append(".items-table th, .items-table td { border: 1px solid #cbd5e1; padding: 8px; text-align: left; }")
          .append(".items-table th { background: #f8fafc; font-weight: 600; }")
          .append(".total-row { font-weight: bold; background: #fef3c7; }")
          .append(".tamil-words { margin-top: 15px; padding: 10px; background: #f1f5f9; border-left: 4px solid #b45309; font-weight: 600; }")
          .append(".footer { margin-top: 30px; font-size: 11px; text-align: center; color: #94a3b8; border-top: 1px solid #e2e8f0; padding-top: 10px; }")
          .append("</style></head><body>");

        sb.append("<div class='header'>")
          .append("<h1 class='title'>ஸ்ரீ அன்பு ஜூவல்லர்ஸ் & பைனான்ஸ்</h1>")
          .append("<div class='subtitle'>SREE ANBU JEWELLERS & FINANCE – PAWN BILL</div>");

        if (isDuplicate || Boolean.TRUE.equals(bill.getIsDuplicate())) {
            sb.append("<div class='duplicate-badge'>DUPLICATE / மறுபிரதி</div>");
        }

        sb.append("</div>");

        sb.append("<div class='bill-meta'>")
          .append("<div class='meta-col'>")
          .append("<div><strong>Bill ID:</strong> ").append(bill.getBillId()).append("</div>")
          .append("<div><strong>அடகு எண் (Pawn No):</strong> <span style='font-size: 16px; font-weight: bold; color: #b45309;'>").append(bill.getPawnNumber()).append("</span></div>")
          .append("<div><strong>Date (தேதி):</strong> ").append(bill.getPawnDate()).append("</div>")
          .append("</div>")
          .append("<div class='meta-col' style='text-align: right;'>")
          .append("<div><strong>Customer (பெயர்):</strong> ").append(bill.getCustomer().getName()).append("</div>")
          .append("<div><strong>Phone:</strong> ").append(bill.getCustomer().getPhone() != null ? bill.getCustomer().getPhone() : "-").append("</div>")
          .append("<div><strong>Village & PIN:</strong> ").append(bill.getCustomer().getVillage()).append(" - ").append(bill.getCustomer().getPinCode()).append("</div>")
          .append("<div><strong>Address:</strong> ").append(bill.getCustomer().getAddress()).append("</div>")
          .append("</div>")
          .append("</div>");

        sb.append("<table class='items-table'><thead><tr>")
          .append("<th>#</th><th>வகை (Type)</th><th>விவரம் (Description)</th><th>தரம் (Purity)</th><th>எண்ணிக்கை (Count)</th><th>மொத்த எடை (Gross g)</th><th>நிகர எடை (Net g)</th>")
          .append("</tr></thead><tbody>");

        int idx = 1;
        for (PawnItem item : bill.getItems()) {
            sb.append("<tr>")
              .append("<td>").append(idx++).append("</td>")
              .append("<td>").append(item.getItemType()).append("</td>")
              .append("<td>").append(item.getDescription()).append("</td>")
              .append("<td>").append(item.getPurity() != null ? item.getPurity() : "-").append("</td>")
              .append("<td>").append(item.getItemCount()).append("</td>")
              .append("<td>").append(item.getGrossWeight()).append(" g</td>")
              .append("<td>").append(item.getNetWeight()).append(" g</td>")
              .append("</tr>");
        }

        sb.append("<tr class='total-row'>")
          .append("<td colspan='4'>மொத்தம் (TOTAL)</td>")
          .append("<td>").append(bill.getTotalItemCount()).append("</td>")
          .append("<td>").append(bill.getGrossWeightGrams()).append(" g</td>")
          .append("<td>").append(bill.getNetWeightGrams()).append(" g</td>")
          .append("</tr></tbody></table>");

        sb.append("<div style='margin-top: 15px; display: flex; justify-content: space-between;'>")
          .append("<div><strong>மதிப்பீடு (Valuation):</strong> Rs. ").append(bill.getValuation()).append("</div>")
          .append("<div><strong>அடகுத் தொகை (Pawn Amount):</strong> <span style='font-size: 18px; font-weight: bold; color: #047857;'>Rs. ").append(bill.getPawnAmount()).append("</span></div>")
          .append("</div>");

        sb.append("<div class='tamil-words'>தொகை தமிழில்: ").append(bill.getPawnAmountWordsTamil()).append("</div>");

        sb.append("<div class='footer'>")
          .append("Sree Anbu Jewellers & Finance • Official Pawn Transaction System • Computer Generated Document")
          .append("</div></body></html>");

        return sb.toString();
    }
}

