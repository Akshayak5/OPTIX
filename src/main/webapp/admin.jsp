<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- Admin panel. Guarded server-side by AdminFilter (mapped to /admin.jsp and /admin/api/*). --%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Admin — OPTIX</title>
<link rel="stylesheet" href="css/style.css">
<style>
/* OPTIX admin panel - builds on the tokens in style.css */
.admin-body { background: var(--paper); }
.adm-shell { display: grid; grid-template-columns: 230px 1fr; min-height: 100vh; }

.adm-side {
  background: var(--violet-900); color: #fff; padding: 22px 16px;
  display: flex; flex-direction: column; gap: 6px; position: sticky; top: 0; height: 100vh;
}
.adm-side .logo { color: #fff; font-size: 1.5rem; padding: 0 10px; }
.adm-side .logo span { color: var(--violet-500); }
.adm-role { font-size: .7rem; letter-spacing: .12em; text-transform: uppercase; opacity: .6; padding: 4px 10px 16px; }
.adm-side nav { display: flex; flex-direction: column; gap: 4px; }
.adm-nav {
  all: unset; cursor: pointer; padding: 11px 12px; border-radius: 10px; font-weight: 600; font-size: .92rem;
  color: rgba(255,255,255,.75);
}
.adm-nav:hover { background: rgba(255,255,255,.08); color: #fff; }
.adm-nav.active { background: var(--violet-600); color: #fff; }
.adm-nav:focus-visible { outline: 2px solid #fff; }
.adm-side-foot { margin-top: auto; display: flex; flex-direction: column; gap: 4px; }
.adm-side-foot a { color: rgba(255,255,255,.75); text-decoration: none; padding: 8px 12px; border-radius: 8px; font-size: .86rem; }
.adm-side-foot a:hover { background: rgba(255,255,255,.08); color: #fff; }
.adm-side-foot a.danger { color: #ff9aa2; }

.adm-main { padding: 26px 32px 60px; min-width: 0; }
.adm-top { display: flex; align-items: center; justify-content: space-between; margin-bottom: 22px; }
.adm-top h1 { margin: 0; font-family: var(--font-display); font-size: 1.6rem; color: var(--violet-900); }
.adm-user { background: var(--violet-100); color: var(--violet-700); font-weight: 600; font-size: .85rem; padding: 6px 12px; border-radius: 999px; }

/* hero: project name + one-line description, centred */
.adm-hero {
  position: relative; overflow: hidden; text-align: center; margin-bottom: 20px;
  padding: 38px 24px 40px; border-radius: var(--radius-l); color: #fff;
  background: radial-gradient(120% 140% at 50% 0%, var(--violet-700) 0%, var(--violet-800) 45%, var(--violet-900) 100%);
}
.adm-hero-name { margin: 0; font-family: var(--font-display); font-weight: 800; font-size: 2.8rem; line-height: 1; letter-spacing: .04em; }
.adm-hero-name span { color: #C9B8FF; }
.adm-hero-line { margin: 12px auto 0; max-width: 70ch; font-size: 1rem; line-height: 1.5; color: rgba(255,255,255,.82); }
.adm-hero-art { position: absolute; top: 50%; width: 220px; fill: none; stroke: rgba(255,255,255,.12); stroke-width: 3; pointer-events: none; }
.adm-hero-art.left { left: -40px; transform: translateY(-50%) rotate(-12deg); }
.adm-hero-art.right { right: -40px; transform: translateY(-50%) rotate(12deg); }

/* stats: one connected strip, hairlines between cells */
.adm-stats {
  display: grid; grid-template-columns: repeat(auto-fit, minmax(210px, 1fr)); gap: 1px; margin-bottom: 20px;
  background: var(--line); border: 1px solid var(--line); border-radius: var(--radius-m); overflow: hidden; box-shadow: var(--shadow-card);
}
.adm-stat { background: #fff; padding: 20px 22px; display: flex; align-items: center; gap: 14px; }
.adm-stat-ic { flex: none; width: 42px; height: 42px; border-radius: 12px; background: var(--violet-100); display: grid; place-items: center; }
.adm-stat-ic svg { width: 22px; height: 22px; fill: none; stroke: var(--violet-700); stroke-width: 1.8; stroke-linecap: round; stroke-linejoin: round; }
.adm-stat span { display: block; font-size: .8rem; color: var(--ink-soft); font-weight: 600; }
.adm-stat strong { display: block; font-family: var(--font-display); font-size: 1.65rem; margin: 3px 0 1px; color: var(--violet-900); }
.adm-stat small { color: var(--ink-soft); font-size: .76rem; }

.adm-ov { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 16px; align-items: start; }
.adm-card-head { display: flex; justify-content: space-between; align-items: baseline; gap: 12px; margin-bottom: 12px; }
.adm-card-head h3 { margin: 0; }
.adm-link { all: unset; cursor: pointer; font-size: .82rem; font-weight: 600; color: var(--violet-700); }
.adm-link:hover { text-decoration: underline; }
.adm-link:focus-visible { outline: 2px solid var(--violet-600); outline-offset: 2px; border-radius: 4px; }

.adm-stocklist, .adm-recent { list-style: none; margin: 0; padding: 0; }
.adm-stocklist li { display: grid; grid-template-columns: minmax(0, 1fr) 90px 84px; align-items: center; gap: 14px; padding: 12px 0; border-top: 1px solid var(--line); font-size: .9rem; color: var(--ink); }
.adm-stocklist li:first-child, .adm-recent li:first-child { border-top: 0; padding-top: 4px; }
.adm-sl-name { overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.adm-sl-bar { height: 6px; border-radius: 999px; background: var(--violet-100); overflow: hidden; }
.adm-sl-bar i { display: block; height: 100%; border-radius: 999px; background: var(--gold); }
.adm-sl-bar.crit i { background: var(--red); }
.adm-sl-n { text-align: right; font-weight: 600; font-size: .84rem; color: var(--ink-soft); }
.adm-sl-n.crit { color: var(--red); }

.adm-recent li { display: grid; grid-template-columns: minmax(0, 1fr) auto auto; align-items: center; gap: 14px; padding: 12px 0; border-top: 1px solid var(--line); font-size: .9rem; }
.adm-recent strong { display: block; color: var(--ink); }
.adm-recent small { display: block; color: var(--ink-soft); font-size: .78rem; margin-top: 2px; }
.adm-recent-amt { font-weight: 600; color: var(--violet-900); }

@media (max-width: 1100px) { .adm-ov { grid-template-columns: 1fr; } }
@media (max-width: 560px) {
  .adm-hero-name { font-size: 2.2rem; }
  .adm-hero-art { display: none; }
  .adm-stocklist li { grid-template-columns: minmax(0, 1fr) 70px 74px; gap: 10px; }
}

.adm-card { background: #fff; border: 1px solid var(--line); border-radius: var(--radius-m); padding: 20px 22px; box-shadow: var(--shadow-card); }
.adm-card h3 { margin: 0 0 12px; font-family: var(--font-display); font-size: 1.05rem; }
.adm-card h3 small { font-family: var(--font-body); color: var(--ink-soft); font-weight: 500; }
.adm-muted { color: var(--ink-soft); font-size: .88rem; }

.adm-toolbar { display: flex; flex-wrap: wrap; gap: 10px; align-items: center; margin-bottom: 14px; }
.adm-toolbar input[type=search], .adm-toolbar select {
  padding: 10px 12px; border: 1px solid var(--line); border-radius: 10px; background: #fff; font: inherit; font-size: .9rem;
}
.adm-toolbar input[type=search] { min-width: 260px; }
.adm-count { color: var(--ink-soft); font-size: .85rem; margin-right: auto; }

.adm-btn {
  font: inherit; font-weight: 600; font-size: .88rem; cursor: pointer; padding: 10px 16px; border-radius: 10px;
  border: 1px solid var(--line); background: #fff; color: var(--ink);
}
.adm-btn:hover { background: var(--violet-50); }
.adm-btn.primary { background: linear-gradient(135deg, var(--violet-600), var(--violet-700)); color: #fff; border-color: transparent; }
.adm-btn.primary:hover { filter: brightness(1.08); }
.adm-btn.small { padding: 6px 11px; font-size: .8rem; }
.adm-btn.danger { color: var(--red); border-color: #f3c9cd; }
.adm-btn.danger:hover { background: #fdf0f1; }
.adm-btn:disabled { opacity: .55; cursor: not-allowed; }

.adm-table-wrap { background: #fff; border: 1px solid var(--line); border-radius: var(--radius-m); overflow-x: auto; box-shadow: var(--shadow-card); }
.adm-table { width: 100%; border-collapse: collapse; font-size: .88rem; }
.adm-table th { text-align: left; padding: 12px 14px; background: var(--violet-50); color: var(--ink-soft); font-size: .74rem; text-transform: uppercase; letter-spacing: .06em; white-space: nowrap; }
.adm-table td { padding: 11px 14px; border-top: 1px solid var(--line); vertical-align: middle; }
.adm-table tr.inactive td { opacity: .55; }
.adm-table td.actions { white-space: nowrap; text-align: right; }
.adm-table td.actions .adm-btn { margin-left: 6px; }
.adm-thumb { width: 54px; height: 40px; border-radius: 8px; background: var(--violet-50); object-fit: cover; display: block; }
.adm-thumb-svg { width: 54px; height: 40px; border-radius: 8px; background: var(--violet-50); display: grid; place-items: center; }
.adm-pname strong { display: block; }
.adm-pname small { color: var(--ink-soft); }
.adm-was { color: var(--ink-soft); text-decoration: line-through; font-size: .78rem; margin-left: 4px; }
.adm-low { color: var(--red); font-weight: 700; }
.adm-tag { display: inline-block; font-size: .7rem; font-weight: 700; padding: 3px 8px; border-radius: 999px; background: var(--violet-100); color: var(--violet-700); }
.adm-tag.CANCELLED { background: #fde8ea; color: var(--red); }
.adm-tag.DELIVERED { background: #def5ea; color: var(--green); }
.adm-tag.ADMIN { background: var(--violet-700); color: #fff; }
.adm-table select { padding: 6px 8px; border: 1px solid var(--line); border-radius: 8px; font: inherit; font-size: .84rem; background: #fff; }
.adm-items { margin: 4px 0 0; padding-left: 16px; color: var(--ink-soft); font-size: .8rem; }

/* toggle switch */
.adm-switch { position: relative; display: inline-block; width: 38px; height: 22px; }
.adm-switch input { opacity: 0; width: 0; height: 0; }
.adm-switch span { position: absolute; inset: 0; background: #cfc9e6; border-radius: 999px; cursor: pointer; transition: .2s; }
.adm-switch span::before { content: ""; position: absolute; width: 16px; height: 16px; left: 3px; top: 3px; background: #fff; border-radius: 50%; transition: .2s; }
.adm-switch input:checked + span { background: var(--violet-600); }
.adm-switch input:checked + span::before { transform: translateX(16px); }
.adm-switch input:focus-visible + span { outline: 2px solid var(--violet-600); outline-offset: 2px; }

/* modal */
.adm-modal { position: fixed; inset: 0; background: rgba(29,22,51,.55); display: grid; place-items: center; padding: 20px; z-index: 50; overflow-y: auto; }
.adm-modal[hidden] { display: none; }
.adm-dialog { background: #fff; border-radius: var(--radius-l); width: min(720px, 100%); padding: 24px 26px; box-shadow: var(--shadow-pop); max-height: calc(100vh - 40px); overflow-y: auto; }
.adm-dialog-head { display: flex; justify-content: space-between; align-items: center; margin-bottom: 14px; }
.adm-dialog-head h2 { margin: 0; font-family: var(--font-display); font-size: 1.3rem; }
.adm-x { all: unset; cursor: pointer; font-size: 1.6rem; line-height: 1; padding: 2px 8px; border-radius: 8px; color: var(--ink-soft); }
.adm-x:hover { background: var(--violet-50); }
.adm-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; margin-bottom: 14px; }
.adm-dialog label { display: flex; flex-direction: column; gap: 5px; font-size: .82rem; font-weight: 600; color: var(--ink); }
.adm-dialog label small { font-weight: 400; color: var(--ink-soft); }
.adm-dialog input:not([type=checkbox]):not([type=file]), .adm-dialog select, .adm-dialog textarea {
  padding: 10px 12px; border: 1px solid var(--line); border-radius: 10px; font: inherit; font-weight: 400; font-size: .92rem; background: #fff; width: 100%;
}
.adm-dialog input:focus, .adm-dialog select:focus, .adm-dialog textarea:focus { outline: 2px solid var(--violet-600); border-color: transparent; }
.adm-dialog input.invalid { border-color: var(--red); }
.adm-dialog label.inline { flex-direction: row; align-items: center; gap: 8px; font-weight: 500; }
.adm-checks { grid-column: 1 / -1; display: flex; gap: 22px; flex-wrap: wrap; }
.adm-dialog label.full { margin-bottom: 14px; }
.adm-image { display: flex; gap: 18px; align-items: flex-start; margin-bottom: 8px; }
.adm-preview { width: 150px; height: 110px; flex: none; border-radius: 12px; background: var(--violet-50); border: 1px dashed var(--line); display: grid; place-items: center; overflow: hidden; color: var(--ink-soft); font-size: .8rem; }
.adm-preview img { width: 100%; height: 100%; object-fit: cover; }
.adm-image-fields { display: flex; flex-direction: column; gap: 10px; flex: 1; }
.adm-error { background: #fde8ea; color: var(--red); border-radius: 10px; padding: 10px 14px; font-size: .86rem; font-weight: 600; margin: 8px 0 0; }
.adm-dialog-foot { display: flex; justify-content: flex-end; gap: 10px; margin-top: 18px; }

.adm-toast { position: fixed; bottom: 24px; left: 50%; transform: translate(-50%, 30px); opacity: 0; pointer-events: none; background: var(--violet-900); color: #fff; padding: 12px 20px; border-radius: 12px; font-size: .9rem; font-weight: 600; transition: .25s; z-index: 80; }
.adm-toast.show { opacity: 1; transform: translate(-50%, 0); }
.adm-toast.err { background: var(--red); }

@media (max-width: 860px) {
  .adm-shell { grid-template-columns: 1fr; }
  .adm-side { position: static; height: auto; flex-direction: row; flex-wrap: wrap; align-items: center; }
  .adm-side nav { flex-direction: row; flex-wrap: wrap; }
  .adm-side-foot { flex-direction: row; margin: 0; }
  .adm-role { display: none; }
  .adm-main { padding: 20px 16px 50px; }
  .adm-grid { grid-template-columns: 1fr; }
  .adm-image { flex-direction: column; }
}

.adm-rx { color: #4B2FCB; font-weight: 600; }

/* frame options tab */
.adm-opts { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; align-items: start; }
.adm-opt-add { display: flex; gap: 10px; align-items: center; margin: 14px 0 6px; flex-wrap: wrap; }
.adm-opt-add input[type=text] { flex: 1; min-width: 140px; padding: 10px 12px; border: 1px solid var(--line); border-radius: 10px; font: inherit; font-size: .92rem; }
.adm-opt-add input[type=text]:focus { outline: 2px solid var(--violet-600); border-color: transparent; }
.adm-opt-add input[type=color] { width: 44px; height: 40px; padding: 2px; border: 1px solid var(--line); border-radius: 10px; background: #fff; cursor: pointer; }
.adm-optlist { list-style: none; margin: 10px 0 0; padding: 0; }
.adm-optlist li { display: flex; align-items: center; gap: 12px; padding: 11px 0; border-top: 1px solid var(--line); font-size: .92rem; }
.adm-optlist li strong { color: var(--ink); }
.adm-optlist small { color: var(--ink-soft); }
.adm-optlist .grow { flex: 1; min-width: 0; }
.adm-dot { width: 22px; height: 22px; border-radius: 50%; flex: none; box-shadow: 0 0 0 1px var(--line); }
/* colour picker (Frame options): round swatches; colours already added are hidden */
.adm-palette { display: flex; flex-wrap: wrap; gap: 10px; margin: 14px 0 4px; }
.adm-pal { all: unset; box-sizing: border-box; position: relative; width: 34px; height: 34px; border-radius: 50%; cursor: pointer;
  box-shadow: 0 0 0 1px var(--line); transition: transform .12s, box-shadow .12s; }
.adm-pal:hover { transform: scale(1.1); }
.adm-pal:focus-visible { outline: 2px solid var(--violet-600); outline-offset: 3px; }
.adm-pal.sel { box-shadow: 0 0 0 2px #fff, 0 0 0 4px var(--violet-600); }
.adm-pal.sel::after { content: "\2713"; position: absolute; inset: 0; display: grid; place-items: center; font-size: 16px; font-weight: 700; color: var(--chk, #fff); text-shadow: 0 0 2px rgba(0,0,0,.35); }
.adm-pal-custom { position: relative; width: 34px; height: 34px; border-radius: 50%; cursor: pointer; overflow: hidden; box-shadow: 0 0 0 1px var(--line);
  background: conic-gradient(#e5484d, #f5a524, #f2e34c, #3fb950, #2bb7d9, #5f3af0, #d946a8, #e5484d); }
.adm-pal-custom.sel { box-shadow: 0 0 0 2px #fff, 0 0 0 4px var(--violet-600); }
.adm-pal-custom input[type=color] { position: absolute; inset: -8px; width: calc(100% + 16px); height: calc(100% + 16px); opacity: 0; cursor: pointer; border: 0; padding: 0; }
.adm-pick-note { margin: 6px 0 0; font-size: .8rem; color: var(--ink-soft); min-height: 1.1em; }
.adm-pick-note.warn { color: var(--red); }
.adm-opt-add .adm-dot.big { width: 40px; height: 40px; }
/* "Transparent" swatch: checkerboard so it reads as see-through */
.clear { background-color: #fff;
  background-image: linear-gradient(45deg, #cfd8de 25%, transparent 25%, transparent 75%, #cfd8de 75%),
                    linear-gradient(45deg, #cfd8de 25%, transparent 25%, transparent 75%, #cfd8de 75%) !important;
  background-size: 8px 8px !important; background-position: 0 0, 4px 4px !important; }
.adm-btn[disabled] { opacity: .45; cursor: not-allowed; }
@media (max-width: 860px) { .adm-opts { grid-template-columns: 1fr; } }
</style>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link href="https://fonts.googleapis.com/css2?family=Sora:wght@600;700;800&family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
</head>
<body class="admin-body">

<div class="adm-shell">
  <aside class="adm-side">
    <a href="index.html" class="logo">OPT<span>IX</span></a>
    <div class="adm-role">Admin panel</div>
    <nav>
      <button class="adm-nav active" data-tab="overview">Overview</button>
      <button class="adm-nav" data-tab="products">Products</button>
      <button class="adm-nav" data-tab="options">Frame options</button>
      <button class="adm-nav" data-tab="orders">Orders</button>
      <button class="adm-nav" data-tab="users">Users</button>
    </nav>
    <div class="adm-side-foot">
      <a href="index.html">← View storefront</a>
      <a href="dashboard.jsp">My dashboard</a>
      <a href="logout" class="danger">Logout</a>
    </div>
  </aside>

  <main class="adm-main">
    <header class="adm-top">
      <h1 id="tabTitle">Overview</h1>
      <span class="adm-user">@<c:out value="${sessionScope.loggedInUser.username}"/></span>
    </header>

    <!-- ============ OVERVIEW ============ -->
    <section class="adm-tab" id="tab-overview">
      <div class="adm-hero">
        <svg class="adm-hero-art left" viewBox="0 0 200 80" aria-hidden="true"><circle cx="50" cy="40" r="30"/><circle cx="150" cy="40" r="30"/><path d="M80 36q20-14 40 0"/></svg>
        <svg class="adm-hero-art right" viewBox="0 0 200 80" aria-hidden="true"><circle cx="50" cy="40" r="30"/><circle cx="150" cy="40" r="30"/><path d="M80 36q20-14 40 0"/></svg>
        <p class="adm-hero-name">OPT<span>IX</span></p>
        <p class="adm-hero-line">Your whole eyewear store, managed in one place.</p>
      </div>

      <div class="adm-stats" id="statGrid"></div>

      <div class="adm-ov">
        <div class="adm-card">
          <h3>Low stock <small>(5 or fewer left)</small></h3>
          <div id="lowStock" class="adm-muted">Loading…</div>
        </div>
        <div class="adm-card">
          <div class="adm-card-head">
            <h3>Recent orders</h3>
            <button type="button" class="adm-link" data-goto="orders">View all orders</button>
          </div>
          <div id="recentOrders" class="adm-muted">Loading…</div>
        </div>
      </div>
    </section>

    <!-- ============ PRODUCTS ============ -->
    <section class="adm-tab" id="tab-products" hidden>
      <div class="adm-toolbar">
        <input type="search" id="pSearch" placeholder="Search brand or name…">
        <select id="pCategory">
          <option value="">All categories</option>
          <option value="eyeglasses">Eyeglasses</option>
          <option value="sunglasses">Sunglasses</option>
          <option value="contact-lenses">Contact lenses</option>
          <option value="accessories">Accessories</option>
        </select>
        <span class="adm-count" id="pCount"></span>
        <button class="adm-btn primary" id="addProductBtn">+ Add product</button>
      </div>
      <div class="adm-table-wrap">
        <table class="adm-table">
          <thead><tr>
            <th></th><th>Product</th><th>Category</th><th>Price</th><th>Stock</th><th>Visible</th><th>Trending</th><th></th>
          </tr></thead>
          <tbody id="productRows"><tr><td colspan="8" class="adm-muted">Loading…</td></tr></tbody>
        </table>
      </div>
    </section>

    <!-- ============ FRAME OPTIONS ============ -->
    <section class="adm-tab" id="tab-options" hidden>
      <p class="adm-muted" style="margin-top:0">
        These lists feed the <em>Frame shape</em> and <em>Frame colour</em> choices on the product form and the
        filters in the store. A shape or colour can only be removed once no product uses it.
      </p>
      <div class="adm-opts">
        <div class="adm-card">
          <h3>Frame shapes <small id="shapeCount"></small></h3>
          <div class="adm-opt-add">
            <input type="text" id="newShapeName" maxlength="40" placeholder="New shape, e.g. Wayfarer" aria-label="New shape name">
            <button type="button" class="adm-btn primary" id="addShapeBtn">Add shape</button>
          </div>
          <ul class="adm-optlist" id="shapeList"><li class="adm-muted">Loading…</li></ul>
        </div>
        <div class="adm-card">
          <h3>Frame colours <small id="colorCount"></small></h3>
          <p class="adm-muted" style="margin:10px 0 0">Pick a colour, give it a name, then add it.</p>
          <div class="adm-palette" id="colorPalette" role="listbox" aria-label="Pick a colour"></div>
          <div class="adm-pick-note" id="colorPickNote"></div>
          <div class="adm-opt-add">
            <i class="adm-dot big" id="colorPreview" aria-hidden="true"></i>
            <input type="text" id="newColorName" maxlength="30" placeholder="Colour name, e.g. Black" aria-label="New colour name">
            <button type="button" class="adm-btn primary" id="addColorBtn">Add colour</button>
          </div>
          <ul class="adm-optlist" id="colorList"><li class="adm-muted">Loading…</li></ul>
        </div>
      </div>
    </section>

    <!-- ============ ORDERS ============ -->
    <section class="adm-tab" id="tab-orders" hidden>
      <div class="adm-toolbar">
        <select id="oStatus">
          <option value="">All statuses</option>
          <option>PLACED</option><option>PROCESSING</option><option>SHIPPED</option><option>DELIVERED</option><option>CANCELLED</option>
        </select>
        <span class="adm-count" id="oCount"></span>
      </div>
      <div class="adm-table-wrap">
        <table class="adm-table">
          <thead><tr><th>Order</th><th>Customer</th><th>Items</th><th>Total</th><th>Payment</th><th>Status</th><th></th></tr></thead>
          <tbody id="orderRows"><tr><td colspan="7" class="adm-muted">Loading…</td></tr></tbody>
        </table>
      </div>
    </section>

    <!-- ============ USERS ============ -->
    <section class="adm-tab" id="tab-users" hidden>
      <div class="adm-toolbar">
        <input type="search" id="uSearch" placeholder="Search name, username or email…">
        <span class="adm-count" id="uCount"></span>
      </div>
      <div class="adm-table-wrap">
        <table class="adm-table">
          <thead><tr><th>Name</th><th>Username</th><th>Email</th><th>Phone</th><th>Role</th><th></th></tr></thead>
          <tbody id="userRows"><tr><td colspan="6" class="adm-muted">Loading…</td></tr></tbody>
        </table>
      </div>
    </section>
  </main>
</div>

<!-- ============ PRODUCT MODAL ============ -->
<div class="adm-modal" id="productModal" hidden>
  <form class="adm-dialog" id="productForm" autocomplete="off" novalidate>
    <div class="adm-dialog-head">
      <h2 id="modalTitle">Add product</h2>
      <button type="button" class="adm-x" data-close aria-label="Close">×</button>
    </div>
    <input type="hidden" name="id" id="f_id">
    <div class="adm-grid">
      <label>Brand *<input name="brand" id="f_brand" maxlength="80" required></label>
      <label>Product name *<input name="name" id="f_name" maxlength="120" required></label>
      <label>Category *
        <select name="category" id="f_category">
          <option value="eyeglasses">Eyeglasses</option>
          <option value="sunglasses">Sunglasses</option>
          <option value="contact-lenses">Contact lenses</option>
          <option value="accessories">Accessories</option>
        </select>
      </label>
      <label>Label
        <select name="flag" id="f_flag">
          <option value="NEW">NEW</option><option value="BESTSELLER">BESTSELLER</option>
          <option value="SALE">SALE</option><option value="">None</option>
        </select>
      </label>
      <label>Price (₹) *<input name="price" id="f_price" type="number" min="1" step="1" required></label>
      <label>Original price (₹) <small>optional, shown struck-through</small><input name="originalPrice" id="f_orig" type="number" min="1" step="1"></label>
      <label>Stock<input name="stock" id="f_stock" type="number" min="0" step="1" value="10"></label>
      <label>Rating (0–5)<input name="rating" id="f_rating" type="number" min="0" max="5" step="0.1" value="4.0"></label>
      <label id="wrap_shape">Frame shape
        <select name="shape" id="f_shape"></select>
      </label>
      <label>Gender
        <select name="gender" id="f_gender">
          <option value="unisex">Unisex</option><option value="men">Men</option><option value="women">Women</option>
        </select>
      </label>
      <label id="wrap_color">Frame colour
        <select name="color" id="f_color"></select>
        <small><a href="#options" data-goto="options" id="manageOptsLink">Add a new shape or colour</a></small>
      </label>
      <div class="adm-checks">
        <label class="inline"><input type="checkbox" name="active" id="f_active" checked> Visible in store</label>
        <label class="inline"><input type="checkbox" name="featured" id="f_featured"> Show in “Trending now”</label>
      </div>
    </div>

    <label class="full">Description<textarea name="description" id="f_desc" rows="3" maxlength="2000"></textarea></label>

    <div class="adm-image">
      <div class="adm-preview" id="imgPreview"><span>No photo</span></div>
      <div class="adm-image-fields">
        <label>Upload photo <small>JPG / PNG / WebP, max 2 MB</small><input type="file" name="image" id="f_image" accept="image/jpeg,image/png,image/webp,image/gif"></label>
        <label>…or image URL<input name="imageUrl" id="f_imgUrl" placeholder="https://…"></label>
        <label class="inline" id="removeImgWrap" hidden><input type="checkbox" id="f_removeImg"> Remove the uploaded photo</label>
        <small class="adm-muted">With no photo, the storefront shows a drawing of the frame shape.</small>
      </div>
    </div>

    <p class="adm-error" id="formError" hidden></p>
    <div class="adm-dialog-foot">
      <button type="button" class="adm-btn" data-close>Cancel</button>
      <button type="submit" class="adm-btn primary" id="saveBtn">Save product</button>
    </div>
  </form>
</div>

<div class="adm-toast" id="admToast"></div>
<script>
(function () {
  "use strict";

  var HEADERS = { "X-Requested-With": "optix-admin" };
  var state = { products: [], orders: [], users: [], options: null, loaded: {} };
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
  var TITLES = { overview: "Overview", products: "Products", options: "Frame options", orders: "Orders", users: "Users" };
  function showTab(name) {
    document.querySelectorAll(".adm-nav").forEach(function (b) { b.classList.toggle("active", b.dataset.tab === name); });
    document.querySelectorAll(".adm-tab").forEach(function (s) { s.hidden = s.id !== "tab-" + name; });
    $("tabTitle").textContent = TITLES[name];
    if (location.hash !== "#" + name) history.replaceState(null, "", "#" + name);
    if (name === "overview") loadOverview();
    if (name === "products") loadProducts();
    if (name === "options") loadOptionsTab();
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
    if (!g) return;
    e.preventDefault();
    if (!modal.hidden) closeModal();
    showTab(g.dataset.goto);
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

  /* ---------------- frame shapes & colours ---------------- */
  function loadOptions() {
    return api("options").then(function (o) { state.options = o; return o; });
  }
  function ensureOptions() {
    return state.options ? Promise.resolve(state.options) : loadOptions();
  }

  /* Fill the product form's shape/colour dropdowns. A product keeps its current value even if it is unlisted. */
  function fillOptionSelects(p) {
    var o = state.options || { shapes: [], colors: [] };
    var shapes = o.shapes.slice(), colors = o.colors.slice();
    if (p && !shapes.some(function (x) { return x.code === p.shape; })) shapes.push({ code: p.shape, label: p.shape });
    if (p && !colors.some(function (x) { return x.hex === p.color; })) colors.push({ hex: p.color, label: p.color });
    $("f_shape").innerHTML = shapes.map(function (x) { return '<option value="' + esc(x.code) + '">' + esc(x.label) + '</option>'; }).join("");
    $("f_color").innerHTML = colors.map(function (x) { return '<option value="' + esc(x.hex) + '">' + esc(x.label) + '</option>'; }).join("");
  }

  function loadOptionsTab() { return loadOptions().then(renderOptions).catch(fail); }

  function renderOptions() {
    var o = state.options;
    $("shapeCount").textContent = "(" + o.shapes.length + ")";
    $("colorCount").textContent = "(" + o.colors.length + ")";

    $("shapeList").innerHTML = o.shapes.map(function (x) {
      return '<li data-code="' + esc(x.code) + '"><span class="grow"><strong>' + esc(x.label) + '</strong> ' +
        '<small>' + x.used + (x.used === 1 ? ' product' : ' products') + '</small></span>' +
        '<button type="button" class="adm-btn small danger" data-del-shape' + (x.used ? ' disabled title="In use by products"' : '') + '>Delete</button></li>';
    }).join("");

    $("colorList").innerHTML = o.colors.map(function (x) {
      return '<li data-hex="' + esc(x.hex) + '"><i class="adm-dot' + (isClear(x.hex) ? ' clear' : '') + '" style="background-color:' + esc(x.hex) + '"></i>' +
        '<span class="grow"><strong>' + esc(x.label) + '</strong> <small>' + x.used + (x.used === 1 ? ' product' : ' products') + '</small></span>' +
        '<button type="button" class="adm-btn small danger" data-del-color' + (x.used ? ' disabled title="In use by products"' : '') + '>Delete</button></li>';
    }).join("");
    renderPalette();
  }

  /* ---- colour picker: round swatches + a custom picker. Hex codes are never shown to the admin. ---- */
  /* "Transparent" has no real colour, so it is stored under a reserved near-white code and drawn as a checkerboard. */
  var CLEAR_HEX = "#F2F7FA";
  var PRESETS = [
    ["Brown", "#6B4423"], ["Navy", "#1F2A5C"], ["Green", "#2E6B4F"],
    ["Silver", "#C0C0C8"], ["Rose Gold", "#B76E79"], ["Beige", "#D8C3A5"], ["Black", "#1D1633"],
    ["Transparent", CLEAR_HEX]
  ];
  var pick = { hex: null, custom: false, autoName: "" };

  function isClear(hex) { return String(hex || "").toUpperCase() === CLEAR_HEX; }
  function paintPreview(hex) {
    var el = $("colorPreview");
    el.style.backgroundColor = hex || "transparent";
    el.classList.toggle("clear", isClear(hex));
  }
  function hexTaken(hex) {
    var h = (hex || "").toUpperCase();
    return !!(state.options && state.options.colors.some(function (c) { return String(c.hex).toUpperCase() === h; }));
  }
  function nameTaken(name) {
    var n = (name || "").trim().toLowerCase();
    return !!(n && state.options && state.options.colors.some(function (c) { return String(c.label).toLowerCase() === n; }));
  }
  function isLight(hex) {
    var n = parseInt(hex.slice(1), 16), r = n >> 16, g = (n >> 8) & 255, b = n & 255;
    return (r * 299 + g * 587 + b * 114) / 1000 > 190;
  }
  function setPickNote(msg, warn) {
    var el = $("colorPickNote");
    el.textContent = msg || "";
    el.className = "adm-pick-note" + (warn ? " warn" : "");
  }

  function renderPalette() {
    var box = $("colorPalette");
    if (!box) return;
    // colours that are already in the list simply disappear from the choices
    var free = PRESETS.filter(function (c) { return !hexTaken(c[1]) && !nameTaken(c[0]); });
    if (!pick.hex || (!pick.custom && !free.some(function (c) { return c[1] === pick.hex; }))) {
      pick.custom = false;
      pick.hex = free.length ? free[0][1] : null;
      if (pick.hex) applyAutoName(free[0][0]);
    }
    box.innerHTML = free.map(function (c) {
      var sel = !pick.custom && pick.hex === c[1];
      var clear = isClear(c[1]);
      return '<button type="button" class="adm-pal' + (clear ? ' clear' : '') + (sel ? ' sel' : '') + '" data-hex="' + c[1] + '" data-label="' + esc(c[0]) + '"' +
        ' style="background-color:' + c[1] + ';--chk:' + (clear || isLight(c[1]) ? '#222' : '#fff') + '"' +
        ' title="' + esc(c[0]) + '" aria-label="' + esc(c[0]) + '"></button>';
    }).join("") +
      '<label class="adm-pal-custom' + (pick.custom ? ' sel' : '') + '" title="Custom colour">' +
      '<input type="color" id="newColorHex" value="' + (pick.custom && pick.hex ? pick.hex : "#8B5A2B") + '" aria-label="Pick a custom colour"></label>';
    paintPreview(pick.hex);
    if (pick.custom && pick.hex && hexTaken(pick.hex)) setPickNote("That colour is already in the list.", true);
    else if (!free.length) setPickNote("All ready-made colours are added. Use the rainbow circle for another one.");
    else setPickNote("");
  }

  /* Pre-fill the name from a swatch, but never overwrite something the admin typed themselves. */
  function applyAutoName(label) {
    var input = $("newColorName"), cur = input.value.trim();
    if (!cur || cur === pick.autoName) { input.value = label; pick.autoName = label; }
  }

  $("colorPalette").addEventListener("click", function (e) {
    var b = e.target.closest(".adm-pal");
    if (!b) return;
    pick.hex = b.dataset.hex; pick.custom = false;
    applyAutoName(b.dataset.label);
    renderPalette();
    $("newColorName").focus();
  });
  /* "input" fires while dragging in the native picker: update the preview live, re-render once on "change". */
  $("colorPalette").addEventListener("input", function (e) {
    if (e.target.id !== "newColorHex") return;
    pick.hex = e.target.value.toUpperCase(); pick.custom = true;
    if ($("newColorName").value.trim() === pick.autoName) { $("newColorName").value = ""; pick.autoName = ""; }
    paintPreview(pick.hex);
    Array.prototype.forEach.call(document.querySelectorAll("#colorPalette .adm-pal.sel"), function (n) { n.classList.remove("sel"); });
    e.target.parentNode.classList.add("sel");
    setPickNote(hexTaken(pick.hex) ? "That colour is already in the list." : "", hexTaken(pick.hex));
  });
  $("colorPalette").addEventListener("change", function (e) {
    if (e.target.id === "newColorHex") { renderPalette(); $("newColorName").focus(); }
  });

  function afterOptionChange(msg) {
    toast(msg);
    return loadOptions().then(renderOptions).catch(fail);
  }

  $("addShapeBtn").addEventListener("click", function () {
    var name = $("newShapeName").value.trim();
    if (!name) { toast("Enter a shape name", true); $("newShapeName").focus(); return; }
    post("options/shape", { label: name }).then(function () {
      $("newShapeName").value = "";
      return afterOptionChange("Shape added");
    }).catch(fail);
  });
  $("newShapeName").addEventListener("keydown", function (e) { if (e.key === "Enter") { e.preventDefault(); $("addShapeBtn").click(); } });

  $("addColorBtn").addEventListener("click", function () {
    var name = $("newColorName").value.trim();
    if (!pick.hex) { toast("Pick a colour first", true); return; }
    if (!name) { toast("Enter a colour name", true); $("newColorName").focus(); return; }
    if (hexTaken(pick.hex)) { toast("That colour is already in the list", true); return; }
    if (nameTaken(name)) { toast("A colour with that name already exists", true); $("newColorName").focus(); return; }
    post("options/color", { label: name, hex: pick.hex }).then(function () {
      $("newColorName").value = "";
      pick.autoName = ""; pick.hex = null; pick.custom = false;
      return afterOptionChange("Colour added");
    }).catch(fail);
  });
  $("newColorName").addEventListener("keydown", function (e) { if (e.key === "Enter") { e.preventDefault(); $("addColorBtn").click(); } });

  $("shapeList").addEventListener("click", function (e) {
    var btn = e.target.closest("[data-del-shape]");
    if (!btn || btn.disabled) return;
    var li = btn.closest("li"), label = li.querySelector("strong").textContent;
    if (!confirm('Delete the shape "' + label + '"?')) return;
    post("options/shape/delete", { code: li.dataset.code }).then(function () { return afterOptionChange("Shape deleted"); }).catch(fail);
  });
  $("colorList").addEventListener("click", function (e) {
    var btn = e.target.closest("[data-del-color]");
    if (!btn || btn.disabled) return;
    var li = btn.closest("li"), label = li.querySelector("strong").textContent;
    if (!confirm('Delete the colour "' + label + '"?')) return;
    post("options/color/delete", { hex: li.dataset.hex }).then(function () { return afterOptionChange("Colour deleted"); }).catch(fail);
  });

  /* ---------------- product modal ---------------- */
  var modal = $("productModal"), form = $("productForm");

  function setPreview(src) {
    $("imgPreview").innerHTML = src ? '<img src="' + esc(src) + '" alt="Preview">' : "<span>No photo</span>";
  }

  function openModal(p) {
    ensureOptions().then(function () { openModalNow(p); }).catch(fail);
  }

  function openModalNow(p) {
    form.reset();
    fillOptionSelects(p);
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
    toggleFrameFields();
    modal.hidden = false;
    document.body.style.overflow = "hidden";
    $("f_brand").focus();
  }

  /* Frame shape / colour don't apply to contact lenses. */
  function toggleFrameFields() {
    var hide = $("f_category").value === "contact-lenses";
    $("wrap_shape").style.display = hide ? "none" : "";
    $("wrap_color").style.display = hide ? "none" : "";
  }
  $("f_category").addEventListener("change", toggleFrameFields);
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
</script>
</body>