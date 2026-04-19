// AiChatService.java
package com.csx.chinsesculture.service;

import com.csx.chinsesculture.config.OllamaConfig;
import com.csx.chinsesculture.entity.ChatResponse;
import com.csx.chinsesculture.entity.HeritageItem;
import com.csx.chinsesculture.entity.Province;
import com.csx.chinsesculture.mapper.HeritageItemMapper;
import com.csx.chinsesculture.mapper.ProvinceMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiChatService {

    private final OllamaConfig ollamaConfig;
    private final DeepSeekConfig deepSeekConfig;
    private final HeritageItemMapper heritageItemMapper;
    private final ProvinceMapper provinceMapper;

    private RestTemplate createRestTemplate() {
        RestTemplate restTemplate = new RestTemplate();
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(30000);
        factory.setReadTimeout(120000);
        restTemplate.setRequestFactory(factory);
        return restTemplate;
    }

    private final RestTemplate restTemplate = createRestTemplate();

    public ChatResponse chat(String message) {
        return chat(message, null, null);
    }

    public ChatResponse chat(String message, Integer heritageId, String heritageName) {
        log.info("AI chat request: {}", message);

        ChatResponse response = new ChatResponse();

        try {
            
            HeritageItem heritage = null;
            List<HeritageItem> relatedHeritage = new ArrayList<>();

            // 如果指定了非遗ID，优先获取该非遗详情
            if (heritageId != null) {
                heritage = heritageItemMapper.selectDetailById(heritageId);
                if (heritage != null) {
                    Province province = provinceMapper.selectByCode(
                        heritage.getProvince() != null ? heritage.getProvince().getProvinceCode() : null);
                    heritage.setProvince(province);
                    relatedHeritage.add(heritage);
                }
            }

            // 如果没有找到指定非遗，检索相关非遗
            if (relatedHeritage.isEmpty()) {
                relatedHeritage = searchRelatedHeritage(message);
            }

            List<ChatResponse.HeritageReference> references = convertToReferences(relatedHeritage, message);
            log.info("Found {} related items", relatedHeritage.size());

            // 2. 构建提示词（包含数据库中的非遗信息）
            String prompt = buildPrompt(message, relatedHeritage, heritage, heritageName);

            // 3. 先尝试调用 Ollama，失败则切换到 DeepSeek
            
            String answer = callWithFallback(prompt);

            response.setAnswer(answer);
            response.setReferences(references);
            response.setSuccess(true);
            

        } catch (Exception e) {
            log.error("AI chat error: {}", e.getMessage());
            response.setSuccess(false);
            response.setError("抱歉，AI服务暂时不可用: " + e.getMessage());
        }

        return response;
    }

    
    private String callWithFallback(String prompt) {
        // 先尝试 Ollama
        try {
            log.info("尝试调用 Ollama (本地模型)...");
            return callOllama(prompt);
        } catch (Exception e) {
            log.warn("Ollama failed: {}, switching to DeepSeek", e.getMessage());
        }

        // Ollama 失败，使用 DeepSeek
        try {
            log.info("调用 DeepSeek API...");
            return callDeepSeek(prompt);
        } catch (Exception e) {
            log.error("DeepSeek also failed: {}", e.getMessage());
            throw new RuntimeException("所有AI服务均不可用: " + e.getMessage());
        }
    }

    private List<HeritageItem> searchRelatedHeritage(String query) {
        // 使用 SQL 直接查询匹配的项目，避免全量加载
        Map<Integer, Province> provinceMap = buildProvinceMap();
        
        // 提取关键词：省份名、级别、类别
        String lowerQuery = query.toLowerCase();
        
        // 首先尝试从省份表中查找匹配的省份
        String matchedProvinceName = null;
        for (Province p : provinceMap.values()) {
            String pName = p.getProvinceName().toLowerCase();
            String pAlias = p.getAliasName() != null ? p.getAliasName().toLowerCase() : "";
            if (lowerQuery.contains(pName) || pName.contains(lowerQuery) 
                || (pAlias.length() > 0 && lowerQuery.contains(pAlias))) {
                matchedProvinceName = p.getProvinceName();
                break;
            }
        }
        
        // 判断是否是通用问题（如"你是谁"）
        String[] genericQuestions = {"你是谁", "你是", "介绍下自己", "介绍一下自己", "who are you", "what are you"};
        for (String q : genericQuestions) {
            if (lowerQuery.contains(q.toLowerCase())) {
                // 返回一个代表性项目用于上下文
                return getRepresentativeItems(provinceMap);
            }
        }
        
        // 提取关键词
        String[] queryWords = lowerQuery.split("[\\s,.!?，。！？、]+");
        List<String> keywords = new ArrayList<>();
        for (String word : queryWords) {
            if (word.length() >= 2) { // 至少2个字符
                keywords.add(word);
            }
        }
        
        // 如果没有有效关键词，返回代表性项目
        if (keywords.isEmpty() && matchedProvinceName == null) {
            return getRepresentativeItems(provinceMap);
        }
        
        // 获取所有非遗进行匹配
        List<HeritageItem> allHeritage = heritageItemMapper.selectAll();
        List<Map.Entry<HeritageItem, Integer>> scored = new ArrayList<>();
        
        for (HeritageItem item : allHeritage) {
            Province province = provinceMap.get(item.getProvinceId());
            String name = item.getName() != null ? item.getName().toLowerCase() : "";
            String category = item.getCategory() != null ? item.getCategory().toLowerCase() : "";
            String level = item.getLevel() != null ? item.getLevel().toLowerCase() : "";
            String area = item.getDeclarationArea() != null ? item.getDeclarationArea().toLowerCase() : "";
            String provinceName = province != null ? province.getProvinceName().toLowerCase() : "";
            String desc = item.getDescription() != null ? item.getDescription().toLowerCase() : "";

            int score = 0;
            for (String keyword : keywords) {
                // 项目名称精确匹配得最高分
                if (name.contains(keyword)) {
                    score += 10;
                    if (name.startsWith(keyword)) {
                        score += 5;
                    }
                }
                // 省份/地区匹配（优先）
                if (matchedProvinceName != null) {
                    String pName = provinceName.toLowerCase();
                    String pAlias = province != null && province.getAliasName() != null 
                        ? province.getAliasName().toLowerCase() : "";
                    if (pName.contains(matchedProvinceName.toLowerCase()) 
                        || (pAlias.length() > 0 && pAlias.contains(matchedProvinceName.toLowerCase()))) {
                        score += 8;
                    }
                    if (area.contains(matchedProvinceName.toLowerCase())) {
                        score += 6;
                    }
                }
                // 通用地区/省份关键词匹配
                if (area.contains(keyword) || provinceName.contains(keyword)) {
                    score += 6;
                }
                // 类别匹配
                if (category.contains(keyword)) {
                    score += 4;
                }
                // 级别匹配
                if (level.contains(keyword)) {
                    score += 3;
                }
                // 描述匹配
                if (desc.contains(keyword)) {
                    score += 2;
                }
            }
            
            // 额外检查：如果指定了省份，优先返回该省份的项目
            if (matchedProvinceName != null && score == 0) {
                Province p = provinceMap.get(item.getProvinceId());
                if (p != null && p.getProvinceName().equals(matchedProvinceName)) {
                    score = 3; // 给基础分数
                }
                if (area.toLowerCase().contains(matchedProvinceName.toLowerCase())) {
                    score = 3;
                }
            }

            if (score > 0) {
                item.setProvince(province);
                scored.add(new AbstractMap.SimpleEntry<>(item, score));
            }
        }

        // 按分数排序，返回前8个
        return scored.stream()
            .sorted((a, b) -> b.getValue().compareTo(a.getValue()))
            .limit(8)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
    
    /**
     * 获取代表性非遗项目
     */
    private List<HeritageItem> getRepresentativeItems(Map<Integer, Province> provinceMap) {
        List<HeritageItem> result = new ArrayList<>();
        List<HeritageItem> nationalLevel = heritageItemMapper.selectRandomNationalLevel();
        for (HeritageItem item : nationalLevel) {
            Province province = provinceMap.get(item.getProvinceId());
            item.setProvince(province);
            result.add(item);
        }
        return result;
    }

    private Map<Integer, Province> buildProvinceMap() {
        Map<Integer, Province> map = new HashMap<>();
        try {
            List<Province> provinces = provinceMapper.selectAll();
            for (Province p : provinces) {
                map.put(p.getId(), p);
            }
        } catch (Exception e) {
            log.warn("加载省份数据失败: {}", e.getMessage());
        }
        return map;
    }

    private List<ChatResponse.HeritageReference> convertToReferences(List<HeritageItem> items, String query) {
        return items.stream().map(item -> {
            ChatResponse.HeritageReference ref = new ChatResponse.HeritageReference();
            ref.setId(item.getId());
            ref.setName(item.getName());
            ref.setCategory(item.getCategory());
            ref.setLevel(item.getLevel());
            ref.setProvince(item.getProvince() != null ? item.getProvince().getProvinceName() : item.getDeclarationArea());
            ref.setMatchReason("与您的问题相关");
            return ref;
        }).collect(Collectors.toList());
    }

    private String buildPrompt(String userMessage, List<HeritageItem> relatedHeritage, HeritageItem heritage, String heritageName) {
        StringBuilder prompt = new StringBuilder();
        
        // 判断是否是通用问题
        String lowerMsg = userMessage.toLowerCase();
        boolean isGenericQuestion = lowerMsg.contains("你是谁") || lowerMsg.contains("介绍下自己") 
            || lowerMsg.contains("介绍一下自己") || lowerMsg.contains("who are you");
        
        // 身份设定（始终可用）
        if (isGenericQuestion) {
            prompt.append("【身份设定】你是一个专业的非遗文化知识问答助手，名叫\"非遗通\"。\n");
            prompt.append("你热情友好，热爱中国传统文化，尤其对非物质文化遗产有着丰富的知识储备。\n");
            prompt.append("你可以用亲切的语气介绍自己，并引导用户了解更多非遗知识。\n\n");
            
            // 添加代表性项目作为背景知识
            if (!relatedHeritage.isEmpty()) {
                prompt.append("【背景知识】以下是系统中的一些代表性国家级非遗项目：\n\n");
                for (int i = 0; i < Math.min(3, relatedHeritage.size()); i++) {
                    HeritageItem item = relatedHeritage.get(i);
                    prompt.append("- ").append(item.getName())
                          .append("（").append(item.getCategory()).append("）\n");
                }
                prompt.append("\n这些项目代表了中华民族优秀的传统文化。\n\n");
            }
            
            prompt.append("【用户问题】").append(userMessage).append("\n\n");
            prompt.append("请介绍一下自己，态度亲切友好，可以提及你是一个非遗知识助手。\n");
            return prompt.toString();
        }

        // 重要指示 - 针对非遗相关问题
        prompt.append("【重要指示】你是一个专业的非遗文化问答助手。如果用户询问的是非遗相关问题，请优先使用以下数据库信息回答。如果数据库中有相关信息，必须基于这些信息回答，禁止编造。\n\n");

        // 如果有指定的非遗项目，以传承人视角回答
        if (heritage != null) {
            String name = heritage.getName();
            String province = heritage.getProvince() != null ? heritage.getProvince().getProvinceName() : "";
            String category = heritage.getCategory() != null ? heritage.getCategory() : "";
            String level = heritage.getLevel() != null ? heritage.getLevel() : "";
            String area = heritage.getDeclarationArea() != null ? heritage.getDeclarationArea() : "";
            String protectUnit = heritage.getProtectUnit() != null ? heritage.getProtectUnit() : "";

            prompt.append("你是").append(name).append("的代表性传承人。\n");
            prompt.append("【项目基本信息】\n");
            prompt.append("- 项目名称：").append(name).append("\n");
            prompt.append("- 所属地区：").append(province.isEmpty() ? area : province).append("\n");
            prompt.append("- 项目级别：").append(level).append("\n");
            prompt.append("- 项目类别：").append(category).append("\n");
            if (!protectUnit.isEmpty()) {
                prompt.append("- 保护单位：").append(protectUnit).append("\n");
            }
            prompt.append("\n");

            if (heritage.getDescription() != null && !heritage.getDescription().isEmpty()) {
                prompt.append("【项目简介】\n").append(heritage.getDescription()).append("\n\n");
            }
            if (heritage.getHistory() != null && !heritage.getHistory().isEmpty()) {
                prompt.append("【历史渊源】\n").append(heritage.getHistory()).append("\n\n");
            }
            if (heritage.getInheritance() != null && !heritage.getInheritance().isEmpty()) {
                prompt.append("【传承情况】\n").append(heritage.getInheritance()).append("\n\n");
            }

            prompt.append("请以传承人的视角，用第一人称\"我\"来回答，态度亲切专业，可以分享你的亲身经历和感受。\n\n");
        } else {
            prompt.append("【数据库查询结果】\n");
            if (!relatedHeritage.isEmpty()) {
                prompt.append("以下是系统中与用户问题相关的非遗项目（共").append(relatedHeritage.size()).append("个）：\n\n");
                for (int i = 0; i < relatedHeritage.size(); i++) {
                    HeritageItem item = relatedHeritage.get(i);
                    String prov = item.getProvince() != null ? item.getProvince().getProvinceName() : (item.getDeclarationArea() != null ? item.getDeclarationArea() : "未知");

                    prompt.append("【项目").append(i + 1).append("】").append(item.getName()).append("\n");
                    prompt.append("- 级别：").append(item.getLevel() != null ? item.getLevel() : "未知").append("\n");
                    prompt.append("- 类别：").append(item.getCategory() != null ? item.getCategory() : "未知").append("\n");
                    prompt.append("- 地区：").append(prov).append("\n");
                    if (item.getDescription() != null && !item.getDescription().isEmpty()) {
                        String desc = item.getDescription().length() > 300
                            ? item.getDescription().substring(0, 300) + "..."
                            : item.getDescription();
                        prompt.append("- 简介：").append(desc).append("\n");
                    }
                    prompt.append("\n");
                }
            } else {
                prompt.append("当前数据库中没有找到完全匹配的项目，但以下是一些代表性非遗项目供参考：\n\n");
                // 添加代表性项目
                List<HeritageItem> sampleItems = heritageItemMapper.selectRandomNationalLevel();
                for (int i = 0; i < Math.min(3, sampleItems.size()); i++) {
                    HeritageItem item = sampleItems.get(i);
                    prompt.append("【项目").append(i + 1).append("】").append(item.getName()).append("\n");
                    prompt.append("- 级别：").append(item.getLevel()).append("\n");
                    prompt.append("- 类别：").append(item.getCategory()).append("\n\n");
                }
            }
        }

        prompt.append("【用户问题】").append(userMessage).append("\n\n");
        prompt.append("请根据以上【数据库查询结果】中的具体信息来回答，回答时可以引用数据库中的项目名称、地区、历史等具体信息。如果用户的问题与数据库中的非遗相关，请务必结合这些信息回答。\n");

        return prompt.toString();
    }

    private String callOllama(String prompt) {
        try {
            String baseUrl = ollamaConfig.getBaseUrl();
            String model = ollamaConfig.getModel();
            String url = baseUrl + "/api/generate";

            log.info("Calling Ollama: {}", url);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);
            requestBody.put("prompt", prompt);
            requestBody.put("stream", false);
            requestBody.put("temperature", 0.7);

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            Map<String, Object> response = restTemplate.postForObject(url, request, Map.class);

            if (response != null && response.get("response") != null) {
                String answer = response.get("response").toString();
                
                return answer;
            }

            log.warn("Response missing 'response' field");
            throw new RuntimeException("Ollama 响应格式异常");

        } catch (Exception e) {
            log.error("Ollama call failed: {}", e.getMessage());
            throw new RuntimeException("Ollama AI服务不可用: " + e.getMessage());
        }
    }

    
    private String callDeepSeek(String prompt) {
        try {
            String apiKey = deepSeekConfig.getApiKey();
            String baseUrl = deepSeekConfig.getBaseUrl();
            String model = deepSeekConfig.getModel();
            String url = baseUrl + "/chat/completions";

            log.info("Calling DeepSeek: {}", url);

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", model);

            // 将提示词作为 user 消息直接发送，不使用 system message 避免冲突
            List<Map<String, String>> messages = new ArrayList<>();
            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", prompt);
            messages.add(userMsg);

            requestBody.put("messages", messages);
            requestBody.put("stream", false);
            requestBody.put("temperature", 0.3); // 降低随机性，更稳定

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);

            
            Map<String, Object> response = restTemplate.postForObject(url, request, Map.class);

            if (response != null && response.get("choices") != null) {
                List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
                if (!choices.isEmpty()) {
                    Map<String, Object> choice = choices.get(0);
                    Map<String, Object> message = (Map<String, Object>) choice.get("message");
                    String answer = message.get("content").toString();
                    log.info("DeepSeek returned {} chars", answer.length());
                    return answer;
                }
            }

            log.warn("DeepSeek response format error");
            throw new RuntimeException("DeepSeek 响应格式异常");

        } catch (Exception e) {
            log.error("DeepSeek call failed: {}", e.getMessage());
            throw new RuntimeException("DeepSeek AI服务不可用: " + e.getMessage());
        }
    }

    @Data
    @org.springframework.boot.context.properties.ConfigurationProperties(prefix = "deepseek")
    @org.springframework.context.annotation.Configuration
    public static class DeepSeekConfig {
        private String apiKey;
        private String baseUrl = "https://api.deepseek.com";
        private String model = "deepseek-chat";
        private Integer timeout = 120;
    }
}
