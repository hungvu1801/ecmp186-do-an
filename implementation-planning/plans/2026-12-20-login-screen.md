# Login Screen Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Ship UI conventions plus a Figma-faithful, validated Log In page at `GET/POST /login`.

**Architecture:** Thymeleaf page on a new chrome-less layout; `LoginForm` DTO validated with Jakarta Validation; `AuthController` talks to an `IAuthService` seam (placeholder impl rejects everything until the credentials subtask).

**Tech Stack:** Spring Boot 3.5.7, Thymeleaf + layout dialect, Jakarta Validation, JUnit 5, MockMvc, vanilla JS/CSS.

**Spec:** `implementation-planning/specs/2026-12-20-login-screen-design.md`

## Global Constraints
- No React/Node (user chose Thymeleaf). Base package `com.hutech.matching`.
- UI copy is Vietnamese; page `lang="vi"`.
- `identifier`: trimmed, required, ≤ 254, allow-list `[A-Za-z0-9._@+-]`.
- `password`: NOT trimmed, required, 8–72 chars, no `\p{Cntrl}`; never re-rendered.
- Failed credential check → one generic message, same page, HTTP 200.
- Tests run on H2 via `@ActiveProfiles("test")`; command `mvn test`.

## Review Focus
- Identifier with only spaces → "required" error (after trim), not a pattern error.
- Identifier `<script>alert(1)</script>` → rejected, and never rendered unescaped.
- Password with leading/trailing spaces is kept verbatim (length counted incl. spaces).
- Password echoed back after a failed POST → must be empty in HTML.
- 73-char password / 255-char identifier → length errors, `IAuthService` never called.
- Null/missing fields in POST → "required" errors, no 500.

## File Structure
- Create `docs/conventions/ui-conventions.md` – the convention doc.
- Modify `src/main/resources/static/css/theme.css` – new design tokens + shared `.btn-cta`.
- Create `src/main/java/com/hutech/matching/dto/LoginForm.java` – validated form.
- Create `.../service/IAuthService.java`, `.../service/AuthService.java` – seam.
- Create `.../controller/AuthController.java`.
- Create `src/main/resources/templates/layout-auth.html`, `templates/auth/login.html`.
- Create `static/css/auth.css`, `static/js/auth-form.js`.
- Create tests `src/test/java/com/hutech/matching/LoginFormValidationTest.java`, `AuthControllerTest.java`.

