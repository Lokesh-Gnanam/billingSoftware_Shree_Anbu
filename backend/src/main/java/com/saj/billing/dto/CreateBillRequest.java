package com.saj.billing.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class CreateBillRequest {

    @NotBlank(message = "Customer name is required")
    private String customerName;

    private String customerPhone;

    @NotBlank(message = "Customer full address is required")
    private String customerAddress;

    @NotBlank(message = "Village is required")
    private String village;

    @NotBlank(message = "PIN code is required")
    private String pinCode;

    // Optional base64 or path for customer photograph (captured via webcam or file upload)
    private String customerPhotoData;

    private LocalDate pawnDate;

    @NotNull(message = "Pawn amount is required")
    @DecimalMin(value = "1.00", message = "Pawn amount must be at least 1.00")
    private BigDecimal pawnAmount;

    @NotNull(message = "Valuation is required")
    @DecimalMin(value = "1.00", message = "Valuation must be positive")
    private BigDecimal valuation;

    @NotEmpty(message = "At least one pledged item is required")
    @Valid
    private List<PawnItemDto> items;

    public CreateBillRequest() {}

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerPhone() { return customerPhone; }
    public void setCustomerPhone(String customerPhone) { this.customerPhone = customerPhone; }

    public String getCustomerAddress() { return customerAddress; }
    public void setCustomerAddress(String customerAddress) { this.customerAddress = customerAddress; }

    public String getVillage() { return village; }
    public void setVillage(String village) { this.village = village; }

    public String getPinCode() { return pinCode; }
    public void setPinCode(String pinCode) { this.pinCode = pinCode; }

    public String getCustomerPhotoData() { return customerPhotoData; }
    public void setCustomerPhotoData(String customerPhotoData) { this.customerPhotoData = customerPhotoData; }

    public LocalDate getPawnDate() { return pawnDate; }
    public void setPawnDate(LocalDate pawnDate) { this.pawnDate = pawnDate; }

    public BigDecimal getPawnAmount() { return pawnAmount; }
    public void setPawnAmount(BigDecimal pawnAmount) { this.pawnAmount = pawnAmount; }

    public BigDecimal getValuation() { return valuation; }
    public void setValuation(BigDecimal valuation) { this.valuation = valuation; }

    public List<PawnItemDto> getItems() { return items; }
    public void setItems(List<PawnItemDto> items) { this.items = items; }
}

