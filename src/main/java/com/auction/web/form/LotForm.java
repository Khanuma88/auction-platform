package com.auction.web.form;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class LotForm {

    @NotBlank(message = "{lot.title.required}")
    @Size(max = 200, message = "{lot.title.size}")
    private String title;

    @NotNull(message = "{lot.category.required}")
    private Long categoryId;

    @Size(max = 2000, message = "{lot.sellerNotes.size}")
    private String sellerNotes;

    @Size(max = 4000, message = "{lot.description.size}")
    private String description;

    @NotNull(message = "{lot.startingPrice.required}")
    @DecimalMin(value = "0.01", message = "{lot.price.positive}")
    @Digits(integer = 10, fraction = 2, message = "{lot.price.format}")
    private BigDecimal startingPrice;

    @NotNull(message = "{lot.minIncrement.required}")
    @DecimalMin(value = "0.01", message = "{lot.price.positive}")
    @Digits(integer = 10, fraction = 2, message = "{lot.price.format}")
    private BigDecimal minIncrement = new BigDecimal("1.00");

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public String getSellerNotes() { return sellerNotes; }
    public void setSellerNotes(String sellerNotes) { this.sellerNotes = sellerNotes; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getStartingPrice() { return startingPrice; }
    public void setStartingPrice(BigDecimal startingPrice) { this.startingPrice = startingPrice; }
    public BigDecimal getMinIncrement() { return minIncrement; }
    public void setMinIncrement(BigDecimal minIncrement) { this.minIncrement = minIncrement; }
}