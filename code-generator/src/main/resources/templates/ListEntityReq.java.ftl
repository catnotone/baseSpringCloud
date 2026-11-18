package ${package.Entity};

<#list table.importPackages as pkg>
import ${pkg};
</#list>
import ${supportPackage}.PageReq;
import ${supportPackage}.QueryMethodWrapper;
import ${supportPackage}.QueryType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

/**
 * <p>
 * ${table.comment!} 列表请求
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ${entity} extends PageReq implements Serializable {

    private static final long serialVersionUID = 1L;

<#list table.fields as field>
<#if field.comment!?length gt 0>
    /**
     * ${field.comment}
     */
</#if>
<#if field.propertyType == "String">
    @QueryMethodWrapper(method = QueryType.LIKE, value = "${field.annotationColumnName}")
<#else>
    @QueryMethodWrapper(method = QueryType.EQ, value = "${field.annotationColumnName}")
</#if>
<#if field.convert>
    @TableField("${field.annotationColumnName}")
</#if>
    private ${field.propertyType} ${field.propertyName};

</#list>
}
