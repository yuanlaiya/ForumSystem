package com.forum.common.constants;

/**
 * 系统常量
 */
public class SystemConstants {

    /**
     * UTF-8 编码
     */
    public static final String UTF8 = "UTF-8";

    /**
     * 默认分页大小
     */
    public static final Integer DEFAULT_PAGE_SIZE = 10;

    /**
     * 最大分页大小
     */
    public static final Integer MAX_PAGE_SIZE = 100;

    /**
     * Redis 键前缀
     */
    public static final String REDIS_PREFIX = "forum:";

    /**
     * Token 前缀
     */
    public static final String TOKEN_PREFIX = "Bearer ";

    /**
     * Access Token 过期时间 (分钟)
     */
    public static final Long ACCESS_TOKEN_EXPIRE_TIME = 30L;

    /**
     * Refresh Token 过期时间 (天)
     */
    public static final Long REFRESH_TOKEN_EXPIRE_TIME = 7L;

    /**
     * JWT Secret Key
     */
    public static final String JWT_SECRET_KEY = "your-256-bit-secret-key-for-jwt-token-generation-and-validation";

    /**
     * 最小密码长度
     */
    public static final Integer MIN_PASSWORD_LENGTH = 6;

    /**
     * 最大密码长度
     */
    public static final Integer MAX_PASSWORD_LENGTH = 20;

    /**
     * 用户名最小长度
     */
    public static final Integer MIN_USERNAME_LENGTH = 3;

    /**
     * 用户名最大长度
     */
    public static final Integer MAX_USERNAME_LENGTH = 20;

    /**
     * 帖子标题最大长度
     */
    public static final Integer MAX_TITLE_LENGTH = 200;

    /**
     * 帖子内容最大长度
     */
    public static final Integer MAX_CONTENT_LENGTH = 50000;

    /**
     * 评论最大长度
     */
    public static final Integer MAX_COMMENT_LENGTH = 2000;

    /**
     * 管理员角色
     */
    public static final String ROLE_ADMIN = "ADMIN";

    /**
     * 普通用户角色
     */
    public static final String ROLE_USER = "USER";

    /**
     * 逻辑删除值 - 未删除
     */
    public static final Integer NOT_DELETED = 0;

    /**
     * 逻辑删除值 - 已删除
     */
    public static final Integer DELETED = 1;

    private SystemConstants() {
        throw new IllegalStateException("Constant class");
    }
}
