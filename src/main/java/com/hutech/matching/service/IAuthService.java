package com.hutech.matching.service;

/** Kiểm tra thông tin đăng nhập. Controller chỉ gọi khi dữ liệu đã qua validation. */
public interface IAuthService {

    /** @return true nếu tên đăng nhập/email và mật khẩu khớp một tài khoản */
    boolean authenticate(String identifier, String password);
}
