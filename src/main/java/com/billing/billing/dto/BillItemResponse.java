package com.billing.billing.dto;

import java.math.BigDecimal;

public class BillItemResponse {

    private String itemName;
    private String hsnNumber;
    private String type;
    private Integer quantity;
    private BigDecimal rate;
    private BigDecimal amount;

    public BillItemResponse() {
    }

    public BillItemResponse(String itemName, String hsnNumber, String type, Integer quantity, BigDecimal rate,
            BigDecimal amount) {
        this.itemName = itemName;
        this.hsnNumber = hsnNumber;
        this.type = type;
        this.quantity = quantity;
        this.rate = rate;
        this.amount = amount;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getHsnNumber() {
        return hsnNumber;
    }

    public void setHsnNumber(String hsnNumber) {
        this.hsnNumber = hsnNumber;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}