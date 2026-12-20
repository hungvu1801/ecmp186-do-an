package com.hutech.matching.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Dữ liệu form đăng nhập. identifier được trim ở Controller (@InitBinder);
 * password KHÔNG được trim hay chỉnh sửa.
 */
public class LoginForm {

    @NotBlank(message = "Vui lòng nhập tên đăng nhập hoặc email")
    @Size(max = 254, message = "Tên đăng nhập hoặc email tối đa 254 ký tự")
    @Pattern(regexp = "^[A-Za-z0-9._@+-]*$",
            message = "Chỉ dùng chữ cái, số và các ký tự . _ @ + -")
    private String identifier;

    @NotNull(message = "Vui lòng nhập mật khẩu")
    @Size(min = 8, max = 72, message = "Mật khẩu phải từ 8 đến 72 ký tự")
    @Pattern(regexp = "^[^\\p{Cntrl}]*$", message = "Mật khẩu chứa ký tự không hợp lệ")
    private String password;

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
}
