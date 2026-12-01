package com.backendengineering.resilience4j.service;

import com.backendengineering.resilience4j.client.DoctorServiceClient;
import com.backendengineering.resilience4j.dto.DoctorResponse;
import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.timelimiter.annotation.TimeLimiter;
import org.springframework.stereotype.Service;
import io.github.resilience4j.retry.annotation.Retry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import io.github.resilience4j.bulkhead.annotation.Bulkhead;
import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

@Service
public class DoctorService {

    private final DoctorServiceClient doctorServiceClient;

    public DoctorService(DoctorServiceClient doctorServiceClient) {
        this.doctorServiceClient = doctorServiceClient;
    }

    @Retry(name = "doctorServiceRetry")
    @TimeLimiter(name = "doctorService")
    @Bulkhead(
        name = "doctorServiceBulkhead",
        type = Bulkhead.Type.SEMAPHORE)
    public CompletionStage<DoctorResponse> getDoctor(
            Long doctorId,
            long delayMs
    ) {
        return CompletableFuture.supplyAsync(
                () -> doctorServiceClient.getDoctor(doctorId, delayMs)
        );
    }
    
    @Retry(name = "doctorServiceRetry")
    public DoctorResponse getDoctorWithRetry(
            Long doctorId,
            int failuresBeforeSuccess
    ) {
        return doctorServiceClient.getDoctorWithTemporaryFailure(
                doctorId,
                failuresBeforeSuccess
        );
    }
    
    public DoctorResponse getDoctorWithInvalidRequest(Long doctorId) {
        return doctorServiceClient.getDoctorWithInvalidRequest(doctorId);
    }
    
    @CircuitBreaker(name = "doctorServiceCircuitBreaker")
    public DoctorResponse getDoctorWithCircuitBreaker(
            Long doctorId,
            long delayMs
    ) {
        return doctorServiceClient.getDoctor(doctorId, delayMs);
    }
    
    @CircuitBreaker(
            name = "doctorServiceCircuitBreaker",
            fallbackMethod = "doctorServiceFallback"
    )
    public DoctorResponse getDoctorWithControlledFailure(
            Long doctorId,
            boolean shouldFail
    ) {
        return doctorServiceClient.getDoctorWithFailure(
                doctorId,
                shouldFail
        );
    }

    private DoctorResponse doctorServiceFallback(
            Long doctorId,
            boolean shouldFail,
            Throwable exception
    ) {
        System.out.println(
                "Fallback triggered: " + exception.getMessage()
        );

        return new DoctorResponse(
                doctorId,
                "Doctor temporarily unavailable",
                "UNKNOWN",
                "TEMPORARILY_UNAVAILABLE"
        );
    }

    @Bulkhead(
        name = "doctorServiceBulkhead",
        type = Bulkhead.Type.SEMAPHORE,
        fallbackMethod = "bulkheadFallback"
        )
        public DoctorResponse getDoctorWithBulkhead(
                Long doctorId,
                long delayMs
        ) {
        return doctorServiceClient.getDoctor(doctorId, delayMs);
        }

        private DoctorResponse bulkheadFallback(
                Long doctorId,
                long delayMs,
                Throwable exception
        ) {
        System.out.println("Bulkhead fallback: " + exception.getMessage());

        return new DoctorResponse(
                doctorId,
                "Doctor service is busy",
                "UNKNOWN",
                "TEMPORARILY_UNAVAILABLE"
        );
        }

        @RateLimiter(
        name = "doctorSearchRateLimiter",
        fallbackMethod = "rateLimiterFallback"
)
public DoctorResponse searchDoctor(Long doctorId) {

    return new DoctorResponse(
            doctorId,
            "Dr. Sharma",
            "Cardiology",
            "AVAILABLE"
    );
}

private DoctorResponse rateLimiterFallback(
        Long doctorId,
        Throwable exception
) {
    System.out.println(
            "RateLimiter fallback: " + exception.getMessage()
    );

    return new DoctorResponse(
            doctorId,
            "Doctor search limit exceeded",
            "UNKNOWN",
            "RATE_LIMIT_EXCEEDED"
    );
}
}