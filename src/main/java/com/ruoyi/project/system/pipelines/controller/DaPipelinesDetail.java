package com.ruoyi.project.system.pipelines.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.ruoyi.framework.web.controller.BaseController;

/**
 * 流程信息Controller
 * 
 * @author liyinong
 * @date 2025-04-02
 */
@Controller
@RequestMapping("/system/pipelinesDetails")
public class DaPipelinesDetail extends BaseController{
	private String prefix = "system/pipelines";
@GetMapping()
    public String projectDetails()
    {
        return prefix + "/pipelinesDetails";
    }
}