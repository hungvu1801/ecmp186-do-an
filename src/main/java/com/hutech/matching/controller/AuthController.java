package com.hutech.matching.controller;

import com.hutech.matching.dto.LoginForm;
import com.hutech.matching.service.IAuthService;
import jakarta.validation.Valid;
import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    static final String LOGIN_VIEW = "auth/login";
    static final String BAD_CREDENTIALS = "Tên đăng nhập hoặc mật khẩu không đúng";

    private final IAuthService authService;

    public AuthController(IAuthService authService) {
        this.authService = authService;
    }

    // Chỉ trim identifier (chuỗi rỗng -> null để @NotBlank bắt); KHÔNG trim mật khẩu.
    @InitBinder("loginForm")
    void initBinder(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, "identifier", new StringTrimmerEditor(true));
    }

    @GetMapping("/login")
    public String showLogin(Model model) {
        model.addAttribute("loginForm", new LoginForm());
        return LOGIN_VIEW;
    }

    @PostMapping("/login")
    public String login(@Valid @ModelAttribute("loginForm") LoginForm form, BindingResult result) {
        if (!result.hasErrors() && authService.authenticate(form.getIdentifier(), form.getPassword())) {
            return "redirect:/";
        }
        if (!result.hasErrors()) {
            // Một thông báo chung: không tiết lộ tài khoản có tồn tại hay không
            result.reject("login.invalid", BAD_CREDENTIALS);
        }
        form.setPassword(null); // không bao giờ gửi lại mật khẩu về trình duyệt
        return LOGIN_VIEW;
    }
}
