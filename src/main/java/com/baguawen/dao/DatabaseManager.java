package com.baguawen.dao;

import java.io.File;
import java.sql.*;

/**
 * SQLite 数据库管理器 —— 单例
 */
public class DatabaseManager {

    private static DatabaseManager instance;
    private Connection connection;

    private static final String DB_DIR = System.getProperty("user.home") + File.separator + ".baguawen";
    private static final String DB_PATH = DB_DIR + File.separator + "baguawen.db";

    private DatabaseManager() {
    }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    /**
     * 初始化数据库连接和表结构
     */
    public void init() throws SQLException {
        // 确保目录存在
        new File(DB_DIR).mkdirs();

        connection = DriverManager.getConnection("jdbc:sqlite:" + DB_PATH);
        connection.setAutoCommit(true);

        // 启用外键约束
        try (Statement stmt = connection.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");
        }

        createTables();
    }

    public Connection getConnection() {
        return connection;
    }

    /**
     * 关闭数据库连接
     */
    public void close() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * 创建表结构
     */
    private void createTables() throws SQLException {
        String sql = """
            -- 分类表
            CREATE TABLE IF NOT EXISTS category (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                name        TEXT    NOT NULL UNIQUE,
                description TEXT    DEFAULT '',
                icon        TEXT    DEFAULT ''
            );

            -- 题目表
            CREATE TABLE IF NOT EXISTS question (
                id            INTEGER PRIMARY KEY AUTOINCREMENT,
                category_id   INTEGER NOT NULL,
                title         TEXT    NOT NULL,
                content       TEXT    DEFAULT '',
                answer        TEXT    NOT NULL,
                difficulty    TEXT    DEFAULT 'medium' CHECK (difficulty IN ('easy','medium','hard')),
                tags          TEXT    DEFAULT '',
                mastered      INTEGER DEFAULT 0,
                favorite      INTEGER DEFAULT 0,
                view_count    INTEGER DEFAULT 0,
                created_at    TEXT    DEFAULT (datetime('now','localtime')),
                updated_at    TEXT    DEFAULT (datetime('now','localtime')),
                FOREIGN KEY (category_id) REFERENCES category(id)
            );

            -- 学习记录表
            CREATE TABLE IF NOT EXISTS study_record (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                question_id INTEGER NOT NULL,
                study_date  TEXT    DEFAULT (date('now','localtime')),
                FOREIGN KEY (question_id) REFERENCES question(id)
            );

            -- 笔记表
            CREATE TABLE IF NOT EXISTS note (
                id          INTEGER PRIMARY KEY AUTOINCREMENT,
                question_id INTEGER NOT NULL UNIQUE,
                content     TEXT    DEFAULT '',
                updated_at  TEXT    DEFAULT (datetime('now','localtime')),
                FOREIGN KEY (question_id) REFERENCES question(id)
            );

            -- 索引
            CREATE INDEX IF NOT EXISTS idx_question_category ON question(category_id);
            CREATE INDEX IF NOT EXISTS idx_question_difficulty ON question(difficulty);
            CREATE INDEX IF NOT EXISTS idx_question_mastered ON question(mastered);
            CREATE INDEX IF NOT EXISTS idx_question_favorite ON question(favorite);
            CREATE INDEX IF NOT EXISTS idx_study_record_date ON study_record(study_date);
            """;

        try (Statement stmt = connection.createStatement()) {
            // 逐条执行（SQLite 不支持一次性多条 DDL 带 IF NOT EXISTS）
            for (String single : sql.split(";")) {
                // 去掉注释行，只保留实际 SQL
                String cleaned = single.replaceAll("(?m)^\\s*--.*$", "").trim();
                if (!cleaned.isEmpty()) {
                    stmt.execute(cleaned);
                }
            }
        }
    }
}
