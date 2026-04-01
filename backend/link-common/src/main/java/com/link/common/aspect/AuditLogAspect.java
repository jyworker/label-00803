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
import java.time.LocalDateTime;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditLogAspect {

    private final AuditLogMapper auditLogMapper;

    @Around("@annotation(auditLogAnnotation)")
    public Object around(ProceedingJoinPoint joinPoint, AuditLog auditLogAnnotation) throws Throwable {
        AuditLogEntity auditLog = new AuditLogEntity();
        Object result = null;

        try {
            setOperatorInfo(auditLog);
            setRequestInfo(auditLog);

            String serviceMethod = joinPoint.getTarget().getClass().getName() + "." + joinPoint.getSignature().getName();
            auditLog.setServiceMethod(serviceMethod);
            auditLog.setModule(auditLogAnnotation.module());
            auditLog.setOperation(auditLogAnnotation.operation().getLabel());

            Object oldValue = getOldValue(joinPoint, auditLogAnnotation);
            if (oldValue != null) {
                auditLog.setOldValue(StrUtil.sub(JSONUtil.toJsonStr(oldValue), 0, 5000));
            }

            String targetId = resolveTargetId(joinPoint, auditLogAnnotation.targetIdExpression());
            auditLog.setTargetId(targetId);

            result = joinPoint.proceed();

            Object newValue = getNewValue(joinPoint, auditLogAnnotation);
            if (newValue != null) {
                auditLog.setNewValue(StrUtil.sub(JSONUtil.toJsonStr(newValue), 0, 5000));
            }

            auditLog.setStatus(1);
            auditLog.setCreateTime(LocalDateTime.now());

        } catch (Exception e) {
            auditLog.setStatus(0);
            auditLog.setErrorMsg(StrUtil.sub(e.getMessage(), 0, 500));
            auditLog.setCreateTime(LocalDateTime.now());
            throw e;
        } finally {
            try {
                auditLogMapper.insert(auditLog);
            } catch (Exception e) {
                log.error("保存审计日志失败", e);
            }
        }

        return result;
    }

    private void setOperatorInfo(AuditLogEntity auditLog) {
        try {
            if (StpUtil.isLogin()) {
                auditLog.setUserId(StpUtil.getLoginIdAsLong());
                auditLog.setUsername(StpUtil.getLoginIdAsString());
            }
        } catch (Exception e) {
            log.debug("获取用户登录信息失败", e);
        }
    }

    private void setRequestInfo(AuditLogEntity auditLog) {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String ip = JakartaServletUtil.getClientIP(request);
                auditLog.setIp(ip);
            }
        } catch (Exception e) {
            log.debug("获取请求信息失败", e);
        }
    }

    private Object getOldValue(ProceedingJoinPoint joinPoint, AuditLog auditLogAnnotation) {
        AuditLog.AuditOperation operation = auditLogAnnotation.operation();
        if (operation == AuditLog.AuditOperation.UPDATE ||
            operation == AuditLog.AuditOperation.DELETE ||
            operation == AuditLog.AuditOperation.CHANGE_STATUS ||
            operation == AuditLog.AuditOperation.CHANGE_PASSWORD) {

            Object[] args = joinPoint.getArgs();
            if (args.length > 0 && args[0] instanceof Long) {
                Long id = (Long) args[0];
                Object targetService = joinPoint.getTarget();
                try {
                    Method getByIdMethod = targetService.getClass().getMethod("getById", Long.class);
                    return getByIdMethod.invoke(targetService, id);
                } catch (Exception e) {
                    log.debug("获取旧值失败: {}", e.getMessage());
                }
            }
        }
        return null;
    }

    private Object getNewValue(ProceedingJoinPoint joinPoint, AuditLog auditLogAnnotation) {
        AuditLog.AuditOperation operation = auditLogAnnotation.operation();
        if (operation == AuditLog.AuditOperation.UPDATE ||
            operation == AuditLog.AuditOperation.CHANGE_STATUS ||
            operation == AuditLog.AuditOperation.CHANGE_PASSWORD) {

            Object[] args = joinPoint.getArgs();
            if (args.length > 0 && args[0] instanceof Long) {
                Long id = (Long) args[0];
                Object targetService = joinPoint.getTarget();
                try {
                    Method getByIdMethod = targetService.getClass().getMethod("getById", Long.class);
                    return getByIdMethod.invoke(targetService, id);
                } catch (Exception e) {
                    log.debug("获取新值失败: {}", e.getMessage());
                }
            }
        }
        return null;
    }

    private String resolveTargetId(ProceedingJoinPoint joinPoint, String expression) {
        Object[] args = joinPoint.getArgs();
        if (args.length > 0) {
            for (Object arg : args) {
                if (arg instanceof Long) {
                    return arg.toString();
                }
                try {
                    Method getIdMethod = arg.getClass().getMethod("getId");
                    Object id = getIdMethod.invoke(arg);
                    if (id != null) {
                        return id.toString();
                    }
                } catch (Exception e) {
                }
            }
        }
        return "";
    }
}
