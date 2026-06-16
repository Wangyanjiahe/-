package com.unicom.campus.common;

import cn.hutool.crypto.digest.BCrypt;

/**
 * 密码加密工具（BCrypt）
 */
public class PasswordUtil {

    /** 加密 */
    public static String encode(String raw) {
        return BCrypt.hashpw(raw, BCrypt.gensalt());
    }

    /** 校验 */
    public static boolean matches(String raw, String encoded) {
        if (raw == null || encoded == null) {
            return false;
        }
        return BCrypt.checkpw(raw, encoded);
    }

    /** 是否已是 BCrypt 密文 */
    public static boolean isEncoded(String pwd) {
        return pwd != null && pwd.startsWith("$2") && pwd.length() == 60;
    }
}
