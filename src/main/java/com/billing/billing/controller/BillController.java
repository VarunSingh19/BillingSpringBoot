package com.billing.billing.controller;

import com.billing.billing.dto.BillRequest;
import com.billing.billing.dto.BillResponse;
import com.billing.billing.service.BillService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bills")
public class BillController {

    @Autowired
    private BillService billService;

    @PostMapping
    public ResponseEntity<BillResponse> createBill(@Valid @RequestBody BillRequest request) {
        BillResponse response = billService.createBill(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<BillResponse>> getAllBills() {
        List<BillResponse> bills = billService.getAllBills();
        return ResponseEntity.ok(bills);
    }

    @GetMapping("/{billNumber}")
    public ResponseEntity<BillResponse> getBillByBillNumber(@PathVariable String billNumber) {
        BillResponse bill = billService.getBillByBillNumber(billNumber);
        return ResponseEntity.ok(bill);
    }

    @PutMapping("/{billNumber}")
    public ResponseEntity<BillResponse> updateBill(@PathVariable String billNumber,
            @Valid @RequestBody BillRequest request) {
        BillResponse response = billService.updateBill(billNumber, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{billNumber}")
    public ResponseEntity<Void> deleteBill(@PathVariable String billNumber) {
        billService.deleteBill(billNumber);
        return ResponseEntity.noContent().build();
    }
}