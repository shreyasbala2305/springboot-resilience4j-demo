# RateLimiter Pattern Implementation

## Objective
Control the number of requests accepted within a time period.

## Configuration
- Maximum calls: 3
- Refresh period: 10 seconds
- Permission timeout: 0 seconds

## Implementation
Used Resilience4j @RateLimiter annotation
with a dedicated Doctor Search endpoint.

## Testing
1. First request: AVAILABLE.
2. Second request: AVAILABLE.
3. Third request: AVAILABLE.
4. Fourth request: RATE_LIMIT_EXCEEDED.
5. After refresh: AVAILABLE.

## Key Learning
RateLimiter protects services from excessive request
traffic by controlling the request frequency.