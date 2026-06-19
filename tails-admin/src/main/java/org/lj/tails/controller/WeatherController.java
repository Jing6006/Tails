package org.lj.tails.controller;

import org.lj.tails.pojo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 天气查询控制器，负责根据用户 IP 或传入 adcode 查询天气信息。
 */
@RestController
public class WeatherController {
    private static final String key = "a1c5d103a9ef2e51604c7878f796b31a";

    @Autowired
    private RestTemplate restTemplate;

    @GetMapping("/weather")
    public Result getWeather(@RequestParam(required = false) String adcode, HttpServletRequest request) {
        try {
            // 1. 自动识别 IP
            String ip = request.getHeader("X-Forwarded-For");
            if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
                ip = request.getRemoteAddr();
            }

            // 2. 自动定位
            if (adcode == null || adcode.isEmpty() || "undefined".equals(adcode)) {
                String ipUrl = "https://restapi.amap.com/v3/ip?key=" + key;
                if (ip != null && !ip.equals("127.0.0.1") && !ip.equals("0:0:0:0:0:0:0:1") && !ip.startsWith("192.168.")) {
                    ipUrl += "&ip=" + ip;
                    System.out.println("使用客户端 IP 进行定位: " + ip);
                } else {
                    System.out.println("本地/内网 IP，将使用高德服务端自动识别");
                }
                Map<String, Object> ipInfo = restTemplate.getForObject(ipUrl, Map.class);
                System.out.println("高德定位返回: " + ipInfo);
                if (ipInfo != null && "1".equals(ipInfo.get("status"))) {
                    adcode = (String) ipInfo.get("adcode");
                }
            }

            // 3. 获取天气
            if (adcode != null && !adcode.isEmpty()) {
                String weatherUrl = "https://restapi.amap.com/v3/weather/weatherInfo?key=" + key + "&city=" + adcode + "&extensions=all";
                String weatherResponse = restTemplate.getForObject(weatherUrl, String.class);
                System.out.println("高德天气API原始返回: " + weatherResponse);
                return Result.success(weatherResponse);
            }
            return Result.error("定位失败");
        } catch (Exception e) {
            return Result.error("系统错误: " + e.getMessage());
        }
    }
}
