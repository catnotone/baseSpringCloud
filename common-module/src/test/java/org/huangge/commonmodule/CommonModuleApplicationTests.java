package org.huangge.commonmodule;

import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * common-module 是工具库，本身没有启动类，这里用一个最小配置类验证 Boot 3.5.6 下上下文可加载。
 */
@SpringBootTest(classes = CommonModuleApplicationTests.TestApplication.class)
class CommonModuleApplicationTests {

    @SpringBootConfiguration
    @EnableAutoConfiguration
    static class TestApplication {
    }

    @Test
    void contextLoads() {
    }

}
