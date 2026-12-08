package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.logging.Logger;

/** Chapitre 13 : calcule le temps d'execution des methodes publiques des services. */
@Aspect
@Component
public class ServiceExecutionTime {

    private final Logger logger = Logger.getLogger(getClass().getName());

    @Around("execution(public * tn.esprit.autoloc.service..*.*(..))")
    public Object mesurer(ProceedingJoinPoint joinPoint) throws Throwable {
        long debut = System.nanoTime();
        try {
            return joinPoint.proceed();
        } finally {
            double dureeMs = (System.nanoTime() - debut) / 1_000_000.0;
            String methode = joinPoint.getTarget().getClass().getSimpleName()
                    + "." + joinPoint.getSignature().getName() + "()";
            logger.info(() -> String.format(Locale.US, "Temps d'execution de %s : %.3f ms", methode, dureeMs));
        }
    }
}
