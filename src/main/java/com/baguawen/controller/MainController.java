package com.baguawen.controller;

import com.baguawen.model.Category;
import com.baguawen.model.Question;
import com.baguawen.model.UserProgress;
import com.baguawen.service.DoubaoService;
import com.baguawen.service.QuestionService;
import com.baguawen.util.MarkdownUtil;
import com.baguawen.App;
import com.baguawen.dao.CategoryDao;
import com.baguawen.dao.NoteDao;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/**
 * 主界面控制器
 */
public class MainController {

    @FXML private TextField searchField;
    @FXML private ListView<Category> categoryList;
    @FXML private ListView<Question> questionList;
    @FXML private Label currentCategoryLabel;
    @FXML private Label progressLabel;
    @FXML private Label todayLabel;

    // 详情面板
    @FXML private Label detailTitle;
    @FXML private Label detailCategory;
    @FXML private Label detailDifficulty;
    @FXML private Label detailViewCount;
    @FXML private Label detailContent;
    @FXML private Button masteredBtn;
    @FXML private Button favoriteBtn;
    @FXML private Button toggleAnswerBtn;
    @FXML private Button backBtn;
    @FXML private WebView answerWebView;

    // AI 问答
    @FXML private WebView aiChatWebView;
    @FXML private TextField aiInputField;
    @FXML private Button aiSendBtn;
    @FXML private Button aiSettingsBtn;
    @FXML private Button clearChatBtn;

    // 答题笔记
    @FXML private Button saveNoteBtn;
    @FXML private TextArea noteTextArea;
    @FXML private javafx.scene.layout.VBox noteBox;

    private final QuestionService questionService = new QuestionService();
    private final CategoryDao categoryDao = new CategoryDao();
    private final NoteDao noteDao = new NoteDao();
    private final DoubaoService doubaoService = new DoubaoService();
    private final ObservableList<Question> questionData = FXCollections.observableArrayList();
    private final List<String[]> chatHistory = new ArrayList<>(); // {role, content}

    private Question currentQuestion;
    private boolean answerVisible = false;

