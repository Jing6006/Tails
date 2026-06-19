package org.lj.tails.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.Components;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI 3 配置类
 * 
 * 访问地址：
 * - Swagger UI: http://localhost:8081/swagger-ui.html
 * - OpenAPI 文档: http://localhost:8081/v3/api-docs
 */
@Configuration
public class SwaggerConfig {

    /**
     * 自定义 OpenAPI 信息
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Tails 培训机构管理系统 API")
                        .version("1.0.0")
                        .description(
                                "## 项目简介\n" +
                                "Tails 是一款面向培训机构的学员管理系统，提供学员管理、员工管理、考勤管理、数据导出、系统监控等功能。\n\n" +
                                "## 技术栈\n" +
                                "- **后端**：Spring Boot 3.4 + MyBatis + Redis + JWT\n" +
                                "- **前端**：Vue 3 + Element Plus + ECharts\n" +
                                "- **数据库**：MySQL 8.0\n" +
                                "- **缓存**：Redis 6.0\n" +
                                "- **AI助手**：DeepSeek API\n\n" +
                                "## 主要功能模块\n" +
                                "1. **权限管理**：基于 RBAC 的角色权限控制\n" +
                                "2. **学员管理**：学员信息 CRUD、考勤记录\n" +
                                "3. **员工管理**：员工信息、职位、部门管理\n" +
                                "4. **班级管理**：班级信息、班主任分配\n" +
                                "5. **数据导出**：Excel 格式导出（学员、员工、考勤等）\n" +
                                "6. **系统监控**：CPU、内存、JVM、数据库、Redis 监控\n" +
                                "7. **AI 智能助手**：基于 DeepSeek 的智能问答\n" +
                                "8. **论坛管理**：帖子发布、评论互动\n" +
                                "9. **视频学习**：阿里云 OSS 视频上传与播放\n" +
                                "10. **请假管理**：学员请假申请与审批"
                        )
                        .contact(new Contact()
                                .name("开发者")
                                .email("developer@example.com")
                                .url("https://github.com"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .components(new Components()
                        // 定义全局安全方案（Token 认证）
                        .addSecuritySchemes("token", new SecurityScheme()
                                .type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER)
                                .name("token")
                                .description("登录成功后获取的 JWT Token")))
                // 所有接口默认需要 Token
                .addSecurityItem(new SecurityRequirement().addList("token"));
    }
}
