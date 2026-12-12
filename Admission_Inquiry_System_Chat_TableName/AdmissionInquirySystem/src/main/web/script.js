/* =========================================
   ADMISSION PORTAL
   FRONTEND + JAVA BACKEND API
========================================= */

let currentRole = "student";

// =========================================
// TOAST MESSAGE
// =========================================

function toast(message) {
 const toastBox = document.querySelector("#toast");
 if (!toastBox) return;

 toastBox.textContent = message;
 toastBox.classList.add("show");

 setTimeout(() => {
  toastBox.classList.remove("show");
 }, 3000);
}

// =========================================
// PAGE NAVIGATION
// =========================================

function showPage() {
 const hash = window.location.hash || "#home";

 const pageMap = {
  "#home": "home",
  "#courses-public": "home",
  "#about": "home",
  "#contact": "home",
  "#login": "login",
  "#register": "register",
  "#dashboard": "app",
  "#app": "app"
 };

 const pageId = pageMap[hash] || "home";

 document.querySelectorAll("main > .page").forEach(page => {
  page.classList.add("hidden");
 });

 const activePage = document.getElementById(pageId);

 if (activePage) {
  activePage.classList.remove("hidden");
 }

 if (pageId === "home" && hash !== "#home") {
  requestAnimationFrame(() => {
   const target = document.querySelector(hash);

   if (target) {
    target.scrollIntoView({
     behavior: "smooth",
     block: "start"
    });
   }
  });
 } else {
  window.scrollTo(0, 0);
 }
}

window.addEventListener("hashchange", showPage);
showPage();

// =========================================
// ROLE SWITCHING
// =========================================

document.querySelectorAll(".role").forEach(button => {
 button.addEventListener("click", () => {
  currentRole = button.dataset.role;

  document.querySelectorAll(".role").forEach(btn => {
   btn.classList.remove("active");
  });

  button.classList.add("active");

  const loginId = document.querySelector("#loginId");
  const label = document.querySelector("#loginIdLabel");
  const error = document.querySelector("#loginError");
  const registerLink = document.querySelector("#studentRegisterLink");

  if (error) error.textContent = "";

  if (currentRole === "admin") {
   label.textContent = "Admin Username";
   loginId.type = "text";
   loginId.placeholder = "Enter admin username";
   registerLink.style.display = "none";
  } else {
   label.textContent = "Email address";
   loginId.type = "email";
   loginId.placeholder = "you@example.com";
   registerLink.style.display = "";
  }
 });
});

// =========================================
// SHOW / HIDE PASSWORD
// =========================================

document.querySelector("#togglePassword")
    ?.addEventListener("click", () => {
     const password = document.querySelector("#loginPassword");
     const button = document.querySelector("#togglePassword");

     if (password.type === "password") {
      password.type = "text";
      button.textContent = "Hide";
     } else {
      password.type = "password";
      button.textContent = "Show";
     }
    });

// =========================================
// LOGIN SUCCESS FUNCTION
// =========================================

function login(user) {
 const name = user.name || user.username || user.email || "User";
 const role = user.role || currentRole;



 const isAdmin = String(role).toLowerCase() === "admin";

 // Hide public menu after student login
 if (String(role).toLowerCase() === "student") {
  document.querySelector("#publicNav").style.display = "none";
  document.querySelector("#mobileMenu").style.display = "none";
 }






// Hide Login option after Admin login
 if (isAdmin) {
  document.querySelectorAll('#publicNav a[href="#login"]').forEach(link => {
   link.style.display = "none";
  });
 }



// Hide complete public menu after Admin login
 if (isAdmin) {
  document.querySelector("#publicNav").style.display = "none";
  document.querySelector("#mobileMenu").style.display = "none";
 }







 const sideName = document.querySelector("#sideName");
 const sideRole = document.querySelector("#sideRole");
 const topName = document.querySelector("#topName");
 const sideAvatar = document.querySelector("#sideAvatar");
 const topAvatar = document.querySelector("#topAvatar");

 if (sideName) sideName.textContent = name;
 if (sideRole) sideRole.textContent = role.toUpperCase();
 if (topName) topName.textContent = name;

 const initial = name.charAt(0).toUpperCase();

 if (sideAvatar) sideAvatar.textContent = initial;
 if (topAvatar) topAvatar.textContent = initial;

 sessionStorage.setItem("admissionUser", JSON.stringify({
  id: user.id ?? null,
  name: name,
  role: role
 }));

 renderSidebarMenu(role);

 window.location.hash = "#dashboard";

 toast("Login successful. Welcome " + name + "!");

 const viewContent = document.querySelector("#viewContent");

 if (viewContent) {
  viewContent.innerHTML = `
   <div class="section-head${isAdmin ? " dashboard-greeting" : ""}">
    <div class="${isAdmin ? "dashboard-greeting-content" : ""}">
     <span class="eyebrow blue">WELCOME</span>
     <h2>${isAdmin ? "Hello, Sir" : `Hello, ${escapeHTML(name)}!`}</h2>
     <p>You are successfully logged in as ${escapeHTML(role)}.</p>
    </div>
   </div>
  `;
 }
}

// =========================================
// ROLE-BASED SIDEBAR MENU
// =========================================

function renderSidebarMenu(role) {
 const sideNav = document.querySelector("#sideNav");
 if (!sideNav) return;

 const adminItems = [
  { id: "dashboard", label: "Dashboard", icon: "⌂" },
  { id: "students", label: "Manage Students", icon: "♙" },
  { id: "courses", label: "Manage Courses", icon: "▤" },
  { id: "admissions", label: "Admissions", icon: "▣" },
  { id: "inquiries", label: "Inquiries", icon: "✉" },
  { id: "chat", label: "Chat", icon: "💬" }
 ];

 const studentItems = [
  { id: "dashboard", label: "Dashboard", icon: "⌂" },
  { id: "courses", label: "Courses", icon: "▤" },
  { id: "admissions", label: "My Admissions", icon: "▣" },
  { id: "profile", label: "My Information", icon: "♙" },
  { id: "inquiries", label: "My Inquiries", icon: "✉" },
  { id: "notifications", label: "Notifications", icon: "🔔" },
  { id: "documents", label: "Documents", icon: "▧" }
 ];

 const items = String(role).toLowerCase() === "admin"
     ? adminItems : studentItems;

 sideNav.innerHTML = items.map(item => `
  <button type="button" class="side-nav-link${item.id === "dashboard" ? " active" : ""}"
          data-menu="${item.id}">
   <span class="side-nav-icon" aria-hidden="true">${item.icon}</span>
   <span>${item.label}</span>
  </button>
 `).join("");

 sideNav.querySelectorAll("[data-menu]").forEach(button => {
  button.addEventListener("click", () => {
   sideNav.querySelectorAll("[data-menu]").forEach(item => {
    item.classList.remove("active");
   });

   button.classList.add("active");
   showDashboardSection(button.dataset.menu, role);
   document.querySelector("#sidebar")?.classList.remove("active");
  });
 });
}

