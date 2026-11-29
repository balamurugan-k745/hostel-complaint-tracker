<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.hostel.util.HtmlUtil" %>
<%
    String ctx = request.getContextPath();
    String selectedType = (String) request.getAttribute("selectedType");
    boolean isStudentTab = "STUDENT".equalsIgnoreCase(selectedType);
    String usernameVal = (String) request.getAttribute("username");
    String rollNoVal = (String) request.getAttribute("rollNo");
    String error = (String) request.getAttribute("error");
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - Hostel Complaint Desk</title>
    <link rel="stylesheet" href="<%= ctx %>/css/style.css">
</head>
<body>
<main class="login-wrapper">
    <div class="login-header">
        <h1>Hostel Complaint Desk</h1>
        <p>Sign in to raise or manage hostel maintenance tickets</p>
    </div>

    <div class="card">
        <% if (error != null) { %>
            <div class="alert alert-error"><%= HtmlUtil.esc(error) %></div>
        <% } %>

        <div class="login-tabs">
            <button type="button"
                    id="tab-warden"
                    class="login-tab-btn <%= !isStudentTab ? "active" : "" %>"
                    onclick="switchLogin('WARDEN')">Warden Login</button>
            <button type="button"
                    id="tab-student"
                    class="login-tab-btn <%= isStudentTab ? "active" : "" %>"
                    onclick="switchLogin('STUDENT')">Student Login</button>
        </div>

        <form id="warden-form" method="post" action="<%= ctx %>/login"
              style="display: <%= !isStudentTab ? "block" : "none" %>;">
            <input type="hidden" name="loginType" value="WARDEN">
            <div class="form-group">
                <label for="username">Username</label>
                <input type="text" id="username" name="username" class="form-control"
                       value="<%= HtmlUtil.esc(usernameVal != null ? usernameVal : "") %>"
                       placeholder="warden">
            </div>
            <div class="form-group">
                <label for="password">Password</label>
                <input type="password" id="password" name="password" class="form-control"
                       placeholder="Enter warden password">
            </div>
            <button type="submit" class="btn btn-primary" style="width: 100%;">Sign In as Warden</button>
        </form>

        <form id="student-form" method="post" action="<%= ctx %>/login"
              style="display: <%= isStudentTab ? "block" : "none" %>;">
            <input type="hidden" name="loginType" value="STUDENT">
            <div class="form-group">
                <label for="rollNo">Roll Number</label>
                <input type="text" id="rollNo" name="rollNo" class="form-control"
                       value="<%= HtmlUtil.esc(rollNoVal != null ? rollNoVal : "") %>"
                       placeholder="e.g. 21CS001">
            </div>
            <div class="form-group">
                <label for="mobile">Registered Mobile (10 digits)</label>
                <input type="text" id="mobile" name="mobile" class="form-control"
                       placeholder="e.g. 9876543210">
            </div>
            <button type="submit" class="btn btn-primary" style="width: 100%;">Sign In as Student</button>
        </form>

        <div class="demo-box">
            <strong>Warden:</strong> username <code>warden</code>, password <code>warden123</code><br>
            <strong>Student:</strong> any registered roll number and mobile (e.g. <code>21CS001</code> / <code>9876543210</code>)
        </div>
    </div>
</main>

<script>
    function switchLogin(type) {
        var isStudent = (type === 'STUDENT');
        document.getElementById('warden-form').style.display = isStudent ? 'none' : 'block';
        document.getElementById('student-form').style.display = isStudent ? 'block' : 'none';
        document.getElementById('tab-warden').className = 'login-tab-btn' + (isStudent ? '' : ' active');
        document.getElementById('tab-student').className = 'login-tab-btn' + (isStudent ? ' active' : '');
    }
</script>
</body>
</html>
