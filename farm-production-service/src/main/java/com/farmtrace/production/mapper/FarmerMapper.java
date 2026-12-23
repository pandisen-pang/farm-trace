package com.farmtrace.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.production.entity.Farmer;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FarmerMapper extends BaseMapper<Farmer> {
}
