package org.huangge.es;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Elasticsearch 连接配置，对应 application.yml 中的 es.* 配置项。
 *
 * @author huangge
 * @since 2026-11-17
 */
@Data
@ConfigurationProperties(prefix = "es")
public class EsProperties {

    /** ES 地址，如 http://localhost:1200 */
    private String uri = "http://localhost:9200";

    /** 用户名，未开启安全认证时留空 */
    private String username;

    /** 密码 */
    private String password;

    /** 连接超时（毫秒） */
    private int connectTimeout = 3000;

    /** 读取超时（毫秒） */
    private int socketTimeout = 5000;
}
