package org.huangge.orderservice.es;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Elasticsearch 连接配置，对应 application.yml 中的 es.* 配置项。
 */
@ConfigurationProperties(prefix = "es")
public class EsProperties {

    /** ES 地址，本地默认 http://localhost:9200 */
    private String uri = "http://localhost:9200";

    /** 用户名，ES 关闭安全认证时留空 */
    private String username = "";

    /** 密码，ES 关闭安全认证时留空 */
    private String password = "";

    /** 连接超时（毫秒） */
    private int connectTimeout = 3000;

    /** 读取超时（毫秒） */
    private int socketTimeout = 5000;

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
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

    public int getConnectTimeout() {
        return connectTimeout;
    }

    public void setConnectTimeout(int connectTimeout) {
        this.connectTimeout = connectTimeout;
    }

    public int getSocketTimeout() {
        return socketTimeout;
    }

    public void setSocketTimeout(int socketTimeout) {
        this.socketTimeout = socketTimeout;
    }
}