// =========================================
// STUDENT API
// =========================================

function studentHeaders() {
 return {
  "Content-Type": "application/json",
  "Accept": "application/json",
  "X-Student-Session": sessionStorage.getItem("studentSession") || ""
 };
}

async function studentApi(resource, method = "GET", body = null) {
 const response = await fetch(`/api/student/${resource}`, {
  method,
  headers: studentHeaders(),
  body: body ? JSON.stringify(body) : undefined
 });

 const raw = await response.text();
 let data;

 try {
  data = JSON.parse(raw);
 } catch {
  throw new Error(`Student API returned invalid response (${response.status}). Restart the updated Java server.`);
 }

 if (!response.ok || !data.success) {
  throw new Error(data.message || "Request failed");
 }

 return data.data ?? data;
}

// =========================================
// LOAD STUDENT SECTION
// =========================================

async function loadStudentSection(section, title) {
 const view = document.querySelector("#viewContent");
 if (!view) return;

 const user = JSON.parse(sessionStorage.getItem("admissionUser") || "{}");

 view.innerHTML = `
  <div class="section-head">
   <div>
    <span class="eyebrow blue">STUDENT PANEL</span>
    <h2>${escapeHTML(title)}</h2>
    <p>Loading your information...</p>
   </div>
  </div>
 `;

 try {
  if (section === "profile") {
   const p = await studentApi("profile");

   view.innerHTML = `
    <div class="section-head">
     <div>
      <span class="eyebrow blue">MY ACCOUNT</span>
      <h2>My Information</h2>
      <p>View and update your personal details.</p>
     </div>
    </div>
    <form id="studentProfileForm" class="admin-editor">
     <label>Full name<input name="studentName" required value="${escapeHTML(p.studentName || "")}"></label>
     <label>Email<input type="email" name="email" required value="${escapeHTML(p.email || "")}"></label>
     <label>Mobile<input name="mobile" required value="${escapeHTML(p.mobile || "")}"></label>
     <label>Gender<input name="gender" value="${escapeHTML(p.gender || "")}"></label>
     <label>Qualification<input name="qualification" value="${escapeHTML(p.qualification || "")}"></label>
     <label>Address<textarea name="address">${escapeHTML(p.address || "")}</textarea></label>
     <button class="btn primary" type="submit">Save Information</button>
    </form>
   `;

   view.querySelector("#studentProfileForm").onsubmit = async e => {
    e.preventDefault();

    const form = e.currentTarget;
    const body = Object.fromEntries(new FormData(form).entries());

    try {
     await studentApi("profile", "PUT", body);
     toast("Profile updated successfully");

     const saved = JSON.parse(sessionStorage.getItem("admissionUser") || "{}");
     saved.name = body.studentName;

     sessionStorage.setItem("admissionUser", JSON.stringify(saved));

     const sideName = document.querySelector("#sideName");
     const topName = document.querySelector("#topName");

     if (sideName) sideName.textContent = body.studentName;
     if (topName) topName.textContent = body.studentName;
    } catch (err) {
     toast(err.message);
    }
   };

   return;
  }

  if (section === "courses") {
   const courses = await studentApi("courses");

   view.innerHTML = `
    <div class="section-head">
     <div>
      <span class="eyebrow blue">AVAILABLE PROGRAMS</span>
      <h2>Courses</h2>
      <p>${courses.length} active course(s). Apply or send an inquiry.</p>
     </div>
    </div>
    <div class="admin-table-wrap">
     <table class="admin-table">
      <thead>
       <tr><th>Course</th><th>Duration</th><th>Fees</th><th>Description</th><th>Action</th></tr>
      </thead>
      <tbody>
       ${courses.map(c => `
        <tr>
         <td>${escapeHTML(c.courseName)}</td>
         <td>${escapeHTML(c.duration)}</td>
         <td>₹${escapeHTML(c.courseFees)}</td>
         <td>${escapeHTML(c.courseDescription || "")}</td>
         <td>
          <button class="btn small primary" data-apply="${c.courseId}">Apply</button>
          <button class="btn small" data-inquire="${c.courseId}">Inquire</button>
          
          
                   </td>
        </tr>
       `).join("") || `<tr><td colspan="5">No active courses available.</td></tr>`}
      </tbody>
     </table>
    </div>
   `;

   view.querySelectorAll("[data-apply]").forEach(b => {
    b.onclick = async () => {
     if (!confirm("Submit admission request for this course?")) return;

     try {
      await studentApi("admissions", "POST", {
       courseId: Number(b.dataset.apply)
      });
      toast("Admission request submitted");
     } catch (err) {
      toast(err.message);
     }
    };
   });

   view.querySelectorAll("[data-inquire]").forEach(b => {
    b.onclick = () => {
     const message = prompt("Write your inquiry:");

     if (!message || !message.trim()) return;

     studentApi("inquiries", "POST", {
      courseId: Number(b.dataset.inquire),
      message: message.trim()
     }).then(() => toast("Inquiry submitted"))
         .catch(e => toast(e.message));
    };
   });

   return;
  }

  if (section === "admissions") {
   const rows = await studentApi("admissions");

   view.innerHTML = `
    <div class="section-head">
     <div>
      <span class="eyebrow blue">APPLICATION TRACKING</span>
      <h2>My Admissions</h2>
      <p>Track your admission and payment status.</p>
     </div>
    </div>
    <div class="admin-table-wrap">
     <table class="admin-table">
      <thead>
       <tr><th>Application ID</th><th>Course ID</th><th>Date</th><th>Payment</th><th>Admission Status</th></tr>
      </thead>
      <tbody>
       ${rows.map(a => `
        <tr>
         <td>${a.admissionId}</td>
         <td>${a.courseId}</td>
         <td>${escapeHTML(a.admissionDate || "")}</td>
         <td>${escapeHTML(a.paymentStatus || "")}</td>
         <td>${escapeHTML(a.admissionStatus || "")}</td>
        </tr>
       `).join("") || `<tr><td colspan="5">You have not submitted any admission requests yet.</td></tr>`}
      </tbody>
     </table>
    </div>
   `;

   return;
  }

  if (section === "inquiries") {
   const rows = await studentApi("inquiries");

   view.innerHTML = `
    <div class="section-head">
     <div>
      <span class="eyebrow blue">SUPPORT</span>
      <h2>My Inquiries</h2>
      <p>Check the inquiries you have sent to the admission team.</p>
     </div>
    </div>
    <div class="admin-table-wrap">
     <table class="admin-table">
      <thead>
       <tr><th>Inquiry ID</th><th>Course ID</th><th>Message</th><th>Status</th><th>Date</th></tr>
      </thead>
      <tbody>
       ${rows.map(i => `
        <tr>
         <td>${i.inquiryId}</td>
         <td>${i.courseId}</td>
         <td>${escapeHTML(i.message || "")}</td>
         <td>${escapeHTML(i.status || "")}</td>
         <td>${escapeHTML(i.inquiryDate || "")}</td>
        </tr>
       `).join("") || `<tr><td colspan="5">No inquiries submitted yet.</td></tr>`}
      </tbody>
     </table>
    </div>
   `;

   return;
  }

  if (section === "notifications") { await renderChatView("student"); return; }

  if (section === "documents") {
   view.innerHTML = `
    <div class="section-head">
     <div>
      <span class="eyebrow blue">DOCUMENTS</span>
      <h2>My Documents</h2>
      <p>Document upload and download storage is not configured in this project yet. Please contact the admission office for document submission.</p>
     </div>
    </div>
   `;
   return;
  }

  const profile = await studentApi("profile");

  const [admissions, inquiries] = await Promise.all([
   studentApi("admissions"),
   studentApi("inquiries")
  ]);

  view.innerHTML = `
   <div class="section-head">
    <div>
     <span class="eyebrow blue">WELCOME</span>
     <h2>Hello, ${escapeHTML(profile.studentName || user.name || "Student")}!</h2>
     <p>Your student portal overview.</p>
    </div>
   </div>

   <div class="stats-grid">
    <div class="stat-card">
     <div>
      <strong>${coursesCountSafe(admissions.length)}</strong>
      <small>Admission Requests</small>
     </div>
    </div>

    <div class="stat-card">
     <div>
      <strong>${inquiries.length}</strong>
      <small>My Inquiries</small>
     </div>
    </div>

    <div class="stat-card">
     <div>
      <strong>${escapeHTML(profile.accountStatus || "Active")}</strong>
      <small>Account Status</small>
     </div>
    </div>
   </div>

   <p>Use the menu to explore courses, update your information and track applications.</p>
  `;

 } catch (e) {
  view.innerHTML = `
   <div class="section-head">
    <h2>${escapeHTML(title)}</h2>
    <p class="error-text">${escapeHTML(e.message)} Please sign in again and make sure the updated Java server is running.</p>
   </div>
  `;
 }
}

