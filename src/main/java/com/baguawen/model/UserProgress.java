package com.baguawen.model;

/**
 * 用户学习进度统计
 */
public class UserProgress {

    private int totalQuestions;
    private int masteredCount;
    private int favoriteCount;
    private int viewedCount;
    private int todayViewed;

    public UserProgress() {
    }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public int getMasteredCount() { return masteredCount; }
    public void setMasteredCount(int masteredCount) { this.masteredCount = masteredCount; }

    public int getFavoriteCount() { return favoriteCount; }
    public void setFavoriteCount(int favoriteCount) { this.favoriteCount = favoriteCount; }

    public int getViewedCount() { return viewedCount; }
    public void setViewedCount(int viewedCount) { this.viewedCount = viewedCount; }

    public int getTodayViewed() { return todayViewed; }
    public void setTodayViewed(int todayViewed) { this.todayViewed = todayViewed; }

    /**
     * 掌握进度百分比
     */
    public double getMasteredPercent() {
        if (totalQuestions == 0) return 0;
        return (double) masteredCount / totalQuestions * 100;
    }

    /**
     * 已学习进度百分比（至少看过一次）
     */
    public double getViewedPercent() {
        if (totalQuestions == 0) return 0;
        return (double) viewedCount / totalQuestions * 100;
    }
}
