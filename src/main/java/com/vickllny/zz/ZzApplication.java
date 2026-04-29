package com.vickllny.zz;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@MapperScan(basePackages = "com.vickllny.zz.**.mapper")
@SpringBootApplication
public class ZzApplication {

    public static void main(String[] args) {
        SpringApplication.run(ZzApplication.class, args);
    }

}
