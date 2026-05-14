package com.seckill.vo;
import lombok.Data;

@Data
public class Result<T> {
    private Integer code;
    private String msg;
    private T data;

    public static <T> Result<T> success(T data) {
        Result<T> res = new Result<>();
        res.setCode(200); res.setMsg("success"); res.setData(data);
        return res;
    }
    public static <T> Result<T> error(String msg) {
        Result<T> res = new Result<>();
        res.setCode(500); res.setMsg(msg);
        return res;
    }
}