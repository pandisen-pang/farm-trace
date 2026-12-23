package com.farmtrace.trace.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.trace.entity.ScanLog;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface ScanLogMapper extends BaseMapper<ScanLog> {

    /** 最近 7 天每天的扫码次数（按日期升序） */
    @Select("SELECT DATE_FORMAT(scan_time, '%Y-%m-%d') AS day, COUNT(*) AS cnt " +
            "FROM t_scan_log GROUP BY DATE_FORMAT(scan_time, '%Y-%m-%d') ORDER BY day DESC LIMIT 7")
    List<Map<String, Object>> scansByDay();

    /** 扫码次数最多的前 10 个溯源码 */
    @Select("SELECT trace_code AS code, COUNT(*) AS cnt " +
            "FROM t_scan_log GROUP BY trace_code ORDER BY cnt DESC LIMIT 10")
    List<Map<String, Object>> topCodes();
}
