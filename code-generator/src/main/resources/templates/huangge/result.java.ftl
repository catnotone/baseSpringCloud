package ${resultPackage};

import lombok.Data;

import java.io.Serializable;

/**
 * <p>
 * 统一返回体
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Data
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    private static final int SUCCESS_CODE = 200;

    private static final int FAILED_CODE = 500;

    /**
     * 状态码：200 成功，500 失败
     */
    private Integer code;

    /**
     * 提示信息
     */
    private String message;

    /**
     * 业务数据
     */
    private T data;

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(SUCCESS_CODE);
        result.setMessage("success");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> failed() {
        return failed("failed");
    }

    public static <T> Result<T> failed(String message) {
        return failed(FAILED_CODE, message);
    }

    public static <T> Result<T> failed(Integer code, String message) {
        Result<T> result = new Result<>();
        result.setCode(code);
        result.setMessage(message);
        return result;
    }

}
