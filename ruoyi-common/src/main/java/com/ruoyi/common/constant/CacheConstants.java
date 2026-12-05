package com.ruoyi.common.constant;

/**
 * 缓存的key 常量
 * 
 * @author ruoyi
 */
public class CacheConstants
{
    /**
     * 登录用户 redis key
     */
    public static final String LOGIN_TOKEN_KEY = "login_tokens:";

    /**
     * 验证码 redis key
     */
    public static final String CAPTCHA_CODE_KEY = "captcha_codes:";

    /**
     * 参数管理 cache key
     */
    public static final String SYS_CONFIG_KEY = "sys_config:";

    /**
     * 字典管理 cache key
     */
    public static final String SYS_DICT_KEY = "sys_dict:";

    /**
     * 防重提交 redis key
     */
    public static final String REPEAT_SUBMIT_KEY = "repeat_submit:";

    /**
     * 限流 redis key
     */
    public static final String RATE_LIMIT_KEY = "rate_limit:";

    /**
     * 登录账户密码错误次数 redis key
     */
    public static final String PWD_ERR_CNT_KEY = "pwd_err_cnt:";

    /**
     * 修复技人员缓存 key
     */
    public static final String REPAIR_TECHNICIAN_KEY = "campus:user:repairtechnician:";

    /**
     * 校园区域缓存 key
     */
    public static final String AREA_KEY = "campus:area:";

    /**
     * 设备型号缓存 key
     */
    public static final String REPAIR_DEVICE_MODEL_KEY = "campus:repair:device:model:";

    /**
     * 设备缓存 key
     */
    public static final String REPAIR_DEVICE_KEY = "campus:repair:device:";

    public static final String SEAT_KEY = "campus:seat:";


}