function coursesCountSafe(value) {
 return Number(value) || 0;
}

// =========================================
// ADMIN API
// =========================================

function adminHeaders() {
 return {
  "Content-Type": "application/json",
  "Accept": "application/json",
  "X-Admin-Session": sessionStorage.getItem("adminSession") || ""
 };
}

async function adminApi(resource, method = "GET", id = "", body = null) {
 const response = await fetch(`/api/admin/${resource}${id ? "/" + id : ""}`, {
  method,
  headers: adminHeaders(),
  body: body ? JSON.stringify(body) : undefined
 });

 const data = await response.json();

 if (!response.ok || !data.success) {
  throw new Error(data.message || "Request failed");
 }

 return data.data ?? data;
}

// =========================================
// DASHBOARD SECTION
// =========================================

function showDashboardSection(section, role) {
 const viewContent = document.querySelector("#viewContent");
 const pageCrumb = document.querySelector("#pageCrumb");

 if (!viewContent) return;

 const titles = {
  dashboard: "Dashboard",
  students: "Manage Students",
  courses: role === "admin" ? "Manage Courses" : "Courses",
  admissions: role === "admin" ? "Admissions" : "My Admissions",
  inquiries: "Inquiries",
  chat: role === "admin" ? "Chat / Messages" : "Notifications",
  notifications: "Notifications",
  profile: "My Profile"
 };

 const title = titles[section] || "Dashboard";

 if (pageCrumb) pageCrumb.textContent = title;

 if (section === "dashboard") {
  const isAdmin = String(role).toLowerCase() === "admin";
  const name = document.querySelector("#sideName")?.textContent || "User";
  if (isAdmin) {
   renderAdminDashboard(viewContent);
  } else {
   viewContent.innerHTML = `
    <div class="section-head">
     <div><span class="eyebrow blue">WELCOME</span><h2>Hello, ${escapeHTML(name)}!</h2>
     <p>You are successfully logged in as ${escapeHTML(role)}.</p></div>
    </div>`;
  }
  return;
 }

 if (role !== "admin") {
  loadStudentSection(section, title);
  return;
 }

 loadAdminSection(section, title);
}

// =========================================
// ADMIN DASHBOARD - LIVE DATABASE SUMMARY
// =========================================
async function renderAdminDashboard(view) {
 const today = new Date().toLocaleDateString(undefined, {weekday:"long", year:"numeric", month:"long", day:"numeric"});
 view.innerHTML = `<div class="section-head dashboard-greeting"><div><span class="eyebrow blue">ADMIN OVERVIEW</span><h2>Hello, Sir</h2><p>${today} · Live summary from your database</p></div></div><div class="dashboard-loading">Loading dashboard data...</div>`;
 try {
  const [students, courses, admissions, inquiries] = await Promise.all([
   adminApi("students"), adminApi("courses"), adminApi("admissions"), adminApi("inquiries")
  ]);
  const safe = v => Array.isArray(v) ? v : [];
  const data = {students:safe(students), courses:safe(courses), admissions:safe(admissions), inquiries:safe(inquiries)};
  const cards = [
   ["Total Students", data.students.length, "♙", "students"],
   ["Total Inquiries", data.inquiries.length, "✉", "inquiries"],
   ["Total Admissions", data.admissions.length, "▣", "admissions"],
   ["Total Courses", data.courses.length, "▤", "courses"],
   ["Pending Inquiries", data.inquiries.filter(x => /pending|new|open/i.test(String(x.status || ""))).length, "◷", "inquiries"]
  ];
  const cardHtml = cards.map(([label,value,icon,section]) => `<button class="dash-stat-card" type="button" data-dash-go="${section}"><span class="dash-stat-icon">${icon}</span><span class="dash-stat-value">${value}</span><span class="dash-stat-label">${label}</span></button>`).join("");
  view.innerHTML = `
   <div class="section-head dashboard-greeting"><div><span class="eyebrow blue">ADMIN OVERVIEW</span><h2>Hello, Sir</h2><p>${today} · Live summary from your database</p></div></div>
   <div class="dash-stats-grid">${cardHtml}</div>
  `;

 } catch (e) {
  view.innerHTML = `<div class="section-head"><div><span class="eyebrow blue">ADMIN OVERVIEW</span><h2>Hello, Sir</h2><p>Dashboard data could not be loaded.</p></div><button class="btn" id="retryAdminDashboard">Retry</button></div><div class="error-text">${escapeHTML(e.message)}. Please check that the Java server is running and admin session is valid.</div>`;
  view.querySelector("#retryAdminDashboard")?.addEventListener("click", () => renderAdminDashboard(view));
 }
}

