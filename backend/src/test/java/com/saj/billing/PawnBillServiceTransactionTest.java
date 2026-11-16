package com.saj.billing;

import com.saj.billing.dto.CreateBillRequest;
import com.saj.billing.dto.PawnItemDto;
import com.saj.billing.exception.DuplicateIdentifierException;
import com.saj.billing.model.AuditLog;
import com.saj.billing.model.Customer;
import com.saj.billing.model.PawnBill;
import com.saj.billing.repository.AuditLogRepository;
import com.saj.billing.repository.PawnBillRepository;
import com.saj.billing.service.CustomerService;
import com.saj.billing.service.PawnBillService;
import com.saj.billing.service.SequenceGeneratorService;
import com.saj.billing.service.StorageService;
import com.saj.billing.service.TamilNumberToWordsConverter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

public class PawnBillServiceTransactionTest {

    private FakePawnBillRepository pawnBillRepository;
    private FakeAuditLogRepository auditLogRepository;
    private StubSequenceGeneratorService sequenceGeneratorService;
    private StubCustomerService customerService;
    private TamilNumberToWordsConverter tamilWordsConverter;
    private StubStorageService storageService;
    private PawnBillService pawnBillService;

    private CreateBillRequest request;

    @BeforeEach
    void setUp() {
        pawnBillRepository = new FakePawnBillRepository();
        auditLogRepository = new FakeAuditLogRepository();
        sequenceGeneratorService = new StubSequenceGeneratorService();
        customerService = new StubCustomerService();
        tamilWordsConverter = new TamilNumberToWordsConverter();
        storageService = new StubStorageService();

        pawnBillService = new PawnBillService(
                pawnBillRepository,
                sequenceGeneratorService,
                customerService,
                tamilWordsConverter,
                storageService,
                auditLogRepository
        );

        request = new CreateBillRequest();
        request.setCustomerName("Muthuvel");
        request.setCustomerPhone("9876543210");
        request.setCustomerAddress("12 North Street");
        request.setVillage("Ambur");
        request.setPinCode("635802");
        request.setPawnDate(LocalDate.of(2026, 11, 16));
        request.setPawnAmount(new BigDecimal("50000.00"));
        request.setValuation(new BigDecimal("65000.00"));

        PawnItemDto item = new PawnItemDto(
                "GOLD",
                "Gold Chain 22K",
                "22K",
                1,
                new BigDecimal("12.500"),
                new BigDecimal("12.000")
        );
        request.setItems(List.of(item));
    }

    @Test
    @DisplayName("Test Duplicate Identifier Prevention: Duplicate Bill ID throws DuplicateIdentifierException")
    void testDuplicateBillIdPrevention() {
        sequenceGeneratorService.nextBillId = "SAJ-2026-161101";
        sequenceGeneratorService.nextPawnNumber = "A-000001";
        pawnBillRepository.existingBillIds.add("SAJ-2026-161101");

        assertThrows(DuplicateIdentifierException.class, () -> {
            pawnBillService.createPawnBill(request);
        });

        assertEquals(0, pawnBillRepository.saveCount);
    }

    @Test
    @DisplayName("Test Duplicate Identifier Prevention: Duplicate Pawn Number throws DuplicateIdentifierException")
    void testDuplicatePawnNumberPrevention() {
        sequenceGeneratorService.nextBillId = "SAJ-2026-161101";
        sequenceGeneratorService.nextPawnNumber = "A-000001";
        pawnBillRepository.existingPawnNumbers.add("A-000001");

        assertThrows(DuplicateIdentifierException.class, () -> {
            pawnBillService.createPawnBill(request);
        });

        assertEquals(0, pawnBillRepository.saveCount);
    }

    @Test
    @DisplayName("Test Transaction Failure Triggers Rollback: Storage failure prevents saving bill")
    void testTransactionRollbackOnStorageFailure() {
        sequenceGeneratorService.nextBillId = "SAJ-2026-161101";
        sequenceGeneratorService.nextPawnNumber = "A-000001";
        storageService.shouldThrowIoException = true;

        assertThrows(IOException.class, () -> {
            pawnBillService.createPawnBill(request);
        });

        // Ensure bill is never committed
        assertEquals(0, pawnBillRepository.saveCount);
    }

