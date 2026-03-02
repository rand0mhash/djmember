package com.example.controller;

import com.example.common.Result;
import com.example.entity.Member;
import com.example.entity.Study;
import com.example.service.AdminService;
import com.example.service.StudyService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/study")
public class StudyController {
    @Resource
    StudyService studyService;

    @GetMapping("/selectAll")//路径为http://ip:port/study/selectAll
    public Result selectAll(Study study ) {
        List<Study> studyList = studyService.selectAll(study);
        return Result.success(studyList);
    }
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10")Integer pageSize,
                             Study study ) {
        PageInfo<Study> pageInfo = studyService.selectPage(pageNum, pageSize,study);
        return  Result.success(pageInfo);//返回分页对象(total,list,pageNum,pageSize)
    }
    @PutMapping("/update")
    public Result update(@RequestBody Study study) {//@RequestBody 接受前端传来的json参数
        studyService.update(study);
        return Result.success();
    }
    @DeleteMapping("/deleteBatch")//路径为http://ip:port/admin/delete
    public Result deleteBatch(@RequestBody List<Study> list) {//@RequestBody 接受前端传来的json数组
        studyService.deleteBatch(list);
        return Result.success();
    }
    @DeleteMapping("/delete/{id}")//路径为http://ip:port/admin/delete
    public Result delete(@PathVariable Integer id) {//@PathVariable 接受路径参数
        studyService.deleteById(id);
        return Result.success();
    }

    @PostMapping("/add")
    public Result add(@RequestBody Study study) {//@RequestBody 接受前端传来的json参数
        studyService.add(study);
        return Result.success();
    }


    }

