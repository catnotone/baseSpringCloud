# 按参考项目重做 code-generator 模块

## Context

当前 `code-generator` 是上一轮自建的实现：`CodeGenerateService` + `templates/huangge/` 下 10 个自定义模板（entity/mapper/xml/service/serviceImpl/controller + VO/Req/Resp/Result），产物分层为 `entity / mapper / service / serviceImpl / controller / vo / dto.req / dto.resp / common.result`。

用户要求改为照 `G:\project\new project\appService\code-generater`（下称"参考项目"）的组织方式重做，替换现有实现，且不能保留与参考不一致的自定义模板。生成器仍需能对任意子模块输出代码，保留 HTTP 触发 + 一次性命令行两种调用方式，最后用真实表 `shop` 生成到 `order-service` 并编译验证。

## 参考项目已确认的事实

- **pom**：Spring Boot 2.2.1 parent、Java 8、依赖版本全部硬编码；核心依赖 `mybatis-plus-generator:3.4.0` + freemarker + mysql-connector-java。
- **引擎**：只有一个无包名的 `Generator.java`，常量区（Author/ProjectURL/Parent/ProjectName/ModuleName/TableNames/CreateReqAndRes…）+ `main` 里 `Scanner` 确认后调用 **6 次** `codeGenerator(TableNames, entity 子包, 文件名模板, onlyEntity)`：
  - 3 次 Req：`codeGenerator(..., "controller.Req", "List%sReq"/"Save%sReq"/"Update%sReq", true)`
  - 1 次 Res：`codeGenerator(..., "controller.Res", "%sRes", true)`
  - 1 次 entity：`codeGenerator(..., "entity", "%s", false)`
  - 1 次 service：`codeGenerator(..., "service", "%s", false)`（同时产出 mapper/service/serviceImpl/controller，XML 置空）
- **模板**：9 个，`templates/entity.java.ftl`、`mapper.java.ftl`、`service.java.ftl`、`serviceImpl.java.ftl`、`controller.java.ftl`、`SaveEntityReq.java.ftl`、`UpdateEntityReq.java.ftl`、`ListEntityReq.java.ftl`、`EntityRes.java.ftl`。
- **产物布局**（以参考工程 `ShopBanner` 实测）：
  ```
  entity/ShopBanner.java
  mapper/ShopBannerMapper.java
  service/IShopBannerService.java
  service/impl/ShopBannerServiceImpl.java
  controller/ShopBannerController.java
  controller/Req/ShopBanner/{List,Save,Update}ShopBannerReq.java
  controller/Res/ShopBanner/ShopBannerRes.java
  ```
  注意：**不生成 Mapper XML**；Service 接口带 `I` 前缀；DTO 按表名首字母大写的实体名再分一层目录。
- **命名/接口约定**：`IShopBannerService extends IService<T>`，5 个方法 `saveX/deleteXById/updateX/listX/getXById`，统一返回 `BaseRes`；Controller 路由 `/{Entity}` + `/save{Entity}`、`/delete{Entity}ById/{id}`、`/update{Entity}`、`/list{Entity}`、`/get{Entity}ById/{id}`；列表请求 `List{Entity}Req extends PageReq`。
- **依赖的支撑类**（参考工程手写，baseSpringCloud 不存在，已读取源码）：
  `config.common.BaseRes`（统一返回体 + `Success/SuccessLimit/isNull`）、`PageReq`、`QueryMethodWrapper`、`QueryType`、`EasyBaseMapper`、`config.common.util.BeanUtils`（`convertor`/`pojoDtoCollectionConvertor`）、`QueryWrapperUtils`（反射读 `@QueryMethodWrapper` 构造 QueryWrapper/UpdateWrapper）。

## 方案

### 1. 新模块文件清单（code-generator）

