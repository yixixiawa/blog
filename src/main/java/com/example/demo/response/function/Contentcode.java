package com.example.demo.response.function;

import com.example.demo.response.Enum.ContentStatusCode;
import lombok.Data;

@Data
public class Contentcode {
    private int code;
    private String msg;

//    构造
    public Contentcode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static Contentcode success() {
        return new Contentcode(ContentStatusCode.SUCCESS);
    }

    public static Contentcode error(ContentStatusCode statusCode) {
        return new Contentcode(statusCode);
    }

}
