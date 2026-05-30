package com.baguawen.model;

import javafx.beans.property.*;

/**
 * 八股文题目
 */
public class Question {

    private final SimpleIntegerProperty id = new SimpleIntegerProperty();
    private final SimpleIntegerProperty categoryId = new SimpleIntegerProperty();
    private final SimpleStringProperty categoryName = new SimpleStringProperty();
    private final SimpleStringProperty title = new SimpleStringProperty();
    private final SimpleStringProperty content = new SimpleStringProperty();   // 题目描述
    private final SimpleStringProperty answer = new SimpleStringProperty();    // 参考答案（支持 Markdown）
    private final SimpleStringProperty difficulty = new SimpleStringProperty(); // easy / medium / hard
    private final SimpleStringProperty tags = new SimpleStringProperty();      // 逗号分隔的标签
    private final SimpleBooleanProperty mastered = new SimpleBooleanProperty(false);
    private final SimpleBooleanProperty favorite = new SimpleBooleanProperty(false);
    private final SimpleIntegerProperty viewCount = new SimpleIntegerProperty(0);

    public Question() {
    }

    // -------- id --------
    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public SimpleIntegerProperty idProperty() { return id; }

    // -------- categoryId --------
    public int getCategoryId() { return categoryId.get(); }
    public void setCategoryId(int categoryId) { this.categoryId.set(categoryId); }
    public SimpleIntegerProperty categoryIdProperty() { return categoryId; }

    // -------- categoryName --------
    public String getCategoryName() { return categoryName.get(); }
    public void setCategoryName(String categoryName) { this.categoryName.set(categoryName); }
    public SimpleStringProperty categoryNameProperty() { return categoryName; }

    // -------- title --------
    public String getTitle() { return title.get(); }
    public void setTitle(String title) { this.title.set(title); }
    public SimpleStringProperty titleProperty() { return title; }

    // -------- content --------
    public String getContent() { return content.get(); }
    public void setContent(String content) { this.content.set(content); }
    public SimpleStringProperty contentProperty() { return content; }

    // -------- answer --------
    public String getAnswer() { return answer.get(); }
    public void setAnswer(String answer) { this.answer.set(answer); }
    public SimpleStringProperty answerProperty() { return answer; }

    // -------- difficulty --------
    public String getDifficulty() { return difficulty.get(); }
    public void setDifficulty(String difficulty) { this.difficulty.set(difficulty); }
    public SimpleStringProperty difficultyProperty() { return difficulty; }

    // -------- tags --------
    public String getTags() { return tags.get(); }
    public void setTags(String tags) { this.tags.set(tags); }
    public SimpleStringProperty tagsProperty() { return tags; }

    // -------- mastered --------
    public boolean isMastered() { return mastered.get(); }
    public void setMastered(boolean mastered) { this.mastered.set(mastered); }
    public SimpleBooleanProperty masteredProperty() { return mastered; }

    // -------- favorite --------
    public boolean isFavorite() { return favorite.get(); }
    public void setFavorite(boolean favorite) { this.favorite.set(favorite); }
    public SimpleBooleanProperty favoriteProperty() { return favorite; }

    // -------- viewCount --------
    public int getViewCount() { return viewCount.get(); }
    public void setViewCount(int viewCount) { this.viewCount.set(viewCount); }
    public SimpleIntegerProperty viewCountProperty() { return viewCount; }

    /**
     * 获取难度的中文显示
     */
    public String getDifficultyDisplay() {
        return switch (getDifficulty()) {
            case "easy" -> "简单";
            case "medium" -> "中等";
            case "hard" -> "困难";
            default -> getDifficulty();
        };
    }
}
