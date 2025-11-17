package com.taskmanager.exception

class ResourceNotFoundException(message: String) : RuntimeException(message)

class UnauthorizedException(message: String) : RuntimeException(message)
