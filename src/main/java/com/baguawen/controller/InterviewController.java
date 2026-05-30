package com.baguawen.controller;

import com.baguawen.dao.NoteDao;
import com.baguawen.model.Question;
import com.baguawen.service.QuestionService;
import com.baguawen.util.MarkdownUtil;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.sql.SQLException;
import java.util.List;

/**
 * 模拟面试控制器
 */
public class InterviewController {

    @FXML private Label interviewTitle;
    @FXML private Label questionIndex;
    @FXML private Label timerLabel;
    @FXML private Label questionTitle;
    @FXML private Label questionContent;
    @FXML private Button showAnswerBtn;
    @FXML private WebView answerView;
    @FXML private TextArea noteTextArea;
    @FXML private Button saveInterviewNoteBtn;
    @FXML private Button prevBtn;
    @FXML private Button nextBtn;
    @FXML private Button endBtn;

    private final QuestionService questionService = new QuestionService();
    private final NoteDao noteDao = new NoteDao();
    private List<Question> questions;
    private int currentIndex = 0;
    private boolean answerShown = false;

    private Timeline timer;
    private int seconds = 0;

    @FXML
    public void initialize() {
        // WebView 背景透明
        answerView.setPageFill(javafx.scene.paint.Color.TRANSPARENT);

        // 设置 TextArea 背景透明
        noteTextArea.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                javafx.application.Platform.runLater(() -> {
                    noteTextArea.setStyle(
                        "-fx-background-color: transparent;" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: rgba(255,255,255,0.2);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 14;"
                    );
                    javafx.scene.Node content = noteTextArea.lookup(".content");
                    if (content != null) {
                        content.setStyle(
                            "-fx-background-color: rgba(255,255,255,0.5);" +
                            "-fx-background-radius: 12;" +
                            "-fx-background-insets: 0;" +
                            "-fx-border-color: transparent;" +
                            "-fx-border-radius: 12;"
                        );
                    }
                    javafx.scene.Node viewport = noteTextArea.lookup(".viewport");
                    if (viewport != null) {
                        viewport.setStyle("-fx-background-color: transparent;");
                    }
                });
            }
        });

        try {
            questions = questionService.getRandomForInterview(5, false);
        } catch (SQLException e) {
            questions = List.of();
        }

        if (questions.isEmpty()) {
            questionTitle.setText("题库为空，请先导入题目");
            showAnswerBtn.setDisable(true);
            nextBtn.setDisable(true);
            return;
        }

        interviewTitle.setText("🎯 模拟面试 (" + questions.size() + " 题)");
        showQuestion();
        startTimer();
    }

    private void showQuestion() {
        if (currentIndex < 0 || currentIndex >= questions.size()) return;

        Question q = questions.get(currentIndex);
        questionIndex.setText((currentIndex + 1) + " / " + questions.size());
        questionTitle.setText(q.getTitle());
        questionContent.setText(q.getContent());

        // 重置答案
        answerShown = false;
        answerView.setVisible(false);
        answerView.setManaged(false);
        showAnswerBtn.setText("💡 查看参考答案");

        // 加载笔记
        try {
            noteDao.getByQuestionId(q.getId()).ifPresentOrElse(
                noteTextArea::setText,
                () -> noteTextArea.clear()
            );
        } catch (SQLException e) {
            noteTextArea.clear();
        }

        // 按钮状态
        prevBtn.setDisable(currentIndex == 0);
        nextBtn.setText(currentIndex == questions.size() - 1 ? "完成 ✅" : "下一题 ➡");
    }

    private void startTimer() {
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            seconds++;
            int min = seconds / 60;
            int sec = seconds % 60;
            timerLabel.setText(String.format("%02d:%02d", min, sec));
        }));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    @FXML
    private void onShowAnswer() {
        if (currentIndex < 0 || currentIndex >= questions.size()) return;

        answerShown = !answerShown;
        if (answerShown) {
            Question q = questions.get(currentIndex);
            showAnswerBtn.setText("🙈 隐藏答案");
            answerView.setVisible(true);
            answerView.setManaged(true);
            String html = MarkdownUtil.toFullHtml(q.getAnswer());
            answerView.getEngine().loadContent(html);
        } else {
            showAnswerBtn.setText("💡 查看参考答案");
            answerView.setVisible(false);
            answerView.setManaged(false);
        }
    }

    @FXML
    private void onSaveNote() {
        if (currentIndex < 0 || currentIndex >= questions.size()) return;
        try {
            Question q = questions.get(currentIndex);
            String content = noteTextArea.getText();
            noteDao.save(q.getId(), content != null ? content : "");
            saveInterviewNoteBtn.setText("✓ 已保存");
            new Thread(() -> {
                try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
                javafx.application.Platform.runLater(() -> saveInterviewNoteBtn.setText("💾 保存"));
            }).start();
        } catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR, "保存失败: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    private void onPrev() {
        if (currentIndex > 0) {
            currentIndex--;
            showQuestion();
        }
    }

    @FXML
    private void onNext() {
        if (currentIndex < questions.size() - 1) {
            currentIndex++;
            showQuestion();
        } else {
            onEnd();
        }
    }

    @FXML
    private void onEnd() {
        timer.stop();

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("面试结束");
        alert.setHeaderText("🎉 模拟面试完成！");
        alert.setContentText(String.format(
                "共 %d 道题\n用时 %d 分 %d 秒\n\n继续加油！💪",
                questions.size(), seconds / 60, seconds % 60));
        alert.showAndWait();

        Stage stage = (Stage) endBtn.getScene().getWindow();
        stage.close();
    }
}
