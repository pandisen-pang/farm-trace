package com.farmtrace.trace.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.trace.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
