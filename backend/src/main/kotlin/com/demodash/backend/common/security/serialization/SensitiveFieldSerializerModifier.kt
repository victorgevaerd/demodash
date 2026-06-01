package com.demodash.backend.common.security.serialization

import com.demodash.backend.common.security.AuthorizablePrincipal
import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.databind.BeanDescription
import com.fasterxml.jackson.databind.SerializationConfig
import com.fasterxml.jackson.databind.SerializerProvider
import com.fasterxml.jackson.databind.ser.BeanPropertyWriter
import com.fasterxml.jackson.databind.ser.BeanSerializerModifier
import org.springframework.security.core.context.SecurityContextHolder

class SensitiveFieldSerializerModifier : BeanSerializerModifier() {
    override fun changeProperties(
        config: SerializationConfig,
        beanDesc: BeanDescription,
        beanProperties: MutableList<BeanPropertyWriter>,
    ): MutableList<BeanPropertyWriter> =
        beanProperties
            .map { writer ->
                val annotation = writer.findAnnotation(SensitiveField::class.java)
                if (annotation != null) SensitiveFieldPropertyWriter(writer, annotation) else writer
            }.toMutableList()
}

private class SensitiveFieldPropertyWriter(
    base: BeanPropertyWriter,
    private val annotation: SensitiveField,
) : BeanPropertyWriter(base) {
    override fun serializeAsField(
        bean: Any?,
        gen: JsonGenerator,
        prov: SerializerProvider,
    ) {
        if (canRead(bean)) super.serializeAsField(bean, gen, prov)
        // else: field is omitted from JSON entirely
    }

    override fun serializeAsOmittedField(
        bean: Any?,
        gen: JsonGenerator,
        prov: SerializerProvider,
    ) {
        if (canRead(bean)) super.serializeAsOmittedField(bean, gen, prov)
    }

    private fun canRead(bean: Any?): Boolean {
        val principal = SecurityContextHolder.getContext().authentication?.principal as? AuthorizablePrincipal
        return SensitiveFieldAccessChecker.canRead(annotation, bean, principal)
    }
}
