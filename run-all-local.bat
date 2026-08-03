@echo off
set commonArgs=--spring.kafka.enabled=false --spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration

echo Starting Authentication Service on port 8081...
start "Auth Service" java -jar auth-service/target/auth-service-1.0.0-SNAPSHOT.jar %commonArgs%

echo Starting Traffic Collector Service on port 8082...
start "Collector Service" java -jar collector-service/target/collector-service-1.0.0-SNAPSHOT.jar %commonArgs%

echo Starting Metrics Analyzer Service on port 8083...
start "Analyzer Service" java -jar analyzer-service/target/analyzer-service-1.0.0-SNAPSHOT.jar %commonArgs%

echo Starting Recommendation Engine Service on port 8084...
start "Optimizer Service" java -jar optimizer-service/target/optimizer-service-1.0.0-SNAPSHOT.jar %commonArgs%

echo Starting Adaptive Feedback Service on port 8085...
start "Feedback Service" java -jar feedback-service/target/feedback-service-1.0.0-SNAPSHOT.jar %commonArgs%

echo Starting Visual Control Dashboard Service on port 8086...
start "Dashboard Service" java -jar dashboard-service/target/dashboard-service-1.0.0-SNAPSHOT.jar %commonArgs%

echo All services launched successfully! You can close this window now.
pause
