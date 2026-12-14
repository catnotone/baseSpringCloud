package ${respPackage};

import lombok.Data;
<#list table.importPackages as pkg>
<#if !(pkg?starts_with("com.baomidou"))>
import ${pkg};
</#if>
</#list>
import ${entityPackage}.${entity};

/**
 * <p>
 * ${table.comment!} 响应对象
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Data
public class ${entity}Resp {

<#list table.fields as field>
    <#if field.comment?? && field.comment?has_content>
    /**
     * ${field.comment}
     */
    </#if>
    private ${field.propertyType} ${field.propertyName};

</#list>
    /**
     * 实体转响应对象
     */
    public static ${entity}Resp from(${entity} entity) {
        if (entity == null) {
            return null;
        }
        ${entity}Resp resp = new ${entity}Resp();
<#list table.fields as field>
    <#if field.propertyType == "boolean">
        resp.set${field.capitalName}(entity.is${field.capitalName}());
    <#else>
        resp.set${field.capitalName}(entity.get${field.capitalName}());
    </#if>
</#list>
        return resp;
    }

}
