package ${package.Controller};

import ${entityPackage}.${entity};
import ${package.Service}.${table.serviceName};
import ${reqPackage}.${entity}Req;
import ${respPackage}.${entity}Resp;
import ${voPackage}.${entity}VO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.Serializable;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 * ${table.comment!} 前端控制器
 * </p>
 *
 * @author ${author}
 * @since ${date}
 */
@RestController
@RequestMapping(value = "/${table.entityPath}")
public class ${table.controllerName} {

    @Autowired
    private ${table.serviceName} ${table.entityPath}Service;

    @GetMapping(value = "/list")
    public List<${entity}VO> list() {
        return ${table.entityPath}Service.list()
                .stream()
                .map(${entity}VO::from)
                .collect(Collectors.toList());
    }

    @GetMapping(value = "/{id}")
    public ${entity}Resp getById(@PathVariable("id") Serializable id) {
        return ${entity}Resp.from(${table.entityPath}Service.getById(id));
    }

    @PostMapping(value = "/save")
    public boolean save(@RequestBody ${entity}Req req) {
        return ${table.entityPath}Service.save(req.toEntity());
    }

    @PutMapping(value = "/update")
    public boolean update(@RequestBody ${entity}Req req) {
        return ${table.entityPath}Service.updateById(req.toEntity());
    }

    @DeleteMapping(value = "/{id}")
    public boolean remove(@PathVariable("id") Serializable id) {
        return ${table.entityPath}Service.removeById(id);
    }

}
