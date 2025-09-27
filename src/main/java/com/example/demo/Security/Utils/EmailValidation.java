package com.example.demo.Security.Utils;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.MailException;
import org.springframework.stereotype.Component;

import java.util.Random;
import java.util.regex.Pattern;

@Component
public class EmailValidation {

    // RFC 5322 简化版邮箱正则
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@([A-Za-z0-9.-]+\\.[A-Za-z]{2,})$");

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private RedisUtils redisUtils;

    @Value("${spring.mail.username:noreply@example.com}")
    private String fromEmail;

    // 验证码有效期（分钟）
    private static final int CODE_EXPIRE_MINUTES = 5;

    // 验证码长度
    private static final int CODE_LENGTH = 10;

    /**
     * 判断邮箱格式是否有效
     * 
     * @param email 邮箱地址
     * @return 格式有效返回true，否则false
     */
    public static boolean isValidEmailFormat(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * 生成6位字母数字验证码
     * 
     * @return 验证码字符串
     */
    public String generateVerificationCode() {
        String chars = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(chars.charAt(random.nextInt(chars.length())));
        }
        return code.toString();
    }

    /**
     * 发送邮箱验证码
     * 
     * @param email 收件人邮箱
     * @return 发送成功返回true，失败返回false
     */
    public boolean sendVerificationCode(String email) {
        if (!isValidEmailFormat(email)) {
            return false;
        }

        try {
            // 检查是否频繁发送（1分钟内只能发送一次）
            String rateLimitKey = "email:rate:" + email;
            if (redisUtils.hasKey(rateLimitKey)) {
                return false; // 发送过于频繁
            }

            // 生成验证码
            String code = generateVerificationCode();

            // 存储验证码到Redis（5分钟有效期）
            String codeKey = "email:code:" + email;
            redisUtils.set(codeKey, code, CODE_EXPIRE_MINUTES * 60);

            // 设置发送频率限制（1分钟）
            redisUtils.set(rateLimitKey, "1", 60);

            // 发送邮件
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromEmail);
                message.setTo(email);
                message.setSubject("博客系统注册验证码");
                message.setText(buildEmailContent(code));

                mailSender.send(message);
                return true;
            } catch (MailException e) {
                e.printStackTrace();
                return false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 验证邮箱验证码
     * 
     * @param email 邮箱地址
     * @param code  用户输入的验证码
     * @return 验证成功返回true，失败返回false
     */
    public boolean verifyCode(String email, String code) {
        if (!isValidEmailFormat(email) || code == null || code.trim().isEmpty()) {
            return false;
        }

        try {
            String codeKey = "email:code:" + email;
            Object storedCode = redisUtils.get(codeKey);

            if (storedCode != null && storedCode.toString().equals(code.trim())) {
                // 验证成功后删除验证码
                redisUtils.delete(codeKey);

                // 标记邮箱已验证（24小时有效期）
                String verifiedKey = "email:verified:" + email;
                redisUtils.set(verifiedKey, "1", 24 * 60 * 60);

                return true;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 检查邮箱是否已验证
     * 
     * @param email 邮箱地址
     * @return 已验证返回true，否则返回false
     */
    public boolean isEmailVerified(String email) {
        if (!isValidEmailFormat(email)) {
            return false;
        }

        String verifiedKey = "email:verified:" + email;
        return redisUtils.hasKey(verifiedKey);
    }

    /**
     * 构建邮件内容
     * 
     * @param code 验证码
     * @return 邮件内容
     */
    private String buildEmailContent(String code) {
        return "亲爱的用户，\n\n" +
                "您正在注册博客系统账号，您的验证码是：\n\n" +
                "【" + code + "】\n\n" +
                "验证码有效期为" + CODE_EXPIRE_MINUTES + "分钟，请及时使用。\n" +
                "如果这不是您的操作，请忽略此邮件。\n\n" +
                "祝您使用愉快！\n" +
                "博客系统团队";
    }
}
