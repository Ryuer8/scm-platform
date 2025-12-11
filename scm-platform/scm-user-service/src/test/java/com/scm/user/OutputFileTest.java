package com.scm.user;

import com.baomidou.mybatisplus.generator.config.OutputFile;

import java.lang.reflect.Field;

public class OutputFileTest {
    public static void main(String[] args) {
        // 获取OutputFile枚举的所有字段
        Field[] fields = OutputFile.class.getFields();
        System.out.println("OutputFile枚举的所有值：");
        for (Field field : fields) {
            // 只打印public static final字段
            if (java.lang.reflect.Modifier.isPublic(field.getModifiers()) &&
                java.lang.reflect.Modifier.isStatic(field.getModifiers()) &&
                java.lang.reflect.Modifier.isFinal(field.getModifiers())) {
                try {
                    System.out.println("- " + field.getName());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }
}