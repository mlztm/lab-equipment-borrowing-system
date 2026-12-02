package com.example.lab5.service;

/**
 * 业务规则不满足时抛出。Web 层只捕获这一种异常并展示为红色提示，
 * 其余异常一律交给统一异常处理，避免把 SQL 细节暴露到页面。
 */
public class BusinessException extends Exception {

    public BusinessException(String message) {
        super(message);
    }
}
