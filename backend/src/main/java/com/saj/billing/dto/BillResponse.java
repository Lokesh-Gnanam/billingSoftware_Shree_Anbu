package com.saj.billing.dto;

import com.saj.billing.model.PawnBill;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

public class BillResponse {

    private String id;
    private String billId;
    private String pawnNumber;
    private String customerId;
    private String customerName;
    private String customerPhone;
    private String customerAddress;
    private String village;
    private String pinCode;
    private String customerPhotoPath;
    private LocalDate pawnDate;
    private BigDecimal pawnAmount;
    private String pawnAmountWordsTamil;
    private BigDecimal grossWeightGrams;
    private BigDecimal netWeightGrams;
    private Integer totalItemCount;
    private BigDecimal valuation;
    private String status;
    private String pdfPath;
    private Boolean isDuplicate;
    private List<PawnItemDto> items;
    private LocalDateTime createdAt;

    public BillResponse() {}

    public static BillResponse fromEntity(PawnBill bill) {
        BillResponse dto = new BillResponse();
        dto.setId(bill.getId());
        dto.setBillId(bill.getBillId());
        dto.setPawnNumber(bill.getPawnNumber());
        if (bill.getCustomer() != null) {
            dto.setCustomerId(bill.getCustomer().getId());
            dto.setCustomerName(bill.getCustomer().getName());
            dto.setCustomerPhone(bill.getCustomer().getPhone());
            dto.setCustomerAddress(bill.getCustomer().getAddress());
            dto.setVillage(bill.getCustomer().getVillage());
            dto.setPinCode(bill.getCustomer().getPinCode());
            dto.setCustomerPhotoPath(bill.getCustomer().getPhotoPath());
        }
        dto.setPawnDate(bill.getPawnDate());
        dto.setPawnAmount(bill.getPawnAmount());
        dto.setPawnAmountWordsTamil(bill.getPawnAmountWordsTamil());
        dto.setGrossWeightGrams(bill.getGrossWeightGrams());
        dto.setNetWeightGrams(bill.getNetWeightGrams());
        dto.setTotalItemCount(bill.getTotalItemCount());
        dto.setValuation(bill.getValuation());
        dto.setStatus(bill.getStatus());
        dto.setPdfPath(bill.getPdfPath());
        dto.setIsDuplicate(bill.getIsDuplicate());
        dto.setCreatedAt(bill.getCreatedAt());

        if (bill.getItems() != null) {
            dto.setItems(bill.getItems().stream()
                    .map(i -> new PawnItemDto(
                            i.getItemType(),
                            i.getDescription(),
                            i.getPurity(),
                            i.getItemCount(),
                            i.getGrossWeight(),
                            i.getNetWeight()))
                    .collect(Collectors.toList()));
        }
        return dto;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getBillId() { return billId; }
    public void setBillId(String billId) { this.billId = billId; }

    public String getPawnNumber() { return pawnNumber; }
    public void setPawnNumber(String pawnNumber) { this.pawnNumber = pawnNumber; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCustomerAddress() { return customerAddress; }
    public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }

    public String getVillage() { return village; }
    public void setVillage(String village) { this.village = village; }

    public String getPinCode() { return pinCode; }
    public void setPinCode(String pinCode) { this.pinCode = pinCode; }

    public String getCustomerPhotoPath() { return customerPhotoPath; }
    public void setCustomerPhotoPath(String customerPhotoPath) { this.customerPhotoPath = customerPhotoPath; }

    public LocalDate getPawnDate() { return pawnDate; }
    public void setPawnDate(LocalDate pawnDate) { this.pawnDate = pawnDate; }

    public BigDecimal getPawnAmount() { return pawnAmount; }
    public void setPawnAmount(BigDecimal pawnAmount) { this.pawnAmount = pawnAmount; }

    public String getPawnAmountWordsTamil() { return pawnAmountWordsTamil; }
    public void setPawnAmountWordsTamil(String pawnAmountWordsTamil) { this.pawnAmountWordsTamil = pawnAmountWordsTamil; }

    public BigDecimal getGrossWeightGrams() { return grossWeightGrams; }
    public void setGrossWeightGrams(BigDecimal grossWeightGrams) { this.grossWeightGrams = grossWeightGrams; }

    public BigDecimal getNetWeightGrams() { return netWeightGrams; }
    public void setNetWeightGrams(BigDecimal netWeightGrams) { this.netWeightGrams = netWeightGrams; }

    public Integer getTotalItemCount() { return totalItemCount; }
    public void setTotalItemCount(Integer totalItemCount) { this.totalItemCount = totalItemCount; }

    public BigDecimal getValuation() { return valuation; }
    public void setValuation(BigDecimal valuation) { this.valuation = valuation; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPdfPath() { return pdfPath; }
    public void setPdfPath(String pdfPath) { this.pdfPath = pdfPath; }

    public Boolean getIsDuplicate() { return isDuplicate; }
    public void setIsDuplicate(Boolean duplicate) { isDuplicate = duplicate; }

    public List<PawnItemDto> getItems() { return items; }
    public void setItems(List<PawnItemDto> items) { this.items = items; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}

