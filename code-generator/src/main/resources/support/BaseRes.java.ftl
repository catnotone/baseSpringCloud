package ${basePackage}.config.common;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.Map;

/**
 * 统一返回体。
 *
 * @author ${author}
 * @since ${date}
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class BaseRes<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final Integer CODE_SUCCESS = 200;

    public static final Integer CODE_FAILURE = 500;

    public static final Integer CODE_PARAM = 400;

    public static final String MSG_SUCCESS = "操作成功";

    public static final String MSG_FAILURE = "操作失败";

    private Integer code;

    private String msg;

    private T data;

    private Integer pageNum;

    private Integer pageSize;

    private Long total;

    private Long totalPage;

    private Boolean encryption;

    private Map<String, Object> other;

    private BaseRes(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }

    private BaseRes(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> BaseRes<T> Success() {
        return new BaseRes<>(CODE_SUCCESS, MSG_SUCCESS);
    }

    public static <T> BaseRes<T> Success(T data) {
        return new BaseRes<>(CODE_SUCCESS, MSG_SUCCESS, data);
    }

    public static <T> BaseRes<T> Success(String msg, T data) {
        return new BaseRes<>(CODE_SUCCESS, msg, data);
    }

    public static <T> BaseRes<T> SuccessLimit(IPage<?> page, T data) {
        BaseRes<T> baseRes = new BaseRes<>(CODE_SUCCESS, MSG_SUCCESS, data);
        if (page != null) {
            baseRes.setPageNum((int) page.getCurrent());
            baseRes.setPageSize((int) page.getSize());
            baseRes.setTotal(page.getTotal());
            baseRes.setTotalPage(page.getPages());
        }
        return baseRes;
    }

    public static <T> BaseRes<T> Failure() {
        return new BaseRes<>(CODE_FAILURE, MSG_FAILURE);
    }

    public static <T> BaseRes<T> Failure(String msg) {
        return new BaseRes<>(CODE_FAILURE, msg);
    }

    public static <T> BaseRes<T> Failure(Integer code, String msg) {
        return new BaseRes<>(code, msg);
    }

    public static <T> BaseRes<T> FailureParam(String msg) {
        return new BaseRes<>(CODE_PARAM, msg);
    }

    public static void isNull(Object obj, String msg) {
        if (obj == null) {
            throw new IllegalArgumentException(msg);
        }
    }

    public static void isNotNull(Object obj, String msg) {
        if (obj != null) {
            throw new IllegalArgumentException(msg);
        }
    }

    public static void IF(Boolean expression, String msg) {
        if (Boolean.TRUE.equals(expression)) {
            throw new IllegalArgumentException(msg);
        }
    }
}
