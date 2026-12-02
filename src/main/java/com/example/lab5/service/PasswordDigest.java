package com.example.lab5.service;

import java.io.UnsupportedEncodingException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * 口令摘要。测试数据里的摘要由 MySQL 的 SHA2(密码, 256) 生成，
 * 这里用同一算法在 Java 侧算出摘要再比对，数据库里不保存明文。
 */
public final class PasswordDigest {

    private PasswordDigest() {
    }

    public static String sha256Hex(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder(64);
            for (byte b : digest) {
                String hex = Integer.toHexString(b & 0xFF);
                if (hex.length() == 1) {
                    sb.append('0');
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("缺少 SHA-256 算法", e);
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException("缺少 UTF-8 编码", e);
        }
    }

    /** 定长比较，避免按字节提前返回造成的时间差。 */
    public static boolean matches(String raw, String expectedHash) {
        if (raw == null || expectedHash == null) {
            return false;
        }
        return MessageDigest.isEqual(sha256Hex(raw).getBytes(), expectedHash.trim().toLowerCase().getBytes());
    }
}
