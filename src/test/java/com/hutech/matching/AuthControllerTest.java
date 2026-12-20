package com.hutech.matching;

import com.hutech.matching.controller.AuthController;
import com.hutech.matching.service.IAuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    static final String GENERIC_ERROR = "Tên đăng nhập hoặc mật khẩu không đúng";

    @Autowired MockMvc mvc;
    @MockitoBean IAuthService authService;

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder login(String identifier, String password) {
        var req = post("/login").contentType(MediaType.APPLICATION_FORM_URLENCODED);
        if (identifier != null) req = req.param("identifier", identifier);
        if (password != null) req = req.param("password", password);
        return req;
    }

    @Test
    void getLogin_rendersForm() throws Exception {
        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attributeExists("loginForm"))
                .andExpect(content().string(containsString("name=\"identifier\"")))
                .andExpect(content().string(containsString("name=\"password\"")))
                .andExpect(content().string(containsString("type=\"password\"")));
    }

    @Test
    void post_blankFields_showsRequiredErrors_andNeverCallsService() throws Exception {
        mvc.perform(login("   ", ""))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attributeHasFieldErrors("loginForm", "identifier", "password"))
                .andExpect(content().string(containsString("Vui lòng nhập tên đăng nhập hoặc email")));
        verifyNoInteractions(authService);
    }

    @Test
    void post_missingParams_isHandledAsValidationErrors_notServerError() throws Exception {
        mvc.perform(login(null, null))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("loginForm", "identifier", "password"));
        verifyNoInteractions(authService);
    }

    @Test
    void post_identifierIsTrimmed_beforeReachingService() throws Exception {
        when(authService.authenticate("dat@mail.com", "  Passw0rd!  ")).thenReturn(true);
        mvc.perform(login("  dat@mail.com  ", "  Passw0rd!  "))
                .andExpect(redirectedUrl("/"));
        verify(authService).authenticate("dat@mail.com", "  Passw0rd!  ");
    }

    @Test
    void post_invalidCredentials_showsGenericMessage_keepsIdentifier_neverEchoesPassword() throws Exception {
        when(authService.authenticate(anyString(), anyString())).thenReturn(false);
        mvc.perform(login("dat@mail.com", "WrongPass1"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(content().string(containsString(GENERIC_ERROR)))
                .andExpect(content().string(containsString("value=\"dat@mail.com\"")))
                .andExpect(content().string(not(containsString("WrongPass1"))));
    }

    @Test
    void post_validCredentials_redirectsToRoot() throws Exception {
        when(authService.authenticate("dat", "Passw0rd!")).thenReturn(true);
        mvc.perform(login("dat", "Passw0rd!"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));
    }

    @Test
    void post_overlongInputs_areRejected_andNeverReachService() throws Exception {
        mvc.perform(login("a".repeat(255), "p".repeat(73)))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("loginForm", "identifier", "password"));
        verify(authService, never()).authenticate(anyString(), anyString());
    }

    @Test
    void post_markupInIdentifier_isRejected_andEscapedInHtml() throws Exception {
        mvc.perform(login("<script>alert(1)</script>", "Passw0rd!"))
                .andExpect(status().isOk())
                .andExpect(model().attributeHasFieldErrors("loginForm", "identifier"))
                .andExpect(content().string(not(containsString("<script>alert(1)"))))
                .andExpect(content().string(containsString("&lt;script&gt;")));
        verifyNoInteractions(authService);
    }
}
