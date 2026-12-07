package com.itheima.common.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 华为云配置：DSC 图片暗水印 + OBS 对象存储。
 * <br/>
 * 对应 application.yml 中的 huawei.oss.*
 */
@Data
@Component
@ConfigurationProperties("huawei.oss")
public class HuaweiOssProperties {

    /** DSC 区域（不是完整域名），例如 cn-north-4（华北-北京四） */
    private String region;

    /**
     * OBS 访问域名，例如 <a href="https://obs.cn-north-4.myhuaweicloud.com">华为云</a>。<br>
     * 留空时根据 region 自动拼成 https://obs.{region}.myhuaweicloud.com
     */
    private String endpoint;

    /** OBS 桶名 */
    private String bucketName;

    /** 项目 ID，在华为云控制台「我的凭证 → API 凭证 → 项目列表」中查看（DSC 需要） */
    private String projectId;

    /** 默认的文字暗水印内容：不超过 32 个字符，仅支持数字和英文大小写字母 */
    private String blindWatermark;

    /** 访问密钥 AK，未配置时回退读取环境变量 HUAWEICLOUD_SDK_AK */
    private String ak;

    /** 访问密钥 SK，未配置时回退读取环境变量 HUAWEICLOUD_SDK_SK */
    private String sk;
}
