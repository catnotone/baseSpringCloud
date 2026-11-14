package org.huangge.pointserver;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.context.annotation.RequestScope;

/**
 * 积分服务（point-server）的启动类，作为 Spring Boot 应用的入口。
 */
@SpringBootApplication
@RequestScope
public class PointServerApplication {

    /**
     * 应用程序主入口，负责启动整个积分服务。
     *
     * @param args 命令行启动参数
     */
    public static void main(String[] args) {
        // 启动 Spring Boot 应用，加载配置并初始化各类组件
        SpringApplication.run(PointServerApplication.class, args);
    }

}
