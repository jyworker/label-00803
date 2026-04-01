package com.link.common.aspect;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import cn.hutool.json.JSONUtil;
import com.link.common.annotation.AuditLog;
import com.link.common.entity.AuditLogEntity;
import com.link.common.mapper.AuditLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
public class AuditLogAspect {

    private final AuditLogMapper auditLogMapper;

    public AuditLogAspect(AuditLogMapper auditLogMapper) {
        this.auditLogMapper = auditLogMapper;
    }

    @Around("@annotation(com.link.common.annotation.AuditLog)")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        AuditLog auditAnnotation = method.getAnnotation(AuditLog.class);

        AuditLogEntity auditLog = new AuditLogEntity();
        auditLog.setModule(auditAnnotation.module());
        auditLog.setOperation(auditAnnotation.type().getLabel());
        auditLog.setMethod(joinPoint.getTarget().getClass().getName() + "." + method.getName());

        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > auditAnnotation.targetIdIndex()) {
            Object targetId = args[auditAnnotation.targetIdIndex()];
            if (targetId != null) {
                auditLog.setTargetId(targetId.toString());
            }
        }

        if (args != null && args.length > 0) {
            try {
                auditLog.setOldValue(StrUtil.sub(JSONUtil.toJsonStr(args), 0, 2000));
            } catch (Exception e) {
                auditLog.setOldValue("参数序列化失败");
            }
        }

        Long userId = null;
        String username = null;
        try {
            userId = StpUtil.getLoginIdAsLong();
            username = (String) StpUtil.getSession().get("username");
        } catch (Exception ignored) {
        }
        auditLog.setUserId(userId);
        auditLog.setUsername(username);

        HttpServletRequest request = getRequest();
        String ip = request != null ? JakartaServletUtil.getClientIP(request) : "unknown";
        auditLog.setIp(ip);

        Object result = null;
        try {
            result = joinPoint.proceed();
            auditLog.setStatus(1);
            if (result != null) {
                try {
                    auditLog.setNewValue(StrUtil.sub(JSONUtil.toJsonStr(result), 0, 2000));
                } catch (Exception e) {
                    auditLog.setNewValue("返回值序列化失败");
                }
            }
        } catch (Exception e) {
            auditLog.setStatus(0);
            auditLog.setErrorMsg(StrUtil.sub(e.getMessage(), 0, 500));
            throw e;
        } finally {
            saveAuditLog(auditLog);
        }

        return result;
    }

    @Async
    public void saveAuditLog(AuditLogEntity auditLog) {
        try {
            auditLogMapper.insert(auditLog);
        } catch (Exception e) {
            log.error("保存审计日志失败", e);
        }
    }

    private HttpServletRequest getRequest() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        return attributes != null ? attributes.getRequest() : null;
    }
}
