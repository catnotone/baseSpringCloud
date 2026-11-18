package org.huangge.pointserver.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(value = "/point")
public class PointController {

    @GetMapping(value = "/test")
    public String test() {
        return "test  app-point-service";
    }


}
