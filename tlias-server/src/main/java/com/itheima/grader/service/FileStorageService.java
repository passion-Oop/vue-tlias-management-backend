package com.itheima.grader.service;

import com.itheima.common.util.HuaweiOssUtil;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;

/**
 * 报告文件落盘。
 *
 * <p>课程设计里直接存本地目录（data/reports），够用且好演示；
 * 上云后把 save() 换成 OBS 上传即可，调用方不用改。
 */
@Slf4j
@Service
public class FileStorageService {

    @Autowired 
    private HuaweiOssUtil huaweiOssUtil;

    /** 存盘，返回绝对路径，路径会写进 report.file_path 
     * @throws IOException */
    public String save(MultipartFile multipartFile) throws IOException {
        log.info("文件上传：{}", multipartFile.getOriginalFilename());
        String originFileName = multipartFile.getName();
        String url = null;
            url = huaweiOssUtil.uploadToObs(multipartFile.getBytes(), originFileName);

        return url;
    }
}
