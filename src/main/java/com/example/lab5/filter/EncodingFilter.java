package com.example.lab5.filter;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import java.io.IOException;

/**
 * 统一 UTF-8。放在过滤器链最前，比每个 Servlet 里各写一行 setCharacterEncoding 可靠：
 * 漏写一个就会出现中文乱码，而这里只写一次。
 */
public class EncodingFilter implements Filter {

    private String encoding = "UTF-8";

    @Override
    public void init(FilterConfig config) {
        String value = config.getInitParameter("encoding");
        if (value != null && !value.trim().isEmpty()) {
            this.encoding = value.trim();
        }
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        req.setCharacterEncoding(encoding);
        resp.setCharacterEncoding(encoding);
        chain.doFilter(req, resp);
    }

    @Override
    public void destroy() {
        // 无需释放资源
    }
}
