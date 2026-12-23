package com.farmtrace.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.production.entity.FarmBase;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FarmBaseMapper extends BaseMapper<FarmBase> {
}