```
code-generator/
├── pom.xml                                   # 保留（仅按需微调）
└── src/main/
    ├── java/org/huangge/codegenerator/
    │   ├── CodeGeneratorApplication.java      # 保留
    │   ├── config/GeneratorProperties.java    # 保留（数据源/target 模块/basePackage/author/tablePrefix/tables/overwrite/autoRun）
    │   ├── core/GeneratorEngine.java          # 新增：对应参考 Generator.java，6 次 run + 支撑类渲染
    │   ├── controller/GeneratorController.java# 保留：GET /generator/generate、/generator/config
    │   └── runner/GeneratorRunner.java        # 保留：auto-run 一次性执行
    └── resources/
        ├── application.yml                    # 保留（端口 20010）
        ├── templates/                         # 新增 9 个，与参考同名同结构
        │   ├── entity.java.ftl  mapper.java.ftl  service.java.ftl
        │   ├── serviceImpl.java.ftl  controller.java.ftl
        │   ├── SaveEntityReq.java.ftl  UpdateEntityReq.java.ftl
        │   ├── ListEntityReq.java.ftl  EntityRes.java.ftl
        └── support/                           # 新增 7 个：生成支撑类
            ├── BaseRes.java.ftl  PageReq.java.ftl
            ├── QueryMethodWrapper.java.ftl  QueryType.java.ftl
            ├── EasyBaseMapper.java.ftl
            ├── BeanUtils.java.ftl  QueryWrapperUtils.java.ftl
```

删除：`service/CodeGenerateService.java`、`resources/templates/huangge/`（全部 10 个旧模板）。

### 2. GeneratorEngine 的 6 次 run（与参考一一对应）

| # | 模板 | package.entity | 输出文件 |
|---|---|---|---|
| 1 | `templates/ListEntityReq.java` | `controller.Req.<Entity>` | `<java>/controller/Req/<Entity>/List<Entity>Req.java` |
| 2 | `templates/SaveEntityReq.java` | `controller.Req.<Entity>` | `<java>/controller/Req/<Entity>/Save<Entity>Req.java` |
| 3 | `templates/UpdateEntityReq.java` | `controller.Req.<Entity>` | `<java>/controller/Req/<Entity>/Update<Entity>Req.java` |
| 4 | `templates/EntityRes.java` | `controller.Res.<Entity>` | `<java>/controller/Res/<Entity>/<Entity>Res.java` |
| 5 | `templates/entity.java` | `entity` | `<java>/entity/<Entity>.java` |
| 6 | `templates/mapper.java + service.java + serviceImpl.java + controller.java` | `service` | `mapper/`、`service/`、`service/impl/`、`controller/` |

实现要点（MyBatis-Plus 3.5.6 与 3.4.0 的 API 差异）：
- 3.5.6 取消了 `GlobalConfig.setEntityName`，改用 `PackageConfig.Builder.pathInfo(Map<OutputFile,String>)` 精确指定 `OutputFile.ENTITY` 的绝对文件路径，从而实现 `List%sReq` 这类自定义文件名；4 个 DTO 分别独立 run，避免 `package.entity` 冲突。
- 每次 run 用 `TemplateConfig` 只启用本类模板（其余置 null），等价于参考的 `setXml(null)/setMapper(null)…`；不产出 XML。
- `PackageConfig.serviceImpl("service.impl")`，与参考 `service/impl` 一致；`service` 目录下模板内写死 `I${entity}Service`，与参考一致。
- `strategyConfig.mapperBuilder().superMapperClass(<base>.config.common.EasyBaseMapper)`、`entityBuilder().enableTableFieldAnnotation().enableSerialVersionUID()`、`logicDeleteFieldName("is_delete")`、`controllerBuilder().enableRestStyle()`，与参考 StrategyConfig 对齐。
- 覆盖开关：`properties.overwrite` 为真时对 entity/mapper/service/controller builder 调 `enableFileOverride()`。
- 表名支持多表与 `all`（`addInclude`），表前缀 `addTablePrefix`，沿用现有 `GeneratorProperties` 语义。
- 模板内不写死 `com.shop.card...`：通过 `InjectionConfig.customMap` 注入 `supportPackage`、`entityPackage`、`reqPackage`、`respPackage`，模板用 `${supportPackage}` 等变量。
- 支撑类在每次生成时渲染一次到 `<base>.config.common` 与 `.config.common.util`（已存在且未开启覆盖则跳过）。

