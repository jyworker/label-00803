package com.link.common.aspect;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.json.JSONUtil;
import com.link.common.annotation.AuditLog;
import com.link.common.entity.AuditLogEntity;
import com.link.common.mapper.AuditLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {

    private final AuditLogMapper auditLogMapper;

    @Around("@annotation(auditLog)")
    public Object around(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        Object result = null;
        Exception exception = null;
        long startTime = System.currentTimeMillis();

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            saveAuditLog(joinPoint, auditLog, result, exception);
        }
    }

    private void saveAuditLog(ProceedingJoinPoint joinPoint, AuditLog auditLog, Object result, Exception exception) {
        try {
            AuditLogEntity auditLogEntity = new AuditLogEntity();

            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();

            auditLogEntity.setModule(auditLog.module());
            auditLogEntity.setOperation(auditLog.operation());
            auditLogEntity.setMethod(joinPoint.getTarget().getClass().getName() + "." + method.getName());
            auditLogEntity.setParams(getParams(joinPoint));

            Long userId = null;
            String username = "";
            try {
                if (StpUtil.isLogin()) {
                    userId = StpUtil.getLoginIdAsLong();
                    username = StpUtil.getSession().getString("username");
                    if (username == null) {
                        username = "";
                    }
                }
            } catch (Exception ignored) {
            }

            auditLogEntity.setUserId(userId);
            auditLogEntity.setUsername(username);

            HttpServletRequest request = getRequest();
            String ip = request != null ? JakartaServletUtil.getClientIP(request) : "unknown";
            auditLogEntity.setIp(ip);

            if (exception != null) {
                auditLogEntity.setStatus(0);
                auditLogEntity.setErrorMsg(StrUtil.sub(exception.getMessage(), 0, 2000));
            } else {
                auditLogEntity.setStatus(1);
                if (result != null) {
                    auditLogEntity.setResult(StrUtil.sub(JSONUtil.toJsonStr(result), 0, 2000));
                }
            }

            auditLogMapper.insert(auditLogEntity);
        } catch (Exception e) {
            log.error("保存审计日志失败", e);
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }

    private String getParams(ProceedingJoinPoint joinPoint) {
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
