package com.saj.billing;

import com.saj.billing.exception.DailyBillLimitExceededException;
import com.saj.billing.model.BillDailySequence;
import com.saj.billing.model.PawnSequence;
import com.saj.billing.repository.BillDailySequenceRepository;
import com.saj.billing.repository.PawnSequenceRepository;
import com.saj.billing.service.SequenceGeneratorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Example;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.FluentQuery;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

public class SequenceGeneratorServiceTest {

    private FakeBillDailySequenceRepository billDailyRepo;
    private FakePawnSequenceRepository pawnRepo;
    private SequenceGeneratorService sequenceGeneratorService;

    private LocalDate dateNov6;
    private LocalDate dateNov7;

    @BeforeEach
    void setUp() {
        billDailyRepo = new FakeBillDailySequenceRepository();
        pawnRepo = new FakePawnSequenceRepository();
        sequenceGeneratorService = new SequenceGeneratorService(billDailyRepo, pawnRepo);

        dateNov6 = LocalDate.of(2026, 11, 6);
        dateNov7 = LocalDate.of(2026, 11, 7);
    }

    @Test
    @DisplayName("Test Daily Bill Numbering format: SAJ-YYYY-DDMMNN")
    void testDailyBillNumbering() {
        billDailyRepo.save(new BillDailySequence(dateNov6, 0, LocalDateTime.now()));

        String billId1 = sequenceGeneratorService.generateNextBillId(dateNov6);
        assertEquals("SAJ-2026-061101", billId1);

        String billId2 = sequenceGeneratorService.generateNextBillId(dateNov6);
        assertEquals("SAJ-2026-061102", billId2);

        assertEquals(2, billDailyRepo.findByBillDate(dateNov6).get().getLastNumber());
    }

    @Test
    @DisplayName("Test Daily Counter Reset to 01 on next calendar date")
    void testDailyCounterReset() {
        billDailyRepo.save(new BillDailySequence(dateNov6, 45, LocalDateTime.now()));

        String billIdDay1 = sequenceGeneratorService.generateNextBillId(dateNov6);
        assertEquals("SAJ-2026-061146", billIdDay1);

        // Next calendar date starts fresh at 0
        String billIdDay2 = sequenceGeneratorService.generateNextBillId(dateNov7);
        assertEquals("SAJ-2026-071101", billIdDay2);
        assertEquals(1, billDailyRepo.findByBillDate(dateNov7).get().getLastNumber());
    }

    @Test
    @DisplayName("Test 99-Bill Daily Limit: Throws DailyBillLimitExceededException on 100th bill")
    void testNinetyNineBillDailyLimit() {
        billDailyRepo.save(new BillDailySequence(dateNov6, 98, LocalDateTime.now()));

        // 99th bill must succeed
        String billId99 = sequenceGeneratorService.generateNextBillId(dateNov6);
        assertEquals("SAJ-2026-061199", billId99);

        // 100th bill must fail
        assertThrows(DailyBillLimitExceededException.class, () -> {
            sequenceGeneratorService.generateNextBillId(dateNov6);
        });
    }

    @Test
    @DisplayName("Test Pawn Sequence Rollover within same prefix (A-000001 to A-999999)")
    void testPawnSequenceWithinPrefix() {
        pawnRepo.save(new PawnSequence(1, "A", 0, LocalDateTime.now()));

        String pawn1 = sequenceGeneratorService.generateNextPawnNumber();
        assertEquals("A-000001", pawn1);

        PawnSequence current = pawnRepo.findById(1).get();
        current.setLastNumber(999998);
        pawnRepo.save(current);

        String pawn999999 = sequenceGeneratorService.generateNextPawnNumber();
        assertEquals("A-999999", pawn999999);
        assertEquals("A", pawnRepo.findById(1).get().getCurrentPrefix());
        assertEquals(999999, pawnRepo.findById(1).get().getLastNumber());
    }