// =========================================
// LOAD ADMIN SECTION
// =========================================

async function loadAdminSection(section, title) {
 const view = document.querySelector("#viewContent");
 if (!view) return;

 if (section === "chat") { await renderChatView("admin"); return; }
 if (section === "inquiries") { await renderInquiryManagement(title); return; }
 // ADMIN PANEL removed
 view.innerHTML = `
  <div class="section-head">
   <div>
    <h2>${escapeHTML(title)}</h2>
    <p>Loading records...</p>
   </div>
  </div>
 `;

 const config = {
  students: {
   resource: "students",
   cols: [
    ["studentId", "ID"],
    ["studentName", "Name"],
    ["email", "Email"],
    ["mobile", "Mobile"],
    ["accountStatus", "Status"]
   ]
  },

  courses: {
   resource: "courses",
   cols: [
    ["courseId", "ID"],
    ["courseName", "Course"],
    ["duration", "Duration"],
    ["courseFees", "Fees"],
    ["courseStatus", "Status"]
   ]
  },

  admissions: {
   resource: "admissions",
   cols: [
    ["admissionId", "ID"],
    ["studentId", "Student ID"],
    ["courseId", "Course ID"],
    ["admissionDate", "Date"],
    ["paymentStatus", "Payment"],
    ["admissionStatus", "Status"]
   ]
  },

  inquiries: {
   resource: "inquiries",
   cols: [
    ["inquiryId", "ID"],
    ["studentId", "Student ID"],
    ["courseId", "Course ID"],
    ["message", "Message"],
    ["status", "Status"]
   ]
  }

 }[section];

 if (!config) {
  view.innerHTML = `<h2>${escapeHTML(title)}</h2>`;
  return;
 }

 try {

  const records = await adminApi(config.resource);

  const headers = config.cols.map(c => `<th>${c[1]}</th>`).join("");

  const rows = records.map(r => `
   <tr>
    ${config.cols.map(c => `<td>${escapeHTML(r[c[0]] ?? "")}</td>`).join("")}
    <td>
     <button class="btn small" data-edit="${r[config.cols[0][0]]}" type="button">Edit</button>
     <button class="btn small danger" data-delete="${r[config.cols[0][0]]}" type="button">Delete</button>
    </td>
   </tr>
  `).join("");

  const addButton = `
   <button class="btn primary" id="addRecord" type="button">Add New</button>
  `;

  // ADMIN PANEL removed here too
  view.innerHTML = `
   <div class="section-head">
    <div>
     <h2>${escapeHTML(title)}</h2>
     <p>${records.length} record(s)</p>
    </div>
    ${addButton}
   </div>

   <div class="admin-table-wrap">
    <table class="admin-table">
     <thead>
      <tr>${headers}<th>Actions</th></tr>
     </thead>
     <tbody>
      ${rows || `<tr><td colspan="${config.cols.length + 1}">No records found.</td></tr>`}
     </tbody>
    </table>
   </div>

   <div id="recordEditor"></div>
  `;

  view.querySelectorAll("[data-delete]").forEach(btn => {
   btn.addEventListener("click", async () => {
    if (!confirm("Delete this record?")) return;

    try {
     await adminApi(config.resource, "DELETE", btn.dataset.delete);
     toast("Record deleted");
     loadAdminSection(section, title);
    } catch (e) {
     toast(e.message);
    }
   });
  });

  view.querySelectorAll("[data-edit]").forEach(btn => {
   btn.addEventListener("click", () => {
    editAdminRecord(
        section,
        records.find(r => String(r[config.cols[0][0]]) === btn.dataset.edit),
        title
    );
   });
  });

  view.querySelector("#addRecord")?.addEventListener("click", () => {
   editAdminRecord(section, {}, title);
  });

 } catch (e) {
  view.innerHTML = `
   <div class="section-head">
    <h2>${escapeHTML(title)}</h2>
    <p class="error-text">${escapeHTML(e.message)}. Please sign in again and verify MySQL is running.</p>
   </div>
  `;
 }
}


// =========================================
// INQUIRY MANAGEMENT (ADMIN)
// =========================================
async function renderInquiryManagement(title = "Inquiries") {
 const view = document.querySelector("#viewContent");
 if (!view) return;
 view.innerHTML = `
  <div class="section-head inquiry-section-head">
   <div><span class="eyebrow blue">INQUIRY MANAGEMENT</span><h2>Inquiry Options</h2><p>Add, view, search, update and delete student inquiries.</p></div>
  </div>
  <div class="inquiry-action-grid">
   <button class="inquiry-action-card add" data-inquiry-action="add"><span class="inquiry-action-icon">＋</span><strong>1. Add Inquiry</strong><small>Create a new inquiry record</small></button>
   <button class="inquiry-action-card view" data-inquiry-action="view"><span class="inquiry-action-icon">◉</span><strong>2. View All Inquiries</strong><small>See all submitted inquiries</small></button>
   <button class="inquiry-action-card find" data-inquiry-action="find"><span class="inquiry-action-icon">⌕</span><strong>3. Get Inquiry By ID</strong><small>Find one inquiry by its ID</small></button>
   <button class="inquiry-action-card update" data-inquiry-action="update"><span class="inquiry-action-icon">⟳</span><strong>4. Update Inquiry</strong><small>Edit an existing inquiry</small></button>
   <button class="inquiry-action-card delete" data-inquiry-action="delete"><span class="inquiry-action-icon">▤</span><strong>5. Delete Inquiry</strong><small>Remove an inquiry record</small></button>
   <button class="inquiry-action-card exit" data-inquiry-action="exit"><span class="inquiry-action-icon">⇥</span><strong>6. Exit</strong><small>Return to dashboard</small></button>
  </div>
  <div id="inquiryWorkspace" class="inquiry-workspace" aria-live="polite"></div>
 `;
 view.querySelectorAll("[data-inquiry-action]").forEach(button => {
  button.addEventListener("click", () => handleInquiryAction(button.dataset.inquiryAction));
 });
}

