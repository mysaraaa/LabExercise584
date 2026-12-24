<html>
<head>
    <title>Search Music</title>
</head>
<body>
    <h2>Search Music Library</h2>

    <%
        String error = request.getParameter("error");
        if (error != null) {
            out.println("<p style='color:red;'>" + error + "</p>");
        }
    %>

    <form action="result_music.jsp" method="post">
        Title: <input type="text" name="title" /><br><br>
        Artist: <input type="text" name="artist" /><br><br>

        Genre:
        <select name="genre">
            <option value="">-- Any --</option>
            <option value="Pop">Pop</option>
            <option value="Indie Folk">Indie Folk</option>
            <option value="RNB">RNB</option>
            <option value="Rock">Rock</option>
        </select><br><br>

        Year from: <input type="text" name="startYear" size="6" />
        to: <input type="text" name="endYear" size="6" /><br><br>

        <input type="submit" value="Search" />
    </form>
    <br>
    <a href="list_music.jsp">Back to Music Library</a>
</body>
</html>