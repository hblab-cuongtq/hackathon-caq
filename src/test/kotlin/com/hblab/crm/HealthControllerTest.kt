package com.hblab.crm

import com.hblab.crm.common.HealthController
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class HealthControllerTest {

	@Test
	fun `health endpoint reports UP`() {
		val response = HealthController().health()
		assertEquals("UP", response["status"])
	}
}
