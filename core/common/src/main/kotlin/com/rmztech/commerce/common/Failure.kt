package com.rmztech.commerce.common

enum class Failure { OFFLINE, TIMEOUT, SERVER, RATE_LIMIT, INVALID_RESPONSE, STORAGE }

class SyncFailure(val reason: Failure, cause: Throwable? = null) : Exception(reason.name, cause)
