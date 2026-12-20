package com.hutech.matching.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Đưa URI hiện tại vào model để layout.html đọc currentPath (Thymeleaf 3.1 không có #request). */
@ControllerAdvice
public class LayoutModelAdvice {

    @ModelAttribute("currentPath")
    public String currentPath(HttpServletRequest request) {
        return request.getRequestURI();
    }
}
