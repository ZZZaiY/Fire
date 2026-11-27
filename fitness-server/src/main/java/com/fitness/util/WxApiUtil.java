package com.fitness.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.common.BusinessException;
import com.fitness.config.WxConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * 微信小程序服务端接口工具。
 * 安全约束：session_key 不落库、不写日志、不返回前端，本方法只在单次请求内使用后丢弃。
 */
@Component
public class WxApiUtil {

    private static final Logger log = LoggerFactory.getLogger(WxApiUtil.class);

    private final WxConfig wxConfig;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    public WxApiUtil(WxConfig wxConfig, ObjectMapper objectMapper) {
        this.wxConfig = wxConfig;
        this.objectMapper = objectMapper;
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(3000);
        factory.setReadTimeout(5000);
        this.restTemplate = new RestTemplate(factory);
    }

    /**
     * code 换取 openid（session_key 仅在本方法内存在，不向外暴露）
     */
    public String getOpenid(String code) {
        if (wxConfig.getAppid() == null || wxConfig.getAppid().isBlank()
                || wxConfig.getAppid().startsWith("your_")) {
            throw new BusinessException("微信小程序 appid/secret 未配置，请设置 WX_APPID / WX_SECRET");
        }
        String url = wxConfig.getJscode2sessionUrl()
                + "?appid=" + wxConfig.getAppid()
                + "&secret=" + wxConfig.getSecret()
                + "&js_code=" + code
                + "&grant_type=authorization_code";
        try {
            String body = restTemplate.getForObject(url, String.class);
            JsonNode node = objectMapper.readTree(body);
            int errcode = node.path("errcode").asInt(0);
            if (errcode != 0) {
                // 只记录错误码，不记录 session_key / secret
                log.warn("微信登录失败 errcode={} errmsg={}", errcode, node.path("errmsg").asText());
                throw new BusinessException("微信登录失败：" + node.path("errmsg").asText("请稍后重试"));
            }
            String openid = node.path("openid").asText(null);
            if (openid == null || openid.isBlank()) {
                throw new BusinessException("微信登录失败：未获取到 openid");
            }
            return openid;
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            // 异常信息可能包含请求 URL，先脱敏再记录，避免 appid/secret 回显
            log.error("调用微信接口异常: {}", mask(e.getMessage()));
            throw new BusinessException("微信服务暂不可用，请稍后重试");
        }
    }

    /** 脱敏：移除异常/日志文本中的 appid 与 secret */
    private String mask(String msg) {
        if (msg == null || msg.isBlank()) {
            return "unknown";
        }
        String masked = msg;
        String secret = wxConfig.getSecret();
        if (secret != null && !secret.isBlank()) {
            masked = masked.replace(secret, "******");
        }
        String appid = wxConfig.getAppid();
        if (appid != null && !appid.isBlank()) {
            masked = masked.replace(appid, "******");
        }
        return masked;
    }
}
