package com.itheima.grader.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * 评分异步线程池。
 *
 * <p>为什么必须异步：一份报告要 8 秒（AI 占 8 秒），10 份就是 80 秒，
 * 同步会让页面卡死。上传接口立刻返回 reportId，前端轮询状态。
 */
@Configuration
public class AsyncConfig {

    @Bean("scoringExecutor")
    public Executor scoringExecutor() {
        ThreadPoolTaskExecutor e = new ThreadPoolTaskExecutor();
        e.setCorePoolSize(4);
        e.setMaxPoolSize(8);
        e.setQueueCapacity(100);
        e.setThreadNamePrefix("scoring-");
        // 队列满了由调用线程自己跑，保证不丢任务
        e.setRejectedExecutionHandler(new java.util.concurrent.ThreadPoolExecutor.CallerRunsPolicy());
        e.initialize();
        return e;
    }
}
