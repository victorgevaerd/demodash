package com.demodash.backend.common.security.serialization

import com.demodash.backend.common.security.permissao.Permissao
import com.fasterxml.jackson.annotation.JacksonAnnotationsInside

// @get:SensitiveField é o site-target correto: Jackson usa BeanPropertyWriter orientado a getter.
// @field: não é encontrado por findAnnotation() no BeanPropertyWriter.
@Target(
    AnnotationTarget.FIELD,
    AnnotationTarget.PROPERTY,
    AnnotationTarget.PROPERTY_GETTER,
)
@Retention(AnnotationRetention.RUNTIME)
@JacksonAnnotationsInside
annotation class SensitiveField(
    val authority: Array<Permissao> = [],
    val superuserOnly: Boolean = false,
    val allowOwner: Boolean = false,
)
