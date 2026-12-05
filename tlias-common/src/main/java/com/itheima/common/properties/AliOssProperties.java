package com.itheima.common.properties;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * &#064;ConfigurationProperties:  阿里云OSS属性配置类
 * <br/>
 * 作用：将application.yml文件中aliyun.oss的属性配置到当前类中
 */
@Data
@Component
@ConfigurationProperties("aliyun.oss")
public class AliOssProperties {
    private String endpoint;
    private String bucketName;
    private String region;
}
