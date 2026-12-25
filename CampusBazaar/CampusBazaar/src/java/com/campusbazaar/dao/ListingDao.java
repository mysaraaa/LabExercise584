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
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ListingDao {
    public static final int DEFAULT_LIMIT = 24;
    public static final List<Integer> DISPLAY_LIMITS =
            Collections.unmodifiableList(Arrays.asList(4, 8, 12, DEFAULT_LIMIT));
    private static final int POPULAR_THRESHOLD = 15;

    public static int normalizeDisplay(int limit) {
        return DISPLAY_LIMITS.contains(limit) ? limit : DEFAULT_LIMIT;
    }

    public List<ItemTypeBean> getAllTypes() throws SQLException {
        List<ItemTypeBean> types = new ArrayList<ItemTypeBean>();
        String sql = "SELECT typeID, typeName FROM ItemType ORDER BY typeID ASC";
        try (Connection con = DBConnection.createConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                types.add(new ItemTypeBean(
                        rs.getInt("typeID"),
                        rs.getString("typeName")));
            }
        }
        return types;
    }

    public List<SubjectCategoryBean> getAllSubjects() throws SQLException {
        List<SubjectCategoryBean> subjects = new ArrayList<SubjectCategoryBean>();
        String sql = "SELECT subjectID, subjectName, typeID FROM SubjectCategory ORDER BY subjectID ASC";
        try (Connection con = DBConnection.createConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                subjects.add(new SubjectCategoryBean(
                        rs.getInt("subjectID"),
                        rs.getString("subjectName"),
                        (Integer) rs.getObject("typeID")));
            }
        }
        return subjects;
    }

    public List<ListingBean> findListings(String keyword, String typeName,
            String subjectName, String sortBy, int displayLimit) throws SQLException {
        List<ListingBean> listings = new ArrayList<ListingBean>();
        List<Object> params = new ArrayList<Object>();

        // Use the stored count only for items with no recorded orders.
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT p.itemID, p.userID, u.username AS sellerName, p.itemName, ")
           .append("p.typeID, t.typeName, p.subjectID, p.category, p.description, ")
           .append("p.price, p.quantityAvailable, ")
           .append("COALESCE(os.orderSold, p.soldCount) AS totalSold, ")
           .append("p.status, p.coverBg, p.coverFg, p.hasPhoto ")
           .append("FROM PrelovedItem p ")
           .append("JOIN Users u ON p.userID = u.userID ")
           .append("LEFT JOIN ItemType t ON p.typeID = t.typeID ")
           .append("LEFT JOIN SubjectCategory s ON p.subjectID = s.subjectID ")
           .append("LEFT JOIN (")
           .append("SELECT itemID, SUM(quantity) AS orderSold FROM Orders GROUP BY itemID")
           .append(") os ON os.itemID = p.itemID ")
           .append("WHERE 1=1");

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
            // Older items may have only a category and no linked subject.
            sql.append(" AND (LOWER(s.subjectName) = LOWER(?) ")
               .append("OR (p.subjectID IS NULL AND LOWER(TRIM(p.category)) = LOWER(?)))");
            params.add(subjectName.trim());
            params.add(subjectName.trim());
        }

        if ("price_asc".equals(sortBy)) {
            sql.append(" ORDER BY p.price ASC, p.itemID ASC");
        } else if ("price_desc".equals(sortBy)) {
            sql.append(" ORDER BY p.price DESC, p.itemID ASC");
        } else {
            sql.append(" ORDER BY totalSold DESC, p.itemID ASC");
        }

        sql.append(" FETCH FIRST ").append(normalizeDisplay(displayLimit)).append(" ROWS ONLY");

        try (Connection con = DBConnection.createConnection();
             PreparedStatement ps = con.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    listings.add(readListing(rs));
                }
            }
        }
        return listings;
    }

    public ListingBean findById(int itemID) throws SQLException {
        String sql = "SELECT p.itemID, p.userID, u.username AS sellerName, p.itemName, "
                + "p.typeID, t.typeName, p.subjectID, p.category, p.description, "
                + "p.price, p.quantityAvailable, "
                + "COALESCE(os.orderSold, p.soldCount) AS totalSold, "
                + "p.status, p.coverBg, p.coverFg, p.hasPhoto "
                + "FROM PrelovedItem p "
                + "JOIN Users u ON p.userID = u.userID "
                + "LEFT JOIN ItemType t ON p.typeID = t.typeID "
                + "LEFT JOIN SubjectCategory s ON p.subjectID = s.subjectID "
                + "LEFT JOIN ("
                + "SELECT itemID, SUM(quantity) AS orderSold FROM Orders GROUP BY itemID"
                + ") os ON os.itemID = p.itemID "
                + "WHERE p.itemID = ?";
        try (Connection con = DBConnection.createConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, itemID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return readListing(rs);
                }
            }
        }
        return null;
    }

    private ListingBean readListing(ResultSet rs) throws SQLException {
        ListingBean bean = new ListingBean();
        bean.setItemID(rs.getInt("itemID"));
        bean.setUserID(rs.getInt("userID"));
        bean.setSellerName(rs.getString("sellerName"));
        bean.setItemName(rs.getString("itemName"));
        bean.setTypeID((Integer) rs.getObject("typeID"));
        bean.setTypeName(rs.getString("typeName"));
        bean.setSubjectID((Integer) rs.getObject("subjectID"));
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
        return bean;
    }
}
