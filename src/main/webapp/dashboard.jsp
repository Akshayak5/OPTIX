<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%--
  Phase 4 - Server-Side Integration and Execution.
  "Create JSP page for user dashboard" + "Restrict dashboard access without login".

  This page relies on the session already carrying a `loggedInUser` attribute
  (set by LoginServlet) and is protected server-side by AdminFilter, so if
  someone hits this URL directly without logging in, or while logged in as a
  non-admin, they are redirected away before this markup is ever rendered.
--%>
<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>Dashboard — OPTIX</title>
<link rel="stylesheet" href="css/style.css">
<link rel="preconnect" href="https://fonts.googleapis.com">
<link href="https://fonts.googleapis.com/css2?family=Sora:wght@600;700;800&family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
</head>
<body>

<div class="dash-shell">
  <aside class="dash-side">
    <a href="index.html" class="logo">OPT<span>IX</span></a>
    <a class="dash-link active" href="dashboard.jsp">
      <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="7" height="9"/><rect x="14" y="3" width="7" height="5"/><rect x="14" y="12" width="7" height="9"/><rect x="3" y="16" width="7" height="5"/></svg>
      Dashboard
    </a>
    <a class="dash-link" href="admin.jsp">
      <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 2l8 4v6c0 5-3.5 8.5-8 10-4.5-1.5-8-5-8-10V6z"/></svg>
      Admin Panel
    </a>
    <a class="dash-link logout" href="logout">
      <svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/></svg>
      Logout
    </a>
  </aside>

  <main class="dash-main">
    <div class="dash-header">
      <div>
        <h1>Welcome back, ${sessionScope.loggedInUser.fullName}!</h1>
        <p>Here's what's happening with your OPTIX account.</p>
      </div>
      <div class="user-chip">
        <span class="avatar" id="avatarInitials">--</span>
        <span>@${sessionScope.loggedInUser.username}</span>
      </div>
    </div>

    <div class="stat-grid">
      <div class="stat-card"><span>Total Orders</span><strong>3</strong><span class="delta">+1 this month</span></div>
      <div class="stat-card"><span>Wishlist Items</span><strong>5</strong><span class="delta">2 on sale</span></div>
      <div class="stat-card"><span>Account Status</span><strong>Active</strong><span class="delta">Verified</span></div>
    </div>

    <div class="dash-grid">
      <div class="panel">
        <h3>Recent orders</h3>
        <div class="order-item">
          <span class="order-thumb"><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="7" cy="12" r="4"/><circle cx="17" cy="12" r="4"/><path d="M11 12h2"/></svg></span>
          <div class="meta"><strong>John Jacobs JJ Tint 1234</strong><small>Ordered 2 days ago</small></div>
          <span class="status-pill">Shipped</span>
        </div>
        <div class="order-item">
          <span class="order-thumb"><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="7" cy="12" r="4"/><circle cx="17" cy="12" r="4"/><path d="M11 12h2"/></svg></span>
          <div class="meta"><strong>Ray-Ban RB 5228</strong><small>Ordered 3 weeks ago</small></div>
          <span class="status-pill">Delivered</span>
        </div>
        <div class="order-item">
          <span class="order-thumb"><svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="7" cy="12" r="4"/><circle cx="17" cy="12" r="4"/><path d="M11 12h2"/></svg></span>
          <div class="meta"><strong>Vince Arthur VA 1012</strong><small>Ordered 2 months ago</small></div>
          <span class="status-pill">Delivered</span>
        </div>
      </div>

      <div class="panel">
        <h3>Profile</h3>
        <div class="profile-row"><span>Full Name</span><span>${sessionScope.loggedInUser.fullName}</span></div>
        <div class="profile-row"><span>Username</span><span>@${sessionScope.loggedInUser.username}</span></div>
        <div class="profile-row"><span>Email</span><span>${sessionScope.loggedInUser.email}</span></div>
        <div class="profile-row"><span>Phone</span><span>${sessionScope.loggedInUser.phone}</span></div>
      </div>
    </div>
  </main>
</div>

<script src="js/dashboard.js"></script>
</body>
</html>