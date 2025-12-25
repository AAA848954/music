package com.example.musicrecommend.controller;

import com.baidu.aip.face.AipFace;
import com.baidu.aip.util.Base64Util;
import org.json.JSONArray;
import org.json.JSONObject;
import org.springframework.web.bind.annotation.*;

import java.util.Base64;
import java.util.Map;

@CrossOrigin
@RestController
@RequestMapping("/face")
public class FaceLoginController {

    // 百度人脸识别 API 配置
    private static final String APP_ID = "7128881";
    private static final String API_KEY = "UFq4uAQ5ve0e2yu0cmVDO4Pc";
    private static final String SECRET_KEY = "AySc4mhq7UCvVMEjegYgbGMbJDR9RBoW";

    /**
     * 人脸登录接口
     * 前端 POST JSON: { "imagebast64": "data:image/png;base64,..." }
     */
    @PostMapping("/face-login")
    public Map<String, Object> searchface(@RequestBody Map<String, String> data) {
        try {
            String imagebast64 = data.get("imagebast64");
            if (imagebast64 == null || imagebast64.isEmpty()) {
                return Map.of("code", 1, "msg", "图片不能为空");
            }

            // 去掉 base64 前缀
            String[] parts = imagebast64.split(",");
            if (parts.length < 2) {
                return Map.of("code", 1, "msg", "base64 数据格式错误");
            }
            String imageData = parts[1];

            byte[] imageBytes = Base64.getDecoder().decode(imageData);
            String imageBase64 = Base64Util.encode(imageBytes);

            // 初始化百度 AI 人脸识别客户端
            AipFace client = new AipFace(APP_ID, API_KEY, SECRET_KEY);

            // 调用百度人脸搜索
            JSONObject res = client.search(imageBase64, "BASE64", "2", null);
            System.out.println("===== 百度人脸返回原始结果 =====");
            System.out.println(res.toString(2));

            if (!res.has("result")) {
                return Map.of("code", 2, "msg", res.optString("error_msg", "认证失败"));
            }

            JSONObject result = res.getJSONObject("result");
            JSONArray userList = result.optJSONArray("user_list");

            if (userList == null || userList.length() == 0) {
                return Map.of("code", 2, "msg", "没有匹配到用户");
            }

            JSONObject bestMatch = userList.getJSONObject(0);
            double bestScore = bestMatch.getDouble("score");
            String bestUserId = bestMatch.getString("user_id");

            // 设置阈值 75
            if (bestScore >= 75) {
                return Map.of("code", 0, "msg", "认证成功", "user_id", bestUserId, "score", bestScore);
            } else {
                return Map.of("code", 3, "msg", "匹配分数过低，请重新刷脸", "user_id", bestUserId, "score", bestScore);
            }

        } catch (Exception e) {
            e.printStackTrace();
            return Map.of("code", 500, "msg", "人脸识别调用异常：" + e.getMessage());
        }
    }
}
