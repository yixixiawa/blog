package com.example.demo.Security.Utils;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 安全工具类
 * 提供安全相关的工具方法，包括IP获取、请求分析、可疑活动记录等
 */
@Component
public class SecurityUtils {

    private static final Logger logger = LoggerFactory.getLogger(SecurityUtils.class);

    /**
     * 获取客户端真实IP地址
     * 考虑代理服务器和负载均衡器的情况
     *
     * @param request HTTP请求对象
     * @return 客户端真实IP地址
     */
    public static String getClientIpAddress(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (StringUtils.hasText(xForwardedFor) && !"unknown".equalsIgnoreCase(xForwardedFor)) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeader("X-Real-IP");
        if (StringUtils.hasText(xRealIp) && !"unknown".equalsIgnoreCase(xRealIp)) {
            return xRealIp;
        }

        String proxyClientIp = request.getHeader("Proxy-Client-IP");
        if (StringUtils.hasText(proxyClientIp) && !"unknown".equalsIgnoreCase(proxyClientIp)) {
            return proxyClientIp;
        }

        String wlProxyClientIp = request.getHeader("WL-Proxy-Client-IP");
        if (StringUtils.hasText(wlProxyClientIp) && !"unknown".equalsIgnoreCase(wlProxyClientIp)) {
            return wlProxyClientIp;
        }

        String httpClientIp = request.getHeader("HTTP_CLIENT_IP");
        if (StringUtils.hasText(httpClientIp) && !"unknown".equalsIgnoreCase(httpClientIp)) {
            return httpClientIp;
        }

        String httpXForwardedFor = request.getHeader("HTTP_X_FORWARDED_FOR");
        if (StringUtils.hasText(httpXForwardedFor) && !"unknown".equalsIgnoreCase(httpXForwardedFor)) {
            return httpXForwardedFor;
        }

        return request.getRemoteAddr();
    }

    /**
     * 判断是否为修改操作（POST、PUT、DELETE、PATCH）
     *
     * @param method HTTP方法
     * @return 如果是修改操作返回true，否则返回false
     */
    public static boolean isModifyOperation(String method) {
        return "POST".equalsIgnoreCase(method) ||
                "PUT".equalsIgnoreCase(method) ||
                "DELETE".equalsIgnoreCase(method) ||
                "PATCH".equalsIgnoreCase(method);
    }

    /**
     * 判断是否为查询操作（GET、HEAD、OPTIONS）
     *
     * @param method HTTP方法
     * @return 如果是查询操作返回true，否则返回false
     */
    public static boolean isReadOperation(String method) {
        return "GET".equalsIgnoreCase(method) ||
                "HEAD".equalsIgnoreCase(method) ||
                "OPTIONS".equalsIgnoreCase(method);
    }

    /**
     * 检查请求是否有请求体
     *
     * @param request HTTP请求对象
     * @return 如果有请求体返回true，否则返回false
     */
    public static boolean hasRequestBody(HttpServletRequest request) {
        String contentType = request.getContentType();
        String contentLength = request.getHeader("Content-Length");

        // 检查Content-Length
        if (StringUtils.hasText(contentLength)) {
            try {
                int length = Integer.parseInt(contentLength);
                if (length > 0) {
                    return true;
                }
            } catch (NumberFormatException e) {
                // 忽略解析错误，继续检查其他条件
            }
        }

        // 检查Content-Type是否表明有请求体
        return StringUtils.hasText(contentType) &&
                (contentType.startsWith("application/json") ||
                        contentType.startsWith("application/xml") ||
                        contentType.startsWith("application/x-www-form-urlencoded") ||
                        contentType.startsWith("multipart/form-data") ||
                        contentType.startsWith("text/"));
    }

    /**
     * 获取请求的内容长度
     *
     * @param request HTTP请求对象
     * @return 内容长度，如果无法获取则返回-1
     */
    public static long getContentLength(HttpServletRequest request) {
        String contentLength = request.getHeader("Content-Length");
        if (StringUtils.hasText(contentLength)) {
            try {
                return Long.parseLong(contentLength);
            } catch (NumberFormatException e) {
                return -1;
            }
        }
        return -1;
    }

