package org.huangge.codegenerator.core;

import com.baomidou.mybatisplus.generator.AutoGenerator;
import com.baomidou.mybatisplus.generator.config.DataSourceConfig;
import com.baomidou.mybatisplus.generator.config.GlobalConfig;
import com.baomidou.mybatisplus.generator.config.InjectionConfig;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.PackageConfig;
import com.baomidou.mybatisplus.generator.config.StrategyConfig;
import com.baomidou.mybatisplus.generator.config.TemplateConfig;
import com.baomidou.mybatisplus.generator.config.TemplateType;
import com.baomidou.mybatisplus.generator.config.builder.ConfigBuilder;
import com.baomidou.mybatisplus.generator.config.po.TableInfo;
import com.baomidou.mybatisplus.generator.config.rules.DateType;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;
import freemarker.template.Configuration;
import freemarker.template.Template;
import org.huangge.codegenerator.config.GeneratorProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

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
import java.util.function.Consumer;

/**
 * 代码生成引擎，组织方式对齐参考项目 code-generater 的 Generator：
 * 每张表依次执行 entity、service、List/Save/Update Req、Res 六次生成，
 * 产物为 entity/、mapper/、service/I*Service、service/impl/、controller/、
 * controller/Req/&lt;Entity&gt;/、controller/Res/&lt;Entity&gt;/，不生成 Mapper XML。
 */
@Service
public class GeneratorEngine {

    private static final Logger LOGGER = LoggerFactory.getLogger(GeneratorEngine.class);

    private static final String TEMPLATE_DIR = "/templates/";

    private static final String SUPPORT_DIR = "/support/";

    private static final String DATE_PATTERN = "yyyy-MM-dd";

    private static final Configuration FREEMARKER = new Configuration(Configuration.DEFAULT_INCOMPATIBLE_IMPROVEMENTS);

    static {
        FREEMARKER.setClassForTemplateLoading(GeneratorEngine.class, "/");
        FREEMARKER.setDefaultEncoding("UTF-8");
    }

    private final GeneratorProperties properties;

    public GeneratorEngine(GeneratorProperties properties) {
        this.properties = properties;
    }

    /**
     * 一次生成任务的四类 DTO，对应参考项目的 codeGenerator(..., "controller.Req", "List%sReq", true) 等调用。
     */
    private record DtoSpec(String fileNameFormat, String template, String packagePrefix) {
    }

    private static final List<DtoSpec> DTO_SPECS = List.of(
            new DtoSpec("List%sReq", TEMPLATE_DIR + "ListEntityReq.java", "controller.Req."),
            new DtoSpec("Save%sReq", TEMPLATE_DIR + "SaveEntityReq.java", "controller.Req."),
            new DtoSpec("Update%sReq", TEMPLATE_DIR + "UpdateEntityReq.java", "controller.Req."),
            new DtoSpec("%sRes", TEMPLATE_DIR + "EntityRes.java", "controller.Res.")
    );

