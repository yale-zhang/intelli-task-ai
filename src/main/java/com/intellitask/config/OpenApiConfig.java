package com.intellitask.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Value("${app.api-server.url:http://localhost:8080}")
    private String apiServerUrl;

    @Bean
    public OpenAPI intelliTaskAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("IntelliTask AI API")
                        .description("""
                                ## IntelliTask AI - 智能学习管理系统 API
                                
                                本 API 提供以下核心功能:
                                - **用户认证**: 注册、登录、JWT Token 管理
                                - **作业管理**: 作业创建、提交、批改
                                - **学习计划**: AI 生成个性化学习计划
                                - **AI 功能**: 作业提取、图像识别、智能批改
                                
                                ### 认证说明
                                大部分接口需要 JWT Token 认证，在请求头中添加:
                                ```
                                Authorization: Bearer <your-token>
                                ```
                                
                                ### 错误处理
                                所有错误返回统一格式:
                                ```json
                                {
                                  "timestamp": "2026-03-14T06:00:00Z",
                                  "status": 400,
                                  "code": "BUSINESS_ERROR",
                                  "message": "错误描述",
                                  "path": "/api/v1/..."
                                }
                                ```
                                """)
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("IntelliTask Team")
                                .email("support@intellitask.ai")
                                .url("https://intellitask.ai"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")))
                .servers(List.of(
                        new Server()
                                .url(apiServerUrl)
                                .description("开发环境"),
                        new Server()
                                .url("https://api.intellitask.ai")
                                .description("生产环境")
                ));
    }
}
