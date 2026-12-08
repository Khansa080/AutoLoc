package tn.esprit.autoloc.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.logging.Logger;

/**
 * Chapitre 13 : journalise le debut et la fin de l'execution
 * des methodes publiques de la couche des depots.
 */
@Aspect
@Component
public class RepositoryLogging {

    private static final String REPOSITORY_PACKAGE = "tn.esprit.autoloc.repository";

    private final Logger logger = Logger.getLogger(getClass().getName());

    /**
     * Methodes publiques des depots : celles declarees dans nos interfaces
     * et celles heritees de Spring Data (findAll, save, ...).
     */
    @Pointcut("execution(public * tn.esprit.autoloc.repository..*.*(..))"
            + " || execution(public * org.springframework.data.repository.Repository+.*(..))")
    public void repositoryMethods() {
        // declaration du point de coupe
    }

    @Before("repositoryMethods()")
    public void logDebut(JoinPoint joinPoint) {
        logger.info(() -> "Debut de " + describe(joinPoint));
    }

    @After("repositoryMethods()")
    public void logFin(JoinPoint joinPoint) {
        logger.info(() -> "Fin de " + describe(joinPoint));
    }

    private static String describe(JoinPoint joinPoint) {
        return repositoryName(joinPoint) + "." + joinPoint.getSignature().getName() + "()";
    }

    /** Nom du depot appele (ex. IAgenceRepository) plutot que l'interface Spring Data qui declare la methode. */
    private static String repositoryName(JoinPoint joinPoint) {
        Object proxy = joinPoint.getThis();
        if (proxy != null) {
            for (Class<?> itf : proxy.getClass().getInterfaces()) {
                if (itf.getPackageName().startsWith(REPOSITORY_PACKAGE)) {
                    return itf.getSimpleName();
                }
            }
        }
        return joinPoint.getSignature().getDeclaringType().getSimpleName();
    }
}