    /**
     * @param tables      表名，可多表；为空或含 all 表示整库
     * @param module      目标模块目录名，为空取配置 generator.target.module
     * @param basePackage 目标基础包名，为空取配置 generator.base-package
     * @return 实际生成的表与文件绝对路径
     */
    public synchronized Map<String, Object> generate(List<String> tables, String module, String basePackage) {
        String targetModule = firstText(module, properties.getTarget().getModule());
        if (!StringUtils.hasText(targetModule)) {
            throw new IllegalArgumentException("未指定目标模块，请配置 generator.target.module 或传入 module 参数");
        }
        String targetPackage = firstText(basePackage, properties.getBasePackage());
        if (!StringUtils.hasText(targetPackage)) {
            throw new IllegalArgumentException("未指定目标基础包，请配置 generator.base-package 或传入 base-package 参数");
        }
        List<String> tableNames = normalizeTables(tables);
        String[] includes = isAllTables(tableNames) ? new String[0] : tableNames.toArray(new String[0]);

        Path moduleDir = Paths.get(properties.getTarget().getProjectRoot())
                .toAbsolutePath()
                .normalize()
                .resolve(targetModule);
        String javaDir = moduleDir.resolve("src").resolve("main").resolve("java").toString();

        String supportPackage = targetPackage + ".config.common";
        Map<String, Object> customMap = new HashMap<>();
        customMap.put("supportPackage", supportPackage);
        customMap.put("entityPackage", targetPackage + ".entity");

        List<String> files = new ArrayList<>(writeSupportClasses(javaDir, targetPackage));

        // 1. entity：templates/entity.java -> entity/${entity}.java
        ConfigBuilder entityConfig = run(includes, javaDir, targetPackage, "entity", customMap,
                new TemplateConfig.Builder()
                        .disable(TemplateType.MAPPER, TemplateType.XML, TemplateType.SERVICE,
                                TemplateType.SERVICE_IMPL, TemplateType.CONTROLLER)
                        .entity(TEMPLATE_DIR + "entity.java")
                        .build(),
                strategy -> {
                    strategy.entityBuilder()
                            .javaTemplate(TEMPLATE_DIR + "entity.java")
                            .enableTableFieldAnnotation()
                            .logicDeleteColumnName("is_delete");
                    strategy.mapperBuilder().disable();
                    strategy.serviceBuilder().disable();
                    strategy.controllerBuilder().disable();
                    if (properties.isOverwrite()) {
                        strategy.entityBuilder().enableFileOverride();
                    }
                });
        List<TableInfo> tableInfos = entityConfig.getTableInfoList();
        for (TableInfo table : tableInfos) {
            files.add(pathOf(entityConfig, OutputFile.entity, table.getEntityName() + ".java"));
        }

        // 2. service：templates/mapper|service|serviceImpl|controller -> mapper/ service/ service/impl/ controller/
        ConfigBuilder serviceConfig = run(includes, javaDir, targetPackage, "service", customMap,
                new TemplateConfig.Builder()
                        .disable(TemplateType.ENTITY, TemplateType.XML)
                        .mapper(TEMPLATE_DIR + "mapper.java")
                        .service(TEMPLATE_DIR + "service.java")
                        .serviceImpl(TEMPLATE_DIR + "serviceImpl.java")
                        .controller(TEMPLATE_DIR + "controller.java")
                        .build(),
                strategy -> {
                    strategy.entityBuilder().disable();
                    strategy.mapperBuilder()
                            .mapperTemplate(TEMPLATE_DIR + "mapper.java")
                            .disableMapperXml()
                            .superClass(supportPackage + ".EasyBaseMapper");
                    strategy.serviceBuilder()
                            .serviceTemplate(TEMPLATE_DIR + "service.java")
                            .serviceImplTemplate(TEMPLATE_DIR + "serviceImpl.java");
                    strategy.controllerBuilder()
                            .template(TEMPLATE_DIR + "controller.java")
                            .enableRestStyle();
                    if (properties.isOverwrite()) {
                        strategy.mapperBuilder().enableFileOverride();
                        strategy.serviceBuilder().enableFileOverride();
                        strategy.controllerBuilder().enableFileOverride();
                    }
                });
        for (TableInfo table : tableInfos) {
            files.add(pathOf(serviceConfig, OutputFile.mapper, table.getMapperName() + ".java"));
            files.add(pathOf(serviceConfig, OutputFile.service, table.getServiceName() + ".java"));
            files.add(pathOf(serviceConfig, OutputFile.serviceImpl, table.getServiceImplName() + ".java"));
            files.add(pathOf(serviceConfig, OutputFile.controller, table.getControllerName() + ".java"));
        }

        // 3. Req/Res：每张表四次，包名 controller.Req.<Entity> / controller.Res.<Entity>
        for (TableInfo table : tableInfos) {
            String entityName = table.getEntityName();
            for (DtoSpec spec : DTO_SPECS) {
                ConfigBuilder dtoConfig = run(new String[]{table.getName()}, javaDir, targetPackage,
                        spec.packagePrefix() + entityName, customMap,
                        new TemplateConfig.Builder()
                                .disable(TemplateType.MAPPER, TemplateType.XML, TemplateType.SERVICE,
                                        TemplateType.SERVICE_IMPL, TemplateType.CONTROLLER)
                                .entity(spec.template())
                                .build(),
                        strategy -> {
                            strategy.entityBuilder()
                                    .javaTemplate(spec.template())
                                    .formatFileName(spec.fileNameFormat())
                                    .enableTableFieldAnnotation()
                                    .logicDeleteColumnName("is_delete");
                            strategy.mapperBuilder().disable();
                            strategy.serviceBuilder().disable();
                            strategy.controllerBuilder().disable();
                            if (properties.isOverwrite()) {
                                strategy.entityBuilder().enableFileOverride();
                            }
                        });
                files.add(pathOf(dtoConfig, OutputFile.entity,
                        String.format(spec.fileNameFormat(), entityName) + ".java"));
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("module", targetModule);
        result.put("basePackage", targetPackage);
        result.put("tables", tableInfos.stream().map(TableInfo::getName).toList());
        result.put("files", files);
        LOGGER.info("代码生成完成：module={}, basePackage={}, tables={}", targetModule, targetPackage,
                result.get("tables"));
        return result;
    }

    private ConfigBuilder run(String[] includes, String javaDir, String targetPackage, String entityPackage,
                              Map<String, Object> customMap, TemplateConfig templateConfig,
                              Consumer<StrategyConfig> customizer) {
        StrategyConfig.Builder strategyBuilder = new StrategyConfig.Builder();
        if (includes.length > 0) {
            strategyBuilder.addInclude(includes);
        }
        String[] prefixes = splitTablePrefixes();
        if (prefixes.length > 0) {
            strategyBuilder.addTablePrefix(prefixes);
        }
        StrategyConfig strategyConfig = strategyBuilder.build();
        customizer.accept(strategyConfig);

        GlobalConfig globalConfig = new GlobalConfig.Builder()
                .author(properties.getAuthor())
                .outputDir(javaDir)
                .dateType(DateType.ONLY_DATE)
                .disableOpenDir()
                .build();

        PackageConfig packageConfig = new PackageConfig.Builder()
                .parent(targetPackage)
                .moduleName("")
                .entity(entityPackage)
                .mapper("mapper")
                .service("service")
                .serviceImpl("service.impl")
                .xml("mapper")
                .controller("controller")
                .build();

        DataSourceConfig dataSourceConfig = new DataSourceConfig.Builder(
                properties.getDatasource().getUrl(),
                properties.getDatasource().getUsername(),
                properties.getDatasource().getPassword())
                .build();

        AutoGenerator generator = new AutoGenerator(dataSourceConfig)
                .global(globalConfig)
                .packageInfo(packageConfig)
                .template(templateConfig)
                .strategy(strategyConfig)
                .injection(new InjectionConfig.Builder().customMap(customMap).build());
        generator.execute(new FreemarkerTemplateEngine());
        return generator.getConfig();
    }

    private String pathOf(ConfigBuilder config, OutputFile outputFile, String fileName) {
        String dir = config.getPathInfo().get(outputFile);
        return dir == null ? null : Paths.get(dir, fileName).toAbsolutePath().toString();
    }

    /**
     * 生成参考项目在 config.common / config.common.util 下的支撑类，缺少目标模块依赖时补齐一次即可。
     */
    private List<String> writeSupportClasses(String javaDir, String targetPackage) {
        String supportPackage = targetPackage + ".config.common";
        Map<String, Object> model = new HashMap<>();
        model.put("basePackage", targetPackage);
        model.put("author", properties.getAuthor());
        model.put("date", new SimpleDateFormat(DATE_PATTERN).format(new Date()));

        Path root = Paths.get(javaDir);
        Path commonDir = root.resolve(supportPackage.replace('.', '/'));
        Path utilDir = commonDir.resolve("util");
        List<String> files = new ArrayList<>();
        files.add(render("BaseRes.java.ftl", model, commonDir, "BaseRes.java"));
        files.add(render("PageReq.java.ftl", model, commonDir, "PageReq.java"));
        files.add(render("QueryMethodWrapper.java.ftl", model, commonDir, "QueryMethodWrapper.java"));
        files.add(render("QueryType.java.ftl", model, commonDir, "QueryType.java"));
        files.add(render("EasyBaseMapper.java.ftl", model, commonDir, "EasyBaseMapper.java"));
        files.add(render("BeanUtils.java.ftl", model, utilDir, "BeanUtils.java"));
        files.add(render("QueryWrapperUtils.java.ftl", model, utilDir, "QueryWrapperUtils.java"));
        return files;
    }

    private String render(String templateName, Map<String, Object> model, Path dir, String fileName) {
        Path file = dir.resolve(fileName);
        try {
            if (Files.exists(file) && !properties.isOverwrite()) {
                return file.toAbsolutePath().toString();
            }
            Template template = FREEMARKER.getTemplate("support/" + templateName, "UTF-8");
            StringWriter writer = new StringWriter();
            template.process(model, writer);
            Files.createDirectories(dir);
            Files.write(file, writer.toString().getBytes(StandardCharsets.UTF_8));
            return file.toAbsolutePath().toString();
        } catch (Exception e) {
            throw new IllegalStateException("生成文件失败：" + file, e);
        }
    }

    private List<String> normalizeTables(List<String> tables) {
        List<String> source = (tables == null || tables.isEmpty()) ? properties.getTables() : tables;
        if (source == null) {
            return new ArrayList<>();
        }
        return source.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .toList();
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

    private String firstText(String value, String fallback) {
        return StringUtils.hasText(value) ? value.trim() : fallback;
    }
}
