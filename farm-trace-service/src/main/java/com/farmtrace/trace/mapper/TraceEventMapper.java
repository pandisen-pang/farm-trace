package com.farmtrace.trace.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.trace.entity.TraceEvent;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface TraceEventMapper extends BaseMapper<TraceEvent> {

    /** 按事件类型统计（各环节事件数） */
    @Select("SELECT event_type AS type, COUNT(*) AS cnt FROM t_trace_event GROUP BY event_type ORDER BY cnt DESC")
    List<Map<String, Object>> countByType();
}
