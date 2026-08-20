package br.com.fiap.vehicles.config;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.*;
@Configuration public class OpenApiConfig { @Bean OpenAPI openAPI(){return new OpenAPI().info(new Info().title("API Revenda de Veículos").version("1.0.0").description("Cadastro de compradores e fluxo completo de reserva, pagamento e retirada."));} }
