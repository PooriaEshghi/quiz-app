package com.eshghi.spring_boot_rest.aspect;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * ASPETTO PURAMENTE DIDATTICO.
 *
 * <p>
 * Scopo: vedere "dal vivo", nei log, QUANDO scatta ogni tipo di advice
 * rispetto all'esecuzione di un metodo dei service. Ogni advice logga con un
 * prefisso diverso così nell'ordine dei log si capisce la sequenza:
 *
 * <pre>
 *   [BEFORE]         -> prima del metodo
 *   [AROUND-inizio]  -> l'@Around avvolge: parte prima
 *      ... esecuzione del metodo reale ...
 *   [AROUND-fine]    -> l'@Around riprende dopo proceed()
 *   [AFTER-RETURNING]-> solo se il metodo NON ha lanciato eccezioni
 *   [AFTER-THROWING] -> solo se il metodo HA lanciato un'eccezione
 *   [AFTER]          -> SEMPRE (come un finally)
 * </pre>
 *
 * <p>
 * NB: è volutamente "rumoroso". In produzione si tiene un solo advice mirato
 * (vedi {@link LoggingAspect} che fa il timing con @Around). Qui l'obiettivo è
 * capire i concetti facendo pratica.
 *
 * <p>
 * @Aspect -> dice a Spring che questa classe contiene advice AOP.
 * <p>
 * @Component -> registra la classe come bean: senza bean non c'è weaving.
 * <p>
 * @Order(1) -> quando più aspetti insistono sullo stesso join point, l'ordine
 * più basso "avvolge" per primo (è più esterno). LoggingAspect
 * non ha @Order, quindi ha priorità più bassa di questo.
 */
@Aspect
@Component
@Order(1)
public class DemoAspect {

    private static final Logger log = LoggerFactory.getLogger(DemoAspect.class);

    /**
     * POINTCUT — un'espressione che SELEZIONA i join point.
     *
     * <p>
     * Sintassi AspectJ di "execution":
     * 
     * <pre>
     *   execution( [modificatori] tipo-ritorno  package..classe.metodo(argomenti) )
     *              *  = qualsiasi tipo di ritorno
     *              com.eshghi.spring_boot_rest.service..*  = qualsiasi classe in
     *                     'service' e sotto-package, qualsiasi metodo
     *              (..) = qualsiasi lista di argomenti (zero o più)
     * </pre>
     *
     * Il metodo annotato è solo un "nome" riutilizzabile per il pointcut:
     * il corpo è vuoto e il tipo di ritorno è void per convenzione.
     */
    @Pointcut("execution(* com.eshghi.spring_boot_rest.service..*(..))")
    public void serviceLayer() {
    }

    /**
     * @Before — eseguito PRIMA del metodo target.
     *         Non può impedire l'esecuzione (per quello serve @Around), ma può
     *         leggere
     *         gli argomenti: utile per validazioni, audit, log d'ingresso.
     *         Riceve un {@link JoinPoint} (sola lettura: firma + argomenti).
     */
    @Before("serviceLayer()")
    public void before(JoinPoint jp) {
        log.info("[BEFORE]          {} args={}",
                jp.getSignature().toShortString(), Arrays.toString(jp.getArgs()));
    }

    /**
     * @AfterReturning — eseguito SOLO se il metodo termina normalmente.
     *                 L'attributo 'returning' lega il valore di ritorno al
     *                 parametro 'result',
     *                 così puoi ispezionarlo (es. loggare l'ID generato dopo un
     *                 save()).
     */
    @AfterReturning(pointcut = "serviceLayer()", returning = "result")
    public void afterReturning(JoinPoint jp, Object result) {
        log.info("[AFTER-RETURNING] {} -> {}",
                jp.getSignature().toShortString(), result);
    }

    /**
     * @AfterThrowing — eseguito SOLO se il metodo lancia un'eccezione.
     *                L'attributo 'throwing' lega l'eccezione al parametro 'ex'.
     *                Utile per un logging centralizzato degli errori senza
     *                try/catch sparsi.
     *                NB: NON "inghiotte" l'eccezione: dopo questo advice,
     *                l'eccezione continua
     *                a propagarsi normalmente verso il chiamante.
     */
    @AfterThrowing(pointcut = "serviceLayer()", throwing = "ex")
    public void afterThrowing(JoinPoint jp, Throwable ex) {
        log.error("[AFTER-THROWING]  {} ha lanciato {}: {}",
                jp.getSignature().toShortString(), ex.getClass().getSimpleName(), ex.getMessage());
    }

    /**
     * @After — eseguito SEMPRE, sia in caso di successo che di eccezione
     *        (semantica "finally"). Non ha accesso né al risultato né
     *        all'eccezione.
     *        Tipico per rilascio risorse o marcatura "operazione conclusa".
     */
    @After("serviceLayer()")
    public void after(JoinPoint jp) {
        log.info("[AFTER]           {} (concluso, comunque sia andata)",
                jp.getSignature().toShortString());
    }

    /**
     * @Around — il più potente: AVVOLGE completamente il metodo.
     *         Riceve un {@link ProceedingJoinPoint}: DEVE chiamare proceed() per
     *         eseguire
     *         il metodo reale. Può:
     *         - eseguire codice prima e dopo,
     *         - misurare il tempo,
     *         - modificare gli argomenti (proceed(nuoviArgs)),
     *         - modificare/sostituire il valore di ritorno,
     *         - decidere di NON chiamare proceed() (cortocircuito),
     *         - gestire le eccezioni.
     *         Deve ritornare un Object (il risultato che vedrà il chiamante).
     */
    @Around("serviceLayer()")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        String method = pjp.getSignature().toShortString();
        log.info("[AROUND-inizio]   {} sto per eseguire il metodo reale", method);
        try {
            Object result = pjp.proceed(); // <-- esegue il metodo target
            log.info("[AROUND-fine]     {} eseguito, risultato passa al chiamante", method);
            return result;
        } catch (Throwable ex) {
            log.info("[AROUND-fine]     {} è uscito con eccezione, la rilancio", method);
            throw ex;
        }
    }
}
