package com.farmtrace.circulation.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.circulation.entity.StockRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StockRecordMapper extends BaseMapper<StockRecord> {
}
