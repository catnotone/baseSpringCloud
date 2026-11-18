package ${package.Entity};

<#list table.importPackages as pkg>
import ${pkg};
</#list>
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * <p>
 * ${table.comment!} 返回对象
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ${entity} implements Serializable {

    private static final long serialVersionUID = 1L;

<#list table.fields as field>
<#if field.comment!?length gt 0>
    /**
     * ${field.comment}
     */
</#if>
<#if field.propertyType == "LocalDateTime">
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
<#elseif field.propertyType == "LocalDate">
    @JsonFormat(pattern = "yyyy-MM-dd", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
</#if>
<#if field.propertyType == "Date">
    private String ${field.propertyName};
<#else>
    private ${field.propertyType} ${field.propertyName};
</#if>

</#list>
}
