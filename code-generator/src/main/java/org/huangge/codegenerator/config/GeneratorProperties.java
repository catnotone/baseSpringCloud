package org.huangge.codegenerator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.ArrayList;
import java.util.List;

/**
 * 代码生成器配置，全部可通过 application.yml 或启动参数覆盖，例如：
 * {@code --generator.tables=shop,user --generator.target.module=user-service --generator.base-package=org.huangge.userservice}
 */
@ConfigurationProperties(prefix = "generator")
public class GeneratorProperties {

    /**
     * 代码来源数据库
     */
    private Datasource datasource = new Datasource();

    /**
     * 代码生成目标
     */
    private Target target = new Target();

    /**
     * 目标模块基础包名，例如 org.huangge.orderservice
     */
    private String basePackage = "org.huangge";

    /**
     * 生成文件的作者
     */
    private String author = "huangge";

    /**
     * 需要剔除的表前缀，多个用英文逗号分隔
     */
    private String tablePrefix = "";

    /**
     * 需要生成的表名，支持多表；为空或包含 all 表示整库
     */
    private List<String> tables = new ArrayList<>();

    /**
     * 目标文件已存在时是否覆盖
     */
    private boolean overwrite = true;

    /**
     * 启动时是否立即按当前配置生成一次
     */
    private boolean autoRun = false;

    public Datasource getDatasource() {
        return datasource;
    }

    public void setDatasource(Datasource datasource) {
        this.datasource = datasource;
    }

    public Target getTarget() {
        return target;
    }

    public void setTarget(Target target) {
        this.target = target;
    }

    public String getBasePackage() {
        return basePackage;
    }

    public void setBasePackage(String basePackage) {
        this.basePackage = basePackage;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getTablePrefix() {
        return tablePrefix;
    }

    public void setTablePrefix(String tablePrefix) {
        this.tablePrefix = tablePrefix;
    }

    public List<String> getTables() {
        return tables;
    }

    public void setTables(List<String> tables) {
        this.tables = tables;
    }

    public boolean isOverwrite() {
        return overwrite;
    }

    public void setOverwrite(boolean overwrite) {
        this.overwrite = overwrite;
    }

    public boolean isAutoRun() {
        return autoRun;
    }

    public void setAutoRun(boolean autoRun) {
        this.autoRun = autoRun;
    }

    public static class Datasource {

        private String url = "jdbc:mysql://localhost:3306/ai";

        private String username = "root";

        private String password = "root";

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }
    }

    public static class Target {

        /**
         * 项目根目录，相对启动时的工作目录；从项目根执行 java -jar 时保持默认即可
         */
        private String projectRoot = ".";

        /**
         * 目标子模块目录名，例如 order-service、user-service
         */
        private String module = "order-service";

        public String getProjectRoot() {
            return projectRoot;
        }

        public void setProjectRoot(String projectRoot) {
            this.projectRoot = projectRoot;
        }

        public String getModule() {
            return module;
        }

        public void setModule(String module) {
            this.module = module;
        }
    }
}
