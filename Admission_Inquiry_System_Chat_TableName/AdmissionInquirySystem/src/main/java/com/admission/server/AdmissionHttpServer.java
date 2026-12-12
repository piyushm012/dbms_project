
package com.admission.server;

import com.admission.admin.Admin;
import com.admission.admin.AdminDAO;
import com.admission.student.Student;
import com.admission.student.StudentDAO;
import com.admission.course.Course;
import com.admission.course.CourseDAO;
import com.admission.admission.Admission;
import com.admission.admission.AdmissionDAO;
import com.admission.inquiry.Inquiry;
import com.admission.inquiry.InquiryDAO;
import java.sql.Date;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import com.admission.util.DBConnection;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import com.admission.util.InputValidator;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AdmissionHttpServer {

    private static final int PORT = Integer.parseInt(
            System.getenv().getOrDefault("PORT", "8080")
    );
    private static final int MAX_REQUEST_SIZE = 64 * 1024;

    private static final Logger LOGGER =
            Logger.getLogger(AdmissionHttpServer.class.getName());

    private static final Gson gson = new Gson();

    private static final StudentDAO studentDAO = new StudentDAO();
    private static final AdminDAO adminDAO = new AdminDAO();
    private static final CourseDAO courseDAO = new CourseDAO();
    private static final AdmissionDAO admissionDAO = new AdmissionDAO();
    private static final InquiryDAO inquiryDAO = new InquiryDAO();
    private static final Map<String, String> adminSessions = new ConcurrentHashMap<>();
    private static final Map<String, Integer> studentSessions = new ConcurrentHashMap<>();

    private static final Path WEB_ROOT = findWebRoot();

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
                new InetSocketAddress(PORT),
                0
        );

        server.createContext("/", AdmissionHttpServer::handleRequest);

        server.setExecutor(Executors.newFixedThreadPool(10));

        server.start();

        System.out.println("------------------------------------");
        System.out.println("ADMISSION INQUIRY SYSTEM STARTED");
        System.out.println("Server: http://localhost:" + PORT);
        System.out.println("Web root: " + WEB_ROOT);
        System.out.println("------------------------------------");
    }

    // =========================================
    // MAIN REQUEST HANDLER
    // =========================================

    private static void handleRequest(HttpExchange exchange)
            throws IOException {

        String path = exchange.getRequestURI().getPath();

        try {

            if (path.equals("/api/student/register")) {
                handleStudentRegistration(exchange);
                return;
            }

            if (path.equals("/api/student/login")) {
                handleStudentLogin(exchange);
                return;
            }

            if (path.equals("/api/admin/login")) {
                handleAdminLogin(exchange);
                return;
            }

            if (path.startsWith("/api/student/") && !path.equals("/api/student/register") && !path.equals("/api/student/login")) {
                handleStudentApi(exchange);
                return;
            }

            if (path.startsWith("/api/")) {
                handleManagementApi(exchange);
                return;
            }

            serveStaticFile(exchange);

        } catch (Exception e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Request processing failed: " + path,
                    e
            );

            if (path.startsWith("/api/")) {

                sendJson(
                        exchange,
                        500,
                        error("Internal server error.")
                );

            } else {

                sendText(
                        exchange,
                        500,
                        "Internal server error."
                );

            }
        }
    }

    // =========================================
    // STUDENT REGISTRATION
    // =========================================

    private static void handleStudentRegistration(
            HttpExchange exchange
    ) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {

            sendJson(
                    exchange,
                    405,
                    error("POST method required.")
            );

            return;
        }

        JsonObject data = readJson(exchange);

        if (data == null) {

            sendJson(
                    exchange,
                    400,
                    error("Invalid JSON request.")
            );

            return;
        }

        String name = getString(data, "studentName");
        String email = getString(data, "email");
        String mobile = getString(data, "mobile");

        String password = getRawString(data, "password");

        String gender = getString(data, "gender");
        String qualification = getString(data, "qualification");
        String address = getString(data, "address");

        if (!InputValidator.isValidName(name)) {

            sendJson(
                    exchange,
                    400,
                    error("Please enter a valid student name.")
            );

            return;
        }

        if (!InputValidator.isValidEmail(email)) {

            sendJson(
                    exchange,
                    400,
                    error("Please enter a valid email address.")
            );

            return;
        }

        if (!InputValidator.isValidMobile(mobile)) {

            sendJson(
                    exchange,
                    400,
                    error("Mobile number must contain 10 to 15 digits.")
            );

            return;
        }

        if (!InputValidator.isValidPassword(password)) {

            sendJson(
                    exchange,
                    400,
                    error("Password must be 8 to 72 UTF-8 bytes.")
            );

            return;
        }

        if (gender != null && !gender.isBlank()) {

            gender = gender.toLowerCase(Locale.ROOT);

            if (!gender.equals("male")
                    && !gender.equals("female")
                    && !gender.equals("other")) {

                sendJson(
                        exchange,
                        400,
                        error("Invalid gender value.")
                );

                return;
            }
        }

        Student student = new Student();

        student.setStudentName(name);
        student.setEmail(email);
        student.setMobile(mobile);
        student.setPassword(password);
        student.setGender(gender);
        student.setQualification(qualification);
        student.setAddress(address);
        student.setAccountStatus("Active");

        boolean success = studentDAO.addStudent(student);

        if (success) {

            sendJson(
                    exchange,
                    201,
                    message("Registration successful. You can now login.")
            );

        } else {

            sendJson(
                    exchange,
                    409,
                    error("Registration failed. Email may already be registered.")
            );

        }
    }

    // =========================================
    // STUDENT LOGIN
    // =========================================

    private static void handleStudentLogin(
            HttpExchange exchange
    ) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {

            sendJson(
                    exchange,
                    405,
                    error("POST method required.")
            );

            return;
        }

        JsonObject data = readJson(exchange);

        if (data == null) {

            sendJson(
                    exchange,
                    400,
                    error("Invalid JSON request.")
            );

            return;
        }

        String email = getString(data, "email");
        String password = getRawString(data, "password");

        if (!InputValidator.isValidEmail(email)
                || password == null
                || password.isEmpty()) {

            sendJson(
                    exchange,
                    400,
                    error("Email and password are required.")
            );

            return;
        }

        boolean valid = studentDAO.validateStudent(
                email,
                password
        );

        if (!valid) {

            sendJson(
                    exchange,
                    401,
                    error("Invalid email or password.")
            );

            return;
        }

        Student student = studentDAO.getStudentByEmail(email);

        if (student == null) {

            sendJson(
                    exchange,
                    401,
                    error("Invalid email or password.")
            );

            return;
        }

        if (!"Active".equalsIgnoreCase(student.getAccountStatus())) {

            sendJson(
                    exchange,
                    403,
                    error("Your account is not active.")
            );

            return;
        }

        Map<String, Object> user = new HashMap<>();

        user.put("studentId", student.getStudentId());
        user.put("studentName", student.getStudentName());
        user.put("email", student.getEmail());
        user.put("mobile", student.getMobile());
        user.put("gender", student.getGender());
        user.put("qualification", student.getQualification());
        user.put("address", student.getAddress());
        user.put("accountStatus", student.getAccountStatus());
        user.put("role", "student");

        Map<String, Object> response = new HashMap<>();

        response.put("success", true);
        response.put("message", "Login successful.");
        response.put("user", user);
        String token = UUID.randomUUID().toString();
        studentSessions.put(token, student.getStudentId());
        response.put("token", token);

        sendJson(exchange, 200, response);
    }

    // =========================================
    // ADMIN LOGIN
    // =========================================

    private static void handleAdminLogin(
            HttpExchange exchange
    ) throws IOException {

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {

            sendJson(
                    exchange,
                    405,
                    error("POST method required.")
            );

            return;
        }

        JsonObject data = readJson(exchange);

        if (data == null) {

            sendJson(
                    exchange,
                    400,
                    error("Invalid JSON request.")
            );

            return;
        }

        String username = getString(data, "username");
        String password = getRawString(data, "password");

        if (username == null || username.isBlank()
                || password == null || password.isEmpty()) {

            sendJson(
                    exchange,
                    400,
                    error("Username and password are required.")
            );

            return;
        }

        boolean valid = adminDAO.validateAdmin(
                username,
                password
        );

        if (!valid) {

            sendJson(
                    exchange,
                    401,
                    error("Invalid username or password.")
            );

            return;
        }

        Admin admin = adminDAO.getAdminByUsername(username);

        if (admin == null) {

            sendJson(
                    exchange,
                    401,
                    error("Invalid username or password.")
            );

            return;
        }

        Map<String, Object> user = new HashMap<>();

        user.put("adminId", admin.getAdminId());
        user.put("username", admin.getUsername());
        user.put("email", admin.getEmail());
        user.put("role", "admin");

        Map<String, Object> response = new HashMap<>();

        response.put("success", true);
        response.put("message", "Admin login successful.");
        response.put("user", user);
        String token = UUID.randomUUID().toString();
        adminSessions.put(token, username);
        response.put("token", token);

        sendJson(exchange, 200, response);
    }

    // =========================================
    // STUDENT SELF-SERVICE API (session scoped)
    // =========================================
    private static void handleStudentApi(HttpExchange ex) throws IOException {
        String token = ex.getRequestHeaders().getFirst("X-Student-Session");
        Integer studentId = token == null ? null : studentSessions.get(token);
        if (studentId == null) { sendJson(ex, 401, error("Please sign in as student again.")); return; }
        String path = ex.getRequestURI().getPath();
        String resource = path.substring("/api/student/".length());
        String method = ex.getRequestMethod().toUpperCase(Locale.ROOT);
        try {
            if (resource.equals("profile") && method.equals("GET")) {
                Student st = studentDAO.getStudentById(studentId);
                if (st == null) { sendJson(ex, 404, error("Student profile not found.")); return; }
                Map<String,Object> m = new HashMap<>();
                m.put("studentId", st.getStudentId()); m.put("studentName", st.getStudentName());
                m.put("email", st.getEmail()); m.put("mobile", st.getMobile()); m.put("gender", st.getGender());
                m.put("qualification", st.getQualification()); m.put("address", st.getAddress());
                m.put("accountStatus", st.getAccountStatus());
                sendJson(ex, 200, Map.of("success", true, "data", m)); return;
            }
            if (resource.equals("profile") && method.equals("PUT")) {
                JsonObject d = readJson(ex); Student st = studentDAO.getStudentById(studentId);
                if (d == null || st == null) { sendJson(ex, 400, error("Invalid profile details.")); return; }
                st.setStudentName(getString(d,"studentName")); st.setEmail(getString(d,"email"));
                st.setMobile(getString(d,"mobile")); st.setGender(getString(d,"gender"));
                st.setQualification(getString(d,"qualification")); st.setAddress(getString(d,"address"));
                st.setAccountStatus("Active");
                if (studentDAO.updateStudent(st)) sendJson(ex,200,message("Profile updated successfully."));
                else sendJson(ex,400,error("Profile update failed. Check name, email and mobile.")); return;
            }
            if (resource.equals("courses") && method.equals("GET")) {
                var courses = courseDAO.getAllCourses().stream().filter(c -> "Active".equalsIgnoreCase(c.getCourseStatus())).toList();
                sendJson(ex,200,Map.of("success",true,"data",courses)); return;
            }
            if (resource.equals("admissions") && method.equals("GET")) {
                var rows = admissionDAO.getAllAdmissions().stream().filter(a -> a.getStudentId() == studentId).toList();
                sendJson(ex,200,Map.of("success",true,"data",rows)); return;
            }
            if (resource.equals("admissions") && method.equals("POST")) {
                JsonObject d = readJson(ex); if (d == null) { sendJson(ex,400,error("Invalid request.")); return; }
                Admission a = new Admission(); a.setStudentId(studentId); a.setCourseId(parseInt(d,"courseId"));
                a.setAdmissionDate(new Date(System.currentTimeMillis())); a.setPaymentStatus("Pending"); a.setAdmissionStatus("Pending");
                if (admissionDAO.addAdmission(a)) sendJson(ex,201,message("Admission request submitted."));
                else sendJson(ex,400,error("Could not submit admission. Check selected course.")); return;
            }
            if (resource.equals("inquiries") && method.equals("GET")) {
                var rows = inquiryDAO.getAllInquiries().stream().filter(i -> i.getStudentId() == studentId).toList();
                sendJson(ex,200,Map.of("success",true,"data",rows)); return;
            }
            if (resource.equals("inquiries") && method.equals("POST")) {
                JsonObject d = readJson(ex); if (d == null) { sendJson(ex,400,error("Invalid request.")); return; }
                Inquiry i = new Inquiry(); i.setStudentId(studentId); i.setCourseId(parseInt(d,"courseId"));
                i.setMessage(getString(d,"message")); i.setStatus("Open");
                if (inquiryDAO.addInquiry(i)) sendJson(ex,201,message("Inquiry submitted successfully."));
                else sendJson(ex,400,error("Could not submit inquiry. Check course and message.")); return;
            }
            if (resource.equals("chat") && method.equals("GET")) {
                sendJson(ex, 200, Map.of("success", true, "data", getChatMessages(studentId, false)));
                markChatRead(studentId, false);
                return;
            }
            if (resource.equals("chat") && method.equals("POST")) {
                JsonObject d = readJson(ex); String text = d == null ? null : getString(d, "message");
                if (text == null || text.isBlank() || text.length() > 2000) { sendJson(ex,400,error("Message must contain 1-2000 characters.")); return; }
                saveChatMessage(studentId, "STUDENT", text);
                sendJson(ex,201,message("Message sent.")); return;
            }
            if (resource.equals("chat/unread") && method.equals("GET")) {
                sendJson(ex,200,Map.of("success",true,"data",Map.of("count",unreadCount(studentId,"ADMIN")))); return;
            }
            sendJson(ex,404,error("Student endpoint not found."));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE,"Student API failed: " + path,e);
            sendJson(ex,500,error("Student request failed. Check database and server log."));
        }
    }

    // =========================================
    // ADMIN MANAGEMENT API
    // =========================================

    private static void handleManagementApi(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod().toUpperCase(Locale.ROOT);
        String token = ex.getRequestHeaders().getFirst("X-Admin-Session");
        if (token == null || !adminSessions.containsKey(token)) {
            sendJson(ex, 401, error("Please sign in as admin again."));
            return;
        }
        String[] parts = path.split("/");
        String resource = parts.length > 3 ? parts[3] : "";
        int id = 0;
        if (parts.length > 4) {
            try { id = Integer.parseInt(parts[4]); } catch (NumberFormatException ignored) { }
        }
        JsonObject data = (method.equals("POST") || method.equals("PUT")) ? readJson(ex) : new JsonObject();
        if ((method.equals("POST") || method.equals("PUT")) && data == null) {
            sendJson(ex, 400, error("Invalid JSON request.")); return;
        }
        try {
            Object result = null;
            boolean ok = false;
            switch (resource) {
                case "students" -> {
                    if (method.equals("GET")) result = studentDAO.getAllStudents().stream().map(st -> {
                        Map<String,Object> m = new HashMap<>(); m.put("studentId",st.getStudentId()); m.put("studentName",st.getStudentName()); m.put("email",st.getEmail()); m.put("mobile",st.getMobile()); m.put("gender",st.getGender()); m.put("qualification",st.getQualification()); m.put("address",st.getAddress()); m.put("accountStatus",st.getAccountStatus()); return m;
                    }).toList();
                    else if (method.equals("DELETE") && id > 0) ok = studentDAO.deleteStudent(id);
                    else if (method.equals("POST")) { Student st = new Student(); st.setStudentName(getString(data,"studentName")); st.setEmail(getString(data,"email")); st.setMobile(getString(data,"mobile")); st.setPassword(getRawString(data,"password")); st.setGender(getString(data,"gender")); st.setQualification(getString(data,"qualification")); st.setAddress(getString(data,"address")); st.setAccountStatus(getString(data,"accountStatus")); ok = studentDAO.addStudent(st); }
                    else if (method.equals("PUT") && id > 0) { Student st = new Student(); st.setStudentId(id); st.setStudentName(getString(data,"studentName")); st.setEmail(getString(data,"email")); st.setMobile(getString(data,"mobile")); st.setGender(getString(data,"gender")); st.setQualification(getString(data,"qualification")); st.setAddress(getString(data,"address")); st.setAccountStatus(getString(data,"accountStatus")); ok = studentDAO.updateStudent(st); }
                }
                case "courses" -> {
                    if (method.equals("GET")) result = courseDAO.getAllCourses();
                    else { Course c = new Course(); c.setCourseId(id); c.setCourseName(getString(data,"courseName")); c.setDuration(getString(data,"duration")); c.setCourseDescription(getString(data,"courseDescription")); c.setCourseFees(parseDouble(data,"courseFees")); c.setCourseStatus(getString(data,"courseStatus"));
                        if (method.equals("POST")) ok = courseDAO.addCourse(c); else if (method.equals("PUT") && id > 0) ok = courseDAO.updateCourse(c); else if (method.equals("DELETE") && id > 0) ok = courseDAO.deleteCourse(id); }
                }
                case "admissions" -> {
                    if (method.equals("GET")) result = admissionDAO.getAllAdmissions();
                    else { Admission a = new Admission(); a.setAdmissionId(id); a.setStudentId(parseInt(data,"studentId")); a.setCourseId(parseInt(data,"courseId")); a.setAdmissionDate(parseDate(getString(data,"admissionDate"))); a.setPaymentStatus(getString(data,"paymentStatus")); a.setAdmissionStatus(getString(data,"admissionStatus"));
                        if (method.equals("POST")) ok = admissionDAO.addAdmission(a); else if (method.equals("PUT") && id > 0) ok = admissionDAO.updateAdmission(a); else if (method.equals("DELETE") && id > 0) ok = admissionDAO.deleteAdmission(id); }
                }
                case "inquiries" -> {
                    if (method.equals("GET") && id > 0) {
                        result = inquiryDAO.getInquiryById(id);
                        if (result == null) { sendJson(ex, 404, error("Inquiry not found.")); return; }
                    } else if (method.equals("GET")) result = inquiryDAO.getAllInquiries();
                    else {
                        Inquiry i = new Inquiry(); i.setInquiryId(id); i.setStudentId(parseInt(data,"studentId")); i.setCourseId(parseInt(data,"courseId")); i.setMessage(getString(data,"message")); i.setStatus(getString(data,"status"));
                        if (method.equals("POST")) ok = inquiryDAO.addInquiry(i);
                        else if (method.equals("PUT") && id > 0) ok = inquiryDAO.updateInquiry(i);
                        else if (method.equals("DELETE") && id > 0) ok = inquiryDAO.deleteInquiry(id);
                    }
                }
                case "chat" -> {
                    if (parts.length == 4 && method.equals("GET")) result = getChatStudents();
                    else if (parts.length > 4 && id > 0 && method.equals("GET")) { result = getChatMessages(id, true); markChatRead(id, true); }
                    else if (parts.length > 4 && id > 0 && method.equals("POST")) {
                        String text = getString(data, "message");
                        if (text == null || text.isBlank() || text.length() > 2000) { sendJson(ex,400,error("Message must contain 1-2000 characters.")); return; }
                        saveChatMessage(id, "ADMIN", text); ok = true;
                    }
                }
                case "chat-unread" -> { if (method.equals("GET")) result = Map.of("count", unreadAdminCount()); }
                default -> { sendJson(ex, 404, error("API endpoint not found.")); return; }
            }
            if (result != null) sendJson(ex, 200, Map.of("success",true,"data",result));
            else if (ok) sendJson(ex, 200, message("Saved successfully."));
            else sendJson(ex, 400, error("Operation failed. Check required fields and database tables."));
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Management API failed: " + path, e);
            sendJson(ex, 500, error("Server error: " + e.getMessage()));
        }
    }

    private static void saveChatMessage(int studentId, String sender, String content) throws SQLException {
        String sql = "INSERT INTO chat (student_id, sender_role, message_text) VALUES (?, ?, ?)";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, studentId); ps.setString(2, sender); ps.setString(3, content.trim()); ps.executeUpdate();
        }
    }

    private static java.util.List<Map<String,Object>> getChatMessages(int studentId, boolean adminView) throws SQLException {
        java.util.List<Map<String,Object>> rows = new java.util.ArrayList<>();
        String sql = "SELECT message_id, student_id, sender_role, message_text, created_at, is_read FROM chat WHERE student_id=? ORDER BY created_at, message_id";
        try (Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setInt(1,studentId); try(ResultSet rs=ps.executeQuery()) { while(rs.next()) {
                Map<String,Object> m=new HashMap<>(); m.put("messageId",rs.getInt("message_id")); m.put("studentId",rs.getInt("student_id"));
                m.put("senderRole",rs.getString("sender_role")); m.put("message",rs.getString("message_text")); m.put("createdAt",rs.getTimestamp("created_at").toString()); m.put("isRead",rs.getBoolean("is_read")); rows.add(m);
            }}
        }
        return rows;
    }

    private static void markChatRead(int studentId, boolean adminReading) throws SQLException {
        String sender = adminReading ? "STUDENT" : "ADMIN";
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement("UPDATE chat SET is_read=TRUE WHERE student_id=? AND sender_role=?")) { ps.setInt(1,studentId); ps.setString(2,sender); ps.executeUpdate(); }
    }

    private static int unreadCount(int studentId, String sender) throws SQLException {
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM chat WHERE student_id=? AND sender_role=? AND is_read=FALSE")) { ps.setInt(1,studentId); ps.setString(2,sender); try(ResultSet rs=ps.executeQuery()){ return rs.next()?rs.getInt(1):0; } }
    }

    private static int unreadAdminCount() throws SQLException {
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement("SELECT COUNT(*) FROM chat WHERE sender_role='STUDENT' AND is_read=FALSE"); ResultSet rs=ps.executeQuery()) { return rs.next()?rs.getInt(1):0; }
    }

    private static java.util.List<Map<String,Object>> getChatStudents() throws SQLException {
        java.util.List<Map<String,Object>> rows=new java.util.ArrayList<>();
        String sql="SELECT s.student_id,s.student_name,s.email, COALESCE((SELECT message_text FROM chat m WHERE m.student_id=s.student_id ORDER BY m.created_at DESC,m.message_id DESC LIMIT 1),'Start a conversation') last_message, (SELECT COUNT(*) FROM chat u WHERE u.student_id=s.student_id AND u.sender_role='STUDENT' AND u.is_read=FALSE) unread, (SELECT MAX(created_at) FROM chat z WHERE z.student_id=s.student_id) last_at FROM students s ORDER BY last_at DESC, s.student_name ASC";
        try(Connection c=DBConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql); ResultSet rs=ps.executeQuery()) { while(rs.next()) { Map<String,Object> m=new HashMap<>(); m.put("studentId",rs.getInt("student_id")); m.put("studentName",rs.getString("student_name")); m.put("email",rs.getString("email")); m.put("lastMessage",rs.getString("last_message")); m.put("unread",rs.getInt("unread")); rows.add(m); } }
        return rows;
    }

    private static int parseInt(JsonObject o, String key) { try { return Integer.parseInt(getString(o,key)); } catch (Exception e) { return 0; } }
    private static double parseDouble(JsonObject o, String key) { try { return Double.parseDouble(getString(o,key)); } catch (Exception e) { return -1; } }
    private static Date parseDate(String value) { try { return Date.valueOf(value); } catch (Exception e) { return null; } }

    // =========================================
    // JSON HELPERS
    // =========================================

    private static JsonObject readJson(HttpExchange exchange)
            throws IOException {

        byte[] body = exchange.getRequestBody()
                .readNBytes(MAX_REQUEST_SIZE + 1);

        if (body.length > MAX_REQUEST_SIZE) {
            return null;
        }

        String json = new String(
                body,
                StandardCharsets.UTF_8
        );

        try {

            return JsonParser.parseString(json).getAsJsonObject();

        } catch (Exception e) {

            return null;

        }
    }

    private static String getString(
            JsonObject data,
            String key
    ) {

        if (!data.has(key) || data.get(key).isJsonNull()) {
            return null;
        }

        try {

            return data.get(key).getAsString().trim();

        } catch (Exception e) {

            return null;

        }
    }

    private static String getRawString(
            JsonObject data,
            String key
    ) {

        if (!data.has(key) || data.get(key).isJsonNull()) {
            return null;
        }

        try {

            return data.get(key).getAsString();

        } catch (Exception e) {

            return null;

        }
    }

    private static Map<String, Object> error(String message) {

        Map<String, Object> response = new HashMap<>();

        response.put("success", false);
        response.put("message", message);

        return response;
    }

    private static Map<String, Object> message(String message) {

        Map<String, Object> response = new HashMap<>();

        response.put("success", true);
        response.put("message", message);

        return response;
    }

    // =========================================
    // SEND JSON RESPONSE
    // =========================================

    private static void sendJson(
            HttpExchange exchange,
            int status,
            Object response
    ) throws IOException {

        byte[] bytes = gson.toJson(response)
                .getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "application/json; charset=UTF-8"
        );

        exchange.getResponseHeaders().set(
                "Cache-Control",
                "no-store"
        );

        exchange.getResponseHeaders().set(
                "X-Content-Type-Options",
                "nosniff"
        );

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // =========================================
    // SEND TEXT RESPONSE
    // =========================================

    private static void sendText(
            HttpExchange exchange,
            int status,
            String response
    ) throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
                "Content-Type",
                "text/plain; charset=UTF-8"
        );

        exchange.getResponseHeaders().set(
                "X-Content-Type-Options",
                "nosniff"
        );

        exchange.sendResponseHeaders(status, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // =========================================
    // STATIC FRONTEND FILES
    // =========================================

    private static void serveStaticFile(HttpExchange exchange)
            throws IOException {

        String method = exchange.getRequestMethod();

        if (!method.equalsIgnoreCase("GET")
                && !method.equalsIgnoreCase("HEAD")) {

            sendText(
                    exchange,
                    405,
                    "Method not allowed."
            );

            return;
        }

        String requestedPath = exchange.getRequestURI().getPath();

        if (requestedPath.equals("/")) {
            requestedPath = "/index.html";
        }

        Path file = WEB_ROOT.resolve(
                requestedPath.substring(1)
        ).normalize();

        if (!file.startsWith(WEB_ROOT)
                || !Files.exists(file)
                || !Files.isRegularFile(file)) {

            sendText(
                    exchange,
                    404,
                    "File not found."
            );

            return;
        }

        String contentType = getContentType(file);

        exchange.getResponseHeaders().set(
                "Content-Type",
                contentType
        );

        exchange.getResponseHeaders().set(
                "X-Content-Type-Options",
                "nosniff"
        );

        if (method.equalsIgnoreCase("HEAD")) {

            exchange.sendResponseHeaders(200, -1);
            exchange.close();

            return;
        }

        byte[] bytes = Files.readAllBytes(file);

        exchange.sendResponseHeaders(200, bytes.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    // =========================================
    // CONTENT TYPE
    // =========================================

    private static String getContentType(Path file) {

        String name = file.getFileName()
                .toString()
                .toLowerCase(Locale.ROOT);

        if (name.endsWith(".html")) {
            return "text/html; charset=UTF-8";
        }

        if (name.endsWith(".css")) {
            return "text/css; charset=UTF-8";
        }

        if (name.endsWith(".js")) {
            return "application/javascript; charset=UTF-8";
        }

        if (name.endsWith(".json")) {
            return "application/json; charset=UTF-8";
        }

        if (name.endsWith(".png")) {
            return "image/png";
        }

        if (name.endsWith(".jpg") || name.endsWith(".jpeg")) {
            return "image/jpeg";
        }

        if (name.endsWith(".svg")) {
            return "image/svg+xml";
        }

        if (name.endsWith(".ico")) {
            return "image/x-icon";
        }

        if (name.endsWith(".webp")) {
            return "image/webp";
        }

        return "application/octet-stream";
    }

    // =========================================
    // FIND WEB ROOT
    // =========================================

    private static Path findWebRoot() {

        Path current = Path.of("").toAbsolutePath();

        for (Path path = current;
             path != null;
             path = path.getParent()) {

            Path candidate = path.resolve("src/main/web");

            if (Files.exists(candidate.resolve("index.html"))) {

                return candidate.toAbsolutePath().normalize();
            }

            Path nested = path.resolve(
                    "AdmissionInquirySystem/src/main/web"
            );

            if (Files.exists(nested.resolve("index.html"))) {

                return nested.toAbsolutePath().normalize();
            }
        }

        throw new IllegalStateException(
                "Could not find src/main/web/index.html"
        );
    }
}
