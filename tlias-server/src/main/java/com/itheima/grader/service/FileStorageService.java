package com.itheima.grader.service;

import com.itheima.common.exception.BizException;
import com.itheima.common.result.ResultCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

/**
 * 报告文件落盘。
 *
 * <p>课程设计里直接存本地目录（data/reports），够用且好演示；
 * 上云后把 save() 换成 OBS 上传即可，调用方不用改。
 */
@Slf4j
@Service
public class FileStorageService {

    @Value("${grader.storage.path:./data/reports}")
    private String rootPath;

    /** 存盘，返回绝对路径，路径会写进 report.file_path */
    public String save(MultipartFile file) {
        // 必须转成绝对路径：transferTo(相对路径) 会被 Tomcat 解析到临时目录
        File dir = new File(rootPath).getAbsoluteFile();
        if (!dir.exists() && !dir.mkdirs()) {
            throw new BizException(ResultCode.SERVER_ERROR,
                    "无法创建上传目录：" + dir.getAbsolutePath());
        }
        // 用 UUID 重命名，避免同名覆盖，也避免中文文件名在 Linux 上的编码问题
        String fileName = UUID.randomUUID().toString().replace("-", "") + ".docx";
        File target = new File(dir, fileName);
        try (var in = file.getInputStream()) {
            // 用 NIO 复制而不是 transferTo：transferTo 对相对路径不友好，这里少一个坑
            java.nio.file.Files.copy(in, target.toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            log.info("报告已存盘：{}（{} 字节）", target, target.length());
            return target.getAbsolutePath();
        } catch (IOException e) {
            log.error("存盘失败", e);
            throw new BizException(ResultCode.SERVER_ERROR, "文件保存失败：" + e.getMessage());
        }
    }

    public void delete(String path) {
        if (path == null || path.isBlank()) {
            return;
        }
        File f = new File(path);
        if (f.exists() && !f.delete()) {
            log.warn("删除失败：{}", path);
        }
    }
}