async function handleInquiryAction(action) {
 const workspace = document.querySelector("#inquiryWorkspace");
 if (!workspace) return;
 if (action === "exit") { showDashboardSection("dashboard", "admin"); return; }
 if (action === "view") { await renderAllInquiries(workspace); return; }
 if (action === "add") { renderInquiryForm(workspace); return; }
 if (action === "find" || action === "update" || action === "delete") {
  const label = action === "find" ? "Get Inquiry By ID" : action === "update" ? "Update Inquiry" : "Delete Inquiry";
  workspace.innerHTML = `<form class="inquiry-lookup-form" id="inquiryLookup"><h3>${label}</h3><label>Inquiry ID<input name="inquiryId" type="number" min="1" placeholder="Enter inquiry ID" required></label><button class="btn primary" type="submit">${action === "find" ? "Search" : action === "update" ? "Load Inquiry" : "Find & Delete"}</button></form><div id="inquiryResult"></div>`;
  workspace.querySelector("#inquiryLookup").onsubmit = async event => {
   event.preventDefault();
   const id = Number(new FormData(event.currentTarget).get("inquiryId"));
   const result = workspace.querySelector("#inquiryResult");
   try {
    const record = await adminApi("inquiries", "GET", id);
    if (!record || !record.inquiryId) { result.innerHTML = `<p class="inquiry-notice">Inquiry #${id} was not found.</p>`; return; }
    if (action === "find") { result.innerHTML = inquiryDetailsCard(record); return; }
    if (action === "update") { renderInquiryForm(workspace, record); return; }
    if (!confirm(`Delete inquiry #${id}? This cannot be undone.`)) return;
    await adminApi("inquiries", "DELETE", id);
    toast("Inquiry deleted successfully");
    result.innerHTML = `<p class="inquiry-notice success">Inquiry #${id} deleted successfully.</p>`;
   } catch (error) { result.innerHTML = `<p class="inquiry-notice error-text">${escapeHTML(error.message)}</p>`; }
  };
 }
}

async function renderAllInquiries(workspace) {
 workspace.innerHTML = `<div class="inquiry-result-panel"><h3>All Inquiries</h3><p>Loading inquiry records...</p></div>`;
 try {
  const records = await adminApi("inquiries");
  workspace.innerHTML = `<div class="inquiry-result-panel"><div class="inquiry-result-heading"><div><h3>All Inquiries</h3><p>${records.length} record(s) found</p></div><button class="btn ghost" id="refreshInquiries" type="button">Refresh</button></div><div class="admin-table-wrap"><table class="admin-table"><thead><tr><th>Inquiry ID</th><th>Student ID</th><th>Course ID</th><th>Message</th><th>Status</th><th>Date</th></tr></thead><tbody>${records.map(r=>`<tr><td>${escapeHTML(r.inquiryId)}</td><td>${escapeHTML(r.studentId)}</td><td>${escapeHTML(r.courseId)}</td><td>${escapeHTML(r.message||"")}</td><td>${escapeHTML(r.status||"")}</td><td>${escapeHTML(r.inquiryDate||"")}</td></tr>`).join("") || `<tr><td colspan="6">No inquiries found.</td></tr>`}</tbody></table></div></div>`;
  workspace.querySelector("#refreshInquiries").onclick = () => renderAllInquiries(workspace);
 } catch (error) { workspace.innerHTML = `<p class="inquiry-notice error-text">${escapeHTML(error.message)}</p>`; }
}

function inquiryDetailsCard(record) {
 return `<div class="inquiry-result-panel inquiry-details"><h3>Inquiry #${escapeHTML(record.inquiryId)}</h3><dl><dt>Student ID</dt><dd>${escapeHTML(record.studentId)}</dd><dt>Course ID</dt><dd>${escapeHTML(record.courseId)}</dd><dt>Message</dt><dd>${escapeHTML(record.message||"")}</dd><dt>Status</dt><dd>${escapeHTML(record.status||"")}</dd><dt>Date</dt><dd>${escapeHTML(record.inquiryDate||"")}</dd></dl></div>`;
}

function renderInquiryForm(workspace, record = {}) {
 const editing = Boolean(record.inquiryId);
 workspace.innerHTML = `<form class="inquiry-form" id="inquiryForm"><h3>${editing ? `Update Inquiry #${escapeHTML(record.inquiryId)}` : "Add New Inquiry"}</h3><div class="inquiry-form-grid"><label>Student ID<input name="studentId" type="number" min="1" value="${escapeHTML(record.studentId ?? "")}" required></label><label>Course ID<input name="courseId" type="number" min="1" value="${escapeHTML(record.courseId ?? "")}" required></label><label class="wide">Inquiry Message<textarea name="message" rows="3" maxlength="2000" required>${escapeHTML(record.message ?? "")}</textarea></label><label>Status<select name="status" required>${["Pending","Active","Rejected"].map(status=>`<option value="${status}" ${String(record.status||"Pending").toLowerCase()===status.toLowerCase()?"selected":""}>${status}</option>`).join("")}</select></label></div><div class="inquiry-form-actions"><button class="btn primary" type="submit">${editing ? "Update Inquiry" : "Save Inquiry"}</button><button class="btn ghost" type="button" id="cancelInquiryForm">Cancel</button></div></form>`;
 workspace.querySelector("#cancelInquiryForm").onclick = () => { workspace.innerHTML = ""; };
 workspace.querySelector("#inquiryForm").onsubmit = async event => {
  event.preventDefault();
  const body = Object.fromEntries(new FormData(event.currentTarget).entries());
  body.studentId = Number(body.studentId); body.courseId = Number(body.courseId);
  try {
   await adminApi("inquiries", editing ? "PUT" : "POST", editing ? record.inquiryId : "", body);
   toast(editing ? "Inquiry updated successfully" : "Inquiry added successfully");
   await renderAllInquiries(workspace);
  } catch (error) { toast(error.message); }
 };
}








function toDateInputValue(value) {
 if (!value) return "";

 const str = String(value).trim();

 // Already in MySQL YYYY-MM-DD format
 const match = str.match(/^(\d{4})-(\d{2})-(\d{2})/);

 if (match) {
  return `${match[1]}-${match[2]}-${match[3]}`;
 }

 // Convert dates like Dec 6, 2026
 const date = new Date(str);

 if (isNaN(date.getTime())) return "";

 const year = date.getFullYear();
 const month = String(date.getMonth() + 1).padStart(2, "0");
 const day = String(date.getDate()).padStart(2, "0");

 return `${year}-${month}-${day}`;
}








