package com.armonia.backend.config

import io.swagger.v3.oas.models.OpenAPI
import io.swagger.v3.oas.models.info.Info
import io.swagger.v3.oas.models.info.Contact
import io.swagger.v3.oas.models.info.License
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class SwaggerConfig {

    @Bean
    fun openAPI(): OpenAPI {
        return OpenAPI()
            .info(
                Info()
                    .title("Armonía Backend - Cycle Tracking API")
                    .description("API REST para seguimiento y cálculo de ciclos menstruales. Permite registrar períodos, predecir ovulación, ventana fértil y gestionar preferencias del ciclo.")
                    .version("1.0.0")
                    .contact(
                        Contact()
                            .name("Armonía Team")
                            .url("https://github.com/biternegativ03/backend_armonia_c")
                    )
                    .license(
                        License()
                            .name("MIT License")
                            .url("https://opensource.org/licenses/MIT")
                    )
            )
    }
}
