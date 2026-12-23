package com.farmtrace.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.production.entity.Inspection;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface InspectionMapper extends BaseMapper<Inspection> {
}
