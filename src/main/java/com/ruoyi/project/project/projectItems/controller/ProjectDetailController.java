package com.ruoyi.project.project.projectItems.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.ruoyi.framework.web.controller.BaseController;

/**
 * 研究项目信息Controller
 * 
 * @author liyinong
 * @date 2024-07-26
 */
@Controller
@RequestMapping("/project/projectDetails")
public class ProjectDetailController extends BaseController{
	private String prefix = "project/projectItems";
@GetMapping()
    public String projectDetails()
    {
        return prefix + "/projectDetails";
    }
}