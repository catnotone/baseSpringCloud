package ${package.Service};

import ${package.Controller}.Req.${entity}.List${entity}Req;
import ${package.Controller}.Req.${entity}.Save${entity}Req;
import ${package.Controller}.Req.${entity}.Update${entity}Req;
import ${package.Controller}.Res.${entity}.${entity}Res;
import ${entityPackage}.${entity};
import ${supportPackage}.BaseRes;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 * ${table.comment!} 服务类
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
public interface I${entity}Service extends IService<${entity}> {

    /**
     * 保存
     */
    Boolean save${entity}(Save${entity}Req reqEntity);

    /**
     * 根据主键删除
     */
    Boolean delete${entity}ById(Integer id);

    /**
     * 更新
     */
    Boolean update${entity}(Update${entity}Req reqEntity);

    /**
     * 分页列表
     */
    BaseRes< List< ${entity}Res>> list${entity}(List${entity}Req reqEntity);

    /**
     * 根据主键查询
     */
    BaseRes<${entity}Res> get${entity}ById(Integer id);

}
