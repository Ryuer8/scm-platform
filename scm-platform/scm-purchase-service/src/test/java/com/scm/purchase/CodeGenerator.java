package com.scm.purchase;

import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * MyBatis-Plus 代码生成器
 */
public class CodeGenerator {

    public static void main(String[] args) {
        // 数据库连接配置
        String url = "jdbc:mysql://localhost:3306/scm_purchase?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=GMT%2B8";
        String username = "root";
        String password = "123456";

        // 代码生成路径
        String projectPath = System.getProperty("user.dir");
        String outputDir = projectPath + "/src/main/java";
        String mapperXmlOutputDir = projectPath + "/src/main/resources/mapper";

        // 包名配置
        String parentPackage = "com.scm.purchase";
        String moduleName = "";

        // 表名配置
        List<String> tables = Arrays.asList(
                "purchase_supplier",
                "purchase_order",
                "purchase_order_item"
        );

        FastAutoGenerator.create(url, username, password)
                // 全局配置
                .globalConfig(builder -> {
                    builder.author("scm") // 设置作者
                            .outputDir(outputDir) // 设置输出目录
                            .disableOpenDir() // 禁止打开输出目录
                            .commentDate("yyyy-MM-dd") // 注释日期
                            .enableSwagger() // 开启Swagger注解
                            .fileOverride(); // 覆盖已生成文件
                })
                // 包配置
                .packageConfig(builder -> {
                    builder.parent(parentPackage) // 设置父包名
                            .moduleName(moduleName) // 设置模块名
                            .entity("entity") // 设置实体包名
                            .mapper("mapper") // 设置Mapper包名
                            .service("service") // 设置Service包名
                            .serviceImpl("service.impl") // 设置ServiceImpl包名
                            .controller("controller"); // 设置Controller包名
                })
                // 策略配置
                .strategyConfig(builder -> {
                    builder.addInclude(tables) // 设置需要生成的表名
                            .addTablePrefix("purchase_") // 设置表前缀
                            // 实体策略配置
                            .entityBuilder()
                            .enableLombok() // 开启Lombok
                            .enableTableFieldAnnotation() // 开启表字段注解
                            .enableActiveRecord() // 开启ActiveRecord模式
                            .versionColumnName("version") // 设置乐观锁字段名
                            .logicDeleteColumnName("deleted") // 设置逻辑删除字段名
                            // Controller策略配置
                            .controllerBuilder()
                            .enableRestStyle() // 开启RestController风格
                            .enableHyphenStyle() // 开启连字符命名
                            // Service策略配置
                            .serviceBuilder()
                            .formatServiceFileName("%sService") // 设置Service接口名称格式
                            .formatServiceImplFileName("%sServiceImpl") // 设置Service实现类名称格式
                            // Mapper策略配置
                            .mapperBuilder()
                            .enableBaseResultMap() // 开启BaseResultMap
                            .enableBaseColumnList(); // 开启BaseColumnList
                })
                // 模板配置
                .templateEngine(new FreemarkerTemplateEngine()) // 使用Freemarker模板引擎
                // 执行生成
                .execute();

        System.out.println("代码生成完成！");
    }
}