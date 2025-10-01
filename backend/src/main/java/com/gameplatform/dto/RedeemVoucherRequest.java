package com.gameplatform.dto;

import jakarta.validation.constraints.NotBlank;

public class RedeemVoucherRequest {
    @NotBlank(message = "Voucher code is required")
    private String code;

    public RedeemVoucherRequest() {}

    public RedeemVoucherRequest(String code) {
        this.code = code;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
}