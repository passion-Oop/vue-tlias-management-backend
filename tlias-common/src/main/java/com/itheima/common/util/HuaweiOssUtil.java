package com.itheima.common.util;

import com.huaweicloud.sdk.core.auth.BasicCredentials;
import com.huaweicloud.sdk.dsc.v1.DscClient;
import com.huaweicloud.sdk.dsc.v1.model.CreateImageWatermarkRequest;
import com.huaweicloud.sdk.dsc.v1.model.CreateImageWatermarkRequestBody;
import com.huaweicloud.sdk.dsc.v1.model.CreateImageWatermarkResponse;
import com.huaweicloud.sdk.dsc.v1.region.DscRegion;
import com.itheima.common.properties.HuaweiOssProperties;
import com.obs.services.ObsClient;
import com.obs.services.model.ObjectMetadata;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

/**
 * 华为云工具：DSC 给图片嵌入文字暗水印，再上传到华为云 OBS，返回公网 URL。
 */
@Component
public class HuaweiOssUtil {

    /** 文字暗水印规则：1~32 位的数字或英文大小写字母 */
    private static final String BLIND_WATERMARK_PATTERN = "[0-9A-Za-z]{1,32}";

    @Autowired
    private HuaweiOssProperties huaweiOssProperties;

    /**
     * 给图片嵌入配置中的默认暗水印，然后上传到华为云 OBS。
     *
     * @param content          原始图片字节
     * @param originalFilename 原始文件名（用于取扩展名并作为 OBS 对象名后缀）
     * @return OBS 访问 URL
     */
    public String embedWatermarkAndUpload(byte[] content, String originalFilename) throws Exception {
        return embedWatermarkAndUpload(content, originalFilename, huaweiOssProperties.getBlindWatermark());
    }

    /**
     * 给图片嵌入指定文字的暗水印，然后上传到华为云 OBS。
     *
     * @param content          原始图片字节
     * @param originalFilename 原始文件名
     * @param blindWatermark   暗水印内容，1~32 位数字或英文大小写字母
     * @return OBS 访问 URL
     */
    public String embedWatermarkAndUpload(byte[] content, String originalFilename, String blindWatermark)
            throws Exception {
        byte[] watermarked = embedBlindWatermark(content, originalFilename, blindWatermark);
        return uploadToObs(watermarked, originalFilename);
    }

    /**
     * 调用 DSC 接口给图片嵌入文字暗水印。
     *
     * @param content          原始图片字节，图片短边需大于 512 像素
     * @param originalFilename 原始文件名（DSC 依靠扩展名识别图片格式）
     * @param blindWatermark   暗水印内容
     * @return 嵌入水印后的图片字节
     */
    public byte[] embedBlindWatermark(byte[] content, String originalFilename, String blindWatermark)
            throws IOException {
        if (content == null || content.length == 0) {
            throw new IllegalArgumentException("待加水印的图片内容不能为空");
        }
        if (!StringUtils.hasText(originalFilename)) {
            throw new IllegalArgumentException("原始文件名不能为空，DSC 需要扩展名识别图片格式");
        }
        if (blindWatermark == null || !blindWatermark.matches(BLIND_WATERMARK_PATTERN)) {
            throw new IllegalArgumentException("文字暗水印必须是 1~32 位的数字或英文大小写字母，当前值：" + blindWatermark);
        }

        DscClient client = buildDscClient();

        CreateImageWatermarkRequestBody body = new CreateImageWatermarkRequestBody()
                .withFile(new ByteArrayInputStream(content), originalFilename)
                .withBlindWatermark(blindWatermark);

        CreateImageWatermarkRequest request = new CreateImageWatermarkRequest().withBody(body);

        CreateImageWatermarkResponse response = client.createImageWatermark(request);

        // 响应体就是嵌入水印后的图片二进制流，读取时 SDK 会自动关闭流
        ByteArrayOutputStream out = new ByteArrayOutputStream(content.length);
        response.consumeDownloadStream(inputStream -> copy(inputStream, out));
        return out.toByteArray();
    }

    /**
     * 把图片上传到华为云 OBS，返回公网 URL。
     */
    public String uploadToObs(byte[] content, String originalFilename) throws IOException {
        String bucketName = huaweiOssProperties.getBucketName();
        if (!StringUtils.hasText(bucketName)) {
            throw new IllegalStateException("未配置 huawei.oss.bucket-name（华为云 OBS 桶名）");
        }

        String endpoint = resolveObsEndpoint();
        String objectName = buildObjectName(originalFilename);

        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentType(guessContentType(originalFilename));

        // ObsClient 实现了 Closeable，用 try-with-resources 保证连接池释放
        try (ObsClient obsClient = new ObsClient(resolveAk(), resolveSk(), endpoint)) {
            obsClient.putObject(bucketName, objectName, new ByteArrayInputStream(content), metadata);
        }

        return buildPublicUrl(endpoint, bucketName, objectName);
    }

