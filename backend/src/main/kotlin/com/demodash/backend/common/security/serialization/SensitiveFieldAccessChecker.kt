package com.demodash.backend.common.security.serialization

import com.demodash.backend.common.security.AuthorizablePrincipal

object SensitiveFieldAccessChecker {
    fun canRead(
        annotation: SensitiveField,
        bean: Any?,
        principal: AuthorizablePrincipal?,
    ): Boolean {
        if (principal == null) return false
        if (principal.isSuperuser) return true
        if (annotation.superuserOnly) return false
        if (annotation.allowOwner &&
            bean is OwnedResource &&
            bean.ownerId != null &&
            bean.ownerId == principal.principalId
        ) {
            return true
        }
        if (annotation.authority.isNotBlank() && annotation.authority in principal.authorityNames) return true
        return false
    }
}
