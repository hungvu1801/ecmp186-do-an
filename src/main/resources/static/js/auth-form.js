// Progressive enhancement for the login form; the server (LoginForm) stays authoritative.
(function () {
  "use strict";

  var form = document.getElementById("login-form");
  if (!form) return;

  var identifier = document.getElementById("identifier");
  if (identifier) {
    identifier.addEventListener("blur", function () {
      identifier.value = identifier.value.trim();
    });
  }

  // Show / hide password
  document.querySelectorAll("[data-toggle-password]").forEach(function (btn) {
    var input = document.getElementById(btn.getAttribute("data-toggle-password"));
    if (!input) return;
    btn.addEventListener("click", function () {
      var show = input.type === "password";
      input.type = show ? "text" : "password";
      btn.setAttribute("aria-pressed", String(show));
      btn.setAttribute("aria-label", show ? "Ẩn mật khẩu" : "Hiện mật khẩu");
    });
  });

  // Trim identifier on submit too (Enter key skips blur) and block double submit
  form.addEventListener("submit", function () {
    if (identifier) identifier.value = identifier.value.trim();
    var submit = form.querySelector("button[type=submit]");
    if (submit) {
      // defer so the browser still serialises the form before the button is disabled
      setTimeout(function () { submit.disabled = true; }, 0);
    }
  });

  // bfcache restore: re-enable the button
  window.addEventListener("pageshow", function () {
    var submit = form.querySelector("button[type=submit]");
    if (submit) submit.disabled = false;
  });
})();
