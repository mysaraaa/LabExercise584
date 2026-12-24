package com.campusbazaar.dao;

import com.campusbazaar.bean.ItemTypeBean;
import com.campusbazaar.bean.ListingBean;
import com.campusbazaar.bean.SubjectCategoryBean;
import com.campusbazaar.util.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ListingDao {
    private static final int POPULAR_THRESHOLD = 15;

    public List<ItemTypeBean> getAllTypes() throws SQLException {
        List<ItemTypeBean> types = new ArrayList<ItemTypeBean>();
        String sql = "SELECT typeID, typeName FROM ItemType ORDER BY typeID ASC";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.createConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                types.add(new ItemTypeBean(
                        rs.getInt("typeID"),
                        rs.getString("typeName")));
            }
        } finally {
            closeQuietly(rs, ps, con);
        }
        return types;
    }

    public List<SubjectCategoryBean> getAllSubjects() throws SQLException {
        List<SubjectCategoryBean> subjects = new ArrayList<SubjectCategoryBean>();
        String sql = "SELECT subjectID, subjectName, typeID FROM SubjectCategory ORDER BY subjectID ASC";
        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.createConnection();
            ps = con.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                subjects.add(new SubjectCategoryBean(
                        rs.getInt("subjectID"),
                        rs.getString("subjectName"),
                        rs.getInt("typeID")));
            }
        } finally {
            closeQuietly(rs, ps, con);
        }
        return subjects;
    }

    public List<ListingBean> findListings(String keyword, String typeName,
            String subjectName, String sortBy, int displayLimit) throws SQLException {
        List<ListingBean> listings = new ArrayList<ListingBean>();
        List<Object> params = new ArrayList<Object>();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.itemID, p.userID, u.username AS sellerName, p.itemName, ")
           .append("p.typeID, t.typeName, p.subjectID, p.category, p.description, ")
           .append("p.price, p.quantityAvailable, ")
           .append("(p.soldCount + COALESCE(os.orderSold, 0)) AS totalSold, ")
           .append("p.status, p.coverBg, p.coverFg, p.hasPhoto ")
           .append("FROM PrelovedItem p ")
           .append("JOIN Users u ON p.userID = u.userID ")
           .append("LEFT JOIN ItemType t ON p.typeID = t.typeID ")
           .append("LEFT JOIN SubjectCategory s ON p.subjectID = s.subjectID ")
           .append("LEFT JOIN (")
           .append("SELECT itemID, SUM(quantity) AS orderSold FROM Orders GROUP BY itemID")
           .append(") os ON os.itemID = p.itemID ")
           .append("WHERE 1=1");

        // Dynamic parameterized filters (following MusicLibrary search pattern).
        if (keyword != null && !keyword.trim().isEmpty()) {
            String pattern = "%" + keyword.trim().toLowerCase() + "%";
            sql.append(" AND (")
               .append("LOWER(p.itemName) LIKE ? ")
               .append("OR LOWER(COALESCE(p.description, '')) LIKE ? ")
               .append("OR LOWER(p.category) LIKE ? ")
               .append("OR LOWER(COALESCE(t.typeName, '')) LIKE ? ")
               .append("OR LOWER(COALESCE(s.subjectName, '')) LIKE ? ")
               .append("OR LOWER(u.username) LIKE ?")
               .append(")");
            for (int i = 0; i < 6; i++) {
                params.add(pattern);
            }
        }

        if (typeName != null && !typeName.trim().isEmpty()) {
            sql.append(" AND LOWER(COALESCE(t.typeName, '')) = LOWER(?)");
            params.add(typeName.trim());
        }

        if (subjectName != null && !subjectName.trim().isEmpty()) {
            String subject = subjectName.trim();
            sql.append(" AND (LOWER(p.category) = LOWER(?) OR LOWER(COALESCE(s.subjectName, '')) = LOWER(?))");
            params.add(subject);
            params.add(subject);
        }

        // Allowlisted sorting clause (prevents SQL injection).
        if ("price_asc".equals(sortBy)) {
            sql.append(" ORDER BY p.price ASC, p.itemID ASC");
        } else if ("price_desc".equals(sortBy)) {
            sql.append(" ORDER BY p.price DESC, p.itemID ASC");
        } else {
            sql.append(" ORDER BY (p.soldCount + COALESCE(os.orderSold, 0)) DESC, p.itemID ASC");
        }

        // Validated Apache Derby row limit syntax.
        int safeLimit = sanitizeLimit(displayLimit);
        sql.append(" FETCH FIRST ").append(safeLimit).append(" ROWS ONLY");

        Connection con = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            con = DBConnection.createConnection();
            ps = con.prepareStatement(sql.toString());
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                ListingBean bean = new ListingBean();
                bean.setItemID(rs.getInt("itemID"));
                bean.setUserID(rs.getInt("userID"));
                bean.setSellerName(rs.getString("sellerName"));
                bean.setItemName(rs.getString("itemName"));
                bean.setTypeID(rs.getInt("typeID"));
                bean.setTypeName(rs.getString("typeName"));
                bean.setSubjectID(rs.getInt("subjectID"));
                bean.setCategory(rs.getString("category"));
                bean.setDescription(rs.getString("description"));
                bean.setPrice(rs.getBigDecimal("price"));
                bean.setQuantityAvailable(rs.getInt("quantityAvailable"));
                int totalSold = rs.getInt("totalSold");
                bean.setSoldCount(totalSold);
                bean.setPopular(totalSold >= POPULAR_THRESHOLD);
                bean.setStatus(rs.getString("status"));
                String bg = rs.getString("coverBg");
                String fg = rs.getString("coverFg");
                bean.setCoverBg(bg == null || bg.trim().isEmpty() ? "#1f3b34" : bg);
                bean.setCoverFg(fg == null || fg.trim().isEmpty() ? "#ffffff" : fg);
                bean.setHasPhoto(rs.getShort("hasPhoto") == 1);
                listings.add(bean);
            }
        } finally {
            closeQuietly(rs, ps, con);
        }
        return listings;
    }

    private int sanitizeLimit(int value) {
        if (value == 4 || value == 8 || value == 12 || value == 24) {
            return value;
        }
        return 24;
    }

    private void closeQuietly(ResultSet rs, PreparedStatement ps, Connection con) {
        if (rs != null) {
            try { rs.close(); } catch (SQLException ignore) { }
        }
        if (ps != null) {
            try { ps.close(); } catch (SQLException ignore) { }
        }
        if (con != null) {
            try { con.close(); } catch (SQLException ignore) { }
        }
    }
}
