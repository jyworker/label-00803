package com.link.auth;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

/**
 * 认证服务启动类
 */
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan(basePackages = "com.link")
@MapperScan("com.link.auth.mapper")
public class LinkAuthApplication {

    public static void main(String[] args) {
        SpringApplication.run(LinkAuthApplication.class, args);
        System.out.println("""
                
                  _      _       _         _         _   _     
                 | |    (_)_ __ | | __    / \\  _   _| |_| |__  
                 | |    | | '_ \\| |/ /   / _ \\| | | | __| '_ \\ 
                 | |___ | | | | |   <   / ___ \\ |_| | |_| | | |
                 |_____|_|_| |_|_|\\_\\ /_/   \\_\\__,_|\\__|_| |_|
                                                               
                 :: Link Auth Service Started ::
                """);
    }
}
