<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head><title>Home Page</title></head>
<body>
    <center>
        <h1>Home Page</h1>
        <p>Welcome <%= request.getAttribute("userName") %></p>
        <a href="LogoutServlet">Logout</a>
    </center>
</body>
</html>
