package com.billing.billing.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

@Entity
@Table(name = "items")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    @NotBlank(message = "Item name is required")
    @Pattern(regexp = "[A-Z][A-Za-z0-9 ]*", message = "Item name must be capitalized")
    private String name;

    @Column(name = "hsn_number", nullable = false, length = 20)
    @NotBlank(message = "HSN number is required")
    private String hsnNumber;

    @Column(name = "type", nullable = false, length = 10)
    @Pattern(regexp = "(Ltr|Kg)", message = "Type must be either 'Ltr' or 'Kg'")
    private String type;

    public Item() {
    }

    public Item(String name, String hsnNumber, String type) {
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