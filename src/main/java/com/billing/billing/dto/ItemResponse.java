package com.billing.billing.dto;

public class ItemResponse {
    private Long id;
    private String name;
    private String hsnNumber;
    private String type;

    public ItemResponse() {
    }

    public ItemResponse(Long id, String name, String hsnNumber, String type) {
        this.id = id;
        this.name = name;
        this.hsnNumber = hsnNumber;
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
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
}