### Task 1: Conventions and tokens
**Files:** Create `docs/conventions/ui-conventions.md`; Modify `static/css/theme.css`.
**Produces:** CSS tokens `--grad-cta`, `--glass-bg`, `--glass-border`, `--radius-card` (40px), `--radius-pill` (999px), `--field-bg` (#fff), `--field-ink` (#14060c), `--danger` (#ffb4be), `--bg-deep` (#0C0E12); class `.btn-cta`.
- [ ] **Step 1:** Write the conventions doc: tokens table, naming (BEM `block__element--modifier`, tokens `--kebab`), file layout (tokens/shared in `theme.css`, page CSS in `static/css/<page>.css`, JS in `static/js/<page>.js`), layouts, form pattern (label → control → `.invalid` message; invalid modifier + `aria-invalid`), a11y (labels bound by `for`, `aria-describedby` for errors, focus ring), copy (Vietnamese, sentence case, generic auth errors), validation rules (trim non-passwords, allow-lists, server authoritative).
- [ ] **Step 2:** Add the tokens to `:root` and `.btn-cta` (pill, 56px, gradient `--grad-cta` crimson `#b3124f` → purple `#7b2fb5` → blue `#1c6fa8`, white bold text, hover brightness, `:focus-visible` ring, `:disabled` dimmed).
- [ ] **Step 3:** Commit `docs(ui): add UI conventions and design tokens`.

### Task 2: `LoginForm` validation
**Files:** Create `dto/LoginForm.java`; Test `LoginFormValidationTest.java`.
**Produces:** `class LoginForm { String identifier; String password; getters/setters }`.
- [ ] **Step 1:** Write tests using `Validation.buildDefaultValidatorFactory().getValidator()`: `validForm_hasNoViolations` (`"dat.ngo+1@mail.com"`, `"Passw0rd!"`); `blankIdentifier_isRequired` (`""`/`null`); `identifierWithMarkup_isRejected` (`<script>alert(1)</script>`, `a b`, `a;b`, `a'b`); `identifierTooLong_isRejected` (255 chars); `passwordRules` (null, 7 chars, 73 chars, `"abc\u0000defgh"` all violate; `"  pass word!  "` valid, i.e. not trimmed and spaces allowed).
- [ ] **Step 2:** Run `mvn -q test -Dtest=LoginFormValidationTest` → FAIL (class missing).
- [ ] **Step 3:** Implement `LoginForm` with `@NotBlank`, `@Size(max=254)`, `@Pattern(regexp="^[A-Za-z0-9._@+-]+$")` on identifier; `@NotBlank` is NOT used on password (it would reject all-space passwords inconsistently) → `@NotNull @Size(min=8,max=72) @Pattern(regexp="^[^\\p{Cntrl}]+$")`. Messages in Vietnamese.
- [ ] **Step 4:** Run the test → PASS. **Step 5:** Commit `feat(auth): add validated LoginForm`.

### Task 3: Controller and auth seam
**Files:** Create `service/IAuthService.java`, `service/AuthService.java`, `controller/AuthController.java`; Test `AuthControllerTest.java` (`@WebMvcTest(AuthController.class)`, `@MockBean IAuthService`).
**Produces:** `boolean IAuthService.authenticate(String identifier, String password)`; routes `GET /login` (view `auth/login`, model `loginForm`), `POST /login`.
- [ ] **Step 1:** Tests: `getLogin_rendersForm`; `post_blankFields_showsErrors_andNeverCallsService`; `post_spacesAroundIdentifier_areTrimmed` (mock gets `"dat@mail.com"`); `post_invalidCredentials_showsGenericMessage_status200_passwordNotEchoed`; `post_validCredentials_redirectsToRoot`; `post_overlongPassword_neverCallsService`; `post_missingParams_noServerError`; `post_markupIdentifier_isEscapedInHtml`.
- [ ] **Step 2:** Run → FAIL.
- [ ] **Step 3:** Implement. `@InitBinder("loginForm")` registers `StringTrimmerEditor(false)` for field `identifier` only. POST: `@Valid @ModelAttribute("loginForm")` + `BindingResult`; on errors or failed auth, blank `password`, add global error `loginError` (generic message), return view. `AuthService` is `@Service` returning `false`.
- [ ] **Step 4:** Run → PASS (needs Task 4 template to render; stub minimal `auth/login.html` first if running ahead). **Step 5:** Commit `feat(auth): add login controller and auth service seam`.

### Task 4: Template, styling, client helper
**Files:** Create `templates/layout-auth.html`, `templates/auth/login.html`, `static/css/auth.css`, `static/js/auth-form.js`.
- [ ] **Step 1:** `layout-auth.html`: head (fonts, `theme.css`, `auth.css`), body `.auth-page` with background glows, `layout:fragment="content"`, footer (Chính sách riêng tư · Điều khoản dịch vụ · © 2024 Lumina Glass).
- [ ] **Step 2:** `login.html` per spec: logo, heading, Google ghost button (`type=button`, disabled look), divider "HOẶC", fields with `th:field`, `th:errors`, `aria-invalid`, `aria-describedby`, `autocomplete="username"/"current-password"`, `maxlength` 254/72, `novalidate`, password toggle, global error block (`role="alert"`), CTA, sign-up line.
- [ ] **Step 3:** `auth.css` (BEM `auth-*`), card ≈478px/padding 40/radius `--radius-card`, glass bg, inputs 56px white pill, responsive ≤ 520px.
- [ ] **Step 4:** `auth-form.js`: trim identifier on blur; toggle password type; disable CTA on submit.
- [ ] **Step 5:** `mvn test` → all pass. Commit `feat(auth): login screen layout and styling`.

### Task 5: Verify and publish
- [ ] **Step 1:** `mvn test` green. **Step 2:** Run app (H2 profile or MySQL) and screenshot `/login` at 1280px and 390px; compare to Figma; fix findings. **Step 3:** Push base branch `feature/dat-auth` then `feature/dat-auth-login-screen`; open PR into `feature/dat-auth` titled `Feature: Authen - Login screen`.
