package com.lostfound;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ItemDAO {

    public long save(Item i) throws SQLException {
        String sql = "INSERT INTO items (type,name,category,description,location,item_date,"
                   + "contact_name,contact_email,contact_phone,status,show_in_lost_items) VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, i.type);
            ps.setString(2, i.name);
            ps.setString(3, i.category);
            ps.setString(4, i.description);
            ps.setString(5, i.location);
            ps.setDate(6, i.itemDate);
            ps.setString(7, i.contactName);
            ps.setString(8, i.contactEmail);
            ps.setString(9, i.contactPhone);
            ps.setString(10, i.status);
            ps.setBoolean(11, i.showInLostItems);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : -1;
            }
        }
    }

    /** Open lost complaints in the same category whose name resembles the found item. */
    public List<Item> findMatchingLost(Item found) throws SQLException {
        String sql = "SELECT * FROM items WHERE type='LOST' AND status='Lost' AND category=? "
                   + "AND (LOWER(name) LIKE ? OR ? LIKE CONCAT('%', LOWER(name), '%'))";
        String like = "%" + found.name.toLowerCase() + "%";
        List<Item> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, found.category);
            ps.setString(2, like);
            ps.setString(3, found.name.toLowerCase());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Item i = new Item();
                    i.id           = rs.getLong("id");
                    i.name         = rs.getString("name");
                    i.category     = rs.getString("category");
                    i.contactName  = rs.getString("contact_name");
                    i.contactEmail = rs.getString("contact_email");
                    out.add(i);
                }
            }
        }
        return out;
    }


    /** Publicly visible lost reports; exposes only the owner's display name, not contact details. */
    public List<Item> findPublicLostItems() throws SQLException {
        String sql = "SELECT id,name,category,description,location,item_date,status,contact_name "
                   + "FROM items WHERE type='LOST' AND show_in_lost_items=TRUE "
                   + "ORDER BY id DESC";
        List<Item> out = new ArrayList<>();
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Item i = new Item();
                i.id = rs.getLong("id");
                i.name = rs.getString("name");
                i.category = rs.getString("category");
                i.description = rs.getString("description");
                i.location = rs.getString("location");
                i.itemDate = rs.getDate("item_date");
                i.status = rs.getString("status");
                i.contactName = rs.getString("contact_name");
                out.add(i);
            }
        }
        return out;
    }

    public void updateStatus(long id, String status) throws SQLException {
        try (Connection c = DBUtil.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE items SET status=? WHERE id=?")) {
            ps.setString(1, status);
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }
}