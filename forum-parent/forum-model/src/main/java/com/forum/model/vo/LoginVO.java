package com.forum.model.vo;

import lombok.Data;

/**
 * 登录响应 VO
 */
@Data
public class LoginVO {

    /**
     * Access Token
     */
    private String accessToken;

    /**
     * Refresh Token
     */
    private String refreshToken;

    /**
     * Token 类型
     */
    private String tokenType;

    /**
     * Access Token 过期时间 (秒)
     */
    private Long expiresIn;

    /**
     * 用户信息
     */
    private UserVO user;

    public LoginVO() {
        this.tokenType = "Bearer";
        this.expiresIn = 1800L; // 30 分钟
    }
}
