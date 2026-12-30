package com.orderhub.order;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateOrderRequest(
    @NotBlank(message = "Email người nhận không được trống")
    @Size(max = 200, message = "Email  người nhận tối đa 200 ký tự")
    @Email(message = "Email  không đúng định dạng")
    String recipientEmail,

    @NotBlank(message = "Tên người nhận không được trống")
    @Size(max = 200, message = "Tên  người nhận tối đa 200 ký tự")
    String recipientName
) {
}
