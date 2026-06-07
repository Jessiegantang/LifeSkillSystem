package com.dbex.LifeSkillSystem.mq.aspect;

import com.dbex.LifeSkillSystem.mq.annotation.OperationLog;
import com.dbex.LifeSkillSystem.config.RabbitMQConfig;
import com.dbex.LifeSkillSystem.mq.producer.RabbitProducer;
import tools.jackson.databind.ObjectMapper;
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

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Aspect
@Component
public class OperationLogAspect {

    @Autowired
    private RabbitProducer rabbitProducer;

    @Autowired
    private ObjectMapper objectMapper;

    @Around("@annotation(operationLog)")
    public Object recordLog(ProceedingJoinPoint joinPoint, OperationLog operationLog) throws Throwable {
        // 1. 获取请求信息
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        HttpServletRequest request = attributes != null ? attributes.getRequest() : null;

        String interfacePath = request != null ? request.getRequestURI() : "";
        Date operationTime = new Date();
        String operationType = operationLog.value();

        // 2. 获取操作人
        String operator = "anonymous";
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            operator = authentication.getName();
        }

        // 3. 获取并序列化请求参数
        String requestParams = "";
        try {
            Map<String, Object> paramsMap = new HashMap<>();
            String[] parameterNames = ((MethodSignature) joinPoint.getSignature()).getParameterNames();
            Object[] args = joinPoint.getArgs();
            if (parameterNames != null && args != null) {
                for (int i = 0; i < args.length; i++) {
                    Object arg = args[i];
                    if (arg instanceof jakarta.servlet.ServletRequest ||
                        arg instanceof jakarta.servlet.ServletResponse ||
                        arg instanceof org.springframework.ui.Model) {
                        continue;
                    }
                    paramsMap.put(parameterNames[i], arg);
                }
            }
            requestParams = objectMapper.writeValueAsString(paramsMap);
        } catch (Exception e) {
            requestParams = "Error serializing request parameters: " + e.getMessage();
        }

        // 4. 执行原方法
        Object result = null;
        String executionResult = "";
        try {
            result = joinPoint.proceed();
            try {
                executionResult = objectMapper.writeValueAsString(result);
            } catch (Exception e) {
                executionResult = result != null ? result.toString() : "成功";
            }
            return result;
        } catch (Throwable t) {
            executionResult = "失败: " + t.getMessage();
            throw t;
        } finally {
            // 5. 异步发送日志消息到 RabbitMQ
            try {
                Map<String, Object> logMessage = new HashMap<>();
                logMessage.put("operator", operator);
                logMessage.put("operationTime", operationTime.getTime());
                logMessage.put("interfacePath", interfacePath);
                logMessage.put("operationType", operationType);
                logMessage.put("requestParams", requestParams);
                logMessage.put("executionResult", executionResult);

                System.out.println("[OperationLogAspect] 发送管理员操作日志消息, 操作: " + operationType);
                rabbitProducer.send(
                    RabbitMQConfig.OPERATION_LOG_EXCHANGE,
                    RabbitMQConfig.OPERATION_LOG_ROUTING_KEY,
                    logMessage
                );
            } catch (Exception e) {
                System.err.println("[OperationLogAspect] 发送日志消息失败, 异常: " + e.getMessage());
            }
        }
    }
}
