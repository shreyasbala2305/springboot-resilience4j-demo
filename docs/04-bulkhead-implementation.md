# Bulkhead Pattern Implementation

## Objective
Prevent resource exhaustion by limiting concurrent calls
to the Doctor Service.

## Implementation
- Used Resilience4j Semaphore Bulkhead.
- Maximum concurrent calls: 2.
- Maximum wait duration: 0 seconds.
- Implemented fallback handling.

## Testing
Sent three concurrent requests with a 5-second delay.

Results:
1. First request: AVAILABLE.
2. Second request: AVAILABLE.
3. Third request: TEMPORARILY_UNAVAILABLE.

## Key Learning
Bulkhead isolates resources and prevents one slow
or overloaded downstream service from exhausting
the application's available capacity.

Bulkhead fallback provides graceful degradation
when all permits are occupied.