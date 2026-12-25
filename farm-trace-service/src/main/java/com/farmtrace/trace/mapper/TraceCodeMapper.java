package com.farmtrace.trace.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.trace.entity.TraceCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface TraceCodeMapper extends BaseMapper<TraceCode> {

    /** 所有溯源码的查询次数合计 */
    @Select("SELECT IFNULL(SUM(scan_count), 0) FROM t_trace_code")
    long sumScanCount();

    /**
     * 原子自增查询次数（并发下避免“先读后写”导致计数丢失）。
     * 返回受影响行数：0 表示该溯源码不存在。
     */
    @Update("UPDATE t_trace_code SET scan_count = IFNULL(scan_count, 0) + 1 WHERE trace_code = #{code}")
    int incrementScanCount(@Param("code") String code);
}
