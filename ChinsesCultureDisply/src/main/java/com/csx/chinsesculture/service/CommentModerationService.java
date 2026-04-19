package com.csx.chinsesculture.service;

import com.csx.chinsesculture.config.OllamaConfig;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentModerationService {
    
    private final OllamaConfig ollamaConfig;
    
    private HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();
    
    // 快速本地敏感词检测（无需调用AI）
    private static final Pattern[] LOCAL_SENSITIVE_PATTERNS = {
        Pattern.compile("(fuck|shit|damn|bitch|asshole|bastard)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(傻逼|傻b|煞笔|sb|草泥马|尼玛|你妈|他妈的|滚蛋|王八|去死|脑残|智障)", Pattern.CASE_INSENSITIVE),
        Pattern.compile("(赌博|色情|毒品|枪支|暴力|恐怖|诈骗|传销)", Pattern.CASE_INSENSITIVE)
    };
    
    /**
     * 审核评论内容（用于提交评论时）
     * @return null表示本地检测通过（需要AI审核），返回违规原因表示直接拒绝
     */
    public String moderateQuick(String content) {
        if (content == null || content.trim().isEmpty()) {
            return "评论内容不能为空";
        }
        
        String trimmed = content.trim();
        
        // 1. 长度检查
        if (trimmed.length() > 500) {
            return "评论内容过长，请控制在500字以内";
        }
        
        // 2. 本地敏感词快速检测 - 如果命中直接拒绝
        for (Pattern pattern : LOCAL_SENSITIVE_PATTERNS) {
            if (pattern.matcher(trimmed).find()) {
                return "评论内容包含敏感词，请修改后重试";
            }
        }
        
        // 本地检测通过，需要AI进一步审核
        return null;
    }
    
    /**
     * 深度审核评论内容（返回AI审核结果）
     * @return ModerationResult 包含aiFlagged和aiResult
     */
    public ModerationResult moderateWithAIResult(String content) {
        ModerationResult result = new ModerationResult();
        result.setAiFlagged(false);
        
        if (content == null || content.trim().isEmpty()) {
            result.setAiFlagged(true);
            result.setAiResult("评论内容不能为空");
            return result;
        }
        
        String trimmed = content.trim();
        
        // 1. 长度检查
        if (trimmed.length() > 500) {
            result.setAiFlagged(true);
            result.setAiResult("评论内容过长，请控制在500字以内");
            return result;
        }
        
        // 2. 本地敏感词检测
        for (Pattern pattern : LOCAL_SENSITIVE_PATTERNS) {
            if (pattern.matcher(trimmed).find()) {
                result.setAiFlagged(true);
                result.setAiResult("包含敏感词");
                return result;
            }
        }
        
        // 3. 调用AI进行深度审核
        try {
            String aiResult = moderateWithAI(trimmed);
            if (aiResult != null) {
                result.setAiFlagged(true);
                result.setAiResult(aiResult);
            } else {
                result.setAiFlagged(false);
                result.setAiResult("AI审核通过");
            }
        } catch (Exception e) {
            log.error("AI审核失败: {}", e.getMessage());
            // AI失败时标记为待人工审核
            result.setAiFlagged(true);
            result.setAiResult("AI审核服务不可用，建议人工审核");
        }
        
        return result;
    }
    
    /**
     * 兼容旧方法
     */
    public String moderate(String content) {
        return moderateQuick(content);
    }
    
    @Data
    public static class ModerationResult {
        private boolean aiFlagged;
        private String aiResult;
    }
    
    private String moderateWithAI(String content) {
        try {
            String prompt = "你是一个内容审核助手。请判断以下评论是否包含违规内容（广告、虚假信息、人身攻击、侮辱性语言、政治敏感等）并且评论内容必须与非遗文化有关。\n\n评论内容：\n" + content + "\n\n请只回复以下格式之一：\n1. 如果评论合规：回复\"合规\"\n2. 如果评论违规：回复\"违规:具体原因\"（如：违规:包含广告推销）\n\n回复：";
            
            String url = ollamaConfig.getBaseUrl() + "/api/generate";
            String jsonBody = String.format(
                "{\"model\":\"%s\",\"prompt\":\"%s\",\"stream\":false,\"temperature\":0.1}",
                escapeJson(ollamaConfig.getModel()),
                escapeJson(prompt)
            );
            
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody))
                    .build();
            
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            
            if (response.statusCode() == 200) {
                String respBody = response.body();
                // 提取AI回复
                int start = respBody.indexOf("\"response\":\"") + 11;
                int end = respBody.indexOf("\"", start);
                if (start > 10 && end > start) {
                    String aiResponse = respBody.substring(start, end).trim();
                    
                    if (aiResponse.startsWith("违规:")) {
                        return aiResponse.substring(3);
                    } else if (aiResponse.contains("违规") || aiResponse.contains("不合规")) {
                        return "内容可能存在违规风险，请修改后重试";
                    }
                }
            }
            
            return null; // 通过审核
            
        } catch (Exception e) {
            log.error("AI审核异常: {}", e.getMessage());
            return null; // 出错时默认通过
        }
    }
    
    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\\", "\\\\")
                  .replace("\"", "\\\"")
                  .replace("\n", "\\n")
                  .replace("\r", "\\r")
                  .replace("\t", "\\t");
    }
}
