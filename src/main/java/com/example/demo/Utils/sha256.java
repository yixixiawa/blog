package com.example.demo.Utils;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class sha256 {

    // 方法：对字符串进行 SHA-256 加密
    public static String encrypt(String str) {
        if (str == null) {
            return null; // 如果输入为 null，返回 null
        }
        try {
            MessageDigest messageDigest = MessageDigest.getInstance("SHA-256");
            messageDigest.update(str.getBytes());
            byte[] bytes = messageDigest.digest();
            StringBuilder stringBuilder = new StringBuilder();

            // 将字节数组转换为十六进制字符串
            for (byte b : bytes) {
                String hex = Integer.toHexString(b & 0xff);
                if (hex.length() == 1) {
                    stringBuilder.append("0"); // 若只有一位，前补零
                }
                stringBuilder.append(hex);
            }
            return stringBuilder.toString();
        } catch (NoSuchAlgorithmException e) {
            // 处理异常
            e.printStackTrace();
            return null;
        }
    }
}
