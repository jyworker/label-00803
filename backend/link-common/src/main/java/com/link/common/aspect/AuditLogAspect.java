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

    private static final ThreadLocal<Long> START_TIME = new ThreadLocal<>();

    @Around("@annotation(auditLog)")
    public Object around(ProceedingJoinPoint joinPoint, AuditLog auditLog) throws Throwable {
        START_TIME.set(System.currentTimeMillis());
        Object result = null;
        Exception exception = null;

        try {
            result = joinPoint.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            try {
                saveAuditLog(joinPoint, auditLog, result, exception);
            } catch (Exception e) {
                log.error("保存审计日志失败", e);
            } finally {
                START_TIME.remove();
            }
        }
    }

    private void saveAuditLog(ProceedingJoinPoint joinPoint, AuditLog auditLog, Object result, Exception exception) {
        try {
            MethodSignature signature = (MethodSignature) joinPoint.getSignature();
            Method method = signature.getMethod();
            HttpServletRequest request = getRequest();

            AuditLogEntity auditLogEntity = new AuditLogEntity();
            auditLogEntity.setModule(auditLog.module());
            auditLogEntity.setOperation(auditLog.operation());
            auditLogEntity.setDescription(auditLog.description());
            auditLogEntity.setMethod(joinPoint.getTarget().getClass().getName() + "." + method.getName());
            auditLogEntity.setParams(getParams(joinPoint));
            auditLogEntity.setIp(request != null ? JakartaServletUtil.getClientIP(request) : "unknown");
            auditLogEntity.setCostTime((int) (System.currentTimeMillis() - START_TIME.get()));
            auditLogEntity.setCreateTime(LocalDateTime.now());

            Long userId = null;
            String username = "";
            try {
                userId = StpUtil.getLoginIdAsLong();
                Object loginUser = StpUtil.getSession().get("loginUser");
                if (loginUser != null) {
                    username = JSONUtil.parseObj(loginUser).getStr("username", "");
                }
            } catch (Exception ignored) {
            }
            auditLogEntity.setUserId(userId);
            auditLogEntity.setUsername(username);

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
            log.error("保存审计日志异常", e);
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
