# Authen – Login screen: design

Date: 2026-12-20 · Branch: `feature/dat-auth-login-screen` (PR base: `feature/dat-auth`)
Figma: Dating App UI Kit – Tinder Style Web UI, frame "Log In (14-inch) - Dark Mode" (node 2-4008)

## Intent
First subtask of Authen. Deliver (1) a UI/styling convention the later auth screens
(Sign Up, Forgot password) and the rest of the app reuse, (2) the Log In screen laid out
as in Figma, and (3) input validation that stops unexpected content (whitespace, special
characters, oversize input) before it reaches any auth logic.

## Goals
- Documented UI conventions (`docs/conventions/ui-conventions.md`) backed by real tokens in `theme.css`.
- Log In page at `GET /login` matching the Figma frame (Vietnamese copy, see calls).
- Server-side validation (Jakarta Validation) with clear, non-leaky error messages; light client-side helpers.
- Tests: validator unit tests + controller (MockMvc) tests, all green under `mvn test`.

## Non-goals
- Real authentication / sessions / Spring Security / password storage (no password column exists yet) — next subtask.
- Sign Up, Forgot password, Google OAuth: the Figma elements are rendered but not functional.
- Restyling existing admin pages.

## Anti-goals
- A login form that "succeeds" without real credential checking.
- Error messages that reveal whether an account exists.
- Silently altering passwords (no trimming of passwords).

## Constraints
- Stack is Spring Boot 3.5 + Thymeleaf (confirmed with the user: option A, **no React**), so
  zod / react-hook-form are replaced by Jakarta Validation + `@InitBinder` + small vanilla JS.
- Existing theme: dark plum + pink in `static/css/theme.css`; keep it, extend with Figma tokens.
- No Spring Security present, hence no CSRF filter yet (noted for the next subtask).

## Approaches considered
1. **Thymeleaf + Jakarta Validation (chosen by the user).** Fits the stack/course, no tooling added.
2. React (Vite) island with zod + react-hook-form. Needs Node build, JSON endpoint, second UI stack. Rejected by the user.

## Design
### Conventions
Tokens added to `:root` in `theme.css` (`--grad-cta`, `--glass-bg`, `--glass-border`, `--radius-card`,
`--radius-pill`, `--field-bg`, `--danger`…). Shared form/button components live in `theme.css`;
page-specific styles in `static/css/<page>.css`, BEM-style (`auth-card`, `auth-card__title`,
`auth-field--invalid`). Layouts: `layout.html` (admin shell), `layout-auth.html` (chrome-less, centered).
Full rules in the conventions doc.

### Screen (from Figma)
Centered glass card (≈478px, padding 40, large radius) over `#0C0E12` with blurred crimson/blue glows:
logo (heart + "MatchLove", gradient text) → "Welcome back!" + subtitle → "Continue with Google" ghost pill
→ "OR" divider → label USERNAME OR EMAIL + white pill input (56px) → label PASSWORD + "Forgot?" link + white
pill input with show/hide toggle → gradient pill CTA "Log In ♥" (398×56) → "Don't have an account? Sign Up"
→ footer (Privacy Policy · Terms of Service · © 2024 Lumina Glass). Responsive: card shrinks to viewport − 32px.

### Validation (`LoginForm`)
| Field | Rules |
|---|---|
| `identifier` | trimmed (`StringTrimmerEditor`), required, ≤ 254, allow-list `[A-Za-z0-9._@+-]` (rejects `< > " ' ; \ / ` space, control chars) |
| `password` | **not trimmed**, required, 8–72 chars (72 = bcrypt limit), no control characters (`\p{Cntrl}`) |

Errors render under each field (`th:errors`, auto-escaped). On failure the password is never echoed back.
A failed credential check shows one generic message ("Tên đăng nhập hoặc mật khẩu không đúng") with
HTTP 200 and the same page. Overlong/odd input is rejected by validation before `IAuthService` is called.

### Backend seam
`IAuthService.authenticate(identifier, password) : boolean` + `AuthService` placeholder that returns `false`
(always "invalid credentials") until the credentials subtask replaces it. `AuthController`: `GET /login`,
`POST /login` (valid + authenticated → `redirect:/`; otherwise re-render). `GET /` still redirects to `/users`.

### Client-side
`static/js/auth-form.js`: trim identifier on blur, toggle password visibility, prevent double submit.
Never the only line of defense; the server is authoritative.

## Calls I made (not decided by the user)
- Vietnamese copy (app is `lang="vi"`); Figma text is English.
- Placeholder `AuthService` that always rejects, so the success path is testable via a mock now.
- Identifier allow-list is deliberately strict (email chars + `._-+`); relax later if usernames need more.
- Google button / Forgot / Sign Up are non-functional links (`#`) until their subtasks.

## Left to the builder
Exact pixel values not in this doc (read from Figma/screenshots), icon SVGs, glow positions.
