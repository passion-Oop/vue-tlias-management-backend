package com.itheima.system.upload.controller;

import com.itheima.common.enums.Role;
import com.itheima.common.result.Result;
import com.itheima.common.security.RequireRole;
import com.itheima.common.util.HuaweiOssUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;


@Slf4j
@RequireRole({Role.ADMIN, Role.TEACHER})
@RestController
public class UploadController {

    @Autowired
    private HuaweiOssUtil huaweiOssUtil;

    @PostMapping("/upload")
    public Result<String> upload(String name, Integer age, @RequestParam("file")MultipartFile multipartFile) throws Exception {

        String originalFilename = multipartFile.getOriginalFilename();

        log.info("文件上传: {}", originalFilename);
        //文件保存到华为云 OBS
        String url = null;
        if (originalFilename != null) {
            url = huaweiOssUtil.uploadToObs(multipartFile.getBytes(), originalFilename);
        }

        return Result.success(url);
    }

}
