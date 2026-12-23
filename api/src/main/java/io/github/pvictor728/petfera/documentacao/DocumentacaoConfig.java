package io.github.pvictor728.petfera.documentacao;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(title = "PetFera", version = "1", description = "Animais e equipe de um petshop"))
public class DocumentacaoConfig {
}
