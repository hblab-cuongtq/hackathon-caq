package com.hblab.crm.shared

import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import java.util.UUID

/** T-10: 3 ranh giới đầu (§5) phải chặn được kể cả khi caller không phải người dùng thật. */
class DomainGuardTest {

    @Test
    fun `requireHuman blocks Actor System`() {
        assertThrows(AutomationForbiddenException::class.java) {
            DomainGuard.requireHuman(Actor.System, "đổi giai đoạn cơ hội")
        }
    }

    @Test
    fun `requireHuman allows Actor User`() {
        assertDoesNotThrow {
            DomainGuard.requireHuman(Actor.User(UUID.randomUUID()), "đổi giai đoạn cơ hội")
        }
    }
}
