package com.link.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * 系统服务启动类
 */
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = "com.link")
@MapperScan("com.link.system.mapper")
public class LinkSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(LinkSystemApplication.class, args);
        System.out.println("""
                
                  _      _       _      ____            _                 
                 | |    (_)_ __ | | __ / ___| _   _ ___| |_ ___ _ __ ___  
                 | |    | | '_ \\| |/ / \\___ \\| | | / __| __/ _ \\ '_ ` _ \\ 
                 | |___ | | | | |   <   ___) | |_| \\__ \\ ||  __/ | | | | |
                 |_____|_|_| |_|_|\\_\\ |____/ \\__, |___/\\__\\___|_| |_| |_|
                                             |___/                        
                 :: Link System Service Started ::
                """);
    }
}
