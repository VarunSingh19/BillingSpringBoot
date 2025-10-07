package com.billing.billing.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public class ItemRequest {

    @NotBlank(message = "Item name is required")
    @Pattern(regexp = "[A-Z][A-Za-z0-9 ]*", message = "Item name must be capitalized")
    private String name;

    @NotBlank(message = "HSN number is required")
    private String hsnNumber;

    @NotBlank(message = "Item type is required")
    @Pattern(regexp = "(Ltr|Kg)", message = "Type must be either 'Ltr' or 'Kg'")
    private String type;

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