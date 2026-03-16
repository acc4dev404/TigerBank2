package ru.bmstu.service;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import ru.bmstu.annotation.Measured;

/**
 * Аспект для измерения производительности методов.
 * Перехватывает методы, аннотированные @Measured, и измеряет время их выполнения.
 * Результаты выводятся в лог и в консоль.
 *
 * Реализует сквозную функциональность (cross-cutting concern) -
 * измерение времени работы пользовательских сценариев.
 */
@Slf4j
@Aspect
@Component
public class PerformanceMonitor {

    /**
     * Измеряет время выполнения метода и логирует результат для метода с аннотацией @Measured.
     *
     * @param joinPoint точка соединения (вызываемый метод)
     * @return результат выполнения метода
     * @throws Throwable если метод выбросил исключение
     */
    @Around("@annotation(ru.bmstu.annotation.Measured)")
    public Object measureTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long startTime = System.currentTimeMillis();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        try {
            Object result = joinPoint.proceed();
            long endTime = System.currentTimeMillis();
            long duration = endTime - startTime;

            String message = String.format("[PERFORMANCE] %s.%s выполнен за %d мс",
                    className, methodName, duration);

            log.info(message);
            System.out.println("\uD83E\uDE7A " + message);

            return result;
        } catch (Throwable throwable) {
            log.error("[PERFORMANCE] {}.{} упал с ошибкой после {} мс",
                    className, methodName, System.currentTimeMillis() - startTime);
            throw throwable;
        }
    }
}