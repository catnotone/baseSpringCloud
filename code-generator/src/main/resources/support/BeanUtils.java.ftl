package ${basePackage}.config.common.util;

import java.util.ArrayList;
import java.util.List;

/**
 * 对象转换工具。
 *
 * @author ${author}
 * @since ${date}
 */
public class BeanUtils {

    /**
     * 单个对象转换。
     */
    public static <T> T convertor(Object source, Class<T> dest) {
        if (source == null) {
            return null;
        }
        try {
            T target = dest.getDeclaredConstructor().newInstance();
            org.springframework.beans.BeanUtils.copyProperties(source, target);
            return target;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("对象转换失败：" + dest.getName(), e);
        }
    }

    /**
     * 属性拷贝到已有对象。
     */
    public static void convertor(Object source, Object target) {
        if (source == null || target == null) {
            return;
        }
        org.springframework.beans.BeanUtils.copyProperties(source, target);
    }

    /**
     * 集合对象转换。
     */
    public static <T> List<T> pojoDtoCollectionConvertor(List<?> source, Class<T> dest) {
        List<T> result = new ArrayList<>();
        if (source == null) {
            return result;
        }
        for (Object item : source) {
            result.add(convertor(item, dest));
        }
        return result;
    }
}
