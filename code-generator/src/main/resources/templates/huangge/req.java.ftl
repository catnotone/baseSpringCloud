package ${reqPackage};

import lombok.Data;
<#list table.importPackages as pkg>
<#if !(pkg?starts_with("com.baomidou"))>
import ${pkg};
</#if>
</#list>
import ${entityPackage}.${entity};

/**
 * <p>
 * ${table.comment!} 请求对象
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Data
public class ${entity}Req {

<#list table.fields as field>
    <#if field.comment?? && field.comment?has_content>
    /**
     * ${field.comment}
     */
    </#if>
    private ${field.propertyType} ${field.propertyName};

</#list>
    /**
     * 请求对象转实体
     */
    public ${entity} toEntity() {
        ${entity} entity = new ${entity}();
<#list table.fields as field>
    <#if field.propertyType == "boolean">
        entity.set${field.capitalName}(is${field.capitalName}());
    <#else>
        entity.set${field.capitalName}(get${field.capitalName}());
    </#if>
</#list>
        return entity;
    }

}
