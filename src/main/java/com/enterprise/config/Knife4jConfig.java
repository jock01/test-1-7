package com.enterprise.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    private static final String SECURITY_SCHEME_NAME = "Authorization";

    @Bean
    public OpenAPI openAPI() {
        // 使用 APIKEY 类型，明确指定 Header 名称，解决全局认证不能自动添加 Header 的问题
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.APIKEY)
                .in(SecurityScheme.In.HEADER)
                .name(SECURITY_SCHEME_NAME)
                .description("请输入 JWT Token，格式: Bearer {token}");

        return new OpenAPI()
                .info(new Info()
                        .title("企业级应用API文档")
                        .description("Enterprise Application RESTful API")
                        .version("v1.0.0")
                        .contact(new Contact().name("Admin").email("admin@enterprise.com"))
                        .license(new License().name("Apache 2.0").url("https://www.apache.org/licenses/LICENSE-2.0")))
                // 把安全方案注册到 components
                .components(new Components().addSecuritySchemes(SECURITY_SCHEME_NAME, securityScheme))
                // 全局启用安全认证，所有接口默认需要认证
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME));
    }
}
