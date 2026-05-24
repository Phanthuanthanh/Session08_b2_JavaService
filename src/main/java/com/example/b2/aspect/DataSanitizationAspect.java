package com.example.b2.aspect;

import com.example.b2.dto.BookTicketRequest;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class DataSanitizationAspect {

    @Around("execution(* com.example.b2.service.TicketService.bookTicket(..)) && args(request)")
    public Object sanitizePassengerName(ProceedingJoinPoint joinPoint, BookTicketRequest request) throws Throwable {
        Object[] args = joinPoint.getArgs();
        if (args.length > 0 && args[0] instanceof BookTicketRequest currentRequest) {
            BookTicketRequest sanitizedRequest = new BookTicketRequest(
                    currentRequest.getFlightNumber() == null ? null : currentRequest.getFlightNumber().trim(),
                    currentRequest.getPassengerName() == null ? null : currentRequest.getPassengerName().trim().toUpperCase(Locale.ROOT)
            );
            args[0] = sanitizedRequest;
            return joinPoint.proceed(args);
        }
        return joinPoint.proceed();
    }
}

