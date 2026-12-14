package org.huangge.codegenerator.service;

import com.baomidou.mybatisplus.generator.AutoGenerator;
import com.baomidou.mybatisplus.generator.config.DataSourceConfig;
import com.baomidou.mybatisplus.generator.config.GlobalConfig;
import com.baomidou.mybatisplus.generator.config.InjectionConfig;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.PackageConfig;
import com.baomidou.mybatisplus.generator.config.StrategyConfig;
import com.baomidou.mybatisplus.generator.config.builder.ConfigBuilder;
import com.baomidou.mybatisplus.generator.config.builder.Controller;
import com.baomidou.mybatisplus.generator.config.builder.Entity;
import com.baomidou.mybatisplus.generator.config.builder.Mapper;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.huangge.codegenerator.config.GeneratorProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.File;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 按「数据库表 -> 目标模块源码目录」执行代码生成。
 */
@Service
public class CodeGenerateService {

    private static final Logger LOGGER = LoggerFactory.getLogger(CodeGenerateService.class);

    private static final String TEMPLATE_DIR = "/templates/huangge/";

    private final GeneratorProperties properties;

    public CodeGenerateService(GeneratorProperties properties) {
        this.properties = properties;
    }

    /**
     * @param tables      表名，可多表；为空或含 all 表示整库
     * @param module      目标模块目录名，为空取配置 generator.target.module
     * @param basePackage 目标基础包名，为空取配置 generator.base-package
     * @return 实际生成的表与文件绝对路径
     */
    public Map<String, Object> generate(List<String> tables, String module, String basePackage) {
        String targetModule = StringUtils.hasText(module) ? module.trim() : properties.getTarget().getModule();
        if (!StringUtils.hasText(targetModule)) {
            throw new IllegalArgumentException("未指定目标模块，请配置 generator.target.module 或传入 module 参数");
        }
        String targetPackage = StringUtils.hasText(basePackage) ? basePackage.trim() : properties.getBasePackage();
        List<String> targetTables = normalizeTables(tables);

        Path moduleDir = Paths.get(properties.getTarget().getProjectRoot())
                .toAbsolutePath()
                .normalize()
                .resolve(targetModule);
        String javaDir = moduleDir.resolve("src").resolve("main").resolve("java").toString();
        String xmlDir = moduleDir.resolve("src").resolve("main").resolve("resources").resolve("mapper").toString();

        StrategyConfig.Builder strategyBuilder = new StrategyConfig.Builder();
        if (!isAllTables(targetTables)) {
            strategyBuilder.addInclude(targetTables);
        }
        String[] prefixes = splitTablePrefixes();
        if (prefixes.length > 0) {
            strategyBuilder.addTablePrefix(prefixes);
        }
        StrategyConfig strategyConfig = strategyBuilder.build();

        Entity.Builder entityBuilder = strategyConfig.entityBuilder()
                .enableTableFieldAnnotation()
                .disableSerialVersionUID()
                .javaTemplate(TEMPLATE_DIR + "entity.java");
        Mapper.Builder mapperBuilder = strategyConfig.mapperBuilder()
                .mapperTemplate(TEMPLATE_DIR + "mapper.java")
                .mapperXmlTemplate(TEMPLATE_DIR + "mapper.xml")
                .enableBaseResultMap()
                .enableBaseColumnList();
        com.baomidou.mybatisplus.generator.config.builder.Service.Builder serviceBuilder = strategyConfig.serviceBuilder()
                .formatServiceFileName("%sService")
                .serviceTemplate(TEMPLATE_DIR + "service.java")
                .serviceImplTemplate(TEMPLATE_DIR + "serviceImpl.java");
        Controller.Builder controllerBuilder = strategyConfig.controllerBuilder()
                .enableRestStyle()
                .template(TEMPLATE_DIR + "controller.java");

        if (properties.isOverwrite()) {
            entityBuilder.enableFileOverride();
            mapperBuilder.enableFileOverride();
            serviceBuilder.enableFileOverride();
            controllerBuilder.enableFileOverride();
        }

        GlobalConfig globalConfig = new GlobalConfig.Builder()
                .author(properties.getAuthor())
                .outputDir(javaDir)
                .disableOpenDir()
                .build();

        Map<OutputFile, String> pathInfo = new HashMap<>();
        pathInfo.put(OutputFile.xml, xmlDir);
        PackageConfig packageConfig = new PackageConfig.Builder()
                .parent(targetPackage)
                .moduleName("")
                .entity("entity")
                .mapper("mapper")
                .service("service")
                .serviceImpl("serviceImpl")
                .xml("mapper")
                .controller("controller")
                .pathInfo(pathInfo)
                .build();

        DataSourceConfig dataSourceConfig = new DataSourceConfig.Builder(
                properties.getDatasource().getUrl(),
                properties.getDatasource().getUsername(),
                properties.getDatasource().getPassword())
                .build();

        AutoGenerator generator = new AutoGenerator(dataSourceConfig)
                .global(globalConfig)
                .packageInfo(packageConfig)
                .strategy(strategyConfig);
        generator.execute(new FreemarkerTemplateEngine());

        ConfigBuilder config = generator.getConfig();
        List<TableInfo> tableInfoList = config.getTableInfoList();
        Map<OutputFile, String> paths = config.getPathInfo();
        List<String> files = new ArrayList<>();
        for (TableInfo table : tableInfoList) {
            files.add(new File(paths.get(OutputFile.entity), table.getEntityName() + ".java").getAbsolutePath());
            files.add(new File(paths.get(OutputFile.mapper), table.getMapperName() + ".java").getAbsolutePath());
            files.add(new File(paths.get(OutputFile.service), table.getServiceName() + ".java").getAbsolutePath());
            files.add(new File(paths.get(OutputFile.serviceImpl), table.getServiceImplName() + ".java").getAbsolutePath());
            files.add(new File(paths.get(OutputFile.controller), table.getControllerName() + ".java").getAbsolutePath());
            files.add(new File(paths.get(OutputFile.xml), table.getXmlName() + ".xml").getAbsolutePath());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("module", targetModule);
        result.put("basePackage", targetPackage);
        result.put("tables", tableInfoList.stream().map(TableInfo::getName).collect(Collectors.toList()));
        result.put("files", files);
        LOGGER.info("代码生成完成：module={}, basePackage={}, tables={}", targetModule, targetPackage,
                result.get("tables"));
        return result;
    }

    private List<String> normalizeTables(List<String> tables) {
        List<String> source = (tables == null || tables.isEmpty()) ? properties.getTables() : tables;
        if (source == null) {
            return new ArrayList<>();
        }
        return source.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .collect(Collectors.toList());
    }

    private boolean isAllTables(List<String> tables) {
        return tables.isEmpty() || tables.stream().anyMatch("all"::equalsIgnoreCase);
    }

    private String[] splitTablePrefixes() {
        String prefix = properties.getTablePrefix();
        if (!StringUtils.hasText(prefix)) {
            return new String[0];
        }
        return Arrays.stream(prefix.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .toArray(String[]::new);
    }
}
