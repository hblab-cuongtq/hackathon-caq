package com.hblab.crm.crm

import com.hblab.crm.shared.Actor
import com.hblab.crm.shared.AutomationForbiddenException
import org.junit.jupiter.api.Assertions.assertDoesNotThrow
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import java.util.UUID

/** FR-7.4, T-10: không tự xoá dữ liệu do người tạo, kể cả gọi ngoài UI. */
class CompanyServiceTest {

    private val repository = mock<CompanyRepository>()
    private val service = CompanyService(repository)

    @Test
    fun `delete blocks non-human actor`() {
        val id = UUID.randomUUID()
        assertThrows(AutomationForbiddenException::class.java) {
            service.delete(id, Actor.System)
        }
    }

    @Test
    fun `delete allowed for a human actor`() {
        val id = UUID.randomUUID()
        assertDoesNotThrow { service.delete(id, Actor.User(UUID.randomUUID())) }
        verify(repository).deleteById(id)
    }
}
