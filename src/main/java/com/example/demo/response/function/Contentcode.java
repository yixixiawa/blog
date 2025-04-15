package com.example.demo.response.function;

import com.example.demo.response.Enum.ContentStatusCode;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class Contentcode {
    private int code;
    private String msg;

//    构造
    public Contentcode(int code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    public static Contentcode success() {
        return new Contentcode(ContentStatusCode.SUCCESS.getCode(), ContentStatusCode.SUCCESS.getMessage());
    }

    public static Contentcode error(ContentStatusCode statusCode) {
        return new Contentcode(statusCode.getCode(), statusCode.getMessage());
    }

}
