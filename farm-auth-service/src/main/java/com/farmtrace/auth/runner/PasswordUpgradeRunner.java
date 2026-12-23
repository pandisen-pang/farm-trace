package com.farmtrace.auth.runner;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.farmtrace.auth.entity.SysUser;
import com.farmtrace.auth.mapper.SysUserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 启动时把演示账号的明文密码升级为 BCrypt 密文。
 * <p>初始化 SQL 里为了可读性写的是明文，这里在首次启动时自动加密并回写，
 * 之后数据库中只保留密文。</p>
 */
@Component
public class PasswordUpgradeRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(PasswordUpgradeRunner.class);

    private final SysUserMapper userMapper;
    private final BCryptPasswordEncoder encoder;

    public PasswordUpgradeRunner(SysUserMapper userMapper, BCryptPasswordEncoder encoder) {
        this.userMapper = userMapper;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        List<SysUser> users = userMapper.selectList(Wrappers.<SysUser>emptyWrapper());
        int upgraded = 0;
        for (SysUser u : users) {
            String pwd = u.getPassword();
            if (pwd != null && !pwd.startsWith("$2")) {
                u.setPassword(encoder.encode(pwd));
                userMapper.updateById(u);
                upgraded++;
            }
        }
        if (upgraded > 0) {
            log.info("已将 {} 个账号的明文密码升级为 BCrypt 密文", upgraded);
        }
    }
}
