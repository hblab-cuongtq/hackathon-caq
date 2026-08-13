package com.hblab.crm.shared

import org.springframework.security.core.context.SecurityContextHolder
import java.util.UUID

data class AuthenticatedAccount(val accountId: UUID, val role: Role)

/** Đọc tài khoản đã xác thực từ SecurityContext — chỉ dùng trong controller (đã qua JwtAuthFilter). */
fun currentAccount(): AuthenticatedAccount =
    SecurityContextHolder.getContext().authentication?.principal as? AuthenticatedAccount
        ?: throw IllegalStateException("Không có người dùng xác thực trong context")

/** [Actor.User] tương ứng tài khoản đang đăng nhập — truyền xuống service để DomainGuard kiểm tra. */
fun currentActor(): Actor.User = Actor.User(currentAccount().accountId)
