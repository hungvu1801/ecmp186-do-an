package com.hutech.matching.service;

import org.springframework.stereotype.Service;

/**
 * Bản tạm: chưa có cột mật khẩu trong bảng users nên mọi thông tin đăng nhập đều bị từ chối
 * (không giả lập đăng nhập thành công). Subtask "Authen - Credentials" sẽ thay thế lớp này.
 */
@Service
public class AuthService implements IAuthService {

    @Override
    public boolean authenticate(String identifier, String password) {
        return false;
    }
}
