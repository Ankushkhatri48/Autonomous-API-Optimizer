# Autonomous API Optimizer - Local Service Runner (No Docker, No Kafka)
# Make sure your local MySQL server is running on port 3306!

$commonArgs = "--spring.kafka.enabled=false --spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration"

Write-Host "Starting Authentication Service on port 8081..." -ForegroundColor Green
Start-Process java -NoNewWindow -WorkingDirectory $pwd.Path -ArgumentList "-jar auth-service/target/auth-service-1.0.0-SNAPSHOT.jar $commonArgs"

Write-Host "Starting Traffic Collector Service on port 8082..." -ForegroundColor Green
Start-Process java -NoNewWindow -WorkingDirectory $pwd.Path -ArgumentList "-jar collector-service/target/collector-service-1.0.0-SNAPSHOT.jar $commonArgs"

Write-Host "Starting Metrics Analyzer Service on port 8083..." -ForegroundColor Green
Start-Process java -NoNewWindow -WorkingDirectory $pwd.Path -ArgumentList "-jar analyzer-service/target/analyzer-service-1.0.0-SNAPSHOT.jar $commonArgs"

Write-Host "Starting Recommendation Engine Service on port 8084..." -ForegroundColor Green
Start-Process java -NoNewWindow -WorkingDirectory $pwd.Path -ArgumentList "-jar optimizer-service/target/optimizer-service-1.0.0-SNAPSHOT.jar $commonArgs"

Write-Host "Starting Adaptive Feedback Service on port 8085..." -ForegroundColor Green
Start-Process java -NoNewWindow -WorkingDirectory $pwd.Path -ArgumentList "-jar feedback-service/target/feedback-service-1.0.0-SNAPSHOT.jar $commonArgs"

Write-Host "Starting Visual Control Dashboard Service on port 8086..." -ForegroundColor Green
Start-Process java -NoNewWindow -WorkingDirectory $pwd.Path -ArgumentList "-jar dashboard-service/target/dashboard-service-1.0.0-SNAPSHOT.jar $commonArgs"

Write-Host "All services launched! Open http://localhost:8086 in your browser once they boot." -ForegroundColor Yellow

Write-Host "Keeping the script running to maintain the background processes active..."
while ($true) {
    Start-Sleep -Seconds 10
}
