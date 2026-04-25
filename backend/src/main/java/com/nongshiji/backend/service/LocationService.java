package com.nongshiji.backend.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

@Service
public class LocationService {

    private static final Logger logger = LoggerFactory.getLogger(LocationService.class);

    @Value("${baidu.map.ak:test_ak}")
    private String baiduAk;

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, String> convertToAddress(Double latitude, Double longitude) {
        Map<String, String> result = new HashMap<>();

        if ("test_ak".equals(baiduAk)) {
            logger.warn("使用测试模式，未配置百度地图AK");
            result.put("province", "北京市");
            result.put("city", "北京市");
            result.put("district", "海淀区");
            return result;
        }

        try {
            String url = String.format(
                    "https://api.map.baidu.com/reverse_geocoding/v3/?ak=%s&output=json&coordtype=wgs84ll&location=%s,%s",
                    baiduAk, latitude, longitude
            );

            String response = restTemplate.getForObject(url, String.class);
            JsonNode root = objectMapper.readTree(response);

            if (root.has("result") && root.get("result").has("addressComponent")) {
                JsonNode addressComponent = root.get("result").get("addressComponent");
                result.put("province", addressComponent.path("province").asText(""));
                result.put("city", addressComponent.path("city").asText(""));
                result.put("district", addressComponent.path("district").asText(""));
            }
        } catch (Exception e) {
            logger.error("百度地图API调用失败", e);
            result.put("province", "");
            result.put("city", "");
            result.put("district", "");
        }

        return result;
    }
}
