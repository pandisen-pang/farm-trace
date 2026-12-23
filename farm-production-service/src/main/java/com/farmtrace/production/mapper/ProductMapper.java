package com.farmtrace.production.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farmtrace.production.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
