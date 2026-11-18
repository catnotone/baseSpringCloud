package org.huangge.codegenerator;

import org.huangge.codegenerator.config.GeneratorProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.web.context.annotation.RequestScope;

/**
 * 独立的 MyBatis-Plus 代码生成器服务。
 * 启动后通过 /generator/generate 为其他业务模块生成 CRUD 代码。
 */
@SpringBootApplication
@EnableConfigurationProperties(GeneratorProperties.class)
@RequestScope
public class CodeGeneratorApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodeGeneratorApplication.class, args);
    }

}
