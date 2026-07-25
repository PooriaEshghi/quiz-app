package com.eshghi.spring_boot_rest.aspect;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/**
 * ASPETTO REALISTICO — Audit trail delle operazioni di scrittura.
 *
 * <p>Traccia in un log dedicato ogni create / update / delete eseguito nei
 * service, con esito (OK / FAILED). È l'esempio del vantaggio "audit trail":
 * una regola scritta una volta copre TUTTI i metodi di scrittura, presenti e
 * futuri, senza sporcare la logica di business.
 *
 * <p>A differenza di {@link DemoAspect} (didattico, molto rumoroso), qui:
 *   - il pointcut è MIRATO: solo i metodi di mutazione, non ogni metodo;
 *   - si usano solo due advice, quelli che servono davvero all'audit
 *     (@AfterReturning per il successo, @AfterThrowing per il fallimento);
 *   - il log usa un logger dedicato ("AUDIT") così è filtrabile/separabile.
 */
@Aspect
@Component
public class AuditAspect {

    /** Logger dedicato: si può indirizzare su un file separato via logback. */
    private static final Logger audit = LoggerFactory.getLogger("AUDIT");

    // --- POINTCUT componibili: ogni categoria di scrittura è un mattoncino ---

    /** create* / add* / save* nei service (es. createStudentRepo, addJob). */
    @Pointcut("execution(* com.eshghi.spring_boot_rest.service..create*(..)) "
            + "|| execution(* com.eshghi.spring_boot_rest.service..add*(..)) "
            + "|| execution(* com.eshghi.spring_boot_rest.service..save*(..))")
    public void creates() {}

    /** update* / patch* nei service (es. updateJob, patchStudent). */
    @Pointcut("execution(* com.eshghi.spring_boot_rest.service..update*(..)) "
            + "|| execution(* com.eshghi.spring_boot_rest.service..patch*(..))")
    public void updates() {}

    /** delete* nei service (es. deleteJob, deleteStudent). */
    @Pointcut("execution(* com.eshghi.spring_boot_rest.service..delete*(..))")
    public void deletes() {}

    /**
     * COMPOSIZIONE DI POINTCUT: si combinano i mattoncini con gli operatori
     * booleani di AspectJ (||, &&, !). "writeOperations" = qualsiasi mutazione.
     */
    @Pointcut("creates() || updates() || deletes()")
    public void writeOperations() {}

    /**
     * @AfterReturning — l'operazione di scrittura è andata a buon fine.
     * Registriamo COSA è stato fatto (tipo op + metodo), CON QUALI dati (args)
     * e l'ESITO (result): per un create il result contiene tipicamente
     * l'entità con l'ID generato dal DB.
     */
    @AfterReturning(pointcut = "writeOperations()", returning = "result")
    public void auditSuccess(JoinPoint jp, Object result) {
        audit.info("{} OK  | {} | args={} | esito={}",
                operationOf(jp),
                jp.getSignature().toShortString(),
                Arrays.toString(jp.getArgs()),
                result);
    }

    /**
     * @AfterThrowing — l'operazione di scrittura è fallita.
     * Un audit trail deve registrare ANCHE i tentativi falliti (chi ha provato
     * a modificare cosa, e perché non è riuscito). L'eccezione continua poi a
     * propagarsi normalmente: qui la registriamo soltanto.
     */
    @AfterThrowing(pointcut = "writeOperations()", throwing = "ex")
    public void auditFailure(JoinPoint jp, Throwable ex) {
        audit.warn("{} FAILED | {} | args={} | causa={}: {}",
                operationOf(jp),
                jp.getSignature().toShortString(),
                Arrays.toString(jp.getArgs()),
                ex.getClass().getSimpleName(),
                ex.getMessage());
    }

    /** Deduce l'etichetta dell'operazione dal nome del metodo intercettato. */
    private String operationOf(JoinPoint jp) {
        String name = jp.getSignature().getName().toLowerCase();
        if (name.startsWith("create") || name.startsWith("add") || name.startsWith("save")) {
            return "CREATE";
        }
        if (name.startsWith("update") || name.startsWith("patch")) {
            return "UPDATE";
        }
        if (name.startsWith("delete")) {
            return "DELETE";
        }
        return "WRITE";
    }
}