    /**
     * 构建 DSC 客户端：凭证优先取配置，未配置则回退到环境变量。
     */
    private DscClient buildDscClient() {
        String projectId = huaweiOssProperties.getProjectId();
        if (!StringUtils.hasText(projectId)) {
            throw new IllegalStateException(
                    "未配置 huawei.oss.project-id，请在华为云控制台「我的凭证 → API 凭证 → 项目列表」中获取");
        }

        String region = huaweiOssProperties.getRegion();
        if (!StringUtils.hasText(region)) {
            throw new IllegalStateException("未配置 huawei.oss.region，例如 cn-north-4");
        }

        BasicCredentials auth = new BasicCredentials()
                .withAk(resolveAk())
                .withSk(resolveSk())
                .withProjectId(projectId);

        return DscClient.newBuilder()
                .withCredential(auth)
                .withRegion(DscRegion.valueOf(region))
                .build();
    }

    /**
     * OBS 访问域名：优先用配置，留空则按 region 拼默认域名。
     */
    private String resolveObsEndpoint() {
        String endpoint = huaweiOssProperties.getEndpoint();
        if (StringUtils.hasText(endpoint)) {
            return endpoint.trim();
        }
        String region = huaweiOssProperties.getRegion();
        if (!StringUtils.hasText(region)) {
            throw new IllegalStateException("未配置 huawei.oss.endpoint 或 huawei.oss.region，无法确定 OBS 域名");
        }
        return "https://obs." + region + ".myhuaweicloud.com";
    }

    /**
     * 生成 OBS 对象名：yyyy/MM/uuid.扩展名，避免同名覆盖。
     */
    private String buildObjectName(String originalFilename) {
        String dir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM"));
        int dot = originalFilename.lastIndexOf('.');
        String extension = dot >= 0 ? originalFilename.substring(dot) : "";
        return dir + "/" + UUID.randomUUID() + extension;
    }

    /**
     * 拼出 OBS 公网访问地址：https://{bucket}.{endpointHost}/{objectName}
     * （要求桶策略为公共读，否则需要改用签名 URL）。
     */
    private String buildPublicUrl(String endpoint, String bucketName, String objectName) {
        String protocol = endpoint.startsWith("http://") ? "http://" : "https://";
        String host = endpoint.replaceFirst("^https?://", "");
        while (host.endsWith("/")) {
            host = host.substring(0, host.length() - 1);
        }
        return protocol + bucketName + "." + host + "/" + objectName;
    }

    private String guessContentType(String filename) {
        String lower = filename.toLowerCase(Locale.ROOT);
        if (lower.endsWith(".png")) {
            return "image/png";
        }
        if (lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".jpe")) {
            return "image/jpeg";
        }
        if (lower.endsWith(".gif")) {
            return "image/gif";
        }
        if (lower.endsWith(".bmp") || lower.endsWith(".dib")) {
            return "image/bmp";
        }
        if (lower.endsWith(".webp")) {
            return "image/webp";
        }
        if (lower.endsWith(".tif") || lower.endsWith(".tiff")) {
            return "image/tiff";
        }
        if (lower.endsWith(".docx") || lower.endsWith(".doc")) {
            return "report/docx";
        }
        return "application/octet-stream";
    }

    private String resolveAk() {
        return resolve("ak", huaweiOssProperties.getAk(), "HUAWEICLOUD_SDK_AK");
    }

    private String resolveSk() {
        return resolve("sk", huaweiOssProperties.getSk(), "HUAWEICLOUD_SDK_SK");
    }

    /**
     * 取配置值，没有配置时回退到同名环境变量，两者都没有则明确报错。
     */
    private String resolve(String name, String configured, String envName) {
        if (StringUtils.hasText(configured)) {
            return configured;
        }
        String envValue = System.getenv(envName);
        if (!StringUtils.hasText(envValue)) {
            throw new IllegalStateException("未配置华为云 " + name.toUpperCase()
                    + "，请设置环境变量 " + envName + " 或 application.yml 中的 huawei.oss." + name);
        }
        return envValue;
    }

    /**
     * 把响应流完整拷贝到内存缓冲区（consumer 内部不能抛受检异常）。
     */
    private void copy(InputStream in, ByteArrayOutputStream out) {
        try {
            byte[] buffer = new byte[8192];
            int len;
            while ((len = in.read(buffer)) != -1) {
                out.write(buffer, 0, len);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("读取 DSC 返回的图片流失败", e);
        }
    }
}
