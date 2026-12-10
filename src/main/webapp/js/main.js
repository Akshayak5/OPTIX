document.addEventListener("DOMContentLoaded", function () {

  const accountLink = document.getElementById("accountLink");
  const accountName = document.getElementById("accountName");
  const navIcons = document.querySelector(".nav-icons");

  if (!accountLink || !navIcons) {
      return;
  }


  fetch("api/user", {
      method: "GET",
      credentials: "include",
      headers: {
          "Accept": "application/json"
      }
  })

  .then(response => {

      if (!response.ok) {
          throw new Error("Not logged in");
      }

      return response.json();
  })

  .then(user => {

      console.log("Logged-in user:", user);

      const name =
          user.fullName ||
          user.username ||
          user.name ||
          user.email ||
          "Account";


      // Show username
      if (accountName) {
          accountName.textContent = name;
      }


      // Profile goes to dashboard
      accountLink.href = "dashboard.jsp";
      accountLink.title = "My Profile";


      // Logout button
      let logoutButton =
          document.getElementById("logoutButton");

      if (!logoutButton) {

          logoutButton =
              document.createElement("a");

          logoutButton.id = "logoutButton";
          logoutButton.className = "logout-link";
          logoutButton.href = "logout";
          logoutButton.textContent = "Logout";

          navIcons.appendChild(logoutButton);
      }

  })

  .catch(error => {

      console.log("No logged-in user");

      // Not logged in
      accountLink.href = "login.html";
      accountLink.title = "Login";

      if (accountName) {
          accountName.textContent = "";
      }


      const logoutButton =
          document.getElementById("logoutButton");

      if (logoutButton) {
          logoutButton.remove();
      }
  });

});

/* ==========================================================================
   Account gate: guests cannot add to cart / wishlist, buy, or open the
   cart / wishlist / checkout pages. They are sent to login (and returned to
   the page they were on afterwards). The server enforces the same rules
   (ShopAuthFilter) - this is the friendly front-end half.
   ========================================================================== */
(function () {
  var loggedIn = null; // null = still checking, true / false once known

  function goLogin(next) {
    var page = next || (location.pathname.split("/").pop() || "index.html") + location.search;
    location.href = "login.html?error=" +
      encodeURIComponent("Please log in or create an account to continue.") +
      "&next=" + encodeURIComponent(page);
  }

  // Buttons that change the cart / wishlist
  var GATED = ".add-cart-btn, .wishlist-btn, #addBtn, #buyBtn, #wishBtn, .pd-heart";
  // Header links to member-only pages
  var GATED_LINKS = "a[href^='cart.html'], a[href^='wishlist.html'], a[href^='checkout.html']";

  // Capture phase on document runs before any page's own click handlers.
  document.addEventListener("click", function (e) {
    if (loggedIn === true) return;
    var link = e.target.closest(GATED_LINKS);
    var btn = e.target.closest(GATED);
    if (!link && !btn) return;
    e.preventDefault();
    e.stopImmediatePropagation();
    goLogin(link ? link.getAttribute("href") : null);
  }, true);

  // Logging out clears this browser's cart / wishlist (they belong to the account).
  document.addEventListener("click", function (e) {
    var out = e.target.closest("a[href^='logout'], a.logout-link");
    if (!out) return;
    try {
      ["optix_cart", "optix_wishlist", "optix_promo"].forEach(function (k) { localStorage.removeItem(k); });
    } catch (err) { /* storage unavailable */ }
  }, true);

  fetch("api/user", { credentials: "include", headers: { "Accept": "application/json" } })
    .then(function (r) { loggedIn = r.ok; })
    .catch(function () { loggedIn = false; })
    .then(function () {
      if (loggedIn) return;
      // Guest: never show a leftover cart / wishlist from this browser.
      try {
        localStorage.removeItem("optix_cart");
        localStorage.removeItem("optix_wishlist");
        localStorage.removeItem("optix_promo");
      } catch (err) { /* storage unavailable */ }
      ["cartBadge", "wishlistBadge"].forEach(function (id) {
        var el = document.getElementById(id);
        if (el) el.style.display = "none";
      });
    });
})();
