package com.example.controller;

//文件上传下载相关接口

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import com.example.common.Result;
import com.example.exception.CustomerExeption;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/files")

public class FileController {
//    文件上传
    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file) throws IOException {
        //上传位置
        Path filePath = Paths.get(System.getProperty("user.dir"), "files");
        if (!FileUtil.isDirectory(filePath)) {
            FileUtil.mkdir(filePath);
        }
        byte[] bytes = file.getBytes();
        String fileName = System.currentTimeMillis()+"_"+file.getOriginalFilename();//文件原始名称前加一个随机数

        //写入文件
        FileUtil.writeBytes(bytes,filePath+"/"+fileName);
        String url = "http://localhost:9999/files/download/"+fileName;
        return Result.success(url);
    }

    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName , HttpServletResponse response) throws Exception {
        //找到文件位置
        Path filePath = Paths.get(System.getProperty("user.dir"), "files", fileName);
        String realPath = filePath.toString();
        boolean exist = FileUtil.exist(realPath);
        if (!exist) {
            throw new CustomerExeption("文件不存在");
        }
        response.setContentType("application/octet-stream");
        response.setCharacterEncoding("UTF-8");//设置响应编码
        String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
        response.setHeader(
                "Content-Disposition",
                "attachment; filename*=UTF-8''" + encodedFileName
        );//防止中文编码


        byte[] bytes =  FileUtil.readBytes(realPath);
        ServletOutputStream os = response.getOutputStream();
        os.write(bytes);
        os.flush();
        os.close();
    }
    //富文本编辑的上传图片
    @PostMapping("/wang/upload")
    public Map<String, Object> wangEditorUpload( MultipartFile file) {
        String flag = System.currentTimeMillis()+"";
        String fileName = file.getOriginalFilename();
        try{
            String filePath = System.getProperty("user.dir") +"/files/";
            FileUtil.writeBytes(file.getBytes(),filePath+flag+"_"+fileName);
            System.out.println(fileName+"--上传成功");
            Thread.sleep(1l);
        } catch (Exception e) {
            System.err.println(fileName+"--文件上传失败");
        }
        String http = "http://localhost:9999/files/download/";
        Map<String, Object> resMap = new HashMap<>();
        resMap.put("errno", 0);
        resMap.put("data", CollUtil.newArrayList(Dict.create().set("url", http+flag+"_"+fileName)));
        return resMap;
    }
    @DeleteMapping("/delete/{fileName}")
    public Result deleteFile(@PathVariable String fileName) {
        try {
            // 1. 校验文件名合法性（防止路径遍历攻击）
            if (!fileName.matches("[a-zA-Z0-9_\\-]+(\\.[a-zA-Z0-9]+)?")) {
                return Result.error("非法文件名");
            }

            // 2. 构建文件路径（与上传下载路径一致）
            Path filePath = Paths.get(
                    System.getProperty("user.dir"),
                    "files",
                    fileName
            );

            // 3. 检查文件是否存在
            if (!FileUtil.exist(filePath.toString())) {
                return Result.error("文件不存在");
            }

            // 4. 执行删除操作
            FileUtil.del(filePath);

            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("删除失败：" + e.getMessage());
        }
    }
}
