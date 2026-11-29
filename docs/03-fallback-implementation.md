
# Fallback Implementation

## Objective
Implemented graceful fallback handling using Resilience4j Circuit Breaker.

## Implementation
Used the @CircuitBreaker annotation with a dedicated fallback method.

## Fallback Scenarios Tested

1. Doctor Service failure:
   - Original service throws an exception.
   - Fallback returns TEMPORARILY_UNAVAILABLE.

2. Circuit Breaker OPEN:
   - Circuit Breaker rejects the request.
   - Doctor Service is not called.
   - Fallback handles CallNotPermittedException.

3. Normal operation:
   - Doctor Service succeeds.
   - Actual doctor response is returned.

## Sample Fallback Response

{
  "doctorId": 101,
  "doctorName": "Doctor temporarily unavailable",
  "specialization": "UNKNOWN",
  "status": "TEMPORARILY_UNAVAILABLE"
}

## Key Learning
Fallback provides graceful degradation when a downstream service is unavailable.

Fallback must never represent an unsuccessful critical operation,
such as an appointment booking or payment, as successful.
