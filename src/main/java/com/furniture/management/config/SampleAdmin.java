package com.furniture.management.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@lombok.RequiredArgsConstructor
public class SampleAdmin implements ApplicationRunner {
    private final JdbcTemplate jdbc;
    private final PasswordEncoder encoder;
    private final Environment env;
    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (jdbc.queryForObject("SELECT COUNT(*) FROM user", Integer.class) != 0) return;
        String input = env.getRequiredProperty("FURNITURE_ADMIN_PASSWORD");
        if (input.isBlank() || input.length() < 12) {
            throw new IllegalArgumentException("请通过 FURNITURE_ADMIN_PASSWORD 设置至少 12 位的本地初始密码");
        }
        jdbc.update("INSERT INTO user (username,password,real_name,status,create_time,update_time) VALUES ('demo',?,'演示管理员',1,CAST(UNIX_TIMESTAMP() AS DECIMAL(20,0)) * 1000,CAST(UNIX_TIMESTAMP() AS DECIMAL(20,0)) * 1000)", encoder.encode(input));
        jdbc.update("INSERT INTO user_role (user_id,role_id) SELECT u.id,r.id FROM user u CROSS JOIN role r WHERE u.username='demo' AND r.role_name='ADMIN'");
    }
}
