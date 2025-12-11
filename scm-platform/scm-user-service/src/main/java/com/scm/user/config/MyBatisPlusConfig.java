package com.scm.user.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.TenantLineInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import com.baomidou.mybatisplus.extension.plugins.handler.TenantLineHandler;
import com.scm.user.context.TenantContext;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus配置类
 */
@Configuration
public class MyBatisPlusConfig {

    /**
     * 配置MyBatis-Plus拦截器，包括租户插件和分页插件
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        
        // 配置租户插件
        TenantLineInnerInterceptor tenantInterceptor = new TenantLineInnerInterceptor();
        tenantInterceptor.setTenantLineHandler(new TenantLineHandlerImpl());
        interceptor.addInnerInterceptor(tenantInterceptor);
        
        // 配置分页插件
        PaginationInnerInterceptor paginationInterceptor = new PaginationInnerInterceptor(DbType.MYSQL);
        paginationInterceptor.setMaxLimit(500L); // 设置最大单页限制数量
        interceptor.addInnerInterceptor(paginationInterceptor);
        
        return interceptor;
    }
    
    /**
     * 租户处理器实现类
     */
    public static class TenantLineHandlerImpl implements TenantLineHandler {
        
        @Override
        public Expression getTenantId() {
            // 从租户上下文中获取当前租户ID
            Long tenantId = TenantContext.getTenantId();
            // 如果没有租户ID（如系统管理员操作），返回null表示不进行租户过滤
            return tenantId != null ? new LongValue(tenantId) : null;
        }
        
        @Override
        public String getTenantIdColumn() {
            // 指定租户ID在数据库表中的字段名
            return "tenant_id";
        }
        
        @Override
        public boolean ignoreTable(String tableName) {
            // 忽略不需要进行租户隔离的表
            // 系统级别的表可以在这里配置忽略
            return "sys_tenant".equals(tableName) || "sys_menu".equals(tableName);
        }
    }
}