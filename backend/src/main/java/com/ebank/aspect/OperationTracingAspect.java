package com.ebank.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Aspect
@Component
public class OperationTracingAspect {
    
    private static final Logger logger = LoggerFactory.getLogger(OperationTracingAspect.class);
    
    /**
     * Tracer les opérations bancaires (virements)
     */
    @Before("execution(* com.ebank.service.VirementService.effectuerVirement(..))")
    public void traceVirementBefore(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        logger.info("=== TRACE OPERATION - DEBUT VIREMENT ===");
        logger.info("Date: {}", LocalDateTime.now());
        logger.info("RIB Emetteur: {}", args.length > 0 ? args[0] : "N/A");
        if (args.length > 1 && args[1] != null) {
            logger.info("Montant: {}", args[1]);
        }
        logger.info("Méthode: {}", joinPoint.getSignature().getName());
    }
    
    @AfterReturning(pointcut = "execution(* com.ebank.service.VirementService.effectuerVirement(..))", returning = "result")
    public void traceVirementAfter(JoinPoint joinPoint, Object result) {
        logger.info("=== TRACE OPERATION - FIN VIREMENT ===");
        logger.info("Date: {}", LocalDateTime.now());
        logger.info("Résultat: Succès");
        logger.info("================================");
    }
    
    /**
     * Tracer la création de compte
     */
    @Before("execution(* com.ebank.service.CompteService.createCompte(..))")
    public void traceCreationCompte(JoinPoint joinPoint) {
        logger.info("=== TRACE OPERATION - CREATION COMPTE ===");
        logger.info("Date: {}", LocalDateTime.now());
        logger.info("Méthode: {}", joinPoint.getSignature().getName());
    }
    
    /**
     * Tracer la création de client
     */
    @Before("execution(* com.ebank.service.ClientService.createClient(..))")
    public void traceCreationClient(JoinPoint joinPoint) {
        logger.info("=== TRACE OPERATION - CREATION CLIENT ===");
        logger.info("Date: {}", LocalDateTime.now());
        logger.info("Méthode: {}", joinPoint.getSignature().getName());
    }
}



