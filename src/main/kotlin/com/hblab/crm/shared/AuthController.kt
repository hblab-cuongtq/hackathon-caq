package com.hblab.crm.shared

import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.http.ResponseEntity
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

data class LoginRequest(
    @field:NotBlank val email: String,
    @field:NotBlank val password: String,
)

data class AuthTokenResponse(val token: String, val role: Role)

@RestController
@RequestMapping("/api/v1/auth")
class AuthController(
    private val accountRepository: AccountRepository,
    private val passwordEncoder: PasswordEncoder,
    private val jwtService: JwtService,
) {

    /** FR-8.6: đăng nhập thật với 2 tài khoản Sales/Quản trị. */
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): ResponseEntity<AuthTokenResponse> {
        val account = accountRepository.findByEmail(request.email).orElse(null)
            ?: return ResponseEntity.status(401).build()
        if (!passwordEncoder.matches(request.password, account.passwordHash)) {
            return ResponseEntity.status(401).build()
        }
        val token = jwtService.issue(account.id, account.role)
        return ResponseEntity.ok(AuthTokenResponse(token, account.role))
    }
}
