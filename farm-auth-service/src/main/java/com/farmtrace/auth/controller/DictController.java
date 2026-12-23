package com.farmtrace.auth.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.farmtrace.auth.entity.Dict;
import com.farmtrace.auth.mapper.DictMapper;
import com.farmtrace.common.result.R;
import com.farmtrace.common.web.SimpleCrudController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 数据字典接口
 */
@RestController
@RequestMapping("/api/dict")
public class DictController extends SimpleCrudController<Dict> {

    private final DictMapper dictMapper;

    public DictController(DictMapper dictMapper) {
        this.dictMapper = dictMapper;
    }

    @Override
    protected BaseMapper<Dict> mapper() {
        return dictMapper;
    }

    /** 按字典类型查询启用项（前端下拉框用） */
    @GetMapping("/type/{dictType}")
    public R<List<Dict>> byType(@PathVariable String dictType) {
        return R.ok(dictMapper.selectList(
                Wrappers.<Dict>lambdaQuery()
                        .eq(Dict::getDictType, dictType)
                        .eq(Dict::getStatus, 1)
                        .orderByAsc(Dict::getSortNo)));
    }
}
