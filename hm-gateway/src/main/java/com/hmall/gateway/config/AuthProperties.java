package com.hmall.gateway.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component//这里直接用Component注解实现一下
@ConfigurationProperties(prefix = "hm.auth")//同样的写法，这里报错但JwtProperties不报错，因为Jwt那个在SecurityConfig中实现了，但这个没实现
public class AuthProperties {
    private List<String> includePaths;
    private List<String> excludePaths;
}
