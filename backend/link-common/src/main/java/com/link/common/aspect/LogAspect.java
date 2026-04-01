package com.link.common.aspect;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.json.JSONUtil;
import com.link.common.annotation.Log;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

/**
 * 操作日志切面
 */
@Slf4j
@Aspect
@Component
public class LogAspect {

    private static final ThreadLocal<Long> START_TIME = new ThreadLocal<>();

    @Before("@annotation(com.link.common.annotation.Log)")
    public void doBefore(JoinPoint joinPoint) {
        START_TIME.set(System.currentTimeMillis());
    }

    @AfterReturning(pointcut = "@annotation(controllerLog)", returning = "result")
    public void doAfterReturning(JoinPoint joinPoint, Log controllerLog, Object result) {
        handleLog(joinPoint, controllerLog, null);
    }

    @AfterThrowing(pointcut = "@annotation(controllerLog)", throwing = "e")
    public void doAfterThrowing(JoinPoint joinPoint, Log controllerLog, Exception e) {
        handleLog(joinPoint, controllerLog, e);
    }

    private void handleLog(JoinPoint joinPoint, Log controllerLog, Exception e) {
        try {
            HttpServletRequest request = getRequest();
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();

            String module = controllerLog.module();
            String operation = controllerLog.type().getLabel();
            String methodName = joinPoint.getTarget().getClass().getName() + "." + method.getName();
            String params = getParams(joinPoint);
            String ip = request != null ? JakartaServletUtil.getClientIP(request) : "unknown";
            long costTime = System.currentTimeMillis() - START_TIME.get();

            Long userId = null;
            try {
                userId = StpUtil.getLoginIdAsLong();
            } catch (Exception ignored) {
            }

            if (e != null) {
                log.error("[操作日志] 用户:{} | 模块:{} | 操作:{} | 方法:{} | IP:{} | 耗时:{}ms | 异常:{}",
                        userId, module, operation, methodName, ip, costTime, e.getMessage());
            } else {
                log.info("[操作日志] 用户:{} | 模块:{} | 操作:{} | 方法:{} | IP:{} | 耗时:{}ms",
                        userId, module, operation, methodName, ip, costTime);
            }

            // TODO: 可以在这里将日志异步写入数据库
        } finally {
            START_TIME.remove();
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getParams(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args == null || args.length == 0) {
            return "";
        }
        try {
            String params = JSONUtil.toJsonStr(args);
            return StrUtil.sub(params, 0, 2000);
        } catch (Exception e) {
            return "参数序列化失败";
        }
    }
}
