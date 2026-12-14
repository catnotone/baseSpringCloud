package ${voPackage};

import lombok.Data;
<#list table.importPackages as pkg>
<#if !(pkg?starts_with("com.baomidou"))>
import ${pkg};
</#if>
</#list>
import ${entityPackage}.${entity};

/**
 * <p>
 * ${table.comment!} VO
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Data
public class ${entity}VO {

<#list table.fields as field>
    <#if field.comment?? && field.comment?has_content>
    /**
     * ${field.comment}
     */
    </#if>
    private ${field.propertyType} ${field.propertyName};

</#list>
    /**
     * 实体转 VO
     */
    public static ${entity}VO from(${entity} entity) {
        if (entity == null) {
            return null;
        }
        ${entity}VO vo = new ${entity}VO();
<#list table.fields as field>
    <#if field.propertyType == "boolean">
        vo.set${field.capitalName}(entity.is${field.capitalName}());
    <#else>
        vo.set${field.capitalName}(entity.get${field.capitalName}());
    </#if>
</#list>
        return vo;
    }

}