    @Test
    @DisplayName("Test Alphabetic Rollover from Z-999999 to AA-000001")
    void testAlphabeticRolloverZtoAA() {
        pawnRepo.save(new PawnSequence(1, "Z", 999999, LocalDateTime.now()));

        String rolledOverPawnNumber = sequenceGeneratorService.generateNextPawnNumber();
        assertEquals("AA-000001", rolledOverPawnNumber);
        assertEquals("AA", pawnRepo.findById(1).get().getCurrentPrefix());
        assertEquals(1, pawnRepo.findById(1).get().getLastNumber());
    }

    @Test
    @DisplayName("Test Excel-Style Base-26 Alphabet Prefix Generator")
    void testExcelStyleBase26Alphabet() {
        assertEquals("A", SequenceGeneratorService.toExcelPrefix(1));
        assertEquals("B", SequenceGeneratorService.toExcelPrefix(2));
        assertEquals("Z", SequenceGeneratorService.toExcelPrefix(26));
        assertEquals("AA", SequenceGeneratorService.toExcelPrefix(27));
        assertEquals("AB", SequenceGeneratorService.toExcelPrefix(28));
        assertEquals("AZ", SequenceGeneratorService.toExcelPrefix(52));
        assertEquals("BA", SequenceGeneratorService.toExcelPrefix(53));
        assertEquals("ZZ", SequenceGeneratorService.toExcelPrefix(702));
        assertEquals("AAA", SequenceGeneratorService.toExcelPrefix(703));

        assertEquals(1, SequenceGeneratorService.fromExcelPrefix("A"));
        assertEquals(26, SequenceGeneratorService.fromExcelPrefix("Z"));
        assertEquals(27, SequenceGeneratorService.fromExcelPrefix("AA"));
        assertEquals(52, SequenceGeneratorService.fromExcelPrefix("AZ"));
        assertEquals(53, SequenceGeneratorService.fromExcelPrefix("BA"));
        assertEquals(702, SequenceGeneratorService.fromExcelPrefix("ZZ"));
        assertEquals(703, SequenceGeneratorService.fromExcelPrefix("AAA"));

        assertEquals("B", SequenceGeneratorService.getNextExcelPrefix("A"));
        assertEquals("AA", SequenceGeneratorService.getNextExcelPrefix("Z"));
        assertEquals("BA", SequenceGeneratorService.getNextExcelPrefix("AZ"));
    }

    // In-memory test fakes with zero mocking overhead
    static class FakeBillDailySequenceRepository implements BillDailySequenceRepository {
        private final Map<LocalDate, BillDailySequence> store = new HashMap<>();

        @Override
        public Optional<BillDailySequence> findByBillDate(LocalDate billDate) {
            return Optional.ofNullable(store.get(billDate));
        }

        @Override
        public <S extends BillDailySequence> S save(S entity) {
            store.put(entity.getBillDate(), entity);
            return entity;
        }

        @Override public Optional<BillDailySequence> findById(LocalDate localDate) { return findByBillDate(localDate); }
        @Override public boolean existsById(LocalDate localDate) { return store.containsKey(localDate); }
        @Override public <S extends BillDailySequence> List<S> saveAll(Iterable<S> entities) { return null; }
        @Override public List<BillDailySequence> findAll() { return new ArrayList<>(store.values()); }
        @Override public List<BillDailySequence> findAllById(Iterable<LocalDate> localDates) { return null; }
        @Override public long count() { return store.size(); }
        @Override public void deleteById(LocalDate localDate) { store.remove(localDate); }
        @Override public void delete(BillDailySequence entity) { store.remove(entity.getBillDate()); }
        @Override public void deleteAllById(Iterable<? extends LocalDate> localDates) {}
        @Override public void deleteAll(Iterable<? extends BillDailySequence> entities) {}
        @Override public void deleteAll() { store.clear(); }
        @Override public void flush() {}
        @Override public <S extends BillDailySequence> S saveAndFlush(S entity) { return save(entity); }
        @Override public <S extends BillDailySequence> List<S> saveAllAndFlush(Iterable<S> entities) { return null; }
        @Override public void deleteAllInBatch(Iterable<BillDailySequence> entities) {}
        @Override public void deleteAllByIdInBatch(Iterable<LocalDate> localDates) {}
        @Override public void deleteAllInBatch() {}
        @Override public BillDailySequence getOne(LocalDate localDate) { return store.get(localDate); }
        @Override public BillDailySequence getById(LocalDate localDate) { return store.get(localDate); }
        @Override public BillDailySequence getReferenceById(LocalDate localDate) { return store.get(localDate); }
        @Override public <S extends BillDailySequence> Optional<S> findOne(Example<S> example) { return Optional.empty(); }
        @Override public <S extends BillDailySequence> List<S> findAll(Example<S> example) { return null; }
        @Override public <S extends BillDailySequence> List<S> findAll(Example<S> example, Sort sort) { return null; }
        @Override public <S extends BillDailySequence> Page<S> findAll(Example<S> example, Pageable pageable) { return null; }
        @Override public <S extends BillDailySequence> long count(Example<S> example) { return 0; }
        @Override public <S extends BillDailySequence> boolean exists(Example<S> example) { return false; }
        @Override public <S extends BillDailySequence, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
        @Override public List<BillDailySequence> findAll(Sort sort) { return null; }
        @Override public Page<BillDailySequence> findAll(Pageable pageable) { return null; }
    }

