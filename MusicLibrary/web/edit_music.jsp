<%@ page import="java.sql.*" %>
<%
    if (session == null || session.getAttribute("username") == null) {
        response.sendRedirect("login.jsp");
        return;
    }

    String id = request.getParameter("id");
    String title = "", artist = "", genre = "";
    int yearReleased = 0;

    Connection conn = null;
    PreparedStatement stmt = null;
    ResultSet rs = null;
    try {
        conn = DriverManager.getConnection(
            "jdbc:derby://localhost:1527/MusicLibraryDB", "app", "app");
        stmt = conn.prepareStatement("SELECT * FROM Music WHERE id = ?");
        stmt.setInt(1, Integer.parseInt(id));
        rs = stmt.executeQuery();
        if (rs.next()) {
            title = rs.getString("title");
            artist = rs.getString("artist");
            genre = rs.getString("genre");
            yearReleased = rs.getInt("yearReleased");
        }
    } catch (Exception e) {
        out.println("Error: " + e.getMessage());
    } finally {
        if (rs != null) rs.close();
        if (stmt != null) stmt.close();
        if (conn != null) conn.close();
    }
%>
<html>
<head>
    <title>Edit Music</title>
</head>
<body>
    <h1>Edit Music</h1>
    <form action="EditMusicServlet" method="post">
        <input type="hidden" name="id" value="<%= id %>" />
        Title: <input type="text" name="title" value="<%= title %>" /><br>
        Artist: <input type="text" name="artist" value="<%= artist %>" /><br>
        Genre: <input type="text" name="genre" value="<%= genre %>" /><br>
        Year Released: <input type="text" name="yearReleased" value="<%= yearReleased %>" /><br>
        <input type="submit" value="Update" />
    </form>
    <a href="list_music.jsp">Cancel</a>
</body>
</html>