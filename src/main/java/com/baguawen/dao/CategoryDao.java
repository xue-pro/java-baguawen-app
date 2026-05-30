package com.baguawen.dao;

import com.baguawen.model.Category;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 分类数据访问
 */
public class CategoryDao {

    private final Connection conn;

    public CategoryDao() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /**
     * 查询所有分类
     */
    public List<Category> findAll() throws SQLException {
        List<Category> list = new ArrayList<>();
        String sql = "SELECT id, name, description, icon FROM category ORDER BY id";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    /**
     * 根据 ID 查询分类
     */
    public Category findById(int id) throws SQLException {
        String sql = "SELECT id, name, description, icon FROM category WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * 新增分类，返回生成的 ID
     */
    public int insert(Category c) throws SQLException {
        String sql = "INSERT INTO category (name, description, icon) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getDescription());
            ps.setString(3, c.getIcon());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    /**
     * 批量插入（忽略重复 name）
     */
    public void insertIfNotExists(Category c) throws SQLException {
        String sql = "INSERT OR IGNORE INTO category (name, description, icon) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getDescription());
            ps.setString(3, c.getIcon());
            ps.executeUpdate();
        }
    }

    /**
     * 统计每个分类下的题目数量
     */
    public int countQuestions(int categoryId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM question WHERE category_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoryId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private Category mapRow(ResultSet rs) throws SQLException {
        return new Category(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("description"),
                rs.getString("icon")
        );
    }
}
