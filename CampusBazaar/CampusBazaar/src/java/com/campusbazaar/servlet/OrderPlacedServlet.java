package com.campusbazaar.servlet;

import com.campusbazaar.auth.RoleAccess;
import com.campusbazaar.bean.OrderSummaryBean;
import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "OrderPlacedServlet", urlPatterns = {
    "/order-placed", "/order-placed.html", "/order-placed.jsp"
})
public class OrderPlacedServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!RoleAccess.canBuy(request)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Buyer access required.");
            return;
        }
        HttpSession session = request.getSession(false);
        Object lastOrderObj = session == null ? null : session.getAttribute("lastOrder");
        if (!(lastOrderObj instanceof OrderSummaryBean)) {
            response.sendRedirect(request.getContextPath() + "/listings");
            return;
        }
        request.setAttribute("order", lastOrderObj);
        request.getRequestDispatcher("/WEB-INF/order-placed.jsp").forward(request, response);
    }
}
