package ${package.ServiceImpl};

import ${package.Controller}.Req.${entity}.List${entity}Req;
import ${package.Controller}.Req.${entity}.Save${entity}Req;
import ${package.Controller}.Req.${entity}.Update${entity}Req;
import ${package.Controller}.Res.${entity}.${entity}Res;
import ${package.Mapper}.${table.mapperName};
import ${package.Service}.I${entity}Service;
import ${entityPackage}.${entity};
import ${supportPackage}.BaseRes;
import ${supportPackage}.util.BeanUtils;
import ${supportPackage}.util.QueryWrapperUtils;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

<#assign keyColumn = "id">
<#list table.fields as field>
<#if field.keyFlag>
<#assign keyColumn = field.name>
</#if>
</#list>
/**
 * <p>
 * ${table.comment!} 服务实现类
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Slf4j
@Service
public class ${table.serviceImplName} extends ServiceImpl<${table.mapperName}, ${entity}> implements I${entity}Service {

    @Resource
    ${table.mapperName} dataMapper;

    @Override
    public Boolean save${entity}(Save${entity}Req reqEntity) {
        ${entity} entity = BeanUtils.convertor(reqEntity, ${entity}.class);
        BaseRes.isNull(entity, "保存失败");
        return this.save(entity);
    }

    @Override
    public Boolean delete${entity}ById(Integer id) {
        return this.removeById(id);
    }

    @Override
    public Boolean update${entity}(Update${entity}Req reqEntity) {
        UpdateWrapper<${entity}> updateWrapper = QueryWrapperUtils.dealWithUpdate(reqEntity, new UpdateWrapper<>());
        return dataMapper.update(new ${entity}(), updateWrapper) > 0;
    }

    @Override
    public BaseRes< List< ${entity}Res>> list${entity}(List${entity}Req reqEntity) {
        QueryWrapper<${entity}> queryWrapper = QueryWrapperUtils.dealWithQuery(reqEntity, new QueryWrapper<>());
        queryWrapper.orderByDesc("${keyColumn}");
        Page<${entity}> page = new Page<>(reqEntity.getPageNum(), reqEntity.getPageSize());
        page = dataMapper.selectPage(page, queryWrapper);
        List<${entity}Res> data = BeanUtils.pojoDtoCollectionConvertor(page.getRecords(), ${entity}Res.class);
        return BaseRes.SuccessLimit(page, data);
    }

    @Override
    public BaseRes<${entity}Res> get${entity}ById(Integer id) {
        ${entity}Res data = dataMapper.get${entity}ById(id);
        BaseRes.isNull(data, "数据不存在");
        return BaseRes.Success(data);
    }
}
