package com.hblab.crm

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.scheduling.annotation.EnableScheduling

/**
 * Entry point. @EnableScheduling cấp hạ tầng cho Scan Scheduler ở module `scan`
 * (Nhóm 5 — xem docs/design/dataflow-vong-quet.puml).
 */
@SpringBootApplication
@EnableScheduling
class CrmApplication

fun main(args: Array<String>) {
	runApplication<CrmApplication>(*args)
}