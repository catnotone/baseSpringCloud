package ${basePackage}.config.common;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 查询/更新条件注解，配合 QueryWrapperUtils 使用。
 *
 * @author ${author}
 * @since ${date}
 */
@Documented
@Target(ElementType.FIELD)
@Retention(RetentionPolicy.RUNTIME)
public @interface QueryMethodWrapper {

    QueryType method();

    String value() default "";
}
