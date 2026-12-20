package com.hutech.matching;

import com.hutech.matching.dto.LoginForm;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class LoginFormValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    private Set<ConstraintViolation<LoginForm>> validate(String identifier, String password) {
        LoginForm form = new LoginForm();
        form.setIdentifier(identifier);
        form.setPassword(password);
        return validator.validate(form);
    }

    private boolean hasViolationOn(Set<ConstraintViolation<LoginForm>> v, String field) {
        return v.stream().anyMatch(c -> c.getPropertyPath().toString().equals(field));
    }

    @Test
    void validForm_hasNoViolations() {
        assertThat(validate("dat.ngo+1@mail.com", "Passw0rd!")).isEmpty();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void blankIdentifier_isRequired(String identifier) {
        assertThat(hasViolationOn(validate(identifier, "Passw0rd!"), "identifier")).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"<script>alert(1)</script>", "a b", "a;b", "a'b", "a\"b", "a\\b", "a/b", "a\u0000b", "a\nb"})
    void identifierWithUnexpectedCharacters_isRejected(String identifier) {
        assertThat(hasViolationOn(validate(identifier, "Passw0rd!"), "identifier")).isTrue();
    }

    @Test
    void identifierTooLong_isRejected() {
        assertThat(hasViolationOn(validate("a".repeat(255), "Passw0rd!"), "identifier")).isTrue();
        assertThat(hasViolationOn(validate("a".repeat(254), "Passw0rd!"), "identifier")).isFalse();
    }

    @Test
    void passwordNull_isRejected() {
        assertThat(hasViolationOn(validate("dat", null), "password")).isTrue();
    }

    @Test
    void passwordLengthBounds() {
        assertThat(hasViolationOn(validate("dat", "1234567"), "password")).isTrue();
        assertThat(hasViolationOn(validate("dat", "12345678"), "password")).isFalse();
        assertThat(hasViolationOn(validate("dat", "p".repeat(72)), "password")).isFalse();
        assertThat(hasViolationOn(validate("dat", "p".repeat(73)), "password")).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"abc\u0000defgh", "abcdefg\nh", "abc\tdefgh"})
    void passwordWithControlCharacters_isRejected(String password) {
        assertThat(hasViolationOn(validate("dat", password), "password")).isTrue();
    }

    @Test
    void passwordIsNotTrimmed_andMayContainSpacesAndSymbols() {
        assertThat(validate("dat", "  pass word!<>'\"  ")).isEmpty();
    }
}
