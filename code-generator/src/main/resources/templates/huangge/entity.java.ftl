package ${package.Entity};

<#list table.importPackages as pkg>
import ${pkg};
</#list>
import lombok.Data;

/**
 * <p>
 * ${table.comment!}
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Data
<#if table.convert>
@TableName("${schemaName}${table.name}")
</#if>
public class ${entity} {

<#list table.fields as field>
    <#if field.comment?? && field.comment?has_content>
    /**
     * ${field.comment}
     */
    </#if>
    <#if field.keyFlag>
        <#if field.keyIdentityFlag>
    @TableId(value = "${field.annotationColumnName}", type = IdType.AUTO)
        <#else>
    @TableId("${field.annotationColumnName}")
        </#if>
    <#else>
    @TableField("${field.annotationColumnName}")
    </#if>
    private ${field.propertyType} ${field.propertyName};

</#list>
}
