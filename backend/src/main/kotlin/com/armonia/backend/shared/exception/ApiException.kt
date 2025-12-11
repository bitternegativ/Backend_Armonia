package com.armonia.backend.shared.exception

open class ApiException(message: String? = null, cause: Throwable? = null) : RuntimeException(message, cause)
