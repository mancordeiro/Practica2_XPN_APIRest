package es.udc.xpn.sgt.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI sgtOpenApi() {
        return new OpenAPI().info(new Info()
                .title("SGT PixelVault - API REST")
                .version("1.0.0")
                .description("Sistema de Gestión de la Tienda simulado para la práctica 2 de XPN (UDC). "
                        + "Permite consultar transacciones y el historial de compensaciones de los usuarios, "
                        + "y registrar compensaciones e incidencias técnicas."));
    }
}
