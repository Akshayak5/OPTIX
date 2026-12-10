(function () {
  "use strict";

  var HEADERS = { "X-Requested-With": "optix-admin" };
  var state = { products: [], orders: [], users: [], loaded: {} };
  var $ = function (id) { return document.getElementById(id); };

  function esc(s) {
    return String(s == null ? "" : s).replace(/[&<>"']/g, function (c) {
      return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c];
    });
  }
  function inr(n) { return "₹" + Number(n).toLocaleString("en-IN"); }

  /* ---------------- toast ---------------- */
  var toastTimer;
  function toast(msg, isErr) {
    var t = $("admToast");
    t.textContent = msg;
    t.classList.toggle("err", !!isErr);
    t.classList.add("show");
    clearTimeout(toastTimer);
    toastTimer = setTimeout(function () { t.classList.remove("show"); }, 2600);
  }

  /* ---------------- API ---------------- */
  function api(path, opts) {
    opts = opts || {};
    opts.credentials = "same-origin";
    opts.headers = Object.assign({}, HEADERS, opts.headers || {});
    return fetch("admin/api/" + path, opts).then(function (res) {
      return res.json().catch(function () { return { ok: false, error: "Unexpected response (are you still logged in?)" }; })
        .then(function (body) {
          if (res.status === 401) { window.location.href = "login.html?error=Please+log+in+to+continue."; }
          if (!res.ok) { var err = new Error((body && body.error) || "Request failed"); err.body = body; throw err; }
          return body;
        });
    });
  }
  function post(path, data) {
    var body = new URLSearchParams();
    Object.keys(data).forEach(function (k) { body.append(k, data[k]); });
    return api(path, { method: "POST", body: body });
  }
  function fail(e) { toast(e.message || "Something went wrong", true); }

  /* ---------------- tabs ---------------- */
  var TITLES = { overview: "Overview", products: "Products", orders: "Orders", users: "Users" };
  function showTab(name) {
    document.querySelectorAll(".adm-nav").forEach(function (b) { b.classList.toggle("active", b.dataset.tab === name); });
    document.querySelectorAll(".adm-tab").forEach(function (s) { s.hidden = s.id !== "tab-" + name; });
    $("tabTitle").textContent = TITLES[name];
    if (location.hash !== "#" + name) history.replaceState(null, "", "#" + name);
    if (name === "overview") loadOverview();
    if (name === "products") loadProducts();
    if (name === "orders") loadOrders();
    if (name === "users") loadUsers();
  }
  document.querySelectorAll(".adm-nav").forEach(function (b) {
    b.addEventListener("click", function () { showTab(b.dataset.tab); });
  });

  /* ---------------- overview ---------------- */
  var ICONS = {
    revenue: '<svg viewBox="0 0 24 24"><path d="M7 5h10M7 9h10M7 5c5 0 7 2 7 4s-2 4-7 4l7 6"/></svg>',
    orders: '<svg viewBox="0 0 24 24"><path d="M5 8h14l-1 12H6L5 8zM9 8V6a3 3 0 016 0v2"/></svg>',
    products: '<svg viewBox="0 0 24 24"><circle cx="7" cy="14" r="4"/><circle cx="17" cy="14" r="4"/><path d="M11 13q1-1.5 2 0"/></svg>',
    customers: '<svg viewBox="0 0 24 24"><circle cx="12" cy="8" r="4"/><path d="M4 20c1-4 4-6 8-6s7 2 8 6"/></svg>'
  };

  function loadOverview() {
    api("stats").then(function (s) {
      var cards = [
        ["revenue", "Revenue", inr(s.revenue), "excluding cancelled"],
        ["orders", "Orders", s.orders, s.pendingOrders + " awaiting dispatch"],
        ["products", "Products", s.products, s.activeProducts + " visible in store"],
        ["customers", "Customers", s.users, "registered accounts"]
      ];
      $("statGrid").innerHTML = cards.map(function (c) {
        return '<div class="adm-stat"><i class="adm-stat-ic">' + ICONS[c[0]] + '</i><div><span>' + c[1] + '</span><strong>' +
          esc(c[2]) + '</strong><small>' + esc(c[3]) + '</small></div></div>';
      }).join("");
    }).catch(fail);

    api("products").then(function (list) {
      state.products = list;
      var low = list.filter(function (p) { return p.stock <= 5; }).sort(function (a, b) { return a.stock - b.stock; });
      $("lowStock").innerHTML = low.length
        ? '<ul class="adm-stocklist">' + low.map(function (p) {
            var cls = p.stock <= 2 ? "crit" : "warn";
            return '<li><span class="adm-sl-name">' + esc(p.brand) + ' ' + esc(p.name) + '</span>' +
              '<span class="adm-sl-bar ' + cls + '"><i style="width:' + Math.max(4, p.stock / 5 * 100) + '%"></i></span>' +
              '<span class="adm-sl-n ' + cls + '">' + (p.stock === 0 ? "Out of stock" : p.stock + " left") + '</span></li>';
          }).join("") + '</ul>'
        : "Everything is well stocked.";
    }).catch(fail);

    api("orders").then(function (list) {
      state.orders = list;
      var recent = list.slice().sort(function (a, b) { return String(b.date).localeCompare(String(a.date)); }).slice(0, 5);
      $("recentOrders").innerHTML = recent.length
        ? '<ul class="adm-recent">' + recent.map(function (o) {
            return '<li><div><strong>' + esc(o.code) + '</strong><small>' + esc(o.customer) + ' · ' + esc(String(o.date).slice(0, 10)) + '</small></div>' +
              '<span class="adm-recent-amt">' + inr(o.total) + '</span><span class="adm-tag ' + esc(o.status) + '">' + esc(o.status) + '</span></li>';
          }).join("") + '</ul>'
        : "No orders yet. New orders will show up here.";
    }).catch(fail);
  }

  document.addEventListener("click", function (e) {
    var g = e.target.closest("[data-goto]");
    if (g) showTab(g.dataset.goto);
  });

  /* ---------------- products ---------------- */
  function loadProducts() {
    return api("products").then(function (list) { state.products = list; renderProducts(); }).catch(fail);
  }

  function shapeIcon() {
    return '<svg viewBox="0 0 120 60" width="40" height="20"><circle cx="35" cy="30" r="18" fill="none" stroke="#4B2FCB" stroke-width="5"/><circle cx="85" cy="30" r="18" fill="none" stroke="#4B2FCB" stroke-width="5"/></svg>';
  }

  function renderProducts() {
    var q = $("pSearch").value.trim().toLowerCase();
    var cat = $("pCategory").value;
    var rows = state.products.filter(function (p) {
      return (!cat || p.category === cat) && (!q || (p.brand + " " + p.name).toLowerCase().indexOf(q) !== -1);
    });
    $("pCount").textContent = rows.length + " of " + state.products.length + " products";
    if (!rows.length) {
      $("productRows").innerHTML = '<tr><td colspan="8" class="adm-muted">No products found.</td></tr>';
      return;
    }
    $("productRows").innerHTML = rows.map(function (p) {
      var thumb = p.image
        ? '<img class="adm-thumb" src="' + esc(p.image) + '" alt="" loading="lazy">'
        : '<span class="adm-thumb-svg">' + shapeIcon(p.shape) + '</span>';
      var price = inr(p.price) + (p.originalPrice ? '<span class="adm-was">' + inr(p.originalPrice) + '</span>' : "");
      return '<tr class="' + (p.active ? "" : "inactive") + '" data-id="' + p.id + '">' +
        '<td>' + thumb + '</td>' +
        '<td class="adm-pname"><strong>' + esc(p.name) + '</strong><small>' + esc(p.brand) + (p.flag ? ' · ' + esc(p.flag) : '') + '</small></td>' +
        '<td>' + esc(p.category.replace("-", " ")) + '</td>' +
        '<td>' + price + '</td>' +
        '<td class="' + (p.stock <= 5 ? "adm-low" : "") + '">' + p.stock + '</td>' +
        '<td><label class="adm-switch"><input type="checkbox" data-toggle="active" ' + (p.active ? "checked" : "") + ' aria-label="Visible in store"><span></span></label></td>' +
        '<td><label class="adm-switch"><input type="checkbox" data-toggle="featured" ' + (p.featured ? "checked" : "") + ' aria-label="Show in Trending now"><span></span></label></td>' +
        '<td class="actions"><button class="adm-btn small" data-edit>Edit</button><button class="adm-btn small danger" data-delete>Delete</button></td>' +
        '</tr>';
    }).join("");
  }

  $("pSearch").addEventListener("input", renderProducts);
  $("pCategory").addEventListener("change", renderProducts);

  $("productRows").addEventListener("click", function (e) {
    var tr = e.target.closest("tr[data-id]");
    if (!tr) return;
    var id = parseInt(tr.dataset.id, 10);
    var p = state.products.find(function (x) { return x.id === id; });
    if (!p) return;
    if (e.target.closest("[data-edit]")) openModal(p);
    if (e.target.closest("[data-delete]")) {
      if (!confirm('Delete "' + p.brand + " " + p.name + '"? This cannot be undone.\n\nPast orders keep their record of the item.')) return;
      post("products/delete", { id: id }).then(function () {
        toast("Product deleted");
        loadProducts();
      }).catch(fail);
    }
  });

  $("productRows").addEventListener("change", function (e) {
    var cb = e.target.closest("[data-toggle]");
    if (!cb) return;
    var id = parseInt(cb.closest("tr").dataset.id, 10);
    post("products/toggle", { id: id, field: cb.dataset.toggle, value: cb.checked }).then(function () {
      var p = state.products.find(function (x) { return x.id === id; });
      p[cb.dataset.toggle] = cb.checked;
      toast(cb.dataset.toggle === "active" ? (cb.checked ? "Now visible in the store" : "Hidden from the store") : (cb.checked ? "Added to Trending now" : "Removed from Trending now"));
      renderProducts();
    }).catch(function (err) { cb.checked = !cb.checked; fail(err); });
  });

  /* ---------------- product modal ---------------- */
  var modal = $("productModal"), form = $("productForm");

  function setPreview(src) {
    $("imgPreview").innerHTML = src ? '<img src="' + esc(src) + '" alt="Preview">' : "<span>No photo</span>";
  }

  function openModal(p) {
    form.reset();
    $("formError").hidden = true;
    form.querySelectorAll(".invalid").forEach(function (el) { el.classList.remove("invalid"); });
    var editing = !!p;
    $("modalTitle").textContent = editing ? "Edit product" : "Add product";
    $("saveBtn").textContent = editing ? "Save changes" : "Add product";
    $("f_id").value = editing ? p.id : "";
    if (editing) {
      $("f_brand").value = p.brand; $("f_name").value = p.name; $("f_category").value = p.category;
      $("f_flag").value = p.flag || ""; $("f_price").value = p.price; $("f_orig").value = p.originalPrice || "";
      $("f_stock").value = p.stock; $("f_rating").value = p.rating; $("f_shape").value = p.shape;
      $("f_gender").value = p.gender; $("f_color").value = p.color; $("f_desc").value = p.description || "";
      $("f_imgUrl").value = p.imageUrl || ""; $("f_active").checked = p.active; $("f_featured").checked = p.featured;
      var hasUpload = p.image && p.image.indexOf("product-image") === 0;
      $("removeImgWrap").hidden = !hasUpload;
      setPreview(p.image);
    } else {
      $("removeImgWrap").hidden = true;
      setPreview(null);
    }
    modal.hidden = false;
    document.body.style.overflow = "hidden";
    $("f_brand").focus();
  }
  function closeModal() { modal.hidden = true; document.body.style.overflow = ""; }

  $("addProductBtn").addEventListener("click", function () { openModal(null); });
  modal.addEventListener("click", function (e) {
    if (e.target === modal || e.target.closest("[data-close]")) closeModal();
  });
  document.addEventListener("keydown", function (e) { if (e.key === "Escape" && !modal.hidden) closeModal(); });

  $("f_image").addEventListener("change", function () {
    var file = this.files[0];
    if (!file) return;
    if (file.size > 2 * 1024 * 1024) { showFormError("That image is larger than 2 MB."); this.value = ""; return; }
    var reader = new FileReader();
    reader.onload = function (ev) { setPreview(ev.target.result); };
    reader.readAsDataURL(file);
  });
  $("f_imgUrl").addEventListener("change", function () { if (this.value && !$("f_image").files.length) setPreview(this.value); });

  function showFormError(msg) { var el = $("formError"); el.textContent = msg; el.hidden = false; }

  form.addEventListener("submit", function (e) {
    e.preventDefault();
    $("formError").hidden = true;
    form.querySelectorAll(".invalid").forEach(function (el) { el.classList.remove("invalid"); });

    var bad = null;
    function need(id, cond, msg) { if (!cond && !bad) { bad = { el: $(id), msg: msg }; } }
    var price = parseInt($("f_price").value, 10), orig = $("f_orig").value ? parseInt($("f_orig").value, 10) : null;
    var rating = $("f_rating").value === "" ? 4 : parseFloat($("f_rating").value);
    need("f_brand", $("f_brand").value.trim().length > 0, "Brand is required.");
    need("f_name", $("f_name").value.trim().length > 0, "Product name is required.");
    need("f_price", price > 0, "Enter a price greater than zero.");
    need("f_orig", orig === null || orig >= price, "Original price must be at least the selling price.");
    need("f_stock", $("f_stock").value === "" || parseInt($("f_stock").value, 10) >= 0, "Stock can't be negative.");
    need("f_rating", rating >= 0 && rating <= 5, "Rating must be between 0 and 5.");
    var url = $("f_imgUrl").value.trim();
    need("f_imgUrl", !url || /^https?:\/\/.+/i.test(url), "Image URL must start with http:// or https://");
    if (bad) { bad.el.classList.add("invalid"); bad.el.focus(); showFormError(bad.msg); return; }

    var fd = new FormData(form);
    fd.set("active", $("f_active").checked ? "true" : "false");
    fd.set("featured", $("f_featured").checked ? "true" : "false");
    fd.set("removeImage", $("f_removeImg").checked ? "true" : "false");
    if (!$("f_image").files.length) fd.delete("image");

    var btn = $("saveBtn"), label = btn.textContent;
    btn.disabled = true; btn.textContent = "Saving…";
    api("products", { method: "POST", body: fd }).then(function () {
      closeModal();
      toast($("f_id").value ? "Product updated" : "Product added");
      loadProducts();
    }).catch(function (err) { showFormError(err.message); })
      .then(function () { btn.disabled = false; btn.textContent = label; });
  });

  /* ---------------- orders ---------------- */
  var STATUSES = ["PLACED", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"];

  function loadOrders() {
    return api("orders").then(function (list) { state.orders = list; renderOrders(); }).catch(fail);
  }
  function renderOrders() {
    var st = $("oStatus").value;
    var rows = state.orders.filter(function (o) { return !st || o.status === st; });
    $("oCount").textContent = rows.length + " of " + state.orders.length + " orders";
    if (!rows.length) { $("orderRows").innerHTML = '<tr><td colspan="7" class="adm-muted">No orders yet.</td></tr>'; return; }
    $("orderRows").innerHTML = rows.map(function (o) {
      var items = '<ul class="adm-items">' + o.items.map(function (i) { return '<li>' + esc(i.name) + ' × ' + i.qty + (i.power ? '<br><small class="adm-rx">\uD83D\uDC53 ' + esc(i.power) + '</small>' : '') + '</li>'; }).join("") + '</ul>';
      return '<tr data-id="' + o.id + '">' +
        '<td><strong>' + esc(o.code) + '</strong><br><small class="adm-muted">' + esc(o.date.slice(0, 16)) + '</small></td>' +
        '<td>' + esc(o.customer) + (o.username ? '<br><small class="adm-muted">@' + esc(o.username) + '</small>' : '<br><small class="adm-muted">guest</small>') +
          '<br><small class="adm-muted">' + esc(o.phone) + ' · ' + esc(o.city) + ', ' + esc(o.district || '') + ', ' + esc(o.state || '') + ' ' + esc(o.pincode) + '</small></td>' +
        '<td>' + items + '</td>' +
        '<td>' + inr(o.total) + (o.discount ? '<br><small class="adm-muted">−' + inr(o.discount) + ' off</small>' : '') + '</td>' +
        '<td><span class="adm-tag">' + esc(o.payment) + '</span></td>' +
        '<td><select data-status>' + STATUSES.map(function (s) { return '<option' + (s === o.status ? " selected" : "") + '>' + s + '</option>'; }).join("") + '</select></td>' +
        '<td class="actions"><button class="adm-btn small danger" data-delete>Delete</button></td></tr>';
    }).join("");
  }
  $("oStatus").addEventListener("change", renderOrders);
  $("orderRows").addEventListener("change", function (e) {
    var sel = e.target.closest("[data-status]");
    if (!sel) return;
    var id = parseInt(sel.closest("tr").dataset.id, 10);
    post("orders/status", { id: id, status: sel.value }).then(function () {
      state.orders.find(function (o) { return o.id === id; }).status = sel.value;
      toast("Order marked " + sel.value.toLowerCase());
    }).catch(function (err) { fail(err); loadOrders(); });
  });
  $("orderRows").addEventListener("click", function (e) {
    var del = e.target.closest("[data-delete]");
    if (!del) return;
    var id = parseInt(del.closest("tr").dataset.id, 10);
    if (!confirm("Delete this order permanently? Consider marking it Cancelled instead.")) return;
    post("orders/delete", { id: id }).then(function () { toast("Order deleted"); loadOrders(); }).catch(fail);
  });

  /* ---------------- users ---------------- */
  var me = (document.querySelector(".adm-user").textContent || "").replace("@", "").trim().toLowerCase();

  function loadUsers() {
    return api("users").then(function (list) { state.users = list; renderUsers(); }).catch(fail);
  }
  function renderUsers() {
    var q = $("uSearch").value.trim().toLowerCase();
    var rows = state.users.filter(function (u) {
      return !q || (u.fullName + " " + u.username + " " + u.email).toLowerCase().indexOf(q) !== -1;
    });
    $("uCount").textContent = rows.length + " of " + state.users.length + " users";
    if (!rows.length) { $("userRows").innerHTML = '<tr><td colspan="6" class="adm-muted">No users found.</td></tr>'; return; }
    $("userRows").innerHTML = rows.map(function (u) {
      var self = u.username.toLowerCase() === me;
      return '<tr data-username="' + esc(u.username) + '">' +
        '<td>' + esc(u.fullName) + '</td><td>@' + esc(u.username) + (self ? ' <span class="adm-tag">you</span>' : '') + '</td>' +
        '<td>' + esc(u.email) + '</td><td>' + esc(u.phone) + '</td>' +
        '<td><select data-role ' + (self ? "disabled" : "") + '><option' + (u.role === "USER" ? " selected" : "") + '>USER</option><option' + (u.role === "ADMIN" ? " selected" : "") + '>ADMIN</option></select></td>' +
        '<td class="actions">' + (self ? "" : '<button class="adm-btn small danger" data-delete>Delete</button>') + '</td></tr>';
    }).join("");
  }
  $("uSearch").addEventListener("input", renderUsers);
  $("userRows").addEventListener("change", function (e) {
    var sel = e.target.closest("[data-role]");
    if (!sel) return;
    var username = sel.closest("tr").dataset.username;
    if (sel.value === "ADMIN" && !confirm("Give @" + username + " full admin access?")) { loadUsers(); return; }
    post("users/role", { username: username, role: sel.value }).then(function () { toast("@" + username + " is now " + sel.value); loadUsers(); })
      .catch(function (err) { fail(err); loadUsers(); });
  });
  $("userRows").addEventListener("click", function (e) {
    var del = e.target.closest("[data-delete]");
    if (!del) return;
    var username = del.closest("tr").dataset.username;
    if (!confirm("Delete the account @" + username + "? Their past orders are kept.")) return;
    post("users/delete", { username: username }).then(function () { toast("User deleted"); loadUsers(); }).catch(fail);
  });

  /* ---------------- start ---------------- */
  var start = (location.hash || "#overview").slice(1);
  showTab(TITLES[start] ? start : "overview");
})();