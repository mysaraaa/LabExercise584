import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class EditMusicServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        // a) bouncer check
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("username") == null) {
            response.sendRedirect("login.html");
            return;
        }

        // b) get the form data
        int id = Integer.parseInt(request.getParameter("id"));
        String title = request.getParameter("title");
        String artist = request.getParameter("artist");
        String genre = request.getParameter("genre");
        int yearReleased = Integer.parseInt(request.getParameter("yearReleased"));

        // c) update the database
        try {
            Connection conn = DriverManager.getConnection(
                    "jdbc:derby://localhost:1527/MusicLibraryDB", "app", "app");
            String query = "UPDATE Music SET title = ?, artist = ?, genre = ?, "
                         + "yearReleased = ? WHERE id = ?";
            PreparedStatement stmt = conn.prepareStatement(query);
            stmt.setString(1, title);
            stmt.setString(2, artist);
            stmt.setString(3, genre);
            stmt.setInt(4, yearReleased);
            stmt.setInt(5, id);
            stmt.executeUpdate();
            stmt.close();
            conn.close();
            
            response.sendRedirect("list_music.jsp");

            // d) success → back to the list
            response.sendRedirect("ListMusicServlet");
        } catch (SQLException e) {
            e.printStackTrace();
            PrintWriter out = response.getWriter();
            out.println("<p>Error updating music: " + e.getMessage() + "</p>");
        }
    }
}