// =========================================
// EDIT ADMIN RECORD
// =========================================

function editAdminRecord(section, record = {}, title = "") {
 const fieldsBySection = {
  courses: [
   ["courseName", "Course name"],
   ["duration", "Duration"],
   ["courseFees", "Fees"],
   ["courseDescription", "Description"],
   ["courseStatus", "Status"]
  ],
  admissions: [
   ["studentId", "Student ID"],
   ["courseId", "Course ID"],
   ["admissionDate", "Admission date"],
   ["paymentStatus", "Payment status"],
   ["admissionStatus", "Admission status"]
  ],
  inquiries: [
   ["studentId", "Student ID"],
   ["courseId", "Course ID"],
   ["message", "Message"],
   ["status", "Status"]
  ],
  students: [
   ["studentName", "Student name"],
   ["email", "Email"],
   ["mobile", "Mobile"],
   ["gender", "Gender"],
   ["qualification", "Qualification"],
   ["address", "Address"],
   ["accountStatus", "Account status"]
  ]
 };

 const fields = fieldsBySection[section];
 const key = {
  courses: "courseId",
  admissions: "admissionId",
  inquiries: "inquiryId",
  students: "studentId"
 }[section];
 const editor = document.querySelector("#recordEditor");

 if (!editor || !fields || !key) {
  toast("Unable to open this record editor.");
  return;
 }

 const isEditing = record[key] !== undefined && record[key] !== null && record[key] !== "";
 const statusOptions = {
  courseStatus: ["Active", "Inactive"],
  paymentStatus: ["Pending", "Paid", "Unpaid"],
  admissionStatus: ["Pending", "Active", "Rejected"],
  accountStatus: ["Active", "Inactive", "Pending", "Rejected"],
  gender: ["Male", "Female", "Other"],
  status: ["Pending","In Progress", "Active", "Rejected"]
 };
 const numericFields = new Set(["studentId", "courseId", "courseFees"]);
 const textAreaFields = new Set(["courseDescription", "message", "address"]);

 const renderField = ([name, label]) => {
  const rawValue = record[name] ?? (name === "accountStatus" ? "Active" : "");
  const value = name === "admissionDate" ? toDateInputValue(rawValue) : String(rawValue);

  if (statusOptions[name]) {
   const options = [...statusOptions[name]];
   if (value && !options.some(option => option.toLowerCase() === value.toLowerCase())) {
    options.unshift(value);
   }
   return `
    <label>${label}
     <select name="${name}" required>
      ${options.map(option => `
       <option value="${escapeHTML(option)}" ${value.toLowerCase() === option.toLowerCase() ? "selected" : ""}>${escapeHTML(option)}</option>
      `).join("")}
     </select>
    </label>
   `;
  }

  if (textAreaFields.has(name)) {
   return `
    <label>${label}
     <textarea name="${name}" ${name === "message" ? "required" : ""}>${escapeHTML(value)}</textarea>
    </label>
   `;
  }

  let type = "text";
  if (name === "admissionDate") type = "date";
  else if (numericFields.has(name)) type = "number";
  else if (name === "email") type = "email";

  const required = !["qualification", "address"].includes(name);
  const min = numericFields.has(name) ? 'min="0"' : "";

  return `
   <label>${label}
    <input name="${name}" type="${type}" value="${escapeHTML(value)}" ${min} ${required ? "required" : ""}>
   </label>
  `;
 };

 const inputFields = fields.map(renderField).join("") + (
     section === "students" && !isEditing
         ? '<label>Password<input name="password" type="password" minlength="6" required></label>'
         : ""
 );

 editor.innerHTML = `
  <form id="recordForm" class="admin-editor">
   <h3>${isEditing ? "Edit" : "Add"} ${escapeHTML(title)}</h3>
   ${inputFields}
   <button class="btn primary" type="submit">Save</button>
   <button class="btn ghost" type="button" id="cancelEdit">Cancel</button>
  </form>
 `;

 editor.querySelector("#cancelEdit").addEventListener("click", () => {
  editor.innerHTML = "";
 });

 editor.querySelector("#recordForm").addEventListener("submit", async event => {
  event.preventDefault();
  const form = event.currentTarget;
  const saveButton = form.querySelector('button[type="submit"]');
  const body = Object.fromEntries(new FormData(form).entries());

  for (const field of numericFields) {
   if (body[field] !== undefined && body[field] !== "") {
    body[field] = Number(body[field]);
    if (!Number.isFinite(body[field])) {
     toast(`${field} must be a valid number.`);
     return;
    }
   }
  }

  saveButton.disabled = true;
  saveButton.textContent = "Saving...";

  try {
   await adminApi(
       section,
       isEditing ? "PUT" : "POST",
       isEditing ? record[key] : "",
       body
   );

   toast(isEditing ? "Record updated successfully." : "Record added successfully.");
   editor.innerHTML = "";
   await loadAdminSection(section, title);
  } catch (error) {
   toast(error.message || "Record could not be saved.");
   saveButton.disabled = false;
   saveButton.textContent = "Save";
  }

});
}

// =========================================
// ADMIN / STUDENT CHAT
// =========================================
let activeChatStudentId = null;
let chatRefreshTimer = null;

async function renderChatView(role, selectedStudentId = null) {
 const view = document.querySelector("#viewContent");
 if (!view) return;
 if (chatRefreshTimer) clearInterval(chatRefreshTimer);
 const isAdmin = role === "admin";
 if (!isAdmin) {
  const user = JSON.parse(sessionStorage.getItem("admissionUser") || "{}");
  activeChatStudentId = Number(user.id || 0);
  view.innerHTML = `<div class="section-head"><div><span class="eyebrow blue">STUDENT SUPPORT</span><h2>Notifications & Messages</h2><p>Chat directly with the admission administrator. Replies will appear here.</p></div></div><div class="chat-shell"><div class="chat-heading"><div class="chat-avatar">A</div><div><strong>Admission Admin</strong><small>Official support conversation</small></div><span class="online-dot"></span></div><div id="chatMessages" class="chat-messages"></div><form id="chatForm" class="chat-compose"><input name="message" maxlength="2000" placeholder="Type your message..." autocomplete="off" required><button class="btn primary" type="submit">Send</button></form></div>`;
  await refreshChatMessages("student");
  view.querySelector("#chatForm").onsubmit = async e => { e.preventDefault(); const input=e.currentTarget.elements.message; const message=input.value.trim(); if(!message)return; try { await studentApi("chat","POST",{message}); input.value=""; await refreshChatMessages("student"); } catch(err){toast(err.message);} };
  chatRefreshTimer = setInterval(() => { if (document.querySelector("#chatMessages")) refreshChatMessages("student"); }, 4000);
  return;
 }
 let students;
 try {
  students = await adminApi("chat");
 } catch (err) {
  view.innerHTML = `<div class="section-head"><div><span class="eyebrow blue">SUPPORT CENTER</span><h2>Student Messages</h2><p>Admin chat could not be loaded.</p></div></div><div class="chat-shell"><div class="chat-empty large">${escapeHTML(err.message || "Unable to load conversations.")}<br><br>Check that you are signed in as admin, the Java server is running, and the chat table exists.<br><br><button class="btn primary" type="button" id="retryChatLoad">Try again</button></div></div>`;
  view.querySelector("#retryChatLoad")?.addEventListener("click", () => renderChatView("admin", selectedStudentId));
  return;
 }
 activeChatStudentId = selectedStudentId || (students[0]?.studentId ?? null);
 view.innerHTML = `<div class="section-head"><div><span class="eyebrow blue">SUPPORT CENTER</span><h2>Student Messages</h2><p>Respond to student messages from one place.</p></div></div><div class="admin-chat-layout"><aside class="chat-contacts"><h3>Conversations <span>${students.length}</span></h3>${students.map(st=>`<button class="chat-contact ${Number(st.studentId)===Number(activeChatStudentId)?"active":""}" data-student="${st.studentId}"><span class="chat-avatar">${escapeHTML((st.studentName||"S").charAt(0).toUpperCase())}</span><span class="contact-info"><strong>${escapeHTML(st.studentName)}</strong><small>${escapeHTML(st.lastMessage||"")}</small></span>${Number(st.unread)>0?`<b class="contact-unread">${st.unread}</b>`:""}</button>`).join("") || `<p class="chat-empty">No student messages yet.</p>`}</aside><section class="chat-shell admin-chat-window" id="adminChatWindow">${activeChatStudentId?`<div class="chat-heading"><div class="chat-avatar">${escapeHTML((students.find(x=>Number(x.studentId)===Number(activeChatStudentId))?.studentName||"S").charAt(0).toUpperCase())}</div><div><strong>${escapeHTML(students.find(x=>Number(x.studentId)===Number(activeChatStudentId))?.studentName||"Student")}</strong><small>Student conversation</small></div></div><div id="chatMessages" class="chat-messages"></div><form id="chatForm" class="chat-compose"><input name="message" maxlength="2000" placeholder="Write a reply..." autocomplete="off" required><button class="btn primary" type="submit">Send</button></form>`:`<div class="chat-empty large">Select a student conversation. New messages from students will appear here.</div>`}</section></div>`;
 view.querySelectorAll("[data-student]").forEach(btn=>btn.onclick=()=>renderChatView("admin",Number(btn.dataset.student)));
 if (activeChatStudentId) {
  await refreshChatMessages("admin");
  view.querySelector("#chatForm").onsubmit = async e => { e.preventDefault(); const input=e.currentTarget.elements.message; const message=input.value.trim(); if(!message)return; try { await adminApi(`chat/${activeChatStudentId}`,"POST","",{message}); input.value=""; await refreshChatMessages("admin"); } catch(err){toast(err.message);} };
  chatRefreshTimer=setInterval(()=>{if(document.querySelector("#chatMessages"))refreshChatMessages("admin");},4000);
 }
}

async function refreshChatMessages(role) {
 try {
  const rows = role === "student" ? await studentApi("chat") : await adminApi(`chat/${activeChatStudentId}`);
  const box=document.querySelector("#chatMessages"); if(!box)return;
  const oldHeight=box.scrollHeight; const wasBottom=box.scrollTop+box.clientHeight>=oldHeight-40;
  box.innerHTML=rows.map(m=>`<div class="chat-message ${String(m.senderRole).toLowerCase()===(role==="student"?"student":"admin")?"mine":"theirs"}"><div>${escapeHTML(m.message)}</div><time>${escapeHTML(String(m.createdAt||"").replace("T"," ").slice(0,16))}</time></div>`).join("") || `<p class="chat-empty">No messages yet. Start the conversation.</p>`;
  box.dataset.loaded = "true";
  if(wasBottom || oldHeight===0) box.scrollTop=box.scrollHeight;
 } catch(err) {
  console.error("Chat refresh failed",err);
  const box=document.querySelector("#chatMessages");
  if (box && !box.dataset.loaded) {
   box.innerHTML = `<p class="chat-empty">${escapeHTML(err.message || "Unable to load messages. Check your connection and sign in again.")}</p>`;
  }
 }
}

// =========================================
// HTML SAFE TEXT
// =========================================

function escapeHTML(value) {
 return String(value).replace(/[&<>"']/g, character => {
  const entities = {
   "&": "&amp;",
   "<": "&lt;",
   ">": "&gt;",
   '"': "&quot;",
   "'": "&#39;"
  };

  return entities[character];
 });
}

// Bell shortcut and unread message indicator
let unreadPollTimer = null;
document.querySelector("#notificationBell")?.addEventListener("click", () => {
 const user=JSON.parse(sessionStorage.getItem("admissionUser")||"{}");
 const role=String(user.role||"").toLowerCase();
 const target=role==="admin"?"chat":"notifications";
 document.querySelectorAll("[data-menu]").forEach(b=>b.classList.toggle("active",b.dataset.menu===target));
 showDashboardSection(target, user.role || "student");
});
async function refreshUnreadBadge() {
 const user=JSON.parse(sessionStorage.getItem("admissionUser")||"{}");
 if(!user.role)return;
 try {
  const countData=String(user.role).toLowerCase()==="admin" ? await adminApi("chat-unread") : await studentApi("chat/unread");
  const count=Number(countData.count||0); const badge=document.querySelector("#unreadBadge");
  if(badge){badge.textContent=count>99?"99+":String(count);badge.classList.toggle("hidden",count===0);}
 } catch(_) {}
}
if(unreadPollTimer) clearInterval(unreadPollTimer);
unreadPollTimer=setInterval(refreshUnreadBadge,5000);

// =========================================
// LOGIN FORM
// JAVA BACKEND API
// =========================================

