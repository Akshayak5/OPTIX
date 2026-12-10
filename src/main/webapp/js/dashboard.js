(function () {
  "use strict";

  fetch("api/user", { credentials: "same-origin" })
    .then(function (res) { return res.json(); })
    .then(function (data) {
      var avatar = document.getElementById("avatarInitials");
      if (avatar && data.fullName) {
        var parts = data.fullName.trim().split(/\s+/);
        var initials = parts[0].charAt(0) + (parts.length > 1 ? parts[parts.length - 1].charAt(0) : "");
        avatar.textContent = initials.toUpperCase();
      }
    })
    .catch(function () { /* keep default avatar initials */ });
})();