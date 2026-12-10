/* ==========================================================================
   OPTIX shop helpers shared by cart.html and checkout.html.
   Depends on products.js (OptixStore, optixShapeIcon).
   Storage keys:
     optix_cart     [[id, qty], ...]        (already used by eyeglasses.html)
     optix_promo    "OPTIX10"               applied promo code
     (optix_shipping removed: checkout now prefills name/phone from /api/user)
     optix_orders   [{id, ...}]             placed demo orders (no card data!)
   ========================================================================== */
   var OptixShop = (function () {
    var FREE_SHIPPING_THRESHOLD = 999;
    var SHIPPING_FEE = 99;
  
    // Demo promo codes. type "pct" = percent off, "flat" = rupees off.
    var PROMOS = {
      OPTIX10:    { type: "pct",  value: 10,  label: "10% off" },
      WELCOME200: { type: "flat", value: 200, label: "₹200 off", min: 1999 }
    };
  
    function inr(n) { return "₹" + Math.round(n).toLocaleString("en-IN"); }
  
    function esc(s) {
      return String(s == null ? "" : s).replace(/[&<>"']/g, function (c) {
        return { "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c];
      });
    }
  
    function cap(s) { return s ? s.charAt(0).toUpperCase() + s.slice(1) : ""; }
  
    var SHAPE_LABEL = { round: "Round", square: "Square", rect: "Rectangle", cateye: "Cat Eye", aviator: "Aviator" };
    function variantText(p) { return (SHAPE_LABEL[p.shape] || cap(p.shape)) + " | " + cap(p.gender); }
  
    function getPromo() {
      try { return localStorage.getItem("optix_promo") || ""; } catch (e) { return ""; }
    }
    function setPromo(code) {
      try { if (code) localStorage.setItem("optix_promo", code); else localStorage.removeItem("optix_promo"); } catch (e) {}
    }
  
    /** Returns {ok:true} or {ok:false, msg} for a code against a subtotal. */
    function checkPromo(code, subtotal) {
      var promo = PROMOS[(code || "").toUpperCase()];
      if (!promo) return { ok: false, msg: "That promo code isn't valid." };
      if (promo.min && subtotal < promo.min) return { ok: false, msg: "Add items worth " + inr(promo.min) + " or more to use this code." };
      return { ok: true, promo: promo };
    }
  
    /** Cart totals. Discount is re-validated on every call. */
    function totals(cart) {
      var subtotal = 0, count = 0;
      cart.forEach(function (qty, id) {
        var p = OptixStore.productById(id);
        if (p) { subtotal += p.price * qty; count += qty; }
      });
      var code = getPromo(), discount = 0, activeCode = "";
      var chk = code ? checkPromo(code, subtotal) : { ok: false };
      if (chk.ok) {
        activeCode = code.toUpperCase();
        discount = chk.promo.type === "pct" ? Math.round(subtotal * chk.promo.value / 100) : chk.promo.value;
        discount = Math.min(discount, subtotal);
      }
      var after = subtotal - discount;
      var shipping = (subtotal === 0 || after >= FREE_SHIPPING_THRESHOLD) ? 0 : SHIPPING_FEE;
      return { subtotal: subtotal, discount: discount, code: activeCode, shipping: shipping, total: after + shipping, count: count };
    }
  
    function summaryRows(t) {
      return '<div class="s-row"><span>Subtotal</span><span>' + inr(t.subtotal) + '</span></div>'
        + (t.discount ? '<div class="s-row discount"><span>Discount (' + esc(t.code) + ')</span><span>− ' + inr(t.discount) + '</span></div>' : '')
        + '<div class="s-row"><span>Shipping</span><span class="' + (t.shipping ? '' : 'free') + '">' + (t.shipping ? inr(t.shipping) : 'FREE') + '</span></div>'
        + '<div class="s-row total"><span>Total</span><span>' + inr(t.total) + '</span></div>';
    }
  
    function cartEntries(cart) {
      var out = [];
      cart.forEach(function (qty, id) {
        var p = OptixStore.productById(id);
        if (p) out.push({ p: p, qty: qty });
      });
      return out;
    }
  
    function saveOrder(order) {
      try {
        var list = JSON.parse(localStorage.getItem("optix_orders") || "[]");
        list.unshift(order);
        localStorage.setItem("optix_orders", JSON.stringify(list.slice(0, 20)));
      } catch (e) {}
    }
  
    function newOrderId() {
      return "OPX" + Date.now().toString(36).toUpperCase().slice(-6) + Math.floor(Math.random() * 90 + 10);
    }
  
    function makeToast(el) {
      var timer;
      return function (msg) {
        el.textContent = msg;
        el.classList.add("show");
        clearTimeout(timer);
        timer = setTimeout(function () { el.classList.remove("show"); }, 2200);
      };
    }
  
    return {
      inr: inr, esc: esc, totals: totals, summaryRows: summaryRows, cartEntries: cartEntries,
      getPromo: getPromo, setPromo: setPromo, checkPromo: checkPromo, variantText: variantText,
      saveOrder: saveOrder, newOrderId: newOrderId, makeToast: makeToast
    };
  })();