    @FXML
    public void initialize() {
        // 设置题目列表
        questionList.setItems(questionData);
        questionList.setCellFactory(q -> new QuestionListCell());

        // 加载分类
        loadCategories();

        // 加载进度
        refreshProgress();

        // 搜索框监听
        searchField.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal == null || newVal.isBlank()) {
                loadAllQuestions();
            } else {
                doSearch(newVal);
            }
        });

        // 分类选择监听
        categoryList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                loadQuestionsByCategory(newVal);
            }
        });

        // 题目选择监听
        questionList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                showQuestionDetail(newVal);
            } else {
                resetDetailPanel();
            }
        });

        // 默认加载全部题目
        loadAllQuestions();

        // 加载 AI 配置
        loadAiConfig();
        // 设置 WebView 背景透明
        aiChatWebView.setPageFill(javafx.scene.paint.Color.TRANSPARENT);

        // 设置 TextArea 背景透明（与 AI 问答框一致）
        noteTextArea.skinProperty().addListener((obs, oldSkin, newSkin) -> {
            if (newSkin != null) {
                Platform.runLater(() -> {
                    noteTextArea.setStyle(
                        "-fx-background-color: transparent;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-color: rgba(255,255,255,0.35);" +
                        "-fx-border-width: 1;" +
                        "-fx-border-radius: 12;"
                    );
                    javafx.scene.Node content = noteTextArea.lookup(".content");
                    if (content != null) {
                        content.setStyle(
                            "-fx-background-color: rgba(255,255,255,0.55);" +
                            "-fx-background-radius: 10;" +
                            "-fx-background-insets: 0;" +
                            "-fx-border-color: transparent;" +
                            "-fx-border-radius: 10;"
                        );
                    }
                    javafx.scene.Node viewport = noteTextArea.lookup(".viewport");
                    if (viewport != null) {
                        viewport.setStyle("-fx-background-color: transparent;");
                    }
                });
            }
        });

        refreshAiChatView();
    }

    // ========== 分类 ==========

    private void loadCategories() {
        try {
            List<Category> categories = categoryDao.findAll();
            // 在前面加一个"全部"选项
            Category all = new Category(0, "全部题目", "显示所有题目", "📋");
            ObservableList<Category> items = FXCollections.observableArrayList();
            items.add(all);
            items.addAll(categories);
            categoryList.setItems(items);
            categoryList.getSelectionModel().selectFirst();
        } catch (SQLException e) {
            showError("加载分类失败: " + e.getMessage());
        }
    }

    // ========== 题目列表 ==========

    private void loadAllQuestions() {
        try {
            List<Question> all = questionService.getUnmastered();
            // 显示全部：获取所有分类下的题目
            questionData.clear();
            for (Category cat : categoryList.getItems()) {
                if (cat.getId() != 0) {
                    questionData.addAll(questionService.getByCategory(cat.getId()));
                }
            }
            currentCategoryLabel.setText("全部题目");
            refreshProgress();
        } catch (SQLException e) {
            showError("加载题目失败: " + e.getMessage());
        }
    }

    private void loadQuestionsByCategory(Category category) {
        try {
            if (category.getId() == 0) {
                loadAllQuestions();
                return;
            }
            List<Question> questions = questionService.getByCategory(category.getId());
            questionData.setAll(questions);
            currentCategoryLabel.setText(category.getIcon() + " " + category.getName());
        } catch (SQLException e) {
            showError("加载题目失败: " + e.getMessage());
        }
    }

    private void doSearch(String keyword) {
        try {
            List<Question> results = questionService.search(keyword);
            questionData.setAll(results);
            currentCategoryLabel.setText("🔍 搜索: " + keyword);
        } catch (SQLException e) {
            showError("搜索失败: " + e.getMessage());
        }
    }

    // ========== 题目详情 ==========

    private void showQuestionDetail(Question q) {
        currentQuestion = q;

        backBtn.setVisible(true);
        backBtn.setManaged(true);
        detailTitle.setText(q.getTitle());
        detailCategory.setText(q.getCategoryName() != null ? q.getCategoryName() : "");
        detailDifficulty.setText(q.getDifficultyDisplay());
        detailViewCount.setText("浏览: " + q.getViewCount());
        detailContent.setText(q.getContent());

        // 按钮状态
        masteredBtn.setText(q.isMastered() ? "✅ 已掌握" : "⬜ 未掌握");
        favoriteBtn.setText(q.isFavorite() ? "⭐ 已收藏" : "☆ 收藏");
        masteredBtn.setDisable(false);
        favoriteBtn.setDisable(false);

        // 重置答案显示
        answerVisible = false;
        toggleAnswerBtn.setText("显示答案");
        answerWebView.setVisible(false);
        answerWebView.setManaged(false);

        // 显示笔记区域
        noteBox.setVisible(true);
        noteBox.setManaged(true);
        // 设置 TextArea 背景透明
        noteTextArea.lookup(".content").setStyle("-fx-background-color: rgba(255,255,255,0.65);");
        try {
            noteDao.getByQuestionId(q.getId()).ifPresentOrElse(
                noteTextArea::setText,
                () -> noteTextArea.clear()
            );
        } catch (SQLException e) {
            noteTextArea.clear();
        }

        // 增加浏览计数（异步）
        try {
            questionService.getDetail(q.getId());
        } catch (SQLException ignored) {
        }
    }

    // ========== 快捷操作 ==========

    @FXML
    private void onShowFavorites() {
        try {
            questionData.setAll(questionService.getFavorites());
            currentCategoryLabel.setText("⭐ 我的收藏");
            categoryList.getSelectionModel().clearSelection();
        } catch (SQLException e) {
            showError("加载收藏失败: " + e.getMessage());
        }
    }

    @FXML
    private void onShowUnmastered() {
        try {
            questionData.setAll(questionService.getUnmastered());
            currentCategoryLabel.setText("❓ 未掌握题目");
            categoryList.getSelectionModel().clearSelection();
        } catch (SQLException e) {
            showError("加载失败: " + e.getMessage());
        }
    }

    @FXML
    private void onStartInterview() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/InterviewDialog.fxml"));
            BorderPane root = loader.load();

            Stage dialog = new Stage();
            dialog.setTitle("模拟面试");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.initOwner(searchField.getScene().getWindow());

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/style.css").toExternalForm());
            dialog.setScene(scene);
            dialog.setMaximized(true);
            dialog.show();

        } catch (Exception e) {
            showError("启动模拟面试失败: " + e.getMessage());
        }
    }

    @FXML
    private void onFilterEasy() {
        filterByDifficulty("easy");
    }

    @FXML
    private void onFilterMedium() {
        filterByDifficulty("medium");
    }

    @FXML
    private void onFilterHard() {
        filterByDifficulty("hard");
    }

    private void filterByDifficulty(String difficulty) {
        try {
            questionData.setAll(questionService.getByDifficulty(difficulty));
            String label = switch (difficulty) {
                case "easy" -> "简单";
                case "medium" -> "中等";
                case "hard" -> "困难";
                default -> difficulty;
            };
            currentCategoryLabel.setText("难度: " + label);
            categoryList.getSelectionModel().clearSelection();
        } catch (SQLException e) {
            showError("筛选失败: " + e.getMessage());
        }
    }

    // ========== 操作按钮 ==========

    @FXML
    private void onToggleMastered() {
        if (currentQuestion == null) return;
        try {
            boolean newVal = questionService.toggleMastered(currentQuestion.getId());
            currentQuestion.setMastered(newVal);
            masteredBtn.setText(newVal ? "✅ 已掌握" : "⬜ 未掌握");
            questionList.refresh();
            refreshProgress();
        } catch (SQLException e) {
            showError("操作失败: " + e.getMessage());
        }
    }

    @FXML
    private void onToggleFavorite() {
        if (currentQuestion == null) return;
        try {
            boolean newVal = questionService.toggleFavorite(currentQuestion.getId());
            currentQuestion.setFavorite(newVal);
            favoriteBtn.setText(newVal ? "⭐ 已收藏" : "☆ 收藏");
            questionList.refresh();
            refreshProgress();
        } catch (SQLException e) {
            showError("操作失败: " + e.getMessage());
        }
    }

    @FXML
    private void onToggleAnswer() {
        if (currentQuestion == null) return;
        answerVisible = !answerVisible;
        if (answerVisible) {
            toggleAnswerBtn.setText("隐藏答案");
            answerWebView.setVisible(true);
            answerWebView.setManaged(true);
            String html = MarkdownUtil.toFullHtml(currentQuestion.getAnswer());
            answerWebView.getEngine().loadContent(html);
        } else {
            toggleAnswerBtn.setText("显示答案");
            answerWebView.setVisible(false);
            answerWebView.setManaged(false);
        }
    }

    // ========== 答题笔记 ==========

    @FXML
    private void onSaveNote() {
        if (currentQuestion == null) return;
        try {
            String content = noteTextArea.getText();
            noteDao.save(currentQuestion.getId(), content != null ? content : "");
            // 简单提示
            saveNoteBtn.setText("✓ 已保存");
            new Thread(() -> {
                try { Thread.sleep(1500); } catch (InterruptedException ignored) {}
                javafx.application.Platform.runLater(() -> saveNoteBtn.setText("💾 保存"));
            }).start();
        } catch (SQLException e) {
            showError("保存笔记失败: " + e.getMessage());
        }
    }

    // ========== 进度 ==========

    private void refreshProgress() {
        try {
            UserProgress p = questionService.getProgress();
            progressLabel.setText(String.format("进度: %d/%d (%.0f%%)",
                    p.getMasteredCount(), p.getTotalQuestions(), p.getMasteredPercent()));
            todayLabel.setText("今日: " + p.getTodayViewed() + " 题");
        } catch (SQLException ignored) {
        }
    }

    // ========== AI 问答 ==========

    private void loadAiConfig() {
        Properties props = new Properties();
        File configDir = new File(System.getProperty("user.home"), ".baguawen");
        File configFile = new File(configDir, "ai-config.properties");
        if (configFile.exists()) {
            try (FileInputStream fis = new FileInputStream(configFile)) {
                props.load(fis);
                doubaoService.setApiKey(props.getProperty("api_key", ""));
                doubaoService.setModelId(props.getProperty("model_id", ""));
                String url = props.getProperty("api_url", "");
                if (!url.isEmpty()) {
                    doubaoService.setApiUrl(url);
                }
            } catch (IOException ignored) {
            }
        }
    }

    private void saveAiConfig() {
        Properties props = new Properties();
        props.setProperty("api_key", doubaoService.getApiKey() != null ? doubaoService.getApiKey() : "");
        props.setProperty("model_id", doubaoService.getModelId() != null ? doubaoService.getModelId() : "");
        props.setProperty("api_url", doubaoService.getApiUrl() != null ? doubaoService.getApiUrl() : "");
        File configDir = new File(System.getProperty("user.home"), ".baguawen");
        configDir.mkdirs();
        File configFile = new File(configDir, "ai-config.properties");
        try (FileOutputStream fos = new FileOutputStream(configFile)) {
            props.store(fos, "豆包 AI 配置");
        } catch (IOException ignored) {
        }
    }

    @FXML
    private void onAiSettings() {
        Stage stage = new Stage();
        stage.setTitle("豆包 AI 设置");
        stage.initModality(Modality.APPLICATION_MODAL);
        stage.initOwner(aiSettingsBtn.getScene().getWindow());

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(12);
        grid.setPadding(new javafx.geometry.Insets(20, 20, 20, 20));

        Label header = new Label("配置火山引擎 ARK API\n获取地址: https://console.volcengine.com/ark");
        header.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
        grid.add(header, 0, 0, 2, 1);

        String apiKey = doubaoService.getApiKey() != null ? doubaoService.getApiKey() : "";
        String modelId = doubaoService.getModelId() != null ? doubaoService.getModelId() : "";
        String apiUrl = doubaoService.getApiUrl() != null ? doubaoService.getApiUrl() : "";

        TextField apiKeyField = new TextField(apiKey);
        apiKeyField.setPromptText("Bearer token");
        apiKeyField.setPrefWidth(350);

        TextField modelIdField = new TextField(modelId);
        modelIdField.setPromptText("ep-xxxxxx (推理接入点 ID)");
        modelIdField.setPrefWidth(350);

        TextField apiUrlField = new TextField(apiUrl);
        apiUrlField.setPrefWidth(350);

        grid.add(new Label("API Key:"), 0, 1);
        grid.add(apiKeyField, 1, 1);
        grid.add(new Label("模型 ID:"), 0, 2);
        grid.add(modelIdField, 1, 2);
        grid.add(new Label("API 地址:"), 0, 3);
        grid.add(apiUrlField, 1, 3);

        Button saveBtn = new Button("保存");
        saveBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 8 24; -fx-background-radius: 6;");
        Button cancelBtn = new Button("取消");
        cancelBtn.setStyle("-fx-padding: 8 24; -fx-background-radius: 6;");
        HBox btnBox = new HBox(10, saveBtn, cancelBtn);
        btnBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
        btnBox.setPadding(new javafx.geometry.Insets(10, 0, 0, 0));
        grid.add(btnBox, 1, 4);

        saveBtn.setOnAction(e -> {
            doubaoService.setApiKey(apiKeyField.getText().trim());
            doubaoService.setModelId(modelIdField.getText().trim());
            doubaoService.setApiUrl(apiUrlField.getText().trim());
            saveAiConfig();
            stage.close();
        });
        cancelBtn.setOnAction(e -> stage.close());

        Scene scene = new Scene(grid, 500, 280);
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    @FXML
    private void onAiAsk() {
        String question = aiInputField.getText().trim();
        if (question.isEmpty()) return;

        if (!doubaoService.isConfigured()) {
            showError("请先点击 ⚙ 设置 配置豆包 API");
            return;
        }

        // 添加用户消息到历史
        chatHistory.add(new String[]{"user", question});
        aiInputField.clear();
        refreshAiChatView();

        // 构建上下文
        String context = "";
        if (currentQuestion != null) {
            context = "题目: " + currentQuestion.getTitle() + "\n内容: " + currentQuestion.getContent();
        }

        // 禁用发送按钮
        aiSendBtn.setDisable(true);
        aiSendBtn.setText("思考中...");

        // 异步调用 AI
        final String ctx = context;
        new Thread(() -> {
            try {
                String answer = doubaoService.ask(question, ctx);
                Platform.runLater(() -> {
                    chatHistory.add(new String[]{"assistant", answer});
                    refreshAiChatView();
                    aiSendBtn.setDisable(false);
                    aiSendBtn.setText("发送");
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    chatHistory.add(new String[]{"assistant", "❌ 错误: " + e.getMessage()});
                    refreshAiChatView();
                    aiSendBtn.setDisable(false);
                    aiSendBtn.setText("发送");
                });
            }
        }).start();
    }

    private void refreshAiChatView() {
        StringBuilder html = new StringBuilder();
        html.append("""
            <html><head><style>
            body { font-family: "Microsoft YaHei", sans-serif; font-size: 13px; margin: 0; padding: 8px; background: transparent; }
            .msg { margin: 8px 0; padding: 10px 14px; border-radius: 12px; max-width: 90%; word-wrap: break-word; }
            .user { background: rgba(79,70,229,0.7); color: white; margin-left: auto; text-align: right; }
            .assistant { background: rgba(255,255,255,0.6); color: #1a1a2e; border: 1px solid rgba(255,255,255,0.4); }
            .hint { color: rgba(0,0,0,0.4); text-align: center; padding: 20px; font-size: 12px; }
            pre { background: rgba(0,0,0,0.3); color: #f8f8f2; padding: 10px; border-radius: 6px; overflow-x: auto; }
            code { background: rgba(0,0,0,0.1); padding: 1px 4px; border-radius: 3px; font-size: 12px; }
            pre code { background: none; padding: 0; }
            </style></head><body>
            """);

        if (chatHistory.isEmpty()) {
            html.append("<div class='hint'>选择题目后，可以向 AI 提问相关问题<br>例如：「这道题的考点是什么？」「能举个例子吗？」</div>");
        } else {
            for (String[] msg : chatHistory) {
                String role = msg[0];
                String content = msg[1];
                // 简单 Markdown 转 HTML
                content = escapeHtml(content);
                content = content.replaceAll("`([^`]+)`", "<code>$1</code>");
                content = content.replaceAll("\\*\\*(.+?)\\*\\*", "<strong>$1</strong>");
                content = content.replaceAll("\n", "<br>");
                String cssClass = "user".equals(role) ? "user" : "assistant";
                html.append("<div class='msg ").append(cssClass).append("'>").append(content).append("</div>");
            }
        }

        html.append("</body></html>");
        aiChatWebView.getEngine().loadContent(html.toString());
        // 滚动到底部
        aiChatWebView.getEngine().getLoadWorker().stateProperty().addListener((obs, old, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                aiChatWebView.getEngine().executeScript("window.scrollTo(0, document.body.scrollHeight)");
            }
        });
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    // ========== 工具方法 ==========

    // ========== 返回 ==========

    @FXML
    private void onBack() {
        questionList.getSelectionModel().clearSelection();
    }

    private void resetDetailPanel() {
        currentQuestion = null;

        backBtn.setVisible(false);
        backBtn.setManaged(false);
        detailTitle.setText("选择一道题目开始学习");
        detailCategory.setText("");
        detailDifficulty.setText("");
        detailViewCount.setText("");
        detailContent.setText("");

        masteredBtn.setText("✅ 已掌握");
        favoriteBtn.setText("⭐ 收藏");
        masteredBtn.setDisable(true);
        favoriteBtn.setDisable(true);

        answerVisible = false;
        toggleAnswerBtn.setText("显示答案");
        answerWebView.setVisible(false);
        answerWebView.setManaged(false);

        noteBox.setVisible(false);
        noteBox.setManaged(false);
        noteTextArea.clear();
    }

    // ========== 退出登录 ==========

    @FXML
    private void onLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "确定退出登录？", ButtonType.YES, ButtonType.NO);
        alert.setHeaderText(null);
        alert.showAndWait().ifPresent(result -> {
            if (result == ButtonType.YES) {
                Stage stage = (Stage) searchField.getScene().getWindow();
                stage.close();
                // 重新打开登录窗口
                try {
                    new App().start(new Stage());
                } catch (Exception e) {
                    showError("重启失败: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void onClearChat() {
        chatHistory.clear();
        refreshAiChatView();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        alert.setHeaderText(null);
        alert.showAndWait();
    }

    /**
     * 题目列表自定义 Cell
     */
    private static class QuestionListCell extends ListCell<Question> {
        @Override
        protected void updateItem(Question item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
            } else {
                // 标题
                Label title = new Label(item.getTitle());
                title.setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-text-fill: #1a1a2e;");
                title.setWrapText(true);

                // 难度标签
                String diffText = item.getDifficultyDisplay();
                String diffColor = switch (item.getDifficulty()) {
                    case "easy" -> "#10b981";
                    case "hard" -> "#ef4444";
                    default -> "#f59e0b";
                };
                Label diff = new Label(diffText);
                diff.setStyle("-fx-text-fill: " + diffColor + "; -fx-font-size: 10.5px; -fx-font-weight: bold;");

                // 分类
                Label cat = new Label(item.getCategoryName() != null ? item.getCategoryName() : "");
                cat.setStyle("-fx-text-fill: #6b7280; -fx-font-size: 10.5px;");

                // 浏览量
                Label views = new Label("👁 " + item.getViewCount());
                views.setStyle("-fx-text-fill: #9ca3af; -fx-font-size: 10.5px;");

                // 状态
                javafx.scene.layout.HBox badges = new javafx.scene.layout.HBox(4);
                badges.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
                if (item.isMastered()) {
                    Label m = new Label("✅");
                    m.setStyle("-fx-font-size: 11px;");
                    badges.getChildren().add(m);
                }
                if (item.isFavorite()) {
                    Label f = new Label("⭐");
                    f.setStyle("-fx-font-size: 11px;");
                    badges.getChildren().add(f);
                }

                // 信息行
                javafx.scene.layout.HBox infoRow = new javafx.scene.layout.HBox(8, diff, cat, views);
                infoRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

                // 右侧状态
                javafx.scene.layout.Region spacer = new javafx.scene.layout.Region();
                javafx.scene.layout.HBox.setHgrow(spacer, javafx.scene.layout.Priority.ALWAYS);

                // 整体布局
                javafx.scene.layout.VBox content = new javafx.scene.layout.VBox(4, title, infoRow);
                content.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

                javafx.scene.layout.HBox row = new javafx.scene.layout.HBox(8, content, spacer, badges);
                row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);

                setGraphic(row);
                setText(null);
            }
        }
    }
}
