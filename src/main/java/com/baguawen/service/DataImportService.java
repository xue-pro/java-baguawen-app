package com.baguawen.service;

import com.baguawen.dao.CategoryDao;
import com.baguawen.dao.QuestionDao;
import com.baguawen.model.Category;
import com.baguawen.model.Question;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * 数据导入服务 —— 从 classpath 下的 JSON 文件导入预置题库
 */
public class DataImportService {

    private final CategoryDao categoryDao = new CategoryDao();
    private final QuestionDao questionDao = new QuestionDao();
    private final Gson gson = new Gson();

    /**
     * 导入预置题库（仅在数据库为空时执行）
     */
    public void importPresetDataIfNeeded() throws SQLException {
        if (questionDao.count() > 0) {
            return; // 已有数据，跳过
        }

        // 读取 JSON
        Type type = new TypeToken<Map<String, List<JsonQuestion>>>() {}.getType();
        Map<String, List<JsonQuestion>> data;
        try (InputStreamReader reader = new InputStreamReader(
                getClass().getResourceAsStream("/data/questions.json"), StandardCharsets.UTF_8)) {
            data = gson.fromJson(reader, type);
        } catch (Exception e) {
            System.err.println("加载预置题库失败: " + e.getMessage());
            return;
        }

        if (data == null) return;

        // 按分类导入
        for (Map.Entry<String, List<JsonQuestion>> entry : data.entrySet()) {
            String categoryName = entry.getKey();
            List<JsonQuestion> questions = entry.getValue();

            // 确保分类存在
            Category cat = new Category();
            cat.setName(categoryName);
            cat.setDescription(getCategoryDescription(categoryName));
            cat.setIcon(getCategoryIcon(categoryName));
            categoryDao.insertIfNotExists(cat);

            // 查询分类 ID
            List<Category> all = categoryDao.findAll();
            int catId = all.stream()
                    .filter(c -> c.getName().equals(categoryName))
                    .findFirst()
                    .map(Category::getId)
                    .orElse(-1);

            if (catId == -1) continue;

            // 插入题目
            for (JsonQuestion jq : questions) {
                Question q = new Question();
                q.setCategoryId(catId);
                q.setTitle(jq.title);
                q.setContent(jq.content != null ? jq.content : "");
                q.setAnswer(jq.answer);
                q.setDifficulty(jq.difficulty != null ? jq.difficulty : "medium");
                q.setTags(jq.tags != null ? jq.tags : "");
                questionDao.insert(q);
            }
        }

        System.out.println("预置题库导入完成，共 " + questionDao.count() + " 道题");
    }

    private String getCategoryDescription(String name) {
        return switch (name) {
            case "Java基础" -> "Java语言核心基础知识";
            case "JVM" -> "Java虚拟机原理与调优";
            case "并发编程" -> "多线程、锁、并发工具";
            case "集合框架" -> "Java集合体系源码与使用";
            case "Spring" -> "Spring / Spring Boot 框架";
            case "MySQL" -> "MySQL数据库原理与优化";
            case "Redis" -> "Redis缓存与数据结构";
            case "计算机网络" -> "TCP/IP、HTTP等网络协议";
            case "操作系统" -> "进程、线程、内存管理";
            case "设计模式" -> "常用设计模式与实践";
            default -> "";
        };
    }

    private String getCategoryIcon(String name) {
        return switch (name) {
            case "Java基础" -> "☕";
            case "JVM" -> "⚙️";
            case "并发编程" -> "🔀";
            case "集合框架" -> "📦";
            case "Spring" -> "🌱";
            case "MySQL" -> "🐬";
            case "Redis" -> "🔴";
            case "计算机网络" -> "🌐";
            case "操作系统" -> "💻";
            case "设计模式" -> "🏗️";
            default -> "📄";
        };
    }

    /**
     * JSON 反序列化用的内部类
     */
    private static class JsonQuestion {
        String title;
        String content;
        String answer;
        String difficulty;
        String tags;
    }
}
