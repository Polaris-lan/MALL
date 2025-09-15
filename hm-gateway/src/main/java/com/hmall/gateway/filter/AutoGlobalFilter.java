package com.hmall.gateway.filter;


import com.hmall.common.exception.UnauthorizedException;
import com.hmall.common.utils.CollUtils;
import com.hmall.gateway.config.AuthProperties;
import com.hmall.gateway.util.JwtTool;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;

import org.springframework.http.HttpStatus;
import org.springframework.http.server.RequestPath;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;

import org.springframework.util.AntPathMatcher;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

@Component
@RequiredArgsConstructor//注意：这个注解的作用是，不用@Autowired注解，使得final修饰的成员变量被注入
public class AutoGlobalFilter implements GlobalFilter, Ordered {

    private final AuthProperties authProperties;

    private final JwtTool jwtTool;

    private final AntPathMatcher antPathMatcher=new AntPathMatcher();
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        //1.获取request
        ServerHttpRequest request = exchange.getRequest();
        //2.判断是否拦截request
        RequestPath path = request.getPath();
        if (isExlude(path.toString())) {
            //若不需要拦截，则放行
            return chain.filter(exchange);
        }
        //3.提取token（在请求头Headers中）
        String token = null;
        List<String> headers = request.getHeaders().get("authorization");
        if (!CollUtils.isEmpty(headers)) {
            token = headers.get(0);
        }
        //4.校验并解析token，获取userId
        Long userId;
        try {
            userId = jwtTool.parseToken(token);
        } catch (UnauthorizedException e) {
            //校验失败，则拦截，抛出状态码401
            ServerHttpResponse response = exchange.getResponse();
//            response.setRawStatusCode(401);
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return response.setComplete();
        }
        //TODO 5.传递相应userId下的用户信息
        String userInfo=userId.toString();
        ServerWebExchange swe=exchange.mutate().request(b->b.header("user-info",userInfo)).build();
        //6。放行
        return chain.filter(swe);
    }

    private boolean isExlude(String antPath) {
        for(String path: authProperties.getExcludePaths()){
            if(antPathMatcher.match(path,antPath)){
                return true;
            }
        }
        return false;
    }

    @Override
    public int getOrder() {
        return 0;
    }
}
