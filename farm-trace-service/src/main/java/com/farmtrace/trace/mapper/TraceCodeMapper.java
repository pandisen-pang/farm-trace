package com.farmtrace.trace.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.trace.entity.TraceCode;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface TraceCodeMapper extends BaseMapper<TraceCode> {

    /** 所有溯源码的扫码次数合计 */
    @Select("SELECT IFNULL(SUM(scan_count), 0) FROM t_trace_code")
    long sumScanCount();
}
