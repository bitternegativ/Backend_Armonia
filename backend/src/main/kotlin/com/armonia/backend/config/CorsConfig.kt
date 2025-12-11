package com.armonia.backend.config

import org.springframework.context.annotation.Configuration
import org.springframework.web.servlet.config.annotation.CorsRegistry
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer

/**
 * Configuración CORS para permitir que el frontend Android acceda al backend.
 * 
 * En desarrollo: permite todas las fuentes (*)
 * En producción: especificar dominios/IPs permitidas
 */
@Configuration
class CorsConfig : WebMvcConfigurer {
    override fun addCorsMappings(registry: CorsRegistry) {
        registry.addMapping("/api/**")
            .allowedOrigins("*") // ⚠️ En producción: cambiar por dominios específicos
            .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
            .allowedHeaders("*")
            .allowCredentials(false)
            .maxAge(3600)
    }
}
