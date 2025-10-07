package com.billing.billing.service;

import com.billing.billing.dto.BillRequest;
import com.billing.billing.dto.BillResponse;

import java.util.List;

public interface BillService {

    BillResponse createBill(BillRequest request);

    BillResponse getBillByBillNumber(String billNumber);

    List<BillResponse> getAllBills();

    BillResponse updateBill(String billNumber, BillRequest request);

    void deleteBill(String billNumber);
}