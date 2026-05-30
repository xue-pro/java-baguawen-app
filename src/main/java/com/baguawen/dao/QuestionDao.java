package com.baguawen.dao;

import com.baguawen.model.Question;
import com.baguawen.model.UserProgress;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 题目数据访问
 */
public class QuestionDao {

    private final Connection conn;

    public QuestionDao() {
        this.conn = DatabaseManager.getInstance().getConnection();
    }

    /**
     * 根据分类查询题目
     */
    public List<Question> findByCategory(int categoryId) throws SQLException {
        String sql = """
            SELECT q.*, c.name AS category_name
            FROM question q
            JOIN category c ON q.category_id = c.id
            WHERE q.category_id = ?
            ORDER BY q.id
            """;
        return queryList(sql, categoryId);
    }

    /**
     * 全文搜索题目（标题 + 内容 + 标签）
     */
    public List<Question> search(String keyword) throws SQLException {
        String sql = """
            SELECT q.*, c.name AS category_name
            FROM question q
            JOIN category c ON q.category_id = c.id
            WHERE q.title LIKE ? OR q.content LIKE ? OR q.tags LIKE ?
            ORDER BY q.id
            """;
        String pattern = "%" + keyword + "%";
        return queryList(sql, pattern, pattern, pattern);
    }

    /**
     * 查询收藏的题目
     */
    public List<Question> findFavorites() throws SQLException {
        String sql = """
            SELECT q.*, c.name AS category_name
            FROM question q
            JOIN category c ON q.category_id = c.id
            WHERE q.favorite = 1
            ORDER BY q.id
            """;
        return queryList(sql);
    }

    /**
     * 查询未掌握的题目
     */
    public List<Question> findUnmastered() throws SQLException {
        String sql = """
            SELECT q.*, c.name AS category_name
            FROM question q
            JOIN category c ON q.category_id = c.id
            WHERE q.mastered = 0
            ORDER BY q.id
            """;
        return queryList(sql);
    }

    /**
     * 按难度筛选
     */
    public List<Question> findByDifficulty(String difficulty) throws SQLException {
        String sql = """
            SELECT q.*, c.name AS category_name
            FROM question q
            JOIN category c ON q.category_id = c.id
            WHERE q.difficulty = ?
            ORDER BY q.id
            """;
        return queryList(sql, difficulty);
    }

    /**
     * 随机抽取 N 道题（模拟面试用）
     */
    public List<Question> findRandom(int count) throws SQLException {
        String sql = """
            SELECT q.*, c.name AS category_name
            FROM question q
            JOIN category c ON q.category_id = c.id
            ORDER BY RANDOM()
            LIMIT ?
            """;
        return queryList(sql, count);
    }

    /**
     * 随机抽取 N 道未掌握的题
     */
    public List<Question> findRandomUnmastered(int count) throws SQLException {
        String sql = """
            SELECT q.*, c.name AS category_name
            FROM question q
            JOIN category c ON q.category_id = c.id
            WHERE q.mastered = 0
            ORDER BY RANDOM()
            LIMIT ?
            """;
        return queryList(sql, count);
    }

    /**
     * 根据 ID 查询
     */
    public Question findById(int id) throws SQLException {
        String sql = """
            SELECT q.*, c.name AS category_name
            FROM question q
            JOIN category c ON q.category_id = c.id
            WHERE q.id = ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * 更新掌握状态
     */
    public void updateMastered(int id, boolean mastered) throws SQLException {
        String sql = "UPDATE question SET mastered = ?, updated_at = datetime('now','localtime') WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mastered ? 1 : 0);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /**
     * 更新收藏状态
     */
    public void updateFavorite(int id, boolean favorite) throws SQLException {
        String sql = "UPDATE question SET favorite = ?, updated_at = datetime('now','localtime') WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, favorite ? 1 : 0);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /**
     * 增加查看次数，并记录学习日期
     */
    public void incrementViewCount(int id) throws SQLException {
        String updateSql = "UPDATE question SET view_count = view_count + 1 WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
        String recordSql = "INSERT INTO study_record (question_id) VALUES (?)";
        try (PreparedStatement ps = conn.prepareStatement(recordSql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * 插入题目（导入用）
     */
    public int insert(Question q) throws SQLException {
        String sql = """
            INSERT INTO question (category_id, title, content, answer, difficulty, tags)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, q.getCategoryId());
            ps.setString(2, q.getTitle());
            ps.setString(3, q.getContent());
            ps.setString(4, q.getAnswer());
            ps.setString(5, q.getDifficulty());
            ps.setString(6, q.getTags());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                return keys.next() ? keys.getInt(1) : -1;
            }
        }
    }

    /**
     * 统计用户进度
     */
    public UserProgress getProgress() throws SQLException {
        UserProgress progress = new UserProgress();
        String sql = """
            SELECT
                COUNT(*)                          AS total,
                SUM(CASE WHEN mastered=1 THEN 1 ELSE 0 END) AS mastered,
                SUM(CASE WHEN favorite=1 THEN 1 ELSE 0 END) AS favorite,
                SUM(CASE WHEN view_count>0 THEN 1 ELSE 0 END) AS viewed
            FROM question
            """;
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                progress.setTotalQuestions(rs.getInt("total"));
                progress.setMasteredCount(rs.getInt("mastered"));
                progress.setFavoriteCount(rs.getInt("favorite"));
                progress.setViewedCount(rs.getInt("viewed"));
            }
        }
        // 今日学习数
        String todaySql = "SELECT COUNT(DISTINCT question_id) FROM study_record WHERE study_date = date('now','localtime')";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(todaySql)) {
            if (rs.next()) {
                progress.setTodayViewed(rs.getInt(1));
            }
        }
        return progress;
    }

    /**
     * 统计总数
     */
    public int count() throws SQLException {
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM question")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    // ========== 内部方法 ==========

    private List<Question> queryList(String sql, Object... params) throws SQLException {
        List<Question> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    private Question mapRow(ResultSet rs) throws SQLException {
        Question q = new Question();
        q.setId(rs.getInt("id"));
        q.setCategoryId(rs.getInt("category_id"));
        q.setTitle(rs.getString("title"));
        q.setContent(rs.getString("content"));
        q.setAnswer(rs.getString("answer"));
        q.setDifficulty(rs.getString("difficulty"));
        q.setTags(rs.getString("tags"));
        q.setMastered(rs.getInt("mastered") == 1);
        q.setFavorite(rs.getInt("favorite") == 1);
        q.setViewCount(rs.getInt("view_count"));
        // category_name 可能不存在（某些查询没有 JOIN）
        try {
            q.setCategoryName(rs.getString("category_name"));
        } catch (SQLException ignored) {
        }
        return q;
    }
}
