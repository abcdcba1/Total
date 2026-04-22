package com.example.board.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springdoc.core.customizers.OperationCustomizer;
import org.springdoc.core.models.GroupedOpenApi;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.board.core.auth.jwt.annotations.Auth;
import com.example.board.core.auth.jwt.dto.AuthUserDTO;

@Configuration
public class SwaggerConfig {

    static {
        // AuthUserDTO 타입은 모든 API 문서 생성 시 무시하도록 설정
        SpringDocUtils.getConfig().addAnnotationsToIgnore(Auth.class); 
        SpringDocUtils.getConfig().addRequestWrapperToIgnore(AuthUserDTO.class);
    }

    @Bean
    public OpenAPI openAPI() {
        String securitySchemeName = "bearerAuth";
        return new OpenAPI()
            .components(
                new Components()
                .addSecuritySchemes(securitySchemeName, new SecurityScheme()
                .name(securitySchemeName)
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT"))
            )
        .info(apiInfo());
    }

    @Bean
    public OperationCustomizer customizeAuthOperation() {
        return (operation, handlerMethod) -> {
            Auth authAnnotation = handlerMethod.getMethodAnnotation(Auth.class);
            if (authAnnotation != null) {
                operation.addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
                if (operation.getRequestBody() != null) {
                    boolean isOnlyAuthUser = java.util.Arrays.stream(handlerMethod.getMethodParameters())
                        .allMatch(p -> p.getParameterType().equals(AuthUserDTO.class));
                    if (isOnlyAuthUser) {
                        operation.setRequestBody(null);
                    }
                }
            }
            return operation;
        };
    }

    private Info apiInfo() {
        return new Info()
            .title("Springdoc 테스트")
            .description("Springdoc을 사용한 Swagger UI 테스트")
        .version("1.0.0");
    }

    @Bean
    public GroupedOpenApi accountsApi(OperationCustomizer customizeAuthOperation) {
        return GroupedOpenApi.builder()
            .group("Accounts-API")
            .pathsToMatch("/api/accounts/**")
            .addOperationCustomizer(customizeAuthOperation)
        .build();
    }

    @Bean
    public GroupedOpenApi tokensApi(OperationCustomizer customizeAuthOperation) {
        return GroupedOpenApi.builder()
            .group("Tokens-API")
            .pathsToMatch("/api/tokens/**")
            .addOperationCustomizer(customizeAuthOperation)
        .build();
    }

    @Bean
    public GroupedOpenApi usersApi(OperationCustomizer customizeAuthOperation) {
        return GroupedOpenApi.builder()
            .group("Users-API")
            .pathsToMatch("/api/users/**")
            .addOperationCustomizer(customizeAuthOperation)
        .build();
    }

    @Bean
    public GroupedOpenApi postsApi(OperationCustomizer customizeAuthOperation) {
        return GroupedOpenApi.builder()
            .group("Posts-API")
            .pathsToMatch("/api/posts/**")
            .addOperationCustomizer(customizeAuthOperation)
        .build();
    }

    @Bean
    public GroupedOpenApi commentsApi(OperationCustomizer customizeAuthOperation) {
        return GroupedOpenApi.builder()
            .group("Comments-API")
            .pathsToMatch("/api/comments/**")
            .addOperationCustomizer(customizeAuthOperation)
        .build();
    }

    @Bean
    public GroupedOpenApi searchApi(OperationCustomizer customizeAuthOperation) {
        return GroupedOpenApi.builder()
            .group("Search-API")
            .pathsToMatch("/api/search/**")
            .addOperationCustomizer(customizeAuthOperation)
        .build();
    }

    @Bean
    public GroupedOpenApi mapApi(OperationCustomizer customizeAuthOperation) {
        return GroupedOpenApi.builder()
            .group("Map-API")
            .pathsToMatch("/api/evaluation/**")
            .addOperationCustomizer(customizeAuthOperation)
        .build();
    }

    @Bean
    public GroupedOpenApi healthApi(OperationCustomizer customizeAuthOperation) {
        return GroupedOpenApi.builder()
            .group("Check-API")
            .pathsToMatch("/check/**")
            .addOperationCustomizer(customizeAuthOperation)
        .build();
    }
}
