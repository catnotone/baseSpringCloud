package ${package.Controller};

import ${package.Controller}.Req.${entity}.List${entity}Req;
import ${package.Controller}.Req.${entity}.Save${entity}Req;
import ${package.Controller}.Req.${entity}.Update${entity}Req;
import ${package.Controller}.Res.${entity}.${entity}Res;
import ${package.Service}.I${entity}Service;
import ${supportPackage}.BaseRes;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * <p>
 * ${table.comment!} 前端控制器
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@Slf4j
@RestController
@RequestMapping("/${entity}")
public class ${table.controllerName} {

    @Resource
    public I${entity}Service i${entity}Service;

    /**
     * 保存
     */
    @PostMapping("/save${entity}")
    public BaseRes save${entity}(@Valid @RequestBody Save${entity}Req reqEntity) {
        return BaseRes.Success(i${entity}Service.save${entity}(reqEntity));
    }

    /**
     * 根据主键删除
     */
    @DeleteMapping("/delete${entity}ById/{id}")
    public BaseRes delete${entity}ById(@PathVariable("id") Integer id) {
        return BaseRes.Success(i${entity}Service.delete${entity}ById(id));
    }

    /**
     * 更新
     */
    @PutMapping("/update${entity}")
    public BaseRes update${entity}(@Valid @RequestBody Update${entity}Req reqEntity) {
        return BaseRes.Success(i${entity}Service.update${entity}(reqEntity));
    }

    /**
     * 分页列表
     */
    @PostMapping("/list${entity}")
    public BaseRes< List< ${entity}Res>> list${entity}(@RequestBody List${entity}Req reqEntity) {
        return i${entity}Service.list${entity}(reqEntity);
    }

    /**
     * 根据主键查询
     */
    @GetMapping("/get${entity}ById/{id}")
    public BaseRes<${entity}Res> get${entity}ById(@PathVariable("id") Integer id) {
        return i${entity}Service.get${entity}ById(id);
    }
}
