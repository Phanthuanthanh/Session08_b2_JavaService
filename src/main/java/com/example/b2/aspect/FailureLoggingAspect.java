package com.example.b2.aspect;

import com.example.b2.entity.ErrorLog;
import com.example.b2.repository.ErrorLogRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class FailureLoggingAspect {

    private final ErrorLogRepository errorLogRepository;

    @AfterThrowing(pointcut = "execution(* com.example.b2.controller..*(..)) || execution(* com.example.b2.service..*(..))", throwing = "exception")
    public void logFailure(JoinPoint joinPoint, Exception exception) {
        ErrorLog errorLog = ErrorLog.builder()
                .timestamp(LocalDateTime.now())
                .methodName(joinPoint.getSignature().toShortString())
                .exceptionMessage(exception.getMessage())
                .build();
        errorLogRepository.save(errorLog);
    }
}

