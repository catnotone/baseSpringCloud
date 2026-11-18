package ${basePackage}.config.common.util;

import ${basePackage}.config.common.QueryMethodWrapper;
import ${basePackage}.config.common.QueryType;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import org.springframework.util.StringUtils;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 根据请求对象上的 {@link QueryMethodWrapper} 构造查询/更新条件。
 *
 * @author ${author}
 * @since ${date}
 */
public class QueryWrapperUtils {

    public static <T> QueryWrapper<T> dealWithQuery(Object reqEntity, QueryWrapper<T> queryWrapper) {
        if (reqEntity == null) {
            return queryWrapper;
        }
        for (Field field : allFields(reqEntity.getClass())) {
            QueryMethodWrapper annotation = field.getAnnotation(QueryMethodWrapper.class);
            if (annotation == null) {
                continue;
            }
            Object value = read(field, reqEntity);
            if (!hasValue(value)) {
                continue;
            }
            switch (annotation.method()) {
                case EQ -> queryWrapper.eq(annotation.value(), value);
                case NE -> queryWrapper.ne(annotation.value(), value);
                case GT -> queryWrapper.gt(annotation.value(), value);
                case GE -> queryWrapper.ge(annotation.value(), value);
                case LT -> queryWrapper.lt(annotation.value(), value);
                case LE -> queryWrapper.le(annotation.value(), value);
                case LIKE -> queryWrapper.like(annotation.value(), value);
                case LIKE_LEFT -> queryWrapper.likeLeft(annotation.value(), value);
                case LIKE_RIGHT -> queryWrapper.likeRight(annotation.value(), value);
                case IN -> queryWrapper.in(annotation.value(), (List<?>) value);
                case NOT_IN -> queryWrapper.notIn(annotation.value(), (List<?>) value);
                case IS_NULL -> queryWrapper.isNull(annotation.value());
                case IS_NOT_NULL -> queryWrapper.isNotNull(annotation.value());
                default -> {
                }
            }
        }
        return queryWrapper;
    }

    public static <T> UpdateWrapper<T> dealWithUpdate(Object reqEntity, UpdateWrapper<T> updateWrapper) {
        if (reqEntity == null) {
            return updateWrapper;
        }
        for (Field field : allFields(reqEntity.getClass())) {
            QueryMethodWrapper annotation = field.getAnnotation(QueryMethodWrapper.class);
            if (annotation == null) {
                continue;
            }
            Object value = read(field, reqEntity);
            switch (annotation.method()) {
                case UPDATE_SET -> {
                    if (value != null) {
                        updateWrapper.set(annotation.value(), value);
                    }
                }
                case EQ -> {
                    if (value != null) {
                        updateWrapper.eq(annotation.value(), value);
                    }
                }
                default -> {
                }
            }
        }
        return updateWrapper;
    }

    private static List<Field> allFields(Class<?> type) {
        List<Field> fields = new ArrayList<>();
        Class<?> current = type;
        while (current != null && current != Object.class) {
            Collections.addAll(fields, current.getDeclaredFields());
            current = current.getSuperclass();
        }
        return fields;
    }

    private static Object read(Field field, Object target) {
        try {
            field.setAccessible(true);
            return field.get(target);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("读取字段失败：" + field.getName(), e);
        }
    }

    private static boolean hasValue(Object value) {
        if (value == null) {
            return false;
        }
        if (value instanceof CharSequence text) {
            return StringUtils.hasText(text);
        }
        return true;
    }
}
