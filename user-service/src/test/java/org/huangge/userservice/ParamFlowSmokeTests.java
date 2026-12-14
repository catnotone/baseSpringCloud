package org.huangge.userservice;

import com.alibaba.csp.sentinel.slots.block.RuleConstant;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRule;
import com.alibaba.csp.sentinel.slots.block.flow.param.ParamFlowRuleManager;
import org.huangge.userservice.controller.UserController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest(properties = {
        "spring.cloud.nacos.discovery.enabled=false",
        "spring.cloud.nacos.config.enabled=false",
        "spring.cloud.sentinel.eager=true"
})
class ParamFlowSmokeTests {

    @Autowired
    private UserController userController;

    @Test
    void hotspotRuleShouldBlockAfterFirstPass() {
        ParamFlowRule rule = new ParamFlowRule("RedisHoot")
                .setParamIdx(2)
                .setGrade(RuleConstant.FLOW_GRADE_QPS)
                .setCount(1)
                .setDurationInSec(5);
        ParamFlowRuleManager.loadRules(List.of(rule));

        System.out.println("CONTROLLER_CLASS=" + userController.getClass().getName());
        for (int i = 1; i <= 4; i++) {
            String result = userController.downLevel("1", "n", "sameShop");
            System.out.println("CALL_" + i + "=" + result);
        }
    }
}
