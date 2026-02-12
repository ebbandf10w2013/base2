package com.lealea.mdr.mdr_backend.config;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "mdr_backend",
        version = "v1"
    ),
    security = @SecurityRequirement(name = "bearerAuth")  // ← 全局 security 放在根節點
)
@SecurityScheme(
    name         = "bearerAuth",
    type         = SecuritySchemeType.HTTP,
    scheme       = "bearer",
    bearerFormat = "JWT"
)
public class OpenApi30Config {
    // @Bean
    // public GroupedOpenApi authApi() {
    //     return GroupedOpenApi.builder()
    //             .group("auth-apis")
    //             .pathsToMatch("/asset_system_backend/api/**")
    //             .addOpenApiCustomizer(openApi -> {
    //                 // 确保所有操作都包含安全要求
    //                 openApi.getPaths().values().forEach(pathItem -> pathItem.readOperations().forEach(
    //                         operation -> operation.addSecurityItem(new SecurityRequirement().addList("bearerAuth"))));
    //             })
    //             .build();
    // }

    // @Bean
    // public GroupedOpenApi publicApi() {
    //     return GroupedOpenApi.builder()
    //             .group("public-apis")
    //             .pathsToMatch("/asset_system_backend/public/**")
    //             .build();
    // }
}
