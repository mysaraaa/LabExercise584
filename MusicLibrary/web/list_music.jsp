<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ page import="java.sql.*" %>
<html>
<head>
    <title>Music Library</title>
</head>
<body>
    <h1>Music Library</h1>
    <c:if test="${param.forwarded eq 'true'}">
     <p>No music found for the given search.</p>
    </c:if>
    <%
        String error = request.getParameter("error");
        if (error != null) {
            out.println("<p style='color:red;'>" + error + "</p>");
        }
    %>
    
    <%
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect("login.jsp");
            return;
        }
    %>
    <%
        String message = (String) request.getAttribute("message");
        if (message != null) {
    %>
        <div style="color: green;"><%= message %></div>
    <%
        }
    %>

    <table border="1">
        <tr>
            <th>ID</th>
            <th>Title</th>
            <th>Artist</th>
            <th>Genre</th>
            <th>Year Released</th>
            <th>Action</th>
        </tr>
        <%
            Connection conn = null;
            PreparedStatement stmt = null;
            ResultSet rs = null;
            try {
                conn = DriverManager.getConnection(
                    "jdbc:derby://localhost:1527/MusicLibraryDB", "app", "app");
                String query = "SELECT * FROM Music";
                stmt = conn.prepareStatement(query);
                rs = stmt.executeQuery();
                while (rs.next()) {
        %>
        <tr>
            <td><%= rs.getInt("id") %></td>
            <td><%= rs.getString("title") %></td>
            <td><%= rs.getString("artist") %></td>
            <td><%= rs.getString("genre") %></td>
            <td><%= rs.getInt("yearReleased") %></td>
            <td><a href="edit_music.jsp?id=<%= rs.getInt("id") %>">Edit</a></td>
        </tr>
        <%
                }
            } catch (SQLException e) {
                out.println("Error retrieving music records: " + e.getMessage());
            } finally {
                if (rs != null) rs.close();
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            }
        %>
    </table>
    <a href="add_music.jsp">Add New Music</a><br>
    <a href="search_music.jsp">Search Music</a>
    <a href="logout.jsp">Logout</a>
</body>
</html>