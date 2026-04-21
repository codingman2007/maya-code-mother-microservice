package com.ai.mayaaicodecommon.util;

import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.json.JSONUtil;

/**
 * 缓存 Key 生成工具类
 * @author 小曾
 * @version 1.0
 * @className CacheKeyUtils
 * @since 1.0
 */
public class CacheKeyUtils {

    /**
     * 根据对象生成缓存key (json + MD5)
     *
     * @param object 要生成key的对象
     * @return MD5加密后的key
     */
    public static String generateKey(Object object) {
        // 为空值建立一个key,预防缓存击穿
        if (object == null) {
            return DigestUtil.md5Hex("null");
        }
        // 转为JSON 再使用md5
        String jsonStr = JSONUtil.toJsonStr(object);
        return DigestUtil.md5Hex(jsonStr);
    }

}