### 3. 适配 baseSpringCloud 的差异（会写进最终对照表）

| 参考项目 | 新实现 | 原因 |
|---|---|---|
| Boot 2.2.1 / Java 8 | Boot 3.5.6 / Java 17（父 pom，版本走 BOM） | 工程基线 |
| mybatis-plus-generator 3.4.0（硬编码） | 3.5.6（根 BOM `${mybatis-plus.version}`） | 根 pom 已在管理 |
| `javax.validation.*`、`javax.annotation.Resource` | `jakarta.*` | Boot 3 |
| `io.swagger.annotations.@Api/@ApiModel/@ApiModelProperty` | 去掉，字段改用 Javadoc 注释 | 项目未引入 swagger；避免为注解新增依赖 |
| PageHelper `PageHelper.startPage` + `PageInfo` | MP `Page<T>` + `mapper.selectPage` | 项目未引入 PageHelper |
| `BeanUtils`（hutool/commons-lang3/jboss-logging） | 同名 API，内部用 Spring `BeanUtils.copyProperties` | 不新增依赖 |
| `QueryWrapperUtils`（commons-lang3） | 同名实现，改 Spring `StringUtils.hasText` | 不新增依赖 |
| `EasyBaseMapper`（hutool + InsertBatchSomeColumn） | 精简为 `extends BaseMapper<T>` + `getOne/getOneById` | 避免注册自定义 SqlInjector |
| 支撑类由各业务工程手写 | 生成器输出到目标模块 `config.common(.util)` | 新工程开箱可用 |
| 硬编码 Mapper SQL `where id = #{id}` | `where ${table.keyColumn!'id'} = #{id}` | 任意表主键列不同 |
| `Scanner` 交互式执行 | HTTP `GET /generator/generate` + 一次性命令行（`--spring.main.web-application-type=none --generator.auto-run=true`） | 用户要求保留现有调用方式 |
| 目标路径硬编码 `app-order` | `generator.target.module` / `module` 参数，任意子模块 | 用户要求 |

### 4. 目标模块改动

- `order-service/pom.xml`：新增 `spring-boot-starter-validation`（`@Valid` + `jakarta.validation.constraints` 需要）。
- 清理上一版遗留产物，避免与新产物冲突：
  - 删除 `service/ShopService.java`、`serviceImpl/`（整个目录）、`vo/`、`dto/`、`common/result/`、`resources/mapper/ShopMapper.xml`
  - `entity/Shop.java`、`mapper/ShopMapper.java`、`controller/ShopController.java` 会被新产物覆盖

### 5. 验证

1. `mvn -B -pl code-generator -am -DskipTests package`（沙箱外执行）
2. 一次性命令行：`java -jar code-generator/target/code-generator-0.0.1-SNAPSHOT.jar --spring.main.web-application-type=none --generator.auto-run=true --generator.tables=shop`
3. 检查 `order-service` 产物是否与参考布局一致（含 `controller/Req/Shop`、`controller/Res/Shop`、`service/impl`）
4. `mvn -B -pl order-service -am -DskipTests compile`
5. 可选：启动 jar 后 `GET http://localhost:20010/generator/generate?tables=shop` 验证 HTTP 触发仍可用
6. 汇报：参考 vs 现实现差异对照、新模块文件清单、生成产物清单、编译结果

## 不做

- 不 git commit / push
- 不改动其他业务模块逻辑
- 不引入 swagger、pagehelper、hutool 等新依赖
