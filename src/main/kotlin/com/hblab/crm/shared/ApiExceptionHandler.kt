package com.hblab.crm.shared

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import java.util.NoSuchElementException

data class ApiError(val status: Int, val message: String, val fieldErrors: Map<String, String> = emptyMap())

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(AutomationForbiddenException::class)
    fun handleAutomationForbidden(ex: AutomationForbiddenException): ResponseEntity<ApiError> =
        ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiError(403, ex.message ?: "Forbidden"))

    @ExceptionHandler(NoSuchElementException::class)
    fun handleNotFound(ex: NoSuchElementException): ResponseEntity<ApiError> =
        ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiError(404, ex.message ?: "Not found"))

    @ExceptionHandler(ActionWindowExpiredException::class)
    fun handleActionWindowExpired(ex: ActionWindowExpiredException): ResponseEntity<ApiError> =
        ResponseEntity.status(HttpStatus.GONE).body(ApiError(410, ex.message ?: "Gone"))

    @ExceptionHandler(IllegalArgumentException::class)
    fun handleBadRequest(ex: IllegalArgumentException): ResponseEntity<ApiError> =
        ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiError(400, ex.message ?: "Bad request"))

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ApiError> {
        val fieldErrors = ex.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "invalid") }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiError(400, "Validation failed", fieldErrors))
    }
}
