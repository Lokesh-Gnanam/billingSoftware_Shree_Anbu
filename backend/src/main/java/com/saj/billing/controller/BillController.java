package com.saj.billing.controller;

import com.saj.billing.dto.BillResponse;
import com.saj.billing.dto.CreateBillRequest;
import com.saj.billing.model.PawnBill;
import com.saj.billing.service.PawnBillService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/bills")
public class BillController {

    private final PawnBillService pawnBillService;

    public BillController(PawnBillService pawnBillService) {
        this.pawnBillService = pawnBillService;
    }

    @PostMapping
    public ResponseEntity<BillResponse> createBill(@Valid @RequestBody CreateBillRequest request) throws IOException {
        PawnBill bill = pawnBillService.createPawnBill(request);
        return new ResponseEntity<>(BillResponse.fromEntity(bill), HttpStatus.CREATED);
    }

    @GetMapping("/{billId}")
    public ResponseEntity<BillResponse> getBillById(@PathVariable String billId) {
        PawnBill bill = pawnBillService.findByBillId(billId);
        return ResponseEntity.ok(BillResponse.fromEntity(bill));
    }

    @GetMapping("/pawn/{pawnNumber}")
    public ResponseEntity<BillResponse> getBillByPawnNumber(@PathVariable String pawnNumber) {
        PawnBill bill = pawnBillService.findByPawnNumber(pawnNumber);
        return ResponseEntity.ok(BillResponse.fromEntity(bill));
    }

    @GetMapping("/recent")
    public ResponseEntity<List<BillResponse>> getRecentBills() {
        List<PawnBill> bills = pawnBillService.findRecentBills();
        return ResponseEntity.ok(bills.stream().map(BillResponse::fromEntity).collect(Collectors.toList()));
    }

    @PostMapping("/{billId}/reprint")
    public ResponseEntity<BillResponse> reprintBill(@PathVariable String billId) throws IOException {
        PawnBill bill = pawnBillService.markReprintAsDuplicate(billId);
        return ResponseEntity.ok(BillResponse.fromEntity(bill));
    }

    @PostMapping("/{billId}/void")
    public ResponseEntity<BillResponse> voidBill(@PathVariable String billId, @RequestBody Map<String, String> body) {
        String reason = body.getOrDefault("reason", "Voided by user");
        PawnBill bill = pawnBillService.voidBill(billId, reason);
        return ResponseEntity.ok(BillResponse.fromEntity(bill));
    }
}

