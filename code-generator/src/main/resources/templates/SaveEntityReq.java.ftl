package ${package.Entity};

<#list table.importPackages as pkg>
import ${pkg};
</#list>
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * <p>
 * ${table.comment!} 保存请求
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
<#if field.propertyType == "String">
    @NotBlank(message = "${field.comment!}不能为空")
    @Size(max = 255, message = "${field.comment!}长度非法")
<#elseif field.keyFlag>
    @NotNull(message = "${field.comment!}不能为空")
</#if>
<#if field.keyFlag>
<#if field.keyIdentityFlag>
    @TableId(value = "${field.annotationColumnName}", type = IdType.AUTO)
<#elseif idType??>
    @TableId(value = "${field.annotationColumnName}", type = IdType.${idType})
<#elseif field.convert>
    @TableId("${field.annotationColumnName}")
</#if>
<#elseif field.convert>
    @TableField("${field.annotationColumnName}")
</#if>
    private ${field.propertyType} ${field.propertyName};

</#list>
}
