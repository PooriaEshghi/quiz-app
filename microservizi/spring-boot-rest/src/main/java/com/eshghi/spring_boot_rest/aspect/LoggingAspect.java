package com.eshghi.spring_boot_rest.aspect;

import java.util.Arrays;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * Aspetto trasversale: logga ogni chiamata ai metodi dei service
 * (argomenti, risultato, tempo di esecuzione ed eventuali eccezioni).
 *
 * <p>@Aspect  -> questa classe contiene advice AOP.
 * <p>@Component -> deve essere un bean Spring per essere "weaved".
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(LoggingAspect.class);

    /**
     * POINTCUT: seleziona tutti i metodi (qualsiasi tipo di ritorno, qualsiasi argomento)
     * dentro il package service e i suoi sotto-package.
     */
    @Pointcut("execution(* com.eshghi.spring_boot_rest.service..*(..))")
    public void serviceMethods() {}

    /**
     * ADVICE @Around: avvolge il metodo intercettato.
     * Deve chiamare joinPoint.proceed() per eseguire il metodo vero e ritornarne il risultato.
     */
    @Around("serviceMethods()")
    public Object logAround(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        log.info("--> {} args={}", method, Arrays.toString(joinPoint.getArgs()));

        long start = System.nanoTime();
        try {
            Object result = joinPoint.proceed();          // esegue il metodo reale
            long ms = (System.nanoTime() - start) / 1_000_000;
            log.info("<-- {} ritornato in {} ms | result={}", method, ms, result);
            return result;
        } catch (Throwable ex) {
            long ms = (System.nanoTime() - start) / 1_000_000;
            log.error("<-- {} FALLITO dopo {} ms: {}", method, ms, ex.toString());
            throw ex;                                      // rilancio: non "inghiotto" l'eccezione
        }
    }
}
