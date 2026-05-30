package com.baguawen.service;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import javax.net.ssl.*;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;

/**
 * 豆包 AI 问答服务（火山引擎 ARK 平台）
 * API 兼容 OpenAI 格式
 */
public class DoubaoService {

    private static final String DEFAULT_API_URL = "https://ark.cn-beijing.volces.com/api/v3/chat/completions";

    private String apiUrl;
    private String apiKey;
    private String modelId;

    public DoubaoService() {
        this.apiUrl = DEFAULT_API_URL;
        this.apiKey = "";
        this.modelId = "";
    }

    public void setApiUrl(String apiUrl) {
        if (apiUrl != null && !apiUrl.isEmpty() && !apiUrl.endsWith("/chat/completions")) {
            apiUrl = apiUrl.replaceAll("/+$", "") + "/chat/completions";
        }
        this.apiUrl = apiUrl;
    }

    public String getApiUrl() {
        return apiUrl;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setModelId(String modelId) {
        this.modelId = modelId;
    }

    public String getModelId() {
        return modelId;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty() && modelId != null && !modelId.isEmpty();
    }

    /**
     * 创建支持 TLS 1.2/1.3 的 SSL 上下文
     */
    private static SSLContext createSSLContext() throws Exception {
        SSLContext ctx = SSLContext.getInstance("TLSv1.2");
        ctx.init(null, new TrustManager[]{new X509TrustManager() {
            public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
            public void checkClientTrusted(X509Certificate[] certs, String authType) {}
            public void checkServerTrusted(X509Certificate[] certs, String authType) {}
        }}, new SecureRandom());
        return ctx;
    }

    /**
     * 向豆包 AI 发送问题并获取回答
     */
    public String ask(String question, String context) throws IOException {
        if (!isConfigured()) {
            throw new IOException("请先配置豆包 API（点击设置按钮）");
        }

        try {
            URL url = new URL(apiUrl);
            HttpsURLConnection conn = (HttpsURLConnection) url.openConnection();

            // 配置 SSL
            SSLContext sslCtx = createSSLContext();
            conn.setSSLSocketFactory(sslCtx.getSocketFactory());
            conn.setHostnameVerifier((hostname, session) -> true);

            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            conn.setRequestProperty("Authorization", "Bearer " + apiKey);
            conn.setDoOutput(true);
            conn.setConnectTimeout(30000);
            conn.setReadTimeout(60000);

            // 构建请求体
            JsonObject body = new JsonObject();
            body.addProperty("model", modelId);

            JsonArray messages = new JsonArray();

            JsonObject systemMsg = new JsonObject();
            systemMsg.addProperty("role", "system");
            systemMsg.addProperty("content",
                    "你是一位专业的 Java 面试辅导助手。请用简洁、准确的中文回答用户关于 Java 面试八股文的问题。" +
                    "如果提供了题目上下文，请结合题目来回答。回答时适当使用 Markdown 格式。");
            messages.add(systemMsg);

            JsonObject userMsg = new JsonObject();
            userMsg.addProperty("role", "user");
            StringBuilder userContent = new StringBuilder();
            if (context != null && !context.isEmpty()) {
                userContent.append("【当前题目】\n").append(context).append("\n\n");
            }
            userContent.append("【我的问题】\n").append(question);
            userMsg.addProperty("content", userContent.toString());
            messages.add(userMsg);

            body.add("messages", messages);
            body.addProperty("temperature", 0.7);
            body.addProperty("max_tokens", 2048);

            // 发送请求
            try (OutputStream os = conn.getOutputStream()) {
                os.write(body.toString().getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            InputStream is = (code >= 200 && code < 300) ? conn.getInputStream() : conn.getErrorStream();

            StringBuilder response = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
            }

            if (code != 200) {
                throw new IOException("API 请求失败 (" + code + "): " + response.toString());
            }

            // 解析响应
            JsonObject json = JsonParser.parseString(response.toString()).getAsJsonObject();
            JsonArray choices = json.getAsJsonArray("choices");
            if (choices == null || choices.isEmpty()) {
                throw new IOException("API 返回为空");
            }

            return choices.get(0).getAsJsonObject()
                    .getAsJsonObject("message")
                    .get("content").getAsString();

        } catch (Exception e) {
            if (e instanceof IOException) throw (IOException) e;
            throw new IOException("请求失败: " + e.getMessage(), e);
        }
    }
}
