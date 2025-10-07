package com.billing.billing.service.impl;

import com.billing.billing.dto.BillItemRequest;
import com.billing.billing.dto.BillItemResponse;
import com.billing.billing.dto.BillRequest;
import com.billing.billing.dto.BillResponse;
import com.billing.billing.entity.Bill;
import com.billing.billing.entity.BillItem;
import com.billing.billing.entity.Item;
import com.billing.billing.repository.BillRepository;
import com.billing.billing.repository.ItemRepository;
import com.billing.billing.service.BillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BillServiceImpl implements BillService {

    @Autowired
    private BillRepository billRepository;

    @Autowired
    private ItemRepository itemRepository;

    private static final BigDecimal GST_RATE = BigDecimal.valueOf(0.18);

    @Override
    public BillResponse createBill(BillRequest request) {
        if (billRepository.existsByBillNumber(request.getBillNumber())) {
            throw new RuntimeException("Bill with number '" + request.getBillNumber() + "' already exists");
        }

        Bill bill = new Bill();
        bill.setBillNumber(request.getBillNumber());
        bill.setPartyName(request.getPartyName());
        bill.setGstNumber(request.getGstNumber());
        bill.setTransportationCost(request.getTransportationCost());

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (BillItemRequest itemReq : request.getItems()) {
            Item item = itemRepository.findByNameIgnoreCase(itemReq.getItemName())
                    .orElseThrow(() -> new RuntimeException("Item not found: " + itemReq.getItemName()));

            BillItem billItem = new BillItem();
            billItem.setItemName(itemReq.getItemName().toUpperCase());
            billItem.setHsnNumber(item.getHsnNumber());
            billItem.setType(item.getType());
            billItem.setQuantity(itemReq.getQuantity());
            billItem.setRate(itemReq.getRate());
            BigDecimal amount = itemReq.getRate().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            billItem.setAmount(amount);
            billItem.setBill(bill);

            bill.getItemList().add(billItem);
            totalAmount = totalAmount.add(amount);
        }

        BigDecimal gstAmount = totalAmount.multiply(GST_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal grandTotal = totalAmount.add(gstAmount).add(request.getTransportationCost());

        bill.setTotalAmount(totalAmount);
        bill.setGstAmount(gstAmount);
        bill.setGrandTotal(grandTotal);

        bill = billRepository.save(bill);

        List<BillItemResponse> items = bill.getItemList().stream()
                .map(bi -> new BillItemResponse(bi.getItemName(), bi.getHsnNumber(), bi.getType(),
                        bi.getQuantity(), bi.getRate(), bi.getAmount()))
                .collect(Collectors.toList());

        return new BillResponse(bill.getBillNumber(), bill.getPartyName(), bill.getGstNumber(),
                bill.getTransportationCost(), items, bill.getTotalAmount(), bill.getGstAmount(),
                bill.getGrandTotal());
    }

    @Override
    public BillResponse getBillByBillNumber(String billNumber) {
        Bill bill = billRepository.findByBillNumber(billNumber)
                .orElseThrow(() -> new RuntimeException("Bill not found with bill number: " + billNumber));

        List<BillItemResponse> items = bill.getItemList().stream()
                .map(bi -> new BillItemResponse(bi.getItemName(), bi.getHsnNumber(), bi.getType(),
                        bi.getQuantity(), bi.getRate(), bi.getAmount()))
                .collect(Collectors.toList());

        return new BillResponse(bill.getBillNumber(), bill.getPartyName(), bill.getGstNumber(),
                bill.getTransportationCost(), items, bill.getTotalAmount(), bill.getGstAmount(),
                bill.getGrandTotal());
    }

    @Override
    public List<BillResponse> getAllBills() {
        return billRepository.findAll().stream()
                .map(bill -> {
                    List<BillItemResponse> items = bill.getItemList().stream()
                            .map(bi -> new BillItemResponse(bi.getItemName(), bi.getHsnNumber(), bi.getType(),
                                    bi.getQuantity(), bi.getRate(), bi.getAmount()))
                            .collect(Collectors.toList());
                    return new BillResponse(bill.getBillNumber(), bill.getPartyName(), bill.getGstNumber(),
                            bill.getTransportationCost(), items, bill.getTotalAmount(), bill.getGstAmount(),
                            bill.getGrandTotal());
                })
                .collect(Collectors.toList());
    }

    @Override
    public BillResponse updateBill(String billNumber, BillRequest request) {
        Bill bill = billRepository.findByBillNumber(billNumber)
                .orElseThrow(() -> new RuntimeException("Bill not found with bill number: " + billNumber));

        if (!bill.getBillNumber().equals(request.getBillNumber()) &&
                billRepository.existsByBillNumber(request.getBillNumber())) {
            throw new RuntimeException("Bill with number '" + request.getBillNumber() + "' already exists");
        }

        bill.setBillNumber(request.getBillNumber());
        bill.setPartyName(request.getPartyName());
        bill.setGstNumber(request.getGstNumber());
        bill.setTransportationCost(request.getTransportationCost());

        bill.getItemList().clear(); // Clear existing items

        BigDecimal totalAmount = BigDecimal.ZERO;
        for (BillItemRequest itemReq : request.getItems()) {
            Item item = itemRepository.findByNameIgnoreCase(itemReq.getItemName())
                    .orElseThrow(() -> new RuntimeException("Item not found: " + itemReq.getItemName()));

            BillItem billItem = new BillItem();
            billItem.setItemName(itemReq.getItemName().toUpperCase());
            billItem.setHsnNumber(item.getHsnNumber());
            billItem.setType(item.getType());
            billItem.setQuantity(itemReq.getQuantity());
            billItem.setRate(itemReq.getRate());
            BigDecimal amount = itemReq.getRate().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            billItem.setAmount(amount);
            billItem.setBill(bill);

            bill.getItemList().add(billItem);
            totalAmount = totalAmount.add(amount);
        }

        BigDecimal gstAmount = totalAmount.multiply(GST_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal grandTotal = totalAmount.add(gstAmount).add(request.getTransportationCost());

        bill.setTotalAmount(totalAmount);
        bill.setGstAmount(gstAmount);
        bill.setGrandTotal(grandTotal);

        bill = billRepository.save(bill);

        List<BillItemResponse> items = bill.getItemList().stream()
                .map(bi -> new BillItemResponse(bi.getItemName(), bi.getHsnNumber(), bi.getType(),
                        bi.getQuantity(), bi.getRate(), bi.getAmount()))
                .collect(Collectors.toList());

        return new BillResponse(bill.getBillNumber(), bill.getPartyName(), bill.getGstNumber(),
                bill.getTransportationCost(), items, bill.getTotalAmount(), bill.getGstAmount(),
                bill.getGrandTotal());
    }

    @Override
    public void deleteBill(String billNumber) {
        if (!billRepository.existsByBillNumber(billNumber)) {
            throw new RuntimeException("Bill not found with bill number: " + billNumber);
        }
        billRepository.deleteByBillNumber(billNumber);
    }
}