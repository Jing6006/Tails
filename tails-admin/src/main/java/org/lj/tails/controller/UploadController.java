package org.lj.tails.controller;

import org.lj.tails.pojo.Result;
import org.lj.tails.utils.AliyunOSSOperator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 文件上传控制器，负责接收前端上传文件并转存到阿里云 OSS。
 */
@RestController
public class UploadController {
    @Autowired
    private AliyunOSSOperator aliyunOSSOperator;;

    @PostMapping("/upload")
    public Result upload(MultipartFile file) throws Exception {
  String url=  aliyunOSSOperator.upload(file.getBytes(), file.getOriginalFilename());
  return Result.success(url);
    }
}
