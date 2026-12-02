package com.itheima.grader.dto;

import lombok.Data;

/**
 * 上传入参。文件走 MultipartFile，其余走表单字段。
 *
 * <p>没用 @Valid + @NotNull：tlias 这个项目没引 validation starter，
 * 参数校验统一放在 Service 里手写（GraderReportServiceImpl.upload 第一段），
 * 与 tlias 其它 Controller 的写法保持一致。
 */
@Data
public class UploadDTO {

    /** 作业批次 id，必填；Service 里判空 */
    private Long assignmentId;

    /** 学生姓名。真实场景应从登录态取，演示允许手填 */
    private String studentName;

    private String studentNo;
}
