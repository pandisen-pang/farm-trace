package com.farmtrace.auth.controller;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.farmtrace.auth.dto.LoginDTO;
import com.farmtrace.auth.entity.SysRole;
import com.farmtrace.auth.entity.SysUser;
import com.farmtrace.auth.mapper.SysRoleMapper;
import com.farmtrace.auth.mapper.SysUserMapper;
import com.farmtrace.common.exception.BusinessException;
import com.farmtrace.common.result.R;
import com.farmtrace.common.util.JwtUtil;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 认证接口：登录、当前用户、用户列表
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final SysUserMapper userMapper;
    private final SysRoleMapper roleMapper;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthController(SysUserMapper userMapper, SysRoleMapper roleMapper, BCryptPasswordEncoder passwordEncoder) {
        this.userMapper = userMapper;
        this.roleMapper = roleMapper;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * 登录：校验账号密码，签发 JWT
     */
    @PostMapping("/login")
    public R<Map<String, Object>> login(@RequestBody LoginDTO dto) {
        if (dto.getUsername() == null || dto.getPassword() == null) {
            throw new BusinessException("账号和密码不能为空");
        }
        SysUser user = userMapper.selectOne(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, dto.getUsername()));
        if (user == null) {
            throw new BusinessException("账号不存在");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw new BusinessException("密码错误");
        }
        String token = JwtUtil.createToken(user.getId(), user.getUsername(), user.getRoleCode());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("token", token);
        data.put("userId", user.getId());
        data.put("username", user.getUsername());
        data.put("realName", user.getRealName());
        data.put("roleCode", user.getRoleCode());
        data.put("expiresIn", JwtUtil.EXPIRE_MILLIS / 1000);
        return R.ok(data);
    }

    /**
     * 当前登录用户信息（从 Authorization 中解析）
     */
    @GetMapping("/info")
    public R<Map<String, Object>> info(@RequestHeader(value = "Authorization", required = false) String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new BusinessException(401, "未登录");
        }
        var claims = JwtUtil.parse(authorization.substring(7));
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("userId", claims.getSubject());
        data.put("username", claims.get("username"));
        data.put("roleCode", claims.get("role"));
        return R.ok(data);
    }

    /**
     * 自助注册：游客可注册账号，默认角色 FARMER（农户）
     */
    @PostMapping("/register")
    public R<Map<String, Object>> register(@RequestBody SysUser user) {
        if (user.getUsername() == null || user.getUsername().isBlank()
                || user.getPassword() == null || user.getPassword().isBlank()) {
            throw new BusinessException("账号和密码不能为空");
        }
        String username = user.getUsername().trim();
        if (username.length() < 3 || username.length() > 30) {
            throw new BusinessException("账号长度需为 3~30 位");
        }
        if (user.getPassword().length() < 6) {
            throw new BusinessException("密码长度不能少于 6 位");
        }
        Long exists = userMapper.selectCount(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, username));
        if (exists != null && exists > 0) {
            throw new BusinessException("账号已存在：" + username);
        }
        SysUser entity = new SysUser();
        entity.setUsername(username);
        entity.setPassword(passwordEncoder.encode(user.getPassword()));
        entity.setRealName((user.getRealName() == null || user.getRealName().isBlank())
                ? username : user.getRealName());
        entity.setPhone(user.getPhone());
        entity.setRoleCode("FARMER");
        entity.setStatus(1);
        userMapper.insert(entity);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("id", entity.getId());
        data.put("username", entity.getUsername());
        data.put("realName", entity.getRealName());
        data.put("roleCode", entity.getRoleCode());
        return R.ok(data);
    }

    /**
     * 用户列表（管理端）
     */
    @GetMapping("/users")
    public R<List<SysUser>> users() {
        List<SysUser> list = userMapper.selectList(Wrappers.<SysUser>emptyWrapper());
        list.forEach(u -> u.setPassword(null)); // 不返回密码字段
        return R.ok(list);
    }

    /**
     * 新增用户：密码可选，默认 123456，入库前做 BCrypt 加密
     */
    @PostMapping("/users")
    public R<SysUser> createUser(@RequestBody SysUser user) {
        if (user.getUsername() == null || user.getUsername().isBlank()) {
            throw new BusinessException("账号不能为空");
        }
        long exist = userMapper.selectCount(
                Wrappers.<SysUser>lambdaQuery().eq(SysUser::getUsername, user.getUsername()));
        if (exist > 0) {
            throw new BusinessException("账号已存在：" + user.getUsername());
        }
        String raw = (user.getPassword() == null || user.getPassword().isBlank()) ? "123456" : user.getPassword();
        user.setPassword(passwordEncoder.encode(raw));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getRoleCode() == null || user.getRoleCode().isBlank()) {
            user.setRoleCode("FARMER");
        }
        userMapper.insert(user);
        user.setPassword(null);
        return R.ok(user);
    }

    /**
     * 修改用户：密码留空表示不改
     */
    @PutMapping("/users")
    public R<SysUser> updateUser(@RequestBody SysUser user) {
        if (user.getId() == null) {
            throw new BusinessException("缺少用户ID");
        }
        if (userMapper.selectById(user.getId()) == null) {
            throw new BusinessException(404, "用户不存在");
        }
        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            user.setPassword(null); // MyBatis-Plus 默认忽略 null 字段
        }
        userMapper.updateById(user);
        user.setPassword(null);
        return R.ok(user);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/users/{id}")
    public R<Void> deleteUser(@PathVariable Long id) {
        userMapper.deleteById(id);
        return R.ok();
    }

    /**
     * 角色列表（管理端下拉框）
     */
    @GetMapping("/roles")
    public R<List<SysRole>> roles() {
        return R.ok(roleMapper.selectList(Wrappers.<SysRole>emptyWrapper()));
    }
}
