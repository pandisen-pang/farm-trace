package com.farmtrace.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.production.entity.Batch;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface BatchMapper extends BaseMapper<Batch> {
}
