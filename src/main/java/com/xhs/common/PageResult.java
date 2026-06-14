package com.xhs.common;

import lombok.Data;
import java.util.List;

@Data
public class PageResult<T> {
    private Long total;    // 总记录数
    private List<T> list;  // 当前页数据

    // 静态工具方法：快速创建分页对象
    public static <T> PageResult<T> build(Long total, List<T> list) {
        PageResult<T> pageResult = new PageResult<>();
        pageResult.setTotal(total);
        pageResult.setList(list);
        return pageResult;
    }
}