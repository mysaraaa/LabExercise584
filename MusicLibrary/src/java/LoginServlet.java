import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

public class LoginServlet extends HttpServlet {

    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        // For simplicity, a hardcoded username and password
        if ("admin".equals(username) && "password".equals(password)) {
            // Create a session (the wristband)
            HttpSession session = request.getSession();
            session.setAttribute("username", username);
            // Go to the main page
            response.sendRedirect("index.html");
        } else {
            // Wrong login
            response.getWriter().println("Invalid login. Try again. <a href='login.html'>Back to login</a>");
        }
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }
}