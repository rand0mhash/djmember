package com.example.controller;
import com.example.common.Result;
import com.example.entity.Member;
import com.example.service.AdminService;
import jakarta.annotation.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
public class WebController {
    @Resource
    AdminService memberService;
   @GetMapping("/")//接口的路径，全局唯一
   public Result hello() {

       return Result.success("hello world");
   }
   @PostMapping("/login")
    public Result login(@RequestBody Member member) {
      Member dbmember = memberService.login(member);
       return Result.success(dbmember);
   }
    @PostMapping("/password")
    public Result updatepassword(@RequestBody Member member) {//@RequestBody 接受前端传来的json参数
        memberService.UpdatePassword(member);
        return Result.success();
    }


}

