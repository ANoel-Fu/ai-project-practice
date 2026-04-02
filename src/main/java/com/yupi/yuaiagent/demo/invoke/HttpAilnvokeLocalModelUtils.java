package com.yupi.yuaiagent.demo.invoke;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.stereotype.Component;

/**
 * HTTP 调用本地 AI 模型工具类
 * 支持 Ollama、LM Studio 等本地大模型的 HTTP API 调用
 */
@Component
public class HttpAilnvokeLocalModelUtils {

    /**
     * 默认的本地模型服务地址
     */
    private static final String DEFAULT_BASE_URL = "http://localhost:11434";

    /**
     * 默认的模型名称
     */
    private static final String DEFAULT_MODEL = "qwen2.5-7b-instruct-1m";

    /**
     * 调用本地 AI 模型（使用默认配置）
     * 
     * @param userMessage 用户消息
     * @return AI 响应内容
     */
    public static String call(String userMessage) {
        return call(DEFAULT_BASE_URL, DEFAULT_MODEL, userMessage);
    }

    /**
     * 调用本地 AI 模型
     * 
     * @param baseUrl 本地模型服务地址
     * @param model 模型名称
     * @param userMessage 用户消息
     * @return AI 响应内容
     */
    public static String call(String baseUrl, String model, String userMessage) {
        return call(baseUrl, model, "You are a helpful assistant.", userMessage);
    }

    /**
     * 调用本地 AI 模型（可指定系统提示词）
     * 
     * @param baseUrl 本地模型服务地址
     * @param model 模型名称
     * @param systemPrompt 系统提示词
     * @param userMessage 用户消息
     * @return AI 响应内容
     */
    public static String call(String baseUrl, String model, String systemPrompt, String userMessage) {
        try {
            // 构建请求 URL
            String url = baseUrl + "/v1/chat/completions";

            // 构建请求 JSON 数据
            JSONObject requestJson = buildRequestJson(model, systemPrompt, userMessage);

            // 发送 POST 请求
            String result = HttpRequest.post(url)
                    .header("Content-Type", "application/json")
                    .body(requestJson.toString())
                    .execute()
                    .body();

            // 解析响应
            return parseResponse(result);
        } catch (Exception e) {
            throw new RuntimeException("调用本地 AI 模型失败：" + e.getMessage(), e);
        }
    }

    /**
     * 构建请求 JSON 对象
     * 
     * @param model 模型名称
     * @param systemPrompt 系统提示词
     * @param userMessage 用户消息
     * @return 请求 JSON 对象
     */
    private static JSONObject buildRequestJson(String model, String systemPrompt, String userMessage) {
        JSONObject requestJson = new JSONObject();
        
        // 设置模型
        requestJson.set("model", model);
        
        // 构建 messages 数组
        JSONObject[] messages = new JSONObject[]{
                buildMessage("system", systemPrompt),
                buildMessage("user", userMessage)
        };
        
        requestJson.set("messages", JSONUtil.createArray().set(messages));
        
        // 可选参数
        requestJson.set("stream", false);  // 不使用流式输出
        
        return requestJson;
    }

    /**
     * 构建单条消息对象
     * 
     * @param role 角色（system/user/assistant）
     * @param content 消息内容
     * @return 消息 JSON 对象
     */
    private static JSONObject buildMessage(String role, String content) {
        JSONObject message = new JSONObject();
        message.set("role", role);
        message.set("content", content);
        return message;
    }

    /**
     * 解析 HTTP 响应
     * 
     * @param responseBody HTTP 响应体
     * @return AI 响应内容
     */
    private static String parseResponse(String responseBody) {
        try {
            JSONObject responseJson = JSONUtil.parseObj(responseBody);
            
            // 检查是否有错误
            if (responseJson.containsKey("error")) {
                JSONObject error = responseJson.getJSONObject("error");
                String errorMessage = error.getStr("message", "未知错误");
                throw new RuntimeException("AI 服务返回错误：" + errorMessage);
            }
            
            // 提取choices 数组中的第一个结果的 content
            var choices = responseJson.getJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                throw new RuntimeException("AI 响应中未找到 choices");
            }
            
            JSONObject firstChoice = choices.getJSONObject(0);
            JSONObject message = firstChoice.getJSONObject("message");
            
            if (message == null) {
                throw new RuntimeException("AI 响应中未找到 message");
            }
            
            String content = message.getStr("content");
            return content != null ? content : "";
            
        } catch (Exception e) {
            throw new RuntimeException("解析 AI 响应失败：" + e.getMessage(), e);
        }
    }

    /**
     * 测试连接是否可用
     * 
     * @param baseUrl 本地模型服务地址
     * @return true-可用，false-不可用
     */
    public static boolean isAvailable(String baseUrl) {
        try {
            String testUrl = baseUrl + "/api/tags";
            String response = HttpRequest.get(testUrl)
                    .timeout(3000)  // 3 秒超时
                    .execute()
                    .body();
            return response != null && !response.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }
}