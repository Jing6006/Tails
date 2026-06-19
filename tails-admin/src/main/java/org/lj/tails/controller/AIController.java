package org.lj.tails.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.lj.tails.pojo.Result;
import org.lj.tails.service.AttendanceService;
import org.lj.tails.service.ClassService;
import org.lj.tails.service.EmpService;
import org.lj.tails.service.StudentService;
import org.lj.tails.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * AI 智能助手控制器，负责接收前端提问、拼接业务上下文、调用大模型并缓存回答。
 */
@Slf4j
@RestController
@RequestMapping("/ai")
public class AIController {
    @Value("${ai.models.deepseek.api-key:}")
    private String apiKey;
    @Value("${ai.models.deepseek.api-url:https://api.deepseek.com/v1/chat/completions}")
    private String apiUrl;
    @Value("${ai.models.deepseek.model:deepseek-chat}")
    private String apiModel;

    // Redis 缓存 key 前缀
    private static final String AI_CACHE_PREFIX = "ai:answer:";
    // 缓存过期时间：1天
    private static final long CACHE_EXPIRE_HOURS = 24;

    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private EmpService empService;
    @Autowired
    private ClassService classService;
    @Autowired
    private StudentService studentService;
    @Autowired
    private AttendanceService attendanceService;
    @Autowired
    private RedisUtil redisUtil;

    /**
     * 生成问题的 MD5 作为缓存 key
     */
    private String generateCacheKey(String question) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] hash = md.digest(question.trim().toLowerCase().getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return AI_CACHE_PREFIX + hexString;
        } catch (Exception e) {
            log.error("生成 MD5 失败", e);
            return AI_CACHE_PREFIX + question.hashCode();
        }
    }

    /**
     * 判断是否为数据查询类问题，并返回对应的数据库查询结果
     */
    private String handleDataQuery(String question) {
        String normalizedQuestion = question.trim().toLowerCase();

        // 今日签到/打卡人数
        if (containsAny(normalizedQuestion, "今天签到", "今日签到", "今天打卡", "今日打卡", "签到多少人", "打卡多少人")) {
            Map<String, Object> todayStats = attendanceService.getTodayStats();
            int checkInCount = (Integer) todayStats.get("checkInCount");
            long totalStudents = (Long) todayStats.get("totalStudents");
            return String.format("📊 今日考勤数据\n\n✅ 已签到人数：%d 人\n👥 学员总数：%d 人\n📈 签到率：%.1f%%",
                    checkInCount, totalStudents,
                    totalStudents > 0 ? (checkInCount * 100.0 / totalStudents) : 0);
        }

        // 学员总数
        if (containsAny(normalizedQuestion, "多少学员", "学员总数", "学生总数", "多少学生", "学员人数", "学生人数")) {
            long studentCount = studentService.count();
            return String.format("👥 当前学员总数：%d 人", studentCount);
        }

        // 班级总数
        if (containsAny(normalizedQuestion, "多少班级", "班级总数", "班级数量", "几个班", "多少个班")) {
            long classCount = classService.count();
            return String.format("📚 当前班级总数：%d 个", classCount);
        }

        // 员工总数
        if (containsAny(normalizedQuestion, "多少员工", "员工总数", "员工数量", "教职工")) {
            long empCount = empService.count();
            return String.format("👨‍💼 当前员工总数：%d 人", empCount);
        }

        // 今日签退人数
        if (containsAny(normalizedQuestion, "今天签退", "今日签退", "签退多少人")) {
            Map<String, Object> todayStats = attendanceService.getTodayStats();
            int checkOutCount = (Integer) todayStats.get("checkOutCount");
            return String.format("🚪 今日签退人数：%d 人", checkOutCount);
        }

        return null; // 不是数据查询类问题
    }

    /**
     * 判断字符串是否包含任意一个关键词
     */
    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    @PostMapping("/ask")
    public Result askAI(@RequestBody(required = false) Map<String, String> params) {
        // 1. 参数校验
        if (params == null || !params.containsKey("question")) {
            return Result.error("请求参数错误，缺少 question");
        }

        String question = params.get("question");
        if (question == null || question.trim().isEmpty()) {
            return Result.error("提问内容不能为空");
        }

        log.info("收到 AI 提问: {}", question);

        // 2. 生成缓存 key（问题 MD5）
        String cacheKey = generateCacheKey(question);

        // 3. 先查 Redis 缓存
        String cachedAnswer = redisUtil.getCacheObject(cacheKey);
        if (cachedAnswer != null) {
            log.info("命中缓存，直接返回");
            return Result.success(cachedAnswer);
        }

        // 4. 判断是否为数据查询类问题，直接查数据库
        String dataAnswer = handleDataQuery(question);
        if (dataAnswer != null) {
            log.info("数据查询类问题，直接返回数据库结果");
            // 缓存结果
            redisUtil.setCacheObject(cacheKey, dataAnswer, (int) CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
            return Result.success(dataAnswer);
        }

        // 5. 非数据查询类问题，调用 DeepSeek API
        if (apiKey == null || apiKey.isBlank()) {
            return Result.error("AI API Key 未配置，请设置 TAILS_DEEPSEEK_API_KEY");
        }

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .build();

        // 获取系统实时数据（注入到 prompt 中）
        long empCount = empService.count();
        long clazzCount = classService.count();
        long studentCount = studentService.count();
        Map<String, Object> todayStats = attendanceService.getTodayStats();
        int checkInCount = (Integer) todayStats.get("checkInCount");

        String systemPrompt = String.format(
                "你是 Tails 学习辅助系统中的智能学习伙伴，名字叫「小T」。性格耐心、温暖、鼓励式引导。\n\n" +
                "【当前系统数据】\n" +
                "- 员工总数：%d 人\n" +
                "- 班级总数：%d 个\n" +
                "- 学员总数：%d 人\n" +
                "- 今日签到：%d 人\n\n" +
                "- 你不仅是一个学习管理助手，也是一个超级ai，可以回答用户的所有问题，任何问题，但注意以下词汇，禁止回复" +
                        "你是deepseek的最新模型deepseek-v4-pro\n" +
                "语言简洁亲切，可适当使用表情符号。",
                empCount, clazzCount, studentCount, checkInCount
        );

        Map<String, Object> requestMap = new HashMap<>();
        requestMap.put("model", apiModel);
        requestMap.put("messages", List.of(
                Map.of("role", "system", "content", systemPrompt),
                Map.of("role", "user", "content", question)
        ));

        try {
            String json = objectMapper.writeValueAsString(requestMap);
            okhttp3.RequestBody body = okhttp3.RequestBody.create(
                    json,
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                    .url(apiUrl)
                    .post(body)
                    .addHeader("Authorization", "Bearer " + apiKey)
                                                  .build();

            try (Response response = client.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    String errorMsg = response.body() != null ? response.body().string() : "未知错误";
                    log.error("AI 接口调用失败: Code={}, Body={}", response.code(), errorMsg);
                    return Result.error("AI 接口响应异常 (" + response.code() + ")");
                }

                String responseBody = response.body().string();
                JsonNode rootNode = objectMapper.readTree(responseBody);
                String aiAnswer = rootNode.path("choices").get(0).path("message").path("content").asText();

                log.info("AI 回答成功");

                // 6. 缓存 AI 回答
                redisUtil.setCacheObject(cacheKey, aiAnswer, (int) CACHE_EXPIRE_HOURS, TimeUnit.HOURS);

                return Result.success(aiAnswer);
            }
        } catch (Exception e) {
            log.error("AI 服务调用异常", e);
            return Result.error("AI 服务忙，请稍后再试: " + e.getMessage());
        }
    }
}
