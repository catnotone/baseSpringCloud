package org.huangge.codegenerator.runner;

import org.huangge.codegenerator.config.GeneratorProperties;
import org.huangge.codegenerator.core.GeneratorEngine;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 当 generator.auto-run=true 时，启动即按配置生成一次，便于命令行一次性使用。
 */
@Component
public class GeneratorRunner implements ApplicationRunner {

    private static final Logger LOGGER = LoggerFactory.getLogger(GeneratorRunner.class);

    private final GeneratorEngine generatorEngine;

    private final GeneratorProperties properties;

    public GeneratorRunner(GeneratorEngine generatorEngine, GeneratorProperties properties) {
        this.generatorEngine = generatorEngine;
        this.properties = properties;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!properties.isAutoRun()) {
            return;
        }
        LOGGER.info("generator.auto-run=true，开始按当前配置生成代码");
        LOGGER.info("生成结果：{}", generatorEngine.generate(properties.getTables(), null, null));
    }
}
