package com.lbx.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                // 1. 文档基本元信息
                .info(new Info()
                        .title("项目后端接口文档")
                        .description("RateHub 本地生活点评与秒杀系统 API 接口文档")
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("个人开发者")
                                .email("2953997419@qq.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }
}
