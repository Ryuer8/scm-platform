package com.scm.user;

import com.baomidou.mybatisplus.generator.config.OutputFile;

public class OutputFileEnumTest {
    public static void main(String[] args) {
        System.out.println("OutputFile枚举的所有值：");
        for (OutputFile outputFile : OutputFile.values()) {
            System.out.println("- " + outputFile.name());
        }
    }
}
