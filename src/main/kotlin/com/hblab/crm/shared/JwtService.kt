package com.hblab.crm.shared

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.Date
import java.util.UUID
import javax.crypto.SecretKey

data class ParsedToken(val accountId: UUID, val role: Role)

@Component
class JwtService(
    @Value("\${app.jwt.secret}") secret: String,
    @Value("\${app.jwt.expiration-minutes}") private val expirationMinutes: Long,
) {
    private val key: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray())

    fun issue(accountId: UUID, role: Role): String {
        val now = Date()
        val expiry = Date(now.time + expirationMinutes * 60_000)
        return Jwts.builder()
            .subject(accountId.toString())
            .claim("role", role.name)
            .issuedAt(now)
            .expiration(expiry)
            .signWith(key)
            .compact()
    }

    fun parse(token: String): ParsedToken {
        val claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).payload
        return ParsedToken(UUID.fromString(claims.subject), Role.valueOf(claims["role"] as String))
    }
}
