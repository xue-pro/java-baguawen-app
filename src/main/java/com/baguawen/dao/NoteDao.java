package com.baguawen.dao;

import java.sql.*;
import java.util.Optional;

/**
 * 笔记数据访问层
 */
public class NoteDao {

    private final Connection conn;

    public NoteDao() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /**
     * 获取指定题目的笔记
     */
    public Optional<String> getByQuestionId(int questionId) throws SQLException {
        String sql = "SELECT content FROM note WHERE question_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return Optional.ofNullable(rs.getString("content"));
            }
            return Optional.empty();
        }
    }

    /**
     * 保存或更新笔记（UPSERT）
     */
    public void save(int questionId, String content) throws SQLException {
        String sql = """
            INSERT INTO note (question_id, content, updated_at)
            VALUES (?, ?, datetime('now','localtime'))
            ON CONFLICT(question_id) DO UPDATE SET
                content = excluded.content,
                updated_at = excluded.updated_at
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            ps.setString(2, content);
            ps.executeUpdate();
        }
    }

    /**
     * 删除笔记
     */
    public void delete(int questionId) throws SQLException {
        String sql = "DELETE FROM note WHERE question_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, questionId);
            ps.executeUpdate();
        }
    }
}
