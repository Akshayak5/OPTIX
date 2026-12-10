/* ==========================================================================
   OPTIX shared product catalogue (metadata only).
   eyeglasses.html keeps its own copy of this list with embedded product
   photos; this file mirrors the same ids/brand/name/price/rating/shape so
   that wishlist.html and cart.html can look up what a saved id refers to
   without having to carry the (large) photo data around on every page.
   ========================================================================== */
   var OPTIX_PRODUCTS = [
    { id: 1,  brand: "John Jacobs",   name: "JJ Tint 1234",    price: 2499,  rating: 4.6, flag: "NEW",        shape: "round",   gender: "unisex", color: "#1D1633" },
    { id: 2,  brand: "Vince Arthur",  name: "VA 1012 Round",   price: 2999,  rating: 4.7, flag: "BESTSELLER", shape: "round",   gender: "men",    color: "#3A5CB2" },
    { id: 3,  brand: "Lenskart Air",  name: "LA E103",         price: 1999,  rating: 4.5, flag: "NEW",        shape: "square",  gender: "women",  color: "#C79A3B" },
    { id: 4,  brand: "Fastrack",      name: "FST 2003",        price: 1899,  rating: 4.4, flag: "NEW",        shape: "rect",    gender: "men",    color: "#8A8A8A" },
    { id: 5,  brand: "Ray-Ban",       name: "RB 5228",         price: 6499,  rating: 4.8, flag: "BESTSELLER", shape: "round",   gender: "unisex", color: "#1D1633" },
    { id: 6,  brand: "Tom Ford",      name: "TF 5601",         price: 11099, rating: 4.9, flag: "NEW",        shape: "square",  gender: "men",    color: "#B23A3A" },
    { id: 7,  brand: "Oakley",        name: "OX 3217",         price: 7499,  rating: 4.6, flag: "NEW",        shape: "rect",    gender: "men",    color: "#5F3AF0" },
    { id: 8,  brand: "Vogue",         name: "VO 4081",         price: 4299,  rating: 4.7, flag: "NEW",        shape: "cateye",  gender: "women",  color: "#B23A3A" },
    { id: 9,  brand: "Prada",         name: "PR 17WV",         price: 10999, rating: 4.8, flag: "NEW",        shape: "square",  gender: "women",  color: "#1D1633" },
    { id: 10, brand: "Titan",         name: "TT 2245",         price: 1599,  rating: 4.3, flag: "NEW",        shape: "aviator", gender: "men",    color: "#C79A3B" },
    { id: 11, brand: "Carrera",       name: "CA 8837",         price: 5299,  rating: 4.5, flag: "BESTSELLER", shape: "aviator", gender: "men",    color: "#8A8A8A" },
    { id: 12, brand: "Gucci",         name: "GG 0027O",        price: 15999, rating: 4.9, flag: "NEW",        shape: "cateye",  gender: "women",  color: "#5F3AF0" },
    { id: 13, brand: "John Jacobs",   name: "JJ Sleek 902",    price: 2799,  rating: 4.4, flag: "NEW",        shape: "rect",    gender: "unisex", color: "#3A5CB2" },
    { id: 14, brand: "Vincent Chase", name: "VC 9012",         price: 1699,  rating: 4.2, flag: "NEW",        shape: "round",   gender: "unisex", color: "#8A8A8A" },
    { id: 15, brand: "Ray-Ban",       name: "RB 3025 Aviator", price: 7999,  rating: 4.9, flag: "BESTSELLER", shape: "aviator", gender: "unisex", color: "#C79A3B" },
    { id: 16, brand: "Lenskart Air",  name: "LA E210",         price: 2199,  rating: 4.3, flag: "NEW",        shape: "cateye",  gender: "women",  color: "#B23A3A" },
    { id: 17, brand: "Fastrack",      name: "FST 3311",        price: 1499,  rating: 4.1, flag: "NEW",        shape: "square",  gender: "men",    color: "#1D1633" },
    { id: 18, brand: "Oakley",        name: "OX 8046",         price: 8299,  rating: 4.7, flag: "NEW",        shape: "rect",    gender: "men",    color: "#3A5CB2" },
    { id: 19, brand: "Tom Ford",      name: "TF 5713",         price: 12499, rating: 4.8, flag: "BESTSELLER", shape: "round",   gender: "women",  color: "#5F3AF0" },
    { id: 20, brand: "Vogue",         name: "VO 5361",         price: 3799,  rating: 4.5, flag: "NEW",        shape: "round",   gender: "women",  color: "#C79A3B" },
    { id: 21, brand: "Titan",         name: "TT 1187",         price: 1399,  rating: 4.0, flag: "NEW",        shape: "square",  gender: "unisex", color: "#8A8A8A" },
    { id: 22, brand: "Carrera",       name: "CA 205",          price: 4999,  rating: 4.4, flag: "NEW",        shape: "aviator", gender: "men",    color: "#1D1633" },
    { id: 23, brand: "Prada",         name: "PR 09WS",         price: 13499, rating: 4.9, flag: "BESTSELLER", shape: "cateye",  gender: "women",  color: "#B23A3A" },
    { id: 24, brand: "Vincent Chase", name: "VC 1145",         price: 1899,  rating: 4.2, flag: "NEW",        shape: "rect",    gender: "unisex", color: "#5F3AF0" }
  ];
  
  /* ==========================================================================
     Live catalogue: the list above is only an offline fallback. On every page
     load the real products are fetched from the server (GET /catalog, backed by
     the MySQL `products` table the admin panel edits). The last good copy is
     cached in localStorage so cart/wishlist render instantly, and any saved
     cart/wishlist ids for products that no longer exist are dropped.
     Pages can listen for the "optix:products" event to re-render with fresh data.
     ========================================================================== */
  (function () {
    var CACHE_KEY = "optix_catalog_v1";

    function replaceAll(list) {
      OPTIX_PRODUCTS.length = 0;
      list.forEach(function (p) { OPTIX_PRODUCTS.push(p); });
    }

    try {
      var cached = JSON.parse(localStorage.getItem(CACHE_KEY) || "null");
      if (Array.isArray(cached) && cached.length) replaceAll(cached);
    } catch (e) { /* ignore a corrupt cache */ }

    function prune() {
      var ids = new Set(OPTIX_PRODUCTS.map(function (p) { return p.id; }));
      try {
        var wl = JSON.parse(localStorage.getItem("optix_wishlist") || "[]").filter(function (id) { return ids.has(id); });
        localStorage.setItem("optix_wishlist", JSON.stringify(wl));
        var cart = JSON.parse(localStorage.getItem("optix_cart") || "[]").filter(function (e) { return ids.has(e[0]); });
        localStorage.setItem("optix_cart", JSON.stringify(cart));
      } catch (e) { /* storage unavailable */ }
    }

    window.OptixCatalog = {
      /** Resolves with the product array (live data if the server answers, else cached/fallback). */
      ready: fetch("catalog", { credentials: "same-origin", headers: { "Accept": "application/json" } })
        .then(function (r) { if (!r.ok) throw new Error("catalog " + r.status); return r.json(); })
        .then(function (list) {
          if (!Array.isArray(list)) throw new Error("bad catalog");
          replaceAll(list);
          try { localStorage.setItem(CACHE_KEY, JSON.stringify(list)); } catch (e) {}
          prune();
          document.dispatchEvent(new CustomEvent("optix:products", { detail: list }));
          if (window.OptixStore) OptixStore.refreshBadges();
          return list;
        })
        .catch(function () { return OPTIX_PRODUCTS; })
    };
  })();

  /* Simple line-art SVG per frame shape, used on the wishlist/cart pages
     (those pages don't carry the big embedded photos eyeglasses.html uses).
     Returns ONLY the inner <path>/<circle> markup - see optixShapeIcon()
     below for a full, safely-sized <svg> wrapper. */
  function optixShapeSvg(shape, strokeColor) {
    var c = strokeColor || "#4B2FCB";
    switch (shape) {
      case "square":
        return '<rect x="14" y="14" width="42" height="32" rx="6" fill="none" stroke="' + c + '" stroke-width="4"/><rect x="64" y="14" width="42" height="32" rx="6" fill="none" stroke="' + c + '" stroke-width="4"/><path d="M56 28 Q60 24 64 28" fill="none" stroke="' + c + '" stroke-width="4"/>';
      case "rect":
        return '<rect x="12" y="18" width="44" height="24" rx="3" fill="none" stroke="' + c + '" stroke-width="4"/><rect x="64" y="18" width="44" height="24" rx="3" fill="none" stroke="' + c + '" stroke-width="4"/><path d="M56 28 Q60 24 64 28" fill="none" stroke="' + c + '" stroke-width="4"/>';
      case "cateye":
        return '<path d="M14 34 Q14 16 40 18 Q56 20 56 30" fill="none" stroke="' + c + '" stroke-width="4"/><path d="M64 34 Q64 16 90 18 Q106 20 106 30" fill="none" stroke="' + c + '" stroke-width="4"/><path d="M56 28 Q60 24 64 28" fill="none" stroke="' + c + '" stroke-width="4"/>';
      case "aviator":
        return '<path d="M14 26 Q14 14 35 14 Q56 16 58 28 Q60 16 81 14 Q102 14 102 26 Q102 42 80 42 Q60 42 58 30 Q56 42 36 42 Q14 42 14 26 Z" fill="none" stroke="' + c + '" stroke-width="4"/>';
      default: // round
        return '<circle cx="35" cy="30" r="20" fill="none" stroke="' + c + '" stroke-width="4"/><circle cx="85" cy="30" r="20" fill="none" stroke="' + c + '" stroke-width="4"/><path d="M55 28 Q60 22 65 28" fill="none" stroke="' + c + '" stroke-width="4"/>';
    }
  }
  
  /**
   * Full <svg> tag with explicit width/height attributes (not just a viewBox),
   * so the icon renders at a fixed, predictable size in every browser - some
   * browsers (notably Safari) can ignore a CSS "width: 85%" rule on an inline
   * <svg> that only has a viewBox, and instead blow it up to fill its container.
   */
  function optixShapeIcon(shape, w, h, strokeColor) {
    w = w || 64; h = h || 32;
    return '<svg viewBox="0 0 120 60" width="' + w + '" height="' + h + '" style="width:' + w + 'px;height:' + h + 'px;">'
      + optixShapeSvg(shape, strokeColor) + '</svg>';
  }
  
  /* ==========================================================================
     Shared wishlist/cart storage helpers (same localStorage keys and shapes
     eyeglasses.html already uses: optix_wishlist = array of ids,
     optix_cart = array of [id, qty] pairs).
     ========================================================================== */
  var OptixStore = {
    getWishlist: function () {
      try { return new Set(JSON.parse(localStorage.getItem("optix_wishlist") || "[]")); }
      catch (e) { return new Set(); }
    },
    saveWishlist: function (set) {
      localStorage.setItem("optix_wishlist", JSON.stringify([...set]));
    },
    getCart: function () {
      try { return new Map(JSON.parse(localStorage.getItem("optix_cart") || "[]")); }
      catch (e) { return new Map(); }
    },
    saveCart: function (map) {
      localStorage.setItem("optix_cart", JSON.stringify([...map]));
    },
    productById: function (id) {
      return OPTIX_PRODUCTS.find(function (p) { return p.id === id; });
    },
    /** Updates #wishlistBadge / #cartBadge on whatever page calls it, if present. */
    refreshBadges: function () {
      var wishlist = OptixStore.getWishlist();
      var cart = OptixStore.getCart();
      var cartCount = 0;
      cart.forEach(function (qty) { cartCount += qty; });
  
      var wishlistBadge = document.getElementById("wishlistBadge");
      if (wishlistBadge) {
        wishlistBadge.textContent = wishlist.size;
        wishlistBadge.style.display = wishlist.size ? "" : "none";
      }
      var cartBadge = document.getElementById("cartBadge");
      if (cartBadge) {
        cartBadge.textContent = cartCount;
        cartBadge.style.display = cartCount ? "" : "none";
      }
    }
  };
  
  document.addEventListener("DOMContentLoaded", OptixStore.refreshBadges);