package com.example.controller;

import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.example.common.Result;
import com.example.entity.Notice;
import com.example.service.NoticeService;
import com.github.pagehelper.PageInfo;
import jakarta.annotation.Resource;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/notice")
public class NoticeController {

    @Resource
    NoticeService noticeService;


    @PostMapping("/add")
    public Result add(@RequestBody Notice notice) {//@RequestBody 接受前端传来的json参数
        noticeService.add(notice);
        return Result.success();
    }


    @PutMapping("/update")
    public Result update(@RequestBody Notice notice) {//@RequestBody 接受前端传来的json参数
        noticeService.update(notice);
        return Result.success();
    }
    @GetMapping("/conunt")
    public Result getConunt(Notice notice) {
        List<Notice>noticeList = noticeService.count(notice);
        return Result.success(noticeList);
    }


    @GetMapping("/selectAll")
    public Result selectAll() {
        List<Notice> notices = noticeService.selectAll(new Notice());
        return Result.success(notices);
    }


    @DeleteMapping("/delete/{id}")//路径为http://ip:port/notice/delete
    public Result delete(@PathVariable Integer id) {//@PathVariable 接受路径参数
        noticeService.deleteById(id);
        return Result.success();
    }
    @DeleteMapping("/deleteBatch")//路径为http://ip:port/notice/delete
    public Result deleteBatch(@RequestBody List<Notice> list) {//@RequestBody 接受前端传来的json数组
        noticeService.deleteBatch(list);
        return Result.success();
    }





    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10")Integer pageSize,
                             Notice notice) {
        PageInfo<Notice> pageInfo = noticeService.selectPage(pageNum, pageSize,notice);
        return  Result.success(pageInfo);//返回分页对象(total,list,pageNum,pageSize)
    }

    @GetMapping("/{id}/statistics")
    public Result statistics(@PathVariable Integer id) {
        Integer confirmed = noticeService.countConfirmedUsers(id);
        Integer total = noticeService.countTotalMembers();
        return Result.success(Map.of("confirmed", confirmed, "total", total));
    }

    /**
     * 获取公告确认/未确认的成员列表（新增）
     */
    @GetMapping("/{id}/members")
    public Result getMembersByStatus(
            @PathVariable Integer id,
            @RequestParam(required = false, defaultValue = "all") String status) {

        List<Map<String, Object>> members;

        if ("confirmed".equals(status)) {
            // 获取已确认成员列表
            members = noticeService.getConfirmedMembers(id);
        } else if ("unconfirmed".equals(status)) {
            // 获取未确认成员列表
            members = noticeService.getUnconfirmedMembers(id);
        } else {
            // 获取所有成员及状态
            members = noticeService.getAllMembersWithStatus(id);
        }

        return Result.success(members);
    }



    /**
     * 获取已确认成员列表
     */
    @GetMapping("/{id}/confirmedMembers")
    public Result getConfirmedMembers(@PathVariable Integer id) {
        List<Map<String, Object>> members = noticeService.getConfirmedMembers(id);
        return Result.success(members);
    }

    /**
     * 获取未确认成员列表
     */
    @GetMapping("/{id}/unconfirmedMembers")
    public Result getUnconfirmedMembers(@PathVariable Integer id) {
        List<Map<String, Object>> members = noticeService.getUnconfirmedMembers(id);
        return Result.success(members);
    }


}
