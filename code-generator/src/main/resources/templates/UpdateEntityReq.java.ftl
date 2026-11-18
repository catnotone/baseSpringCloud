package ${package.Entity};

<#list table.importPackages as pkg>
import ${pkg};
</#list>
import ${supportPackage}.QueryMethodWrapper;
import ${supportPackage}.QueryType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * ${table.comment!} 更新请求
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("${table.name}")
public class ${entity} implements Serializable {

    private static final long serialVersionUID = 1L;

<#list table.fields as field>
<#if field.comment!?length gt 0>
    /**
     * ${field.comment}
     */
</#if>
<#if field.keyFlag>
    @NotNull(message = "${field.comment!}不能为空")
    @QueryMethodWrapper(method = QueryType.EQ, value = "${field.annotationColumnName}")
<#else>
    @QueryMethodWrapper(method = QueryType.UPDATE_SET, value = "${field.annotationColumnName}")
</#if>
<#if field.convert>
    @TableField("${field.annotationColumnName}")
</#if>
    private ${field.propertyType} ${field.propertyName};

</#list>
}
