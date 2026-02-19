package tamarilt.accountservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI accountServiceAPI() {
        return new OpenAPI()
            .info(new Info()
                .title("Account Service API")
                .description("Микросервис управления банковскими счетами TamariltBank")
                .version("1.0.0"));
    }
}
