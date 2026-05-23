package com.mdkj.ai.oa;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@MapperScan("com.mdkj.ai.oa.**.mapper")
@ConfigurationPropertiesScan
@SpringBootApplication
public class AiOaApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiOaApplication.class, args);
    }
}