    /**
     * 记录可疑活动
     *
     * @param request        HTTP请求对象
     * @param method         HTTP方法
     * @param requestPath    请求路径
     * @param clientIp       客户端IP
     * @param token          JWT令牌（可能为空或无效）
     * @param hasRequestBody 是否有请求体
     */
    public static void logSuspiciousActivity(HttpServletRequest request, String method, String requestPath,
            String clientIp, String token, boolean hasRequestBody) {

        String userAgent = request.getHeader("User-Agent");
        String referer = request.getHeader("Referer");
        String contentType = request.getContentType();
        String contentLength = request.getHeader("Content-Length");

        StringBuilder logMessage = new StringBuilder();
        logMessage.append("🚨 SUSPICIOUS ACTIVITY DETECTED 🚨\n");
        logMessage.append("=====================================\n");
        logMessage.append("IP Address: ").append(clientIp != null ? clientIp : "UNKNOWN").append("\n");
        logMessage.append("Method: ").append(method).append("\n");
        logMessage.append("Path: ").append(requestPath).append("\n");
        logMessage.append("Has Request Body: ").append(hasRequestBody).append("\n");

        if (StringUtils.hasText(contentType)) {
            logMessage.append("Content-Type: ").append(contentType).append("\n");
        }

        if (StringUtils.hasText(contentLength)) {
            logMessage.append("Content-Length: ").append(contentLength).append("\n");
        }

        if (StringUtils.hasText(token)) {
            logMessage.append("Invalid Token Present: YES (").append(token.substring(0, Math.min(20, token.length())))
                    .append("...)\n");
        } else {
            logMessage.append("Token Present: NO\n");
        }

        if (StringUtils.hasText(userAgent)) {
            logMessage.append("User-Agent: ").append(userAgent).append("\n");
        }

        if (StringUtils.hasText(referer)) {
            logMessage.append("Referer: ").append(referer).append("\n");
        }

        logMessage.append("Timestamp: ").append(new java.util.Date()).append("\n");
        logMessage.append("=====================================");

        // 使用WARN级别确保这些日志会被记录
        logger.warn(logMessage.toString());

        // 如果是尝试插入数据的操作，额外记录
        if (hasRequestBody && isModifyOperation(method)) {
            logger.error("🔥 ATTEMPTED DATA MODIFICATION WITHOUT AUTHENTICATION 🔥 - IP: {}, Path: {} {}",
                    clientIp, method, requestPath);
        }
    }

    /**
     * 记录认证失败事件
     *
     * @param request HTTP请求对象
     * @param reason  失败原因
     * @param token   失败的令牌
     */
    public static void logAuthenticationFailure(HttpServletRequest request, String reason, String token) {
        String clientIp = getClientIpAddress(request);
        String userAgent = request.getHeader("User-Agent");
        String requestPath = request.getRequestURI();
        String method = request.getMethod();

        logger.warn("🔐 AUTHENTICATION FAILURE - IP: {}, Path: {} {}, Reason: {}, Token: {}, User-Agent: {}",
                clientIp, method, requestPath, reason,
                token != null ? token.substring(0, Math.min(20, token.length())) + "..." : "NULL",
                userAgent);
    }

    /**
     * 检查IP是否为内网IP
     *
     * @param ip IP地址
     * @return 如果是内网IP返回true，否则返回false
     */
    public static boolean isInternalIp(String ip) {
        if (!StringUtils.hasText(ip) || "unknown".equalsIgnoreCase(ip)) {
            return false;
        }

        return ip.startsWith("192.168.") ||
                ip.startsWith("10.") ||
                ip.startsWith("172.") ||
                "127.0.0.1".equals(ip) ||
                "localhost".equals(ip) ||
                "0:0:0:0:0:0:0:1".equals(ip) ||
                "::1".equals(ip);
    }

    /**
     * 记录成功的认证事件
     *
     * @param request  HTTP请求对象
     * @param username 用户名
     */
    public static void logSuccessfulAuthentication(HttpServletRequest request, String username) {
        String clientIp = getClientIpAddress(request);
        String requestPath = request.getRequestURI();
        String method = request.getMethod();

        logger.info("✅ SUCCESSFUL AUTHENTICATION - User: {}, IP: {}, Path: {} {}",
                username, clientIp, method, requestPath);
    }
}