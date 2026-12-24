package com.campusbazaar.servlet;

import com.campusbazaar.bean.ItemTypeBean;
import com.campusbazaar.bean.ListingBean;
import com.campusbazaar.bean.SubjectCategoryBean;
import com.campusbazaar.dao.ListingDao;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "ListingsServlet", urlPatterns = {"/listings", "/listings.html"})
public class ListingsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        String searchQuery = trim(request.getParameter("q"));
        String selectedType = trim(request.getParameter("type"));
        String selectedSubject = trim(request.getParameter("subject"));
        String selectedSort = normalizeSort(trim(request.getParameter("sort")));
        int selectedDisplay = normalizeDisplay(trim(request.getParameter("display")));

        ListingDao dao = new ListingDao();
        List<ItemTypeBean> types = Collections.emptyList();
        List<SubjectCategoryBean> subjects = Collections.emptyList();
        List<ListingBean> listings = Collections.emptyList();

        try {
            types = dao.getAllTypes();
            subjects = dao.getAllSubjects();
            listings = dao.findListings(searchQuery, selectedType, selectedSubject,
                    selectedSort, selectedDisplay);
        } catch (SQLException ex) {
            request.setAttribute("dbError", "Unable to load listings from database: " + ex.getMessage());
        }

        request.setAttribute("types", types);
        request.setAttribute("subjects", subjects);
        request.setAttribute("listings", listings);
        request.setAttribute("searchQuery", searchQuery);
        request.setAttribute("selectedType", selectedType);
        request.setAttribute("selectedSubject", selectedSubject);
        request.setAttribute("selectedSort", selectedSort);
        request.setAttribute("selectedDisplay", Integer.valueOf(selectedDisplay));

        request.getRequestDispatcher("/listings.jsp").forward(request, response);
    }

    private String normalizeSort(String sort) {
        if ("price_asc".equals(sort) || "price_desc".equals(sort)) {
            return sort;
        }
        return "best_selling";
    }

    private int normalizeDisplay(String display) {
        if (display.isEmpty()) {
            return 24;
        }
        try {
            int value = Integer.parseInt(display);
            if (value == 4 || value == 8 || value == 12 || value == 24) {
                return value;
            }
        } catch (NumberFormatException ignore) {
            // Fall through to default display count.
        }
        return 24;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
