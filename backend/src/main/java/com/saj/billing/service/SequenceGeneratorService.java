package com.saj.billing.service;

import com.saj.billing.exception.DailyBillLimitExceededException;
import com.saj.billing.exception.InvalidIdentifierFormatException;
import com.saj.billing.model.BillDailySequence;
import com.saj.billing.model.PawnSequence;
import com.saj.billing.repository.BillDailySequenceRepository;
import com.saj.billing.repository.PawnSequenceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

@Service
public class SequenceGeneratorService {

    private static final int MAX_DAILY_BILLS = 99;
    private static final int MAX_PAWN_NUMBER_PER_PREFIX = 999999;
    private static final Pattern BILL_ID_PATTERN = Pattern.compile("^SAJ-\\d{4}-\\d{2}\\d{2}(0[1-9]|[1-8][0-9]|9[0-9])$");
    private static final Pattern PAWN_NUMBER_PATTERN = Pattern.compile("^[A-Z]+-\\d{6}$");

    private final BillDailySequenceRepository billDailySequenceRepository;
    private final PawnSequenceRepository pawnSequenceRepository;

    public SequenceGeneratorService(BillDailySequenceRepository billDailySequenceRepository,
                                    PawnSequenceRepository pawnSequenceRepository) {
        this.billDailySequenceRepository = billDailySequenceRepository;
        this.pawnSequenceRepository = pawnSequenceRepository;
    }

    /**
     * Generates the next atomic Bill ID for the given date.
     * Format: SAJ-YYYY-DDMMNN (e.g., SAJ-2026-061101)
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public String generateNextBillId(LocalDate date) {
        final LocalDate targetDate = (date != null) ? date : LocalDate.now();

        BillDailySequence sequence = billDailySequenceRepository.findByBillDate(targetDate)
                .orElseGet(() -> new BillDailySequence(targetDate, 0, LocalDateTime.now()));

        if (sequence.getLastNumber() >= MAX_DAILY_BILLS) {
            throw new DailyBillLimitExceededException(
                    "Daily bill limit of " + MAX_DAILY_BILLS + " reached for date: " + targetDate
            );
        }

        int nextSerial = sequence.getLastNumber() + 1;
        sequence.setLastNumber(nextSerial);
        sequence.setUpdatedAt(LocalDateTime.now());
        billDailySequenceRepository.save(sequence);

        String billId = String.format("SAJ-%04d-%02d%02d%02d",
                targetDate.getYear(),
                targetDate.getDayOfMonth(),
                targetDate.getMonthValue(),
                nextSerial);

        validateBillId(billId);
        return billId;
    }

    /**
     * Generates the next continuous Pawn Number (e.g., A-000001, A-999999 -> B-000001, Z-999999 -> AA-000001).
     */
    @Transactional(propagation = Propagation.MANDATORY)
    public String generateNextPawnNumber() {
        PawnSequence sequence = pawnSequenceRepository.findById(1)
                .orElseGet(() -> new PawnSequence(1, "A", 0, LocalDateTime.now()));

        String currentPrefix = sequence.getCurrentPrefix() != null ? sequence.getCurrentPrefix().trim().toUpperCase() : "A";
        int lastNumber = sequence.getLastNumber() != null ? sequence.getLastNumber() : 0;

        String nextPrefix;
        int nextNumber;

        if (lastNumber < MAX_PAWN_NUMBER_PER_PREFIX) {
            nextPrefix = currentPrefix;
            nextNumber = lastNumber + 1;
        } else {
            // Rollover prefix using Excel base-26 column logic
            nextPrefix = getNextExcelPrefix(currentPrefix);
            nextNumber = 1;
        }

        sequence.setCurrentPrefix(nextPrefix);
        sequence.setLastNumber(nextNumber);
        sequence.setUpdatedAt(LocalDateTime.now());
        pawnSequenceRepository.save(sequence);

        String pawnNumber = String.format("%s-%06d", nextPrefix, nextNumber);
        validatePawnNumber(pawnNumber);
        return pawnNumber;
    }

    public static void validateBillId(String billId) {
        if (billId == null || !BILL_ID_PATTERN.matcher(billId).matches()) {
            throw new InvalidIdentifierFormatException("Invalid Bill ID format: " + billId + ". Expected SAJ-YYYY-DDMMNN (NN: 01-99).");
        }
    }

    public static void validatePawnNumber(String pawnNumber) {
        if (pawnNumber == null || !PAWN_NUMBER_PATTERN.matcher(pawnNumber).matches()) {
            throw new InvalidIdentifierFormatException("Invalid Pawn Number format: " + pawnNumber + ". Expected [A-Z]+-000000.");
        }
    }

    public static String getNextExcelPrefix(String currentPrefix) {
        long index = fromExcelPrefix(currentPrefix);
        return toExcelPrefix(index + 1);
    }

    public static String toExcelPrefix(long n) {
        if (n <= 0) {
            throw new IllegalArgumentException("Index must be greater than zero");
        }
        StringBuilder sb = new StringBuilder();
        while (n > 0) {
            n--;
            sb.insert(0, (char) ('A' + (n % 26)));
            n /= 26;
        }
        return sb.toString();
    }

    public static long fromExcelPrefix(String prefix) {
        if (prefix == null || prefix.trim().isEmpty()) {
            throw new IllegalArgumentException("Prefix cannot be empty");
        }
        long result = 0;
        for (char c : prefix.trim().toUpperCase().toCharArray()) {
            if (c < 'A' || c > 'Z') {
                throw new IllegalArgumentException("Invalid prefix character: " + c);
            }
            result = result * 26 + (c - 'A' + 1);
        }
        return result;
    }
}
