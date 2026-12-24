<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<html>
<head>
    <title>Staff Result</title>
</head>
<body>
    <h1>Staff Information</h1>

    <jsp:useBean id="staff" class="person.bean.Staff" scope="request" />

    <jsp:setProperty name="staff" property="firstname"
                     value="<%= request.getParameter("firstname") %>" />
    <jsp:setProperty name="staff" property="lastname"
                     value="<%= request.getParameter("lastname") %>" />
    <jsp:setProperty name="staff" property="age"
                     value="<%= request.getParameter("age") %>" />

    <p>First Name: <jsp:getProperty name="staff" property="firstname" /></p>
    <p>Last Name: <jsp:getProperty name="staff" property="lastname" /></p>
    <p>Age: <jsp:getProperty name="staff" property="age" /></p>

    <p>Full Name: <jsp:getProperty name="staff" property="fullName" /></p>
    <p>Age category: <jsp:getProperty name="staff" property="ageCategory" /></p>

</body>
</html>