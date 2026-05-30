package com.baguawen.service;

import com.baguawen.dao.QuestionDao;
import com.baguawen.model.Question;
import com.baguawen.model.UserProgress;

import java.sql.SQLException;
import java.util.List;

/**
 * 题目业务逻辑
 */
public class QuestionService {

    private final QuestionDao questionDao = new QuestionDao();

    /**
     * 获取分类下的题目
     */
    public List<Question> getByCategory(int categoryId) throws SQLException {
        return questionDao.findByCategory(categoryId);
    }

    /**
     * 搜索题目
     */
    public List<Question> search(String keyword) throws SQLException {
        if (keyword == null || keyword.isBlank()) {
            return List.of();
        }
        return questionDao.search(keyword.trim());
    }

    /**
     * 获取收藏题目
     */
    public List<Question> getFavorites() throws SQLException {
        return questionDao.findFavorites();
    }

    /**
     * 获取未掌握题目
     */
    public List<Question> getUnmastered() throws SQLException {
        return questionDao.findUnmastered();
    }

    /**
     * 按难度筛选
     */
    public List<Question> getByDifficulty(String difficulty) throws SQLException {
        return questionDao.findByDifficulty(difficulty);
    }

    /**
     * 获取题目详情（同时增加浏览计数）
     */
    public Question getDetail(int id) throws SQLException {
        questionDao.incrementViewCount(id);
        return questionDao.findById(id);
    }

    /**
     * 切换掌握状态
     */
    public boolean toggleMastered(int id) throws SQLException {
        Question q = questionDao.findById(id);
        if (q == null) return false;
        boolean newVal = !q.isMastered();
        questionDao.updateMastered(id, newVal);
        return newVal;
    }

    /**
     * 切换收藏状态
     */
    public boolean toggleFavorite(int id) throws SQLException {
        Question q = questionDao.findById(id);
        if (q == null) return false;
        boolean newVal = !q.isFavorite();
        questionDao.updateFavorite(id, newVal);
        return newVal;
    }

    /**
     * 模拟面试 —— 随机抽题
     *
     * @param count        题目数量
     * @param onlyUnmastered 是否只从未掌握的题中抽取
     */
    public List<Question> getRandomForInterview(int count, boolean onlyUnmastered) throws SQLException {
        if (onlyUnmastered) {
            return questionDao.findRandomUnmastered(count);
        }
        return questionDao.findRandom(count);
    }

    /**
     * 获取用户进度
     */
    public UserProgress getProgress() throws SQLException {
        return questionDao.getProgress();
    }

    /**
     * 获取题目总数
     */
    public int getCount() throws SQLException {
        return questionDao.count();
    }
}