    @Test
    @DisplayName("Test Successful Bill Creation inside Transaction")
    void testSuccessfulBillCreation() throws Exception {
        sequenceGeneratorService.nextBillId = "SAJ-2026-161101";
        sequenceGeneratorService.nextPawnNumber = "A-000001";

        PawnBill bill = pawnBillService.createPawnBill(request);

        assertNotNull(bill);
        assertEquals("SAJ-2026-161101", bill.getBillId());
        assertEquals("A-000001", bill.getPawnNumber());
        assertEquals("ஐம்பதாயிரம் ரூபாய் மட்டும்", bill.getPawnAmountWordsTamil());
        assertEquals(new BigDecimal("12.500"), bill.getGrossWeightGrams());
        assertEquals(new BigDecimal("12.000"), bill.getNetWeightGrams());
        assertEquals(1, bill.getTotalItemCount());
        assertEquals(new BigDecimal("50000.00"), bill.getPawnAmount());
        assertEquals(new BigDecimal("65000.00"), bill.getValuation());
        assertEquals("ACTIVE", bill.getStatus());
        assertFalse(bill.getIsDuplicate());

        assertEquals(1, pawnBillRepository.saveCount);
        assertEquals(1, auditLogRepository.saveCount);
    }

    // Clean stubs
    static class StubSequenceGeneratorService extends SequenceGeneratorService {
        String nextBillId = "SAJ-2026-161101";
        String nextPawnNumber = "A-000001";

        public StubSequenceGeneratorService() {
            super(null, null);
        }

        @Override
        public String generateNextBillId(LocalDate date) {
            return nextBillId;
        }

        @Override
        public String generateNextPawnNumber() {
            return nextPawnNumber;
        }
    }

    static class StubCustomerService extends CustomerService {
        public StubCustomerService() {
            super(null, null);
        }

        @Override
        public Customer getOrCreateCustomer(String name, String phone, String address, String village, String pinCode, String photoData) {
            return new Customer("cust-123", name, phone, address, village, pinCode, null);
        }
    }

    static class StubStorageService extends StorageService {
        boolean shouldThrowIoException = false;

        public StubStorageService() {
            super(new com.saj.billing.config.StorageProperties());
        }

        @Override
        public String saveBillDocument(String billId, String content, boolean isDuplicate) throws IOException {
            if (shouldThrowIoException) {
                throw new IOException("Simulated storage write error for transaction rollback test");
            }
            return "/data/bills/" + billId + ".html";
        }
    }

    static class FakePawnBillRepository implements PawnBillRepository {
        Set<String> existingBillIds = new HashSet<>();
        Set<String> existingPawnNumbers = new HashSet<>();
        int saveCount = 0;

        @Override public boolean existsByBillId(String billId) { return existingBillIds.contains(billId); }
        @Override public boolean existsByPawnNumber(String pawnNumber) { return existingPawnNumbers.contains(pawnNumber); }
        @Override public Optional<PawnBill> findByBillId(String billId) { return Optional.empty(); }
        @Override public Optional<PawnBill> findByPawnNumber(String pawnNumber) { return Optional.empty(); }
        @Override public List<PawnBill> findByPawnDate(LocalDate pawnDate) { return List.of(); }
        @Override public List<PawnBill> findByPawnDateBetween(LocalDate startDate, LocalDate endDate) { return List.of(); }
        @Override public List<PawnBill> findTop50ByOrderByCreatedAtDesc() { return List.of(); }

        @Override public <S extends PawnBill> S save(S entity) {
            saveCount++;
            return entity;
        }