document.querySelector("#loginForm")
    ?.addEventListener("submit", async event => {
     event.preventDefault();

     const formElement = event.currentTarget;

     const id = document.querySelector("#loginId").value.trim();
     const password = document.querySelector("#loginPassword").value;

     const errorBox = document.querySelector("#loginError");
     errorBox.textContent = "";

     if (!id || !password) {
      errorBox.textContent = "Please enter username/email and password.";
      return;
     }

     const submitButton = formElement.querySelector('button[type="submit"]');

     submitButton.disabled = true;
     submitButton.textContent = "Signing in...";

     try {
      let url;
      let body;

      if (currentRole === "admin") {
       url = "/api/admin/login";
       body = {
        username: id,
        password: password
       };
      } else {
       url = "/api/student/login";
       body = {
        email: id.toLowerCase(),
        password: password
       };
      }

      const response = await fetch(url, {
       method: "POST",
       headers: {
        "Content-Type": "application/json",
        "Accept": "application/json"
       },
       credentials: "same-origin",
       body: JSON.stringify(body)
      });

      const rawResponse = await response.text();
      let data;

      try {
       data = JSON.parse(rawResponse);
      } catch {
       throw new Error(`API returned an invalid response (${response.status}). Check that the updated Java server is running.`);
      }

      if (!response.ok || data.success !== true) {
       errorBox.textContent = data.message || "Invalid username/email or password.";
       return;
      }

      const user = data.user || {};

      if (currentRole === "admin" && data.token) {
       sessionStorage.setItem("adminSession", data.token);
      }

      if (currentRole === "student" && data.token) {
       sessionStorage.setItem("studentSession", data.token);
      }

      login({
       ...user,
       id: user.id ?? user.adminId ?? user.studentId,
       name: user.name || user.username || user.studentName || id,
       role: currentRole
      });

      formElement.reset();
      refreshUnreadBadge();

     } catch (error) {
      console.error("Login Error:", error);

      errorBox.textContent = error.message ||
          "Cannot reach Java server. Run AdmissionHttpServer and open this site at http://localhost:8080.";

     } finally {
      submitButton.disabled = false;
      submitButton.innerHTML = 'Sign in <span>→</span>';
     }
    });

// =========================================
// STUDENT REGISTRATION
// JAVA BACKEND API
// =========================================

document.querySelector("#registerForm")
    ?.addEventListener("submit", async event => {
     event.preventDefault();

     const formElement = event.currentTarget;
     const form = new FormData(formElement);
     const errorBox = document.querySelector("#registerError");

     errorBox.textContent = "";

     const name = (form.get("name") || "").trim();
     const email = (form.get("email") || "").trim().toLowerCase();
     const mobile = (form.get("mobile") || "").trim();
     const password = form.get("password") || "";

     if (!name || !email || !mobile || !password) {
      errorBox.textContent = "Please fill all required fields.";
      return;
     }

     if (!/^[6-9][0-9]{9}$/.test(mobile)) {
      errorBox.textContent = "Please enter a valid 10-digit mobile number.";
      return;
     }

     if (password.length < 6) {
      errorBox.textContent = "Password must contain at least 6 characters.";
      return;
     }

     const submitButton = formElement.querySelector('button[type="submit"]');

     submitButton.disabled = true;
     submitButton.textContent = "Creating account...";

     try {
      const response = await fetch("/api/student/register", {
       method: "POST",
       headers: {
        "Content-Type": "application/json",
        "Accept": "application/json"
       },
       credentials: "same-origin",
       body: JSON.stringify({
        studentName: name,
        email: email,
        mobile: mobile,
        password: password,
        gender: form.get("gender") || "",
        qualification: form.get("qualification") || "",
        address: form.get("address") || ""
       })
      });

      const rawResponse = await response.text();
      let data;

      try {
       data = JSON.parse(rawResponse);
      } catch {
       throw new Error(`Registration API returned an invalid response (${response.status}). Restart the updated Java server.`);
      }

      if (!response.ok || data.success !== true) {
       errorBox.textContent = data.message || "Registration failed. Please try again.";
       return;
      }

      formElement.reset();
      toast("Account created successfully. Please sign in.");
      window.location.hash = "#login";

     } catch (error) {
      console.error("Student Registration Error:", error);

      errorBox.textContent = error.message ||
          "Cannot reach Java server. Run AdmissionHttpServer and open this site at http://localhost:8080.";

     } finally {
      submitButton.disabled = false;
      submitButton.textContent = "Create account →";
     }
    });

// =========================================
// LOGOUT
// =========================================

document.querySelector("#logoutBtn")
    ?.addEventListener("click", () => {
     if (chatRefreshTimer) clearInterval(chatRefreshTimer);
     sessionStorage.removeItem("admissionUser");
     sessionStorage.removeItem("adminSession");
     sessionStorage.removeItem("studentSession");

     const loginForm = document.querySelector("#loginForm");

     if (loginForm) loginForm.reset();

     currentRole = "student";

     // Show public menu after logout
     document.querySelector("#publicNav").style.display = "";
     document.querySelector("#mobileMenu").style.display = "";




     // Show Login option again after logout
     document.querySelectorAll('#publicNav a[href="#login"]').forEach(link => {
      link.style.display = "";
     });






     const sideNav = document.querySelector("#sideNav");
     if (sideNav) sideNav.innerHTML = "";

     document.querySelectorAll(".role").forEach(button => {
      button.classList.toggle(
          "active",
          button.dataset.role === "student"
      );
     });

     const loginIdLabel = document.querySelector("#loginIdLabel");
     const loginId = document.querySelector("#loginId");
     const registerLink = document.querySelector("#studentRegisterLink");

     if (loginIdLabel) loginIdLabel.textContent = "Email address";

     if (loginId) {
      loginId.type = "email";
      loginId.placeholder = "you@example.com";
     }

     if (registerLink) registerLink.style.display = "";

     window.location.hash = "#home";

     toast("You have been signed out.");
    });

// =========================================
// SIDEBAR TOGGLE
// =========================================

document.querySelector("#sideToggle")
    ?.addEventListener("click", () => {
     document.querySelector("#sidebar")?.classList.toggle("active");
    });

// =========================================
// MOBILE MENU
// =========================================

document.querySelector("#mobileMenu")
    ?.addEventListener("click", () => {
     document.querySelector("#publicNav")?.classList.toggle("active");
    });

// =========================================
// CLOSE MOBILE MENU AFTER NAVIGATION
// =========================================

document.querySelectorAll("#publicNav a").forEach(link => {
 link.addEventListener("click", () => {
  document.querySelector("#publicNav")?.classList.remove("active");
 });
});