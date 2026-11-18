package ${basePackage}.config.common;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serializable;

/**
 * 分页请求基类。
 *
 * @author ${author}
 * @since ${date}
 */
@Data
public class PageReq implements Serializable {

    private static final long serialVersionUID = 1L;

    @NotNull(message = "页数不能为空")
    private Integer pageNum = 1;

    @NotNull(message = "条数不能为空")
    private Integer pageSize = 10;

    private String sortField;

    private String sortOrder;
}
