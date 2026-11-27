package com.fitness.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 微信小程序配置（appid / secret 通过环境变量注入，禁止硬编码）。
 */
@Configuration
@ConfigurationProperties(prefix = "fitness.wx")
public class WxConfig {

    private String appid;
    private String secret;
    /** 微信 jscode2session 地址 */
    private String jscode2sessionUrl = "https://api.weixin.qq.com/sns/jscode2session";

    public String getAppid() {
        return appid;
    }

    public void setAppid(String appid) {
        this.appid = appid;
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public String getJscode2sessionUrl() {
        return jscode2sessionUrl;
    }

    public void setJscode2sessionUrl(String jscode2sessionUrl) {
        this.jscode2sessionUrl = jscode2sessionUrl;
    }
}
