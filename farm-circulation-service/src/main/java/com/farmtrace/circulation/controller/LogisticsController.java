package com.farmtrace.circulation.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.farmtrace.circulation.entity.Logistics;
import com.farmtrace.circulation.entity.LogisticsNode;
import com.farmtrace.circulation.mapper.LogisticsMapper;
import com.farmtrace.circulation.mapper.LogisticsNodeMapper;
import com.farmtrace.common.result.R;
import com.farmtrace.common.web.SimpleCrudController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 物流单接口
 */
@RestController
@RequestMapping("/api/logistics")
public class LogisticsController extends SimpleCrudController<Logistics> {

    private final LogisticsMapper logisticsMapper;
    private final LogisticsNodeMapper nodeMapper;

    public LogisticsController(LogisticsMapper logisticsMapper, LogisticsNodeMapper nodeMapper) {
        this.logisticsMapper = logisticsMapper;
        this.nodeMapper = nodeMapper;
    }

    @Override
    protected BaseMapper<Logistics> mapper() {
        return logisticsMapper;
    }

    /** 物流轨迹节点 */
    @GetMapping("/{id}/nodes")
    public R<List<LogisticsNode>> nodes(@PathVariable Long id) {
        return R.ok(nodeMapper.selectList(
                Wrappers.<LogisticsNode>lambdaQuery()
                        .eq(LogisticsNode::getLogisticsId, id)
                        .orderByAsc(LogisticsNode::getNodeTime)));
    }
}
