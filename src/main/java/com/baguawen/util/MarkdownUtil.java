package com.baguawen.util;

/**
 * Markdown 转 HTML 工具（轻量实现，不依赖第三方库）
 * 后续可替换为 flexmark-java 等完整实现
 */
public class MarkdownUtil {

    /**
     * 将 Markdown 文本转为 HTML
     */
    public static String toHtml(String markdown) {
        if (markdown == null || markdown.isEmpty()) {
            return "";
        }

        String html = markdown;

        // 代码块 ```...```
        html = html.replaceAll("```(\\w*)\\n([\\s\\S]*?)```",
                "<pre><code class=\"language-$1\">$2</code></pre>");

        // 行内代码 `...`
        html = html.replaceAll("`([^`]+)`", "<code>$1</code>");

        // 标题 ### -> <h3> 等
        html = html.replaceAll("(?m)^######\\s+(.+)$", "<h6>$1</h6>");
        html = html.replaceAll("(?m)^#####\\s+(.+)$", "<h5>$1</h5>");
        html = html.replaceAll("(?m)^####\\s+(.+)$", "<h4>$1</h4>");
        html = html.replaceAll("(?m)^###\\s+(.+)$", "<h3>$1</h3>");
        html = html.replaceAll("(?m)^##\\s+(.+)$", "<h2>$1</h2>");
        html = html.replaceAll("(?m)^#\\s+(.+)$", "<h1>$1</h1>");

        // 加粗 **...**
        html = html.replaceAll("\\*\\*(.+?)\\*\\*", "<strong>$1</strong>");
        // 斜体 *...*
        html = html.replaceAll("\\*(.+?)\\*", "<em>$1</em>");

        // 无序列表
        html = html.replaceAll("(?m)^[-*]\\s+(.+)$", "<li>$1</li>");
        html = html.replaceAll("(<li>.*</li>\\n?)+", "<ul>$0</ul>");

        // 有序列表 1. 2. 3.
        html = html.replaceAll("(?m)^\\d+\\.\\s+(.+)$", "<li>$1</li>");

        // 分割线 ---
        html = html.replaceAll("(?m)^---+$", "<hr>");

        // 换行：连续两个空格 + 换行，或两个换行
        html = html.replaceAll("(?m)  $", "<br>");
        html = html.replaceAll("\n\n", "</p><p>");
        html = html.replaceAll("\n", "<br>");

        // 包裹在 <p> 中
        html = "<p>" + html + "</p>";

        return html;
    }

    /**
     * 生成包含样式的完整 HTML 页面
     */
    public static String toFullHtml(String markdown) {
        String body = toHtml(markdown);
        return """
            <!DOCTYPE html>
            <html>
            <head>
            <meta charset="UTF-8">
            <style>
                body {
                    font-family: "Microsoft YaHei", "PingFang SC", sans-serif;
                    font-size: 14px;
                    line-height: 1.8;
                    color: #1a1a2e;
                    padding: 10px 15px;
                    background: transparent;
                }
                h1, h2, h3, h4 { color: #1a1a2e; margin: 16px 0 8px; }
                h1 { font-size: 22px; border-bottom: 2px solid rgba(79,70,229,0.4); padding-bottom: 6px; }
                h2 { font-size: 18px; }
                h3 { font-size: 16px; color: #4f46e5; }
                code {
                    background: rgba(0,0,0,0.08);
                    padding: 2px 6px;
                    border-radius: 3px;
                    font-family: "JetBrains Mono", "Consolas", monospace;
                    font-size: 13px;
                    color: #ef4444;
                }
                pre {
                    background: #1e1e1e;
                    color: #d4d4d4;
                    padding: 14px;
                    border-radius: 8px;
                    overflow-x: auto;
                    line-height: 1.5;
                }
                pre code {
                    background: none;
                    color: inherit;
                    padding: 0;
                    font-size: 13px;
                }
                ul, ol { padding-left: 24px; }
                li { margin: 4px 0; }
                hr { border: none; border-top: 1px solid rgba(0,0,0,0.1); margin: 16px 0; }
                strong { color: #ef4444; }
                p { margin: 8px 0; }
            </style>
            </head>
            <body>%s</body>
            </html>
            """.formatted(body);
    }
}
