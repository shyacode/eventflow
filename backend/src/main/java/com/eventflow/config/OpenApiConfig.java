package com.eventflow.config;

import com.eventflow.dto.response.ApiError;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI eventFlowOpenApi() {
        return new OpenAPI()
                .info(new Info().title("EventFlow API").version("1.0.0")
                        .description("Manage events, organizers, venues, attendees and registrations."))
                .components(new Components());
    }

    /** Documents the error responses each operation can return, all sharing the ApiError body. */
    @Bean
    OpenApiCustomizer errorResponses() {
        return api -> {
            ModelConverters.getInstance().read(ApiError.class).forEach(api.getComponents()::addSchemas);
            api.getPaths().forEach((path, item) -> item.readOperationsMap().forEach((method, operation) -> {
                var responses = operation.getResponses();
                boolean write = !method.name().equals("GET");
                if (operation.getRequestBody() != null || operation.getParameters() != null) {
                    responses.addApiResponse("400", error("Validation failed or invalid input"));
                }
                if (path.contains("{") || write) {
                    responses.addApiResponse("404", error("Resource not found"));
                }
                if (write) {
                    responses.addApiResponse("409", error("Duplicate resource or business rule violation"));
                }
                responses.addApiResponse("500", error("Unexpected server error"));
            }));
        };
    }

    private static ApiResponse error(String description) {
        return new ApiResponse().description(description).content(new Content().addMediaType("application/json",
                new MediaType().schema(new Schema<>().$ref("#/components/schemas/ApiError"))));
    }
}
