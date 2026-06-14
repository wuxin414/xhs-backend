package com.xhs.common.exception;

import com.xhs.common.enums.ResultCode;
import lombok.Getter;

// 只负责抛出异常
@Getter
public class BusinessException extends RuntimeException {

    private final ResultCode resultCode;

    // 可以直接让 Result 抛出异常
    public BusinessException(ResultCode resultCode) {
        this.resultCode = resultCode;
    }
}