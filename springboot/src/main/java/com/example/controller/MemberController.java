package com.example.controller;

import cn.hutool.poi.excel.ExcelReader;
import cn.hutool.poi.excel.ExcelUtil;
import cn.hutool.poi.excel.ExcelWriter;
import com.example.common.Result;
import com.example.entity.Member;
import com.example.service.AdminService;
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
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/admin")
public class MemberController {

    @Resource
    AdminService memberService;
    @Autowired
    private AdminService adminService;


    @PostMapping("/add")
    public Result add(@RequestBody Member member) {//@RequestBody 接受前端传来的json参数
        memberService.add(member);
        return Result.success();
    }


    @PutMapping("/update")
    public Result update(@RequestBody Member member) {//@RequestBody 接受前端传来的json参数
        memberService.update(member);
        return Result.success();
    }

    @GetMapping("/selectAll")//路径为http://ip:port/admin/selectAll
    public Result selectAll(Member member) {
      List<Member> memberList = memberService.selectAll(member);
      return Result.success(memberList);
    }



    @DeleteMapping("/delete/{id}")//路径为http://ip:port/admin/delete
    public Result delete(@PathVariable Integer id) {//@PathVariable 接受路径参数
        memberService.deleteById(id);
        return Result.success();
    }
    @DeleteMapping("/deleteBatch")//路径为http://ip:port/admin/delete
    public Result deleteBatch(@RequestBody List<Member> list) {//@RequestBody 接受前端传来的json数组
        memberService.deleteBatch(list);
        return Result.success();
    }

    /**
     * 数据导出（通过流的方式导出）
     */
    @GetMapping("/export")
    public void exportData( Member member, HttpServletResponse response) throws Exception {
        //1.拿到所有数据
        List<Member> list = memberService.selectAll(member);
        //2构造writer对象
        ExcelWriter writer = ExcelUtil.getWriter(true);
        //3.设计中文表头
        writer.addHeaderAlias("name","姓名");
        writer.addHeaderAlias("sex","性别");
        writer.addHeaderAlias("birthDate","出生日期");
        writer.addHeaderAlias("joinDate","入党日期");
        writer.addHeaderAlias("workDate","工作日期");
        writer.addHeaderAlias("idCard","身份证号");
        writer.addHeaderAlias("status","党籍状态");
        writer.addHeaderAlias("idStatus","职称");
        writer.addHeaderAlias("phone","电话");
        writer.addHeaderAlias("emil","邮箱");
        writer.addHeaderAlias("nation","民族");
        writer.addHeaderAlias("branchId","党支部编号");
        //只写出有表头的数据
        writer.setOnlyAlias(true);
        //4.写出数据到writer
        writer.write(list);
        //5.设置输出的文件的名称以及输出流的头信息
        String filName = URLEncoder.encode("管理员信息", StandardCharsets.UTF_8);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet;charset=utf-8");
        response.setHeader("Content-disposition", "attachment;filename=" + filName + ".xlsx");
        //6.写出到输出流并关闭writer
        ServletOutputStream os = response.getOutputStream();
        writer.flush(os);
        writer.close();
        os.close();
    }



    /**
     * 分页查询
     */
    @GetMapping("/selectPage")
    public Result selectPage(@RequestParam(defaultValue = "1") Integer pageNum,
                             @RequestParam(defaultValue = "10")Integer pageSize,
                             Member member) {
        PageInfo<Member> pageInfo = memberService.selectPage(pageNum, pageSize,member);
        return  Result.success(pageInfo);//返回分页对象(total,list,pageNum,pageSize)
    }
    @GetMapping("/selectByStatus")
    public Result selectByStatus() {
        // 硬编码查询条件，无需前端传递参数
        List<Member> memberList = memberService.findByStatusIn(Arrays.asList("支部书记", "宣传委员","组织委员"));
        return Result.success(memberList);
    }





    /**
     * 批量导入
     * @return
     */
    @PostMapping("/import")
    public Result importData(MultipartFile file) throws Exception {
        //1.拿取输入流，构建reader
        InputStream inputStream = file.getInputStream();
        ExcelReader reader = ExcelUtil.getReader(inputStream);
        //2.通过reader 读取excel里的数据
        reader.addHeaderAlias("姓名","name");
        reader.addHeaderAlias("性别","sex");
        reader.addHeaderAlias("出生日期","birthDate");
        reader.addHeaderAlias("入党日期","joinDate");
        reader.addHeaderAlias("工作日期","workDate");
        reader.addHeaderAlias("身份证号","idCard");
        reader.addHeaderAlias("党籍状态","status");
        reader.addHeaderAlias("职称","idStatus");
        reader.addHeaderAlias("电话","phone");
        reader.addHeaderAlias("邮箱","emil");
        reader.addHeaderAlias("民族","nation");
        reader.addHeaderAlias("党支部编号","branchId");
        List<Member> list = reader.readAll(Member.class);
        //3.将数据写到数据库
        for (Member member : list) {
            memberService.add(member);
        }
        return Result.success();

    }



}
