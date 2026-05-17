package com.demodash.backend.common.security.serialization

import com.fasterxml.jackson.annotation.JacksonAnnotationsInside

@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY,
    AnnotationTarget.PROPERTY_GETTER,
    AnnotationTarget.VALUE_PARAMETER,
)
@Retention(AnnotationRetention.RUNTIME)
@JacksonAnnotationsInside
annotation class SensitiveField(
    val authority: String = "",
    val superuserOnly: Boolean = false,
    val allowOwner: Boolean = false,
)
