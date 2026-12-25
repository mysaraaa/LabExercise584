package com.campusbazaar.servlet;

import com.campusbazaar.auth.RoleAccess;
import com.campusbazaar.dao.ListingDao;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "ListingsServlet", urlPatterns = {"/listings", "/listings.html", "/listings.jsp"})
public class ListingsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String searchQuery = trim(request.getParameter("q"));
        String selectedType = trim(request.getParameter("type"));
        String selectedSubject = trim(request.getParameter("subject"));
        String selectedSort = normalizeSort(trim(request.getParameter("sort")));
        String display = trim(request.getParameter("display"));
        int selectedDisplay = ListingDao.DEFAULT_LIMIT;
        if (!display.isEmpty()) {
            try {
                selectedDisplay = ListingDao.normalizeDisplay(Integer.parseInt(display));
            } catch (NumberFormatException ex) {
                selectedDisplay = ListingDao.DEFAULT_LIMIT;
            }
        }

        ListingDao dao = new ListingDao();
        try {
            request.setAttribute("types", dao.getAllTypes());
            request.setAttribute("subjects", dao.getAllSubjects());
            request.setAttribute("listings", dao.findListings(searchQuery, selectedType,
                    selectedSubject, selectedSort, selectedDisplay));
        } catch (SQLException ex) {
            log("Unable to load listings", ex);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            request.setAttribute("dbError", "Listings are unavailable. Please try again later.");
        }

        request.setAttribute("displayLimits", ListingDao.DISPLAY_LIMITS);
        request.setAttribute("searchQuery", searchQuery);
        request.setAttribute("selectedType", selectedType);
        request.setAttribute("selectedSubject", selectedSubject);
        request.setAttribute("selectedSort", selectedSort);
        request.setAttribute("selectedDisplay", selectedDisplay);
        request.setAttribute("isSignedIn", Boolean.valueOf(RoleAccess.isSignedIn(request)));
        request.setAttribute("canBuy", Boolean.valueOf(RoleAccess.canBuy(request)));
        request.setAttribute("currentUserId", RoleAccess.getUserId(request));

        request.getRequestDispatcher("/WEB-INF/listings.jsp").forward(request, response);
    }

    private String normalizeSort(String sort) {
        if ("price_asc".equals(sort) || "price_desc".equals(sort)) {
            return sort;
        }
        return "best_selling";
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
