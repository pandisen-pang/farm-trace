package com.farmtrace.common.web;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.farmtrace.common.result.R;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * 通用 CRUD 控制器基类。
 * <p>子类只需声明 @RequestMapping("/api/xxx") 并实现 mapper()，即可获得增删改查 5 个接口，
 * 避免每个实体重复写样板代码。</p>
 *
 * @param <T> 实体类型
 */
public abstract class SimpleCrudController<T> {

    /** 子类返回对应实体的 Mapper */
    protected abstract BaseMapper<T> mapper();

    /** 列表查询 */
    @GetMapping("/list")
    public R<List<T>> list() {
        return R.ok(mapper().selectList(Wrappers.<T>emptyWrapper()));
    }

    /** 按主键查询 */
    @GetMapping("/{id}")
    public R<T> detail(@PathVariable Long id) {
        return R.ok(mapper().selectById(id));
    }

    /** 新增 */
    @PostMapping
    public R<T> save(@RequestBody T entity) {
        mapper().insert(entity);
        return R.ok(entity);
    }

    /** 修改 */
    @PutMapping
    public R<T> update(@RequestBody T entity) {
        mapper().updateById(entity);
        return R.ok(entity);
    }

    /** 删除 */
    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        mapper().deleteById(id);
        return R.ok();
    }
}
