package com.company.bus.aspect;

import com.company.bus.annotation.OperationLog;
import com.company.bus.entity.SysOperationLog;
import com.company.bus.entity.SysUser;
import com.company.bus.mapper.SysOperationLogMapper;
import com.company.bus.mapper.SysUserMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
public class OperationLogAspect {
    
    @Autowired
    private SysOperationLogMapper operationLogMapper;
    
    @Autowired
    private SysUserMapper userMapper;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    @Around("@annotation(com.company.bus.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint point) throws Throwable {
        long beginTime = System.currentTimeMillis();
        Object result = null;
        Exception exception = null;
        
        try {
            result = point.proceed();
            return result;
        } catch (Exception e) {
            exception = e;
            throw e;
        } finally {
            try {
                saveLog(point, result, exception, System.currentTimeMillis() - beginTime);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
    
    private void saveLog(ProceedingJoinPoint point, Object result, Exception exception, long time) {
        MethodSignature signature = (MethodSignature) point.getSignature();
        Method method = signature.getMethod();
        
        SysOperationLog log = new SysOperationLog();
        
        OperationLog operationLog = method.getAnnotation(OperationLog.class);
        if (operationLog != null) {
            log.setModule(operationLog.module());
            log.setOperation(operationLog.operation());
        }
        
        String className = point.getTarget().getClass().getName();
        String methodName = signature.getName();
        log.setMethod(className + "." + methodName + "()");
        
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            HttpServletRequest request = attributes.getRequest();
            log.setRequestUrl(request.getRequestURI());
            log.setRequestMethod(request.getMethod());
            log.setIp(getIpAddress(request));
            log.setBrowser(request.getHeader("User-Agent"));
        }
        
        try {
            Object[] args = point.getArgs();
            if (args != null && args.length > 0) {
                String params = objectMapper.writeValueAsString(args);
                log.setRequestParams(params.length() > 2000 ? params.substring(0, 2000) : params);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && !"anonymousUser".equals(authentication.getPrincipal())) {
            String username = authentication.getName();
            log.setUsername(username);
            try {
                SysUser user = userMapper.selectOne(
                    new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, username)
                );
                if (user != null) {
                    log.setUserId(user.getId());
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        if (exception != null) {
            log.setStatus(0);
            log.setErrorMsg(exception.getMessage());
        } else {
            log.setStatus(1);
            try {
                if (result != null) {
                    String resultStr = objectMapper.writeValueAsString(result);
                    log.setResponseResult(resultStr.length() > 2000 ? resultStr.substring(0, 2000) : resultStr);
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        log.setExecuteTime(time);
        log.setCreateTime(LocalDateTime.now());
        
        operationLogMapper.insert(log);
    }
    
    private String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
