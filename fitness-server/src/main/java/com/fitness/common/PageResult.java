package com.fitness.common;

/**
 * 分页响应体：{total, list, pageNum, pageSize}
 */
public class PageResult<T> {

    private Long total;
    private java.util.List<T> list;
    private Long pageNum;
    private Long pageSize;

    public PageResult() {
    }

    public PageResult(Long total, java.util.List<T> list, Long pageNum, Long pageSize) {
        this.total = total;
        this.list = list;
        this.pageNum = pageNum;
        this.pageSize = pageSize;
    }

    public static <T> PageResult<T> of(com.baomidou.mybatisplus.core.metadata.IPage<T> page) {
        return new PageResult<>(page.getTotal(), page.getRecords(), page.getCurrent(), page.getSize());
    }

    public static <T> PageResult<T> of(java.util.List<T> list, long total, long pageNum, long pageSize) {
        return new PageResult<>(total, list, pageNum, pageSize);
    }

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }

    public java.util.List<T> getList() {
        return list;
    }

    public void setList(java.util.List<T> list) {
        this.list = list;
    }

    public Long getPageNum() {
        return pageNum;
    }

    public void setPageNum(Long pageNum) {
        this.pageNum = pageNum;
    }

    public Long getPageSize() {
        return pageSize;
    }

    public void setPageSize(Long pageSize) {
        this.pageSize = pageSize;
    }
}
