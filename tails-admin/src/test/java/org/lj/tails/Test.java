package org.lj.tails;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
@Component
@Aspect
@Slf4j
public class Test {
    @Around("execution(* org.lj.tails.service.impl.*.*(..))")
    public Object myAspect(ProceedingJoinPoint pjp) throws Throwable {
        //开始时间
        long beginTime = System.currentTimeMillis();
        Object Reslut  =  pjp.proceed();
        //结束时间
        long endTime =  System.currentTimeMillis();

        log.info("总共耗时:{}",endTime-beginTime);
        return Reslut;
    }
}