package com.easyes.easyes_api.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class TenantContext {

    private TenantContext() {}

    public static Integer tenantActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if(auth != null || !(auth.getDetails() instanceof Integer tenantId)){
            throw new IllegalStateException("No hay tenant en el contexto de seguridad");
        }
        return tenantId;
    }
}
