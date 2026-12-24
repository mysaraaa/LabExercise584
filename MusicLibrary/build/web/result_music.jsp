<%@ page import="java.sql.*, java.util.*" %>
<html>
<head>
    <title>Search Results</title>
</head>
<body>
    <h2>Search Results</h2>
    <%
        String title = request.getParameter("title");
        String artist = request.getParameter("artist");
        String genre = request.getParameter("genre");
        String startYear = request.getParameter("startYear");
        String endYear = request.getParameter("endYear");

        StringBuilder sql = new StringBuilder("SELECT * FROM Music WHERE 1=1");
        List<Object> values = new ArrayList<Object>();

        try {
            if (title != null && !title.trim().isEmpty()) {
                sql.append(" AND LOWER(title) LIKE ?");
                values.add("%" + title.trim().toLowerCase() + "%");
            }
            if (artist != null && !artist.trim().isEmpty()) {
                sql.append(" AND LOWER(artist) LIKE ?");
                values.add("%" + artist.trim().toLowerCase() + "%");
            }
            if (genre != null && !genre.isEmpty()) {
                sql.append(" AND genre = ?");
                values.add(genre);
            }
            if (startYear != null && !startYear.trim().isEmpty()) {
                sql.append(" AND yearReleased >= ?");
                values.add(Integer.parseInt(startYear.trim()));
            }
            if (endYear != null && !endYear.trim().isEmpty()) {
                sql.append(" AND yearReleased <= ?");
                values.add(Integer.parseInt(endYear.trim()));
            }
        } catch (NumberFormatException e) {
            response.sendRedirect("search_music.jsp?error=Year must be a number");
            return;
        }

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        boolean found = false;
        try {
            conn = DriverManager.getConnection(
                "jdbc:derby://localhost:1527/MusicLibraryDB", "app", "app");
            stmt = conn.prepareStatement(sql.toString());
            for (int i = 0; i < values.size(); i++) {
                stmt.setObject(i + 1, values.get(i));
            }
            rs = stmt.executeQuery();
    %>
    <table border="1">
        <tr>
            <th>ID</th><th>Title</th><th>Artist</th><th>Genre</th><th>Year Released</th>
        </tr>
        <%
            while (rs.next()) {
                found = true;
        %>
        <tr>
            <td><%= rs.getInt("id") %></td>
            <td><%= rs.getString("title") %></td>
            <td><%= rs.getString("artist") %></td>
            <td><%= rs.getString("genre") %></td>
            <td><%= rs.getInt("yearReleased") %></td>
        </tr>
        <%
            }
        %>
    </table>
    <%
            if (!found) {
                out.println("<p style='color:red;'>No music found for your search.</p>");
            }
        } catch (SQLException e) {
            out.println("Error: " + e.getMessage());
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            if (conn != null) conn.close();
        }
    %>
    <br>
    <a href="search_music.jsp">Search again</a> |
    <a href="list_music.jsp">Back to Music Library</a>
</body>
</html>