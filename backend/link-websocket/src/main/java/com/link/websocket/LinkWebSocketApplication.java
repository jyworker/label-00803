package com.link.websocket;

import com.link.websocket.server.NettyWebSocketServer;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;

/**
 * WebSocket 服务启动类
 */
@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
@EnableDiscoveryClient
@ComponentScan(basePackages = "com.link.websocket")
public class LinkWebSocketApplication {

    public static void main(String[] args) {
        SpringApplication.run(LinkWebSocketApplication.class, args);
        System.out.println("""
                
                  _      _       _     __        ______  
                 | |    (_)_ __ | | __ \\ \\      / / ___| 
                 | |    | | '_ \\| |/ /  \\ \\ /\\ / /\\___ \\ 
                 | |___ | | | | |   <    \\ V  V /  ___) |
                 |_____|_|_| |_|_|\\_\\    \\_/\\_/  |____/ 
                                                         
                 :: Link WebSocket Service Started ::
                """);
    }

    @Bean
    public CommandLineRunner startNettyServer(NettyWebSocketServer server) {
        return args -> {
            new Thread(() -> {
                try {
                    server.start();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }).start();
        };
    }
}
