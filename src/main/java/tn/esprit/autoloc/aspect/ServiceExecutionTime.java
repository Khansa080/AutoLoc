package tn.esprit.autoloc.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.logging.Logger;

/** Chapitre 13 : calcule le temps d'execution des methodes publiques des services. */
@Aspect
@Component
public class ServiceExecutionTime {

    private final Logger logger = Logger.getLogger(getClass().getName());

    // Une pile par thread : un service peut en appeler un autre, les durees s'imbriquent
    private final ThreadLocal<Deque<Long>> debuts = ThreadLocal.withInitial(ArrayDeque::new);

    @Pointcut("execution(public * tn.esprit.autoloc.service..*.*(..))")
    public void serviceMethods() {
        // declaration du point de coupe
    }

    @Before("serviceMethods()")
    public void demarrer() {
        debuts.get().push(System.nanoTime());
    }

    @After("serviceMethods()")
    public void arreter(JoinPoint joinPoint) {
        Deque<Long> pile = debuts.get();
        double dureeMs = (System.nanoTime() - pile.pop()) / 1_000_000.0;
        if (pile.isEmpty()) {
            debuts.remove();
        }
        String methode = joinPoint.getTarget().getClass().getSimpleName()
                + "." + joinPoint.getSignature().getName() + "()";
        logger.info(() -> String.format(Locale.US, "Temps d'execution de %s : %.3f ms", methode, dureeMs));
    }
}
