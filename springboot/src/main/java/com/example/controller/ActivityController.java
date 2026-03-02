package com.example.controller;

import com.example.common.Result;
import com.example.entity.Activity;
import com.example.service.ActivityService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/activity")
public class ActivityController {

    @Autowired
    ActivityService activityService;


    @PostMapping("/add")
    public Result add(@RequestBody Activity activity) {//@RequestBody 接受前端传来的json参数
        activityService.add(activity);
        return Result.success();
    }


    @PutMapping("/update")
    public Result update(@RequestBody Activity activity) {//@RequestBody 接受前端传来的json参数
        activityService.update(activity);
        return Result.success();
    }

    @GetMapping("/selectAll")//路径为http://ip:port/activity/selectAll
    public Result selectAll(Activity activity) {
      List<Activity> activityList = activityService.selectAll(activity);
      return Result.success(activityList);
    }

    @DeleteMapping("/delete/{id}")//路径为http://ip:port/activity/delete
    public Result delete(@PathVariable Integer id) {//@PathVariable 接受路径参数
        activityService.deleteById(id);
        return Result.success();
    }
    @DeleteMapping("/deleteBatch")//路径为http://ip:port/activity/delete
    public Result deleteBatch(@RequestBody List<Activity> list) {//@RequestBody 接受前端传来的json数组
        activityService.deleteBatch(list);
        return Result.success();
    }





    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10")Integer pageSize,
                             Activity activity) {
        PageInfo<Activity> pageInfo = activityService.selectPage(pageNum, pageSize,activity);
        return  Result.success(pageInfo);//返回分页对象(total,list,pageNum,pageSize)
    }


}
