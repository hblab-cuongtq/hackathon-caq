package com.hblab.crm.scan

import org.springframework.boot.context.event.ApplicationReadyEvent
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.event.EventListener
import org.springframework.scheduling.TaskScheduler
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler
import org.springframework.stereotype.Component

@Configuration
class ScanSchedulingConfig {

    @Bean
    fun scanTaskScheduler(): TaskScheduler = ThreadPoolTaskScheduler().apply {
        setPoolSize(2)
        setThreadNamePrefix("scan-scheduler-")
        initialize()
    }
}

/** Khởi động vòng quét sau khi app sẵn sàng — lịch chạy đọc `ScanConfigService` động mỗi vòng. */
@Component
class ScanScheduler(
    private val scanTaskScheduler: TaskScheduler,
    private val scanCycleRunner: ScanCycleRunner,
    private val scanConfigService: ScanConfigService,
) {

    @EventListener(ApplicationReadyEvent::class)
    fun start() {
        scanTaskScheduler.schedule(
            { scanCycleRunner.runOnce() },
            ScanIntervalTrigger { scanConfigService.currentIntervalSeconds() },
        )
    }
}
