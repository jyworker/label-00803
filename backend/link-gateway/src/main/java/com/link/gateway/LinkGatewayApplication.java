package com.link.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

/**
 * 网关启动类
 */
@SpringBootApplication
@EnableDiscoveryClient
public class LinkGatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(LinkGatewayApplication.class, args);
        System.out.println("""
                
                  _      _       _       ____       _                           
                 | |    (_)_ __ | | __  / ___| __ _| |_ _____      ____ _ _   _ 
                 | |    | | '_ \\| |/ / | |  _ / _` | __/ _ \\ \\ /\\ / / _` | | | |
                 | |___ | | | | |   <  | |_| | (_| | ||  __/\\ V  V / (_| | |_| |
                 |_____|_|_| |_|_|\\_\\  \\____|\\__,_|\\__\\___| \\_/\\_/ \\__,_|\\__, |
                                                                         |___/ 
                 :: Link Gateway Started ::
                """);
    }
}