    static class FakePawnSequenceRepository implements PawnSequenceRepository {
        private final Map<Integer, PawnSequence> store = new HashMap<>();

        @Override
        public Optional<PawnSequence> findById(Integer id) {
            return Optional.ofNullable(store.get(id));
        }

        @Override
        public <S extends PawnSequence> S save(S entity) {
            store.put(entity.getId(), entity);
            return entity;
        }

        @Override public boolean existsById(Integer integer) { return store.containsKey(integer); }
        @Override public <S extends PawnSequence> List<S> saveAll(Iterable<S> entities) { return null; }
        @Override public List<PawnSequence> findAll() { return new ArrayList<>(store.values()); }
        @Override public List<PawnSequence> findAllById(Iterable<Integer> integers) { return null; }
        @Override public long count() { return store.size(); }
        @Override public void deleteById(Integer integer) { store.remove(integer); }
        @Override public void delete(PawnSequence entity) { store.remove(entity.getId()); }
        @Override public void deleteAllById(Iterable<? extends Integer> integers) {}
        @Override public void deleteAll(Iterable<? extends PawnSequence> entities) {}
        @Override public void deleteAll() { store.clear(); }
        @Override public void flush() {}
        @Override public <S extends PawnSequence> S saveAndFlush(S entity) { return save(entity); }
        @Override public <S extends PawnSequence> List<S> saveAllAndFlush(Iterable<S> entities) { return null; }
        @Override public void deleteAllInBatch(Iterable<PawnSequence> entities) {}
        @Override public void deleteAllByIdInBatch(Iterable<Integer> integers) {}
        @Override public void deleteAllInBatch() {}
        @Override public PawnSequence getOne(Integer integer) { return store.get(integer); }
        @Override public PawnSequence getById(Integer integer) { return store.get(integer); }
        @Override public PawnSequence getReferenceById(Integer integer) { return store.get(integer); }
        @Override public <S extends PawnSequence> Optional<S> findOne(Example<S> example) { return Optional.empty(); }
        @Override public <S extends PawnSequence> List<S> findAll(Example<S> example) { return null; }
        @Override public <S extends PawnSequence> List<S> findAll(Example<S> example, Sort sort) { return null; }
        @Override public <S extends PawnSequence> Page<S> findAll(Example<S> example, Pageable pageable) { return null; }
        @Override public <S extends PawnSequence> long count(Example<S> example) { return 0; }
        @Override public <S extends PawnSequence> boolean exists(Example<S> example) { return false; }
        @Override public <S extends PawnSequence, R> R findBy(Example<S> example, Function<FluentQuery.FetchableFluentQuery<S>, R> queryFunction) { return null; }
        @Override public List<PawnSequence> findAll(Sort sort) { return null; }
        @Override public Page<PawnSequence> findAll(Pageable pageable) { return null; }
    }
}
