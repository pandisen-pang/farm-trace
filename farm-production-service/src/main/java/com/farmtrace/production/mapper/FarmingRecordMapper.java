package com.farmtrace.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.production.entity.FarmingRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface FarmingRecordMapper extends BaseMapper<FarmingRecord> {
}
