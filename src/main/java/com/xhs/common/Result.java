package com.xhs.common;

import com.xhs.common.enums.ResultCode;
import lombok.Data;

@Data
public class Result<T> {

    private Integer code;    // 状态码
    private String message;  // 提示信息
    private T data;          // 数据载荷
/*
统一接口返回格式
{
  "code": 200,
  "message": "操作成功",
  "data": { ... }
}
 */

    // 成功，不带数据
    public static <T> Result<T> success() {
        return success(null);
    }
    // 成功，带数据
    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(ResultCode.SUCCESS.getCode());
        result.setMessage(ResultCode.SUCCESS.getMessage());
        result.setData(data);
        return result;
    }

    // 失败，调用枚举类 ResultCode 里面的 枚举常量，输出错误内容
    public static <T> Result<T> error(ResultCode resultCode) {
        Result<T> result = new Result<>();
        result.setCode(resultCode.getCode());
        result.setMessage(resultCode.getMessage());
        return result;
    }
    //失败，自定义信息
    public static <T> Result<T> error(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }
}