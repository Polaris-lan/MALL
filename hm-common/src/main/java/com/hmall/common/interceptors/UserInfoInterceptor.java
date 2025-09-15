package com.hmall.common.interceptors;



import cn.hutool.core.util.StrUtil;
import com.hmall.common.utils.UserContext;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class UserInfoInterceptor implements HandlerInterceptor {
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //1.获取请求头中的user信息（在请求头header中）
        String userInfo=request.getHeader("user-info");
        //2.判断header是否为空
        if(StrUtil.isNotBlank(userInfo)){
            //3.若不为空则保存到ThreadLocal
            UserContext.setUser(Long.valueOf(userInfo));
        }

        //4.放行
        return true;
    }
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        //移除user信息
        UserContext.removeUser();
    }
}
