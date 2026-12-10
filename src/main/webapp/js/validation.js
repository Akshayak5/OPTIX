/* ==========================================================================
   OPTIX - Phase 3 client-side interaction handling
   - empty field checks
   - format checks (email, phone, username, password)
   - blocks submission until the form is valid, then lets it POST normally
     to the servlet (RegisterServlet / LoginServlet) for server-side checks
   ========================================================================== */
   (function () {
    "use strict";
  
    var EMAIL_RE = /^(?!.*\.\.)[A-Za-z0-9][A-Za-z0-9._%+-]{2,63}@([A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?\.)+[A-Za-z]{2,6}$/;
    var EMAIL_TYPO_RE = /@(gmial|gmai|gmal|gnail|gamil|yahooo|yaho|hotmial|outlok)\.|@gmail\.(co|con|om|cm)$/i;
    var PHONE_RE = /^[0-9]{10}$/;
    var USERNAME_RE = /^[A-Za-z][A-Za-z0-9_]{3,19}$/;
  
    function setError(fieldId, message) {
      var input = document.getElementById(fieldId);
      var errorEl = document.getElementById(fieldId + "Error");
      if (errorEl) errorEl.textContent = message || "";
      if (input) input.classList.toggle("invalid", !!message);
    }
  
    function isPasswordStrong(pw) {
      if (!pw || pw.length < 8 || pw.length > 64 || /\s/.test(pw)) return false;
      return /[A-Z]/.test(pw) && /[a-z]/.test(pw) && /[0-9]/.test(pw) && /[^A-Za-z0-9\s]/.test(pw);
    }
  
    function showBanner(id, message) {
      var el = document.getElementById(id);
      if (!el) return;
      el.textContent = message;
      el.classList.add("show");
    }
  
    // ------------------------------------------------------------------
    // Surface messages the servlets pass back via redirect query params
    // ------------------------------------------------------------------
    var params = new URLSearchParams(window.location.search);
  
    if (params.get("error")) {
      showBanner("errorBanner", params.get("error"));
    }
    if (params.get("registered") === "true") {
      showBanner("successBanner", "Account created! Please log in" + (params.get("username") ? " as " + params.get("username") : "") + ".");
    }
    if (params.get("loggedout") === "true") {
      showBanner("successBanner", "You have been logged out.");
    }
  
    // Re-fill the registration form with whatever was typed before a server-side error.
    ["fullName", "email", "phone", "username"].forEach(function (id) {
      var input = document.getElementById(id);
      if (input && params.get(id)) {
        input.value = params.get(id);
      }
    });
  
    // ------------------------------------------------------------------
    // Login form validation
    // ------------------------------------------------------------------
    var loginForm = document.getElementById("loginForm");
    if (loginForm) {
      loginForm.addEventListener("submit", function (e) {
        var username = document.getElementById("username").value.trim();
        var password = document.getElementById("password").value;
        var valid = true;
  
        if (!username) {
          setError("username", "Please enter your username, email or phone.");
          valid = false;
        } else {
          setError("username", "");
        }
  
        if (!password) {
          setError("password", "Please enter your password.");
          valid = false;
        } else {
          setError("password", "");
        }
  
        if (!valid) {
          e.preventDefault();
        }
      });
    }
  
    // ------------------------------------------------------------------
    // Registration form validation
    // ------------------------------------------------------------------
    var registerForm = document.getElementById("registerForm");
    if (registerForm) {
      registerForm.addEventListener("submit", function (e) {
        var fullName = document.getElementById("fullName").value.trim();
        var email = document.getElementById("email").value.trim();
        var phone = document.getElementById("phone").value.trim();
        var username = document.getElementById("username").value.trim();
        var password = document.getElementById("password").value;
        var confirmPassword = document.getElementById("confirmPassword").value;
        var terms = document.getElementById("terms").checked;
        var valid = true;
  
        if (!fullName || !/^[A-Za-z ]{2,}$/.test(fullName)) {
          setError("fullName", "Enter your full name (letters only).");
          valid = false;
        } else {
          setError("fullName", "");
        }
  
        if (!email || !EMAIL_RE.test(email) || EMAIL_TYPO_RE.test(email)) {
          setError("email", "Enter a valid email like name@gmail.com.");
          valid = false;
        } else {
          setError("email", "");
        }
  
        if (!phone || !PHONE_RE.test(phone)) {
          setError("phone", "Enter a valid 10-digit phone number.");
          valid = false;
        } else {
          setError("phone", "");
        }
  
        if (!username || !USERNAME_RE.test(username)) {
          setError("username", "4-20 characters, starting with a letter.");
          valid = false;
        } else {
          setError("username", "");
        }
  
        if (!isPasswordStrong(password)) {
          setError("password", "8+ characters with uppercase, lowercase, a number and a special character (e.g. @ # $ !), no spaces.");
          valid = false;
        } else {
          setError("password", "");
        }
  
        if (!confirmPassword || confirmPassword !== password) {
          setError("confirmPassword", "Passwords do not match.");
          valid = false;
        } else {
          setError("confirmPassword", "");
        }
  
        if (!terms) {
          setError("terms", "Please accept the Terms & Conditions to continue.");
          valid = false;
        } else {
          setError("terms", "");
        }
  
        if (!valid) {
          e.preventDefault();
        }
      });
    }
  })();