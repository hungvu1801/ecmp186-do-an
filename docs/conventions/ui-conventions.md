# UI / UX conventions

Source of truth for styling and interaction of the Matching web app. Derived from the Figma kit
"Dating App UI Kit – Tinder Style Web UI" (dark mode). Stack: Thymeleaf + plain CSS/JS (no build step).

## 1. Files
| What | Where |
|---|---|
| Design tokens + shared components (`.btn`, `.panel`, form controls, `.invalid`) | `static/css/theme.css` |
| Page/feature styles | `static/css/<feature>.css` (e.g. `auth.css`) |
| Page/feature scripts | `static/js/<feature>.js` (progressive enhancement only) |
| Admin shell layout (top bar + rail) | `templates/layout.html` |
| Chrome-less centered layout (login, sign up, …) | `templates/layout-auth.html` |
| Page templates | `templates/<feature>/<page>.html` |

## 2. Tokens (`:root` in `theme.css`)
Never hard-code a color, radius or shadow in a feature stylesheet if a token exists; add a token first.

| Token | Value | Use |
|---|---|---|
| `--bg-deep` | `#0c0e12` | Auth page background (Figma frame fill) |
| `--brand` / `--brand-press` | `#e7a0b8` / `#c46b8a` | Links, accents, focus |
| `--ink` / `--muted` | `#f4eef2` / 62% ink | Text / secondary text |
| `--glass-bg` / `--glass-border` | white 4% / white 10% | Card surfaces |
| `--field-bg` / `--field-ink` / `--field-placeholder` | `#fff` / `#14060c` / `#9a9098` | Auth input pills |
| `--grad-cta` | crimson `#b3124f` → purple `#7b2fb5` → blue `#1c6fa8` | Primary call to action |
| `--danger` / `--danger-line` | `#ffb4be` / `#ff8b98` | Error text / invalid border |
| `--radius-card` / `--radius-pill` | 40px / 999px | Cards / buttons and inputs |
| `--focus-ring` | 3px brand @45% | Keyboard focus |
| `--font` | Plus Jakarta Sans | All text |

## 3. Naming
- CSS: BEM — `block__element--modifier` (`auth-card`, `auth-field__input`, `auth-field--invalid`). State classes shared across pages keep the existing `is-*`/`.invalid` names.
- Tokens: `--kebab-case`, named by role, not by color.
- Thymeleaf: form object attribute is the camelCase DTO name (`loginForm`); view names mirror the template path (`auth/login`).

## 4. Components
- **Primary CTA** `.btn.btn-cta`: 56px high pill, gradient, white bold text, one per screen.
- **Secondary** `.btn.btn-ghost`: translucent pill with border.
- **Field**: `label` (uppercase, 10–11px, letter-spaced, muted) → control → optional `.invalid` message. White pill (56px) on auth pages; translucent rounded rect in the admin shell.
- **Card** (`.panel` in admin, `.auth-card` on auth): glass bg + border + blur, `--radius-card` on auth screens.

## 5. Accessibility
- Every control has a `<label for>`; icon buttons have `aria-label`.
- Invalid control: `aria-invalid="true"` and `aria-describedby` pointing at its error element; form-level errors use `role="alert"`.
- Visible `:focus-visible` ring on all interactive elements; contrast ≥ 4.5:1 for body text.
- Forms work without JavaScript; JS only enhances.

## 6. Copy
- Language: Vietnamese (`lang="vi"`), sentence case, short, no jargon.
- Auth errors never reveal whether an account exists: one generic message for bad credentials.
- Field errors say what to do ("Mật khẩu phải từ 8 đến 72 ký tự").

## 7. Validation and input safety
1. The server is authoritative: Jakarta Validation on a DTO (`@Valid` + `BindingResult`). Client checks are convenience only.
2. Trim free-text identifiers (`StringTrimmerEditor`); **never trim or alter passwords**.
3. Prefer allow-lists (`@Pattern`) over block-lists; always set `@Size(max)` and a matching `maxlength`.
4. Reject control characters in every text field.
5. Render with `th:text`/`th:field` only (auto-escaped); never `th:utext` for user input.
6. Never echo a password back into HTML.
7. Validation failure re-renders the same page with field errors (HTTP 200); the user's non-secret input is preserved.

## 8. Responsive
Design width 1280. Cards are fixed max-width and `calc(100% - 32px)` below 520px; inputs and CTA stay 56px high.
