package com.billing.billing.dto;

import java.math.BigDecimal;
import java.util.List;

public class BillResponse {

    private String billNumber;
    private String partyName;
    private String gstNumber;
    private BigDecimal transportationCost;
    private List<BillItemResponse> items;
    private BigDecimal totalAmount;
    private BigDecimal gstAmount;
    private BigDecimal grandTotal;

    public BillResponse() {
    }

    public BillResponse(String billNumber, String partyName, String gstNumber, BigDecimal transportationCost,
            List<BillItemResponse> items, BigDecimal totalAmount, BigDecimal gstAmount,
            BigDecimal grandTotal) {
        this.billNumber = billNumber;
        this.partyName = partyName;
        this.gstNumber = gstNumber;
        this.transportationCost = transportationCost;
        this.items = items;
        this.totalAmount = totalAmount;
        this.gstAmount = gstAmount;
        this.grandTotal = grandTotal;
    }

    public String getBillNumber() {
        return billNumber;
    }

    public void setBillNumber(String billNumber) {
        this.billNumber = billNumber;
    }

    public String getPartyName() {
        return partyName;
    }

    public void setPartyName(String partyName) {
        this.partyName = partyName;
    }

    public String getGstNumber() {
        return gstNumber;
    }

    public void setGstNumber(String gstNumber) {
        this.gstNumber = gstNumber;
    }

    public BigDecimal getTransportationCost() {
        return transportationCost;
    }

    public void setTransportationCost(BigDecimal transportationCost) {
        this.transportationCost = transportationCost;
    }

    public List<BillItemResponse> getItems() {
        return items;
    }

    public void setItems(List<BillItemResponse> items) {
        this.items = items;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getGstAmount() {
        return gstAmount;
    }

    public void setGstAmount(BigDecimal gstAmount) {
        this.gstAmount = gstAmount;
    }

    public BigDecimal getGrandTotal() {
        return grandTotal;
    }

    public void setGrandTotal(BigDecimal grandTotal) {
        this.grandTotal = grandTotal;
    }
}