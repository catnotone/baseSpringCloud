package org.huangge.codegenerator.controller;

import org.huangge.codegenerator.config.GeneratorProperties;
import org.huangge.codegenerator.core.GeneratorEngine;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 代码生成入口。
 */
@RestController
@RequestMapping(value = "/generator")
public class GeneratorController {

    private final GeneratorEngine generatorEngine;

    private final GeneratorProperties properties;

    public GeneratorController(GeneratorEngine generatorEngine, GeneratorProperties properties) {
        this.generatorEngine = generatorEngine;
        this.properties = properties;
    }

    /**
     * 示例：GET /generator/generate?tables=shop,user&module=user-service&base-package=org.huangge.userservice
     */
    @GetMapping(value = "/generate")
    public Map<String, Object> generate(@RequestParam(name = "tables", required = false) List<String> tables,
                                        @RequestParam(name = "module", required = false) String module,
                                        @RequestParam(name = "base-package", required = false) String basePackage) {
        return generatorEngine.generate(tables, module, basePackage);
    }

    /**
     * 查看当前生效配置（不回显密码）。
     */
    @GetMapping(value = "/config")
    public Map<String, Object> config() {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("jdbcUrl", properties.getDatasource().getUrl());
        result.put("username", properties.getDatasource().getUsername());
        result.put("projectRoot", properties.getTarget().getProjectRoot());
        result.put("module", properties.getTarget().getModule());
        result.put("basePackage", properties.getBasePackage());
        result.put("tables", properties.getTables());
        result.put("tablePrefix", properties.getTablePrefix());
        result.put("author", properties.getAuthor());
        result.put("overwrite", properties.isOverwrite());
        result.put("autoRun", properties.isAutoRun());
        return result;
    }
}