        @Override public void flush() {}
        @Override public <S extends PawnBill> S saveAndFlush(S entity) { return save(entity); }
        @Override public <S extends PawnBill> List<S> saveAllAndFlush(Iterable<S> entities) { return null; }
        @Override public void deleteAllInBatch(Iterable<PawnBill> entities) {}
        @Override public void deleteAllByIdInBatch(Iterable<String> strings) {}
        @Override public void deleteAllInBatch() {}
        @Override public PawnBill getOne(String s) { return null; }
        @Override public PawnBill getById(String s) { return null; }
        @Override public PawnBill getReferenceById(String s) { return null; }
        @Override public <S extends PawnBill> Optional<S> findOne(Example<S> example) { return Optional.empty(); }
        @Override public <S extends PawnBill> List<S> findAll(Example<S> example) { return null; }
        @Override public <S extends PawnBill> List<S> findAll(Example<S> example, Sort sort) { return null; }
        @Override public <S extends PawnBill> Page<S> findAll(Example<S> example, Pageable pageable) { return null; }
        @Override public <S extends PawnBill> long count(Example<S> example) { return 0; }
        @Override public <S extends PawnBill> boolean exists(Example<S> example) { return false; }
        @Override public <S extends PawnBill, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
        @Override public <S extends PawnBill> List<S> saveAll(Iterable<S> entities) { return null; }
        @Override public Optional<PawnBill> findById(String s) { return Optional.empty(); }
        @Override public boolean existsById(String s) { return false; }
        @Override public List<PawnBill> findAll() { return List.of(); }
        @Override public List<PawnBill> findAllById(Iterable<String> strings) { return List.of(); }
        @Override public long count() { return 0; }
        @Override public void deleteById(String s) {}
        @Override public void delete(PawnBill entity) {}
        @Override public void deleteAllById(Iterable<? extends String> strings) {}
        @Override public void deleteAll(Iterable<? extends PawnBill> entities) {}
        @Override public void deleteAll() {}
        @Override public List<PawnBill> findAll(Sort sort) { return List.of(); }
        @Override public Page<PawnBill> findAll(Pageable pageable) { return null; }
    }

    static class FakeAuditLogRepository implements AuditLogRepository {
        int saveCount = 0;
        @Override public <S extends AuditLog> S save(S entity) { saveCount++; return entity; }
        @Override public List<AuditLog> findByEntityTypeAndEntityIdOrderByCreatedAtDesc(String entityType, String entityId) { return List.of(); }
        @Override public void flush() {}
        @Override public <S extends AuditLog> S saveAndFlush(S entity) { return save(entity); }
        @Override public <S extends AuditLog> List<S> saveAllAndFlush(Iterable<S> entities) { return null; }
        @Override public void deleteAllInBatch(Iterable<AuditLog> entities) {}
        @Override public void deleteAllByIdInBatch(Iterable<String> strings) {}
        @Override public void deleteAllInBatch() {}
        @Override public AuditLog getOne(String s) { return null; }
        @Override public AuditLog getById(String s) { return null; }
        @Override public AuditLog getReferenceById(String s) { return null; }
        @Override public <S extends AuditLog> Optional<S> findOne(Example<S> example) { return Optional.empty(); }
        @Override public <S extends AuditLog> List<S> findAll(Example<S> example) { return null; }
        @Override public <S extends AuditLog> List<S> findAll(Example<S> example, Sort sort) { return null; }
        @Override public <S extends AuditLog> Page<S> findAll(Example<S> example, Pageable pageable) { return null; }
        @Override public <S extends AuditLog> long count(Example<S> example) { return 0; }
        @Override public <S extends AuditLog> boolean exists(Example<S> example) { return false; }
        @Override public <S extends AuditLog, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
        @Override public <S extends AuditLog> List<S> saveAll(Iterable<S> entities) { return null; }
        @Override public Optional<AuditLog> findById(String s) { return Optional.empty(); }
        @Override public boolean existsById(String s) { return false; }
        @Override public List<AuditLog> findAll() { return List.of(); }
        @Override public List<AuditLog> findAllById(Iterable<String> strings) { return List.of(); }
        @Override public long count() { return 0; }
        @Override public void deleteById(String s) {}
        @Override public void delete(AuditLog entity) {}
        @Override public void deleteAllById(Iterable<? extends String> strings) {}
        @Override public void deleteAll(Iterable<? extends AuditLog> entities) {}
        @Override public void deleteAll() {}
        @Override public List<AuditLog> findAll(Sort sort) { return List.of(); }
        @Override public Page<AuditLog> findAll(Pageable pageable) { return null; }
    }
}
