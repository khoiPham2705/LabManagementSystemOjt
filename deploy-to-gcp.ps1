# Deploy all services to Google Cloud Run
# This script builds, pushes, and deploys all microservices

$PROJECT_ID = "lab-management-backend-2025"
$REGION = "asia-southeast1"
$REGISTRY = "gcr.io/$PROJECT_ID"

# Services to deploy
$SERVICES = @(
    "eureka-server",
    "api-gateway",
    "iam-service",
    "instrument-service",
    "warehouse-service",
    "patient-service",
    "testorder-service",
    "monitoring-service"
)

Write-Host "================================" -ForegroundColor Cyan
Write-Host "Starting deployment to GCP..." -ForegroundColor Cyan
Write-Host "================================" -ForegroundColor Cyan
Write-Host ""

# Step 1: Tag existing images for GCR
Write-Host "[1/2] Tagging Docker images for GCR..." -ForegroundColor Yellow
foreach ($service in $SERVICES) {
    Write-Host "Tagging $service..." -ForegroundColor Green
    docker tag "hcm25_cpl_java_09_group_05-$service" "$REGISTRY/${service}:latest"
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Failed to tag $service. Make sure 'docker compose up -d --build' was run first." -ForegroundColor Red
        exit 1
    }
}
Write-Host ""

# Step 2: Push all images to GCR
Write-Host "[2/2] Pushing images to Google Container Registry..." -ForegroundColor Yellow
foreach ($service in $SERVICES) {
    Write-Host "Pushing $service..." -ForegroundColor Green
    docker push "$REGISTRY/${service}:latest"
    if ($LASTEXITCODE -ne 0) {
        Write-Host "Failed to push $service" -ForegroundColor Red
        exit 1
    }
}
Write-Host ""

# Step 3: Deploy to Cloud Run

# Deploy Eureka Server (no extra config needed)
Write-Host "Deploying eureka-server..." -ForegroundColor Green
gcloud run deploy eureka-server `
    --image="$REGISTRY/eureka-server:latest" `
    --region=$REGION `
    --allow-unauthenticated `
    --port=8761 `
    --memory=512Mi `
    --min-instances=1 `
    --timeout=300 `
    --cpu=1 `
    --max-instances=3

# Deploy API Gateway
Write-Host "Deploying api-gateway..." -ForegroundColor Green
gcloud run deploy api-gateway `
    --image="$REGISTRY/api-gateway:latest" `
    --region=$REGION `
    --allow-unauthenticated `
    --port=8762 `
    --memory=512Mi `
    --min-instances=1 `
    --timeout=300 `
    --cpu=1 `
    --max-instances=3 `
    --set-env-vars="EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=https://eureka-server-1043192611700.asia-southeast1.run.app/eureka/,EUREKA_INSTANCE_HOSTNAME=api-gateway-1043192611700.asia-southeast1.run.app,EUREKA_INSTANCE_INSTANCE_ID=api-gateway-1043192611700.asia-southeast1.run.app:443,EUREKA_INSTANCE_PREFER_IP_ADDRESS=false,EUREKA_INSTANCE_SECURE_PORT=443,EUREKA_INSTANCE_SECURE_PORT_ENABLED=true,EUREKA_INSTANCE_NON_SECURE_PORT_ENABLED=false,EUREKA_INSTANCE_HOME_PAGE_URL=https://api-gateway-1043192611700.asia-southeast1.run.app/,EUREKA_INSTANCE_STATUS_PAGE_URL=https://api-gateway-1043192611700.asia-southeast1.run.app/actuator/info,EUREKA_INSTANCE_HEALTH_CHECK_URL=https://api-gateway-1043192611700.asia-southeast1.run.app/actuator/health"

# Deploy IAM Service
Write-Host "Deploying iam-service..." -ForegroundColor Green
gcloud run deploy iam-service `
    --image="$REGISTRY/iam-service:latest" `
    --region=$REGION `
    --allow-unauthenticated `
    --port=5000 `
    --memory=1Gi `
    --min-instances=1 `
    --timeout=300 `
    --cpu=1 `
    --max-instances=3 `
    --set-env-vars="EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=https://eureka-server-1043192611700.asia-southeast1.run.app/eureka/,EUREKA_INSTANCE_HOSTNAME=iam-service-1043192611700.asia-southeast1.run.app,EUREKA_INSTANCE_INSTANCE_ID=iam-service-1043192611700.asia-southeast1.run.app:443,EUREKA_INSTANCE_PREFER_IP_ADDRESS=false,EUREKA_INSTANCE_SECURE_PORT=443,EUREKA_INSTANCE_SECURE_PORT_ENABLED=true,EUREKA_INSTANCE_NON_SECURE_PORT_ENABLED=false,EUREKA_INSTANCE_HOME_PAGE_URL=https://iam-service-1043192611700.asia-southeast1.run.app/,EUREKA_INSTANCE_STATUS_PAGE_URL=https://iam-service-1043192611700.asia-southeast1.run.app/actuator/info,EUREKA_INSTANCE_HEALTH_CHECK_URL=https://iam-service-1043192611700.asia-southeast1.run.app/actuator/health"

# Deploy Instrument Service
Write-Host "Deploying instrument-service..." -ForegroundColor Green
gcloud run deploy instrument-service `
    --image="$REGISTRY/instrument-service:latest" `
    --region=$REGION `
    --allow-unauthenticated `
    --port=8082 `
    --memory=512Mi `
    --min-instances=1 `
    --timeout=300 `
    --cpu=1 `
    --max-instances=3 `
    --set-env-vars="EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=https://eureka-server-1043192611700.asia-southeast1.run.app/eureka/,SPRING_KAFKA_BOOTSTRAP_SERVERS=34.87.159.61:9092,EUREKA_INSTANCE_HOSTNAME=instrument-service-1043192611700.asia-southeast1.run.app,EUREKA_INSTANCE_INSTANCE_ID=instrument-service-1043192611700.asia-southeast1.run.app:443,EUREKA_INSTANCE_PREFER_IP_ADDRESS=false,EUREKA_INSTANCE_SECURE_PORT=443,EUREKA_INSTANCE_SECURE_PORT_ENABLED=true,EUREKA_INSTANCE_NON_SECURE_PORT_ENABLED=false,EUREKA_INSTANCE_HOME_PAGE_URL=https://instrument-service-1043192611700.asia-southeast1.run.app/,EUREKA_INSTANCE_STATUS_PAGE_URL=https://instrument-service-1043192611700.asia-southeast1.run.app/actuator/info,EUREKA_INSTANCE_HEALTH_CHECK_URL=https://instrument-service-1043192611700.asia-southeast1.run.app/actuator/health"

# Deploy Warehouse Service
Write-Host "Deploying warehouse-service..." -ForegroundColor Green
gcloud run deploy warehouse-service `
    --image="$REGISTRY/warehouse-service:latest" `
    --region=$REGION `
    --allow-unauthenticated `
    --port=8083 `
    --memory=512Mi `
    --min-instances=1 `
    --timeout=300 `
    --cpu=1 `
    --max-instances=3 `
    --set-env-vars="EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=https://eureka-server-1043192611700.asia-southeast1.run.app/eureka/,EUREKA_INSTANCE_HOSTNAME=warehouse-service-1043192611700.asia-southeast1.run.app,EUREKA_INSTANCE_INSTANCE_ID=warehouse-service-1043192611700.asia-southeast1.run.app:443,EUREKA_INSTANCE_PREFER_IP_ADDRESS=false,EUREKA_INSTANCE_SECURE_PORT=443,EUREKA_INSTANCE_SECURE_PORT_ENABLED=true,EUREKA_INSTANCE_NON_SECURE_PORT_ENABLED=false,EUREKA_INSTANCE_HOME_PAGE_URL=https://warehouse-service-1043192611700.asia-southeast1.run.app/,EUREKA_INSTANCE_STATUS_PAGE_URL=https://warehouse-service-1043192611700.asia-southeast1.run.app/actuator/info,EUREKA_INSTANCE_HEALTH_CHECK_URL=https://warehouse-service-1043192611700.asia-southeast1.run.app/actuator/health"

# Deploy Test Order Service
Write-Host "Deploying testorder-service..." -ForegroundColor Green
gcloud run deploy testorder-service `
    --image="$REGISTRY/testorder-service:latest" `
    --region=$REGION `
    --allow-unauthenticated `
    --port=5003 `
    --memory=512Mi `
    --min-instances=1 `
    --timeout=300 `
    --cpu=1 `
    --max-instances=3 `
    --set-env-vars="EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=https://eureka-server-1043192611700.asia-southeast1.run.app/eureka/,SPRING_KAFKA_BOOTSTRAP_SERVERS=34.87.159.61:9092,EUREKA_INSTANCE_HOSTNAME=testorder-service-1043192611700.asia-southeast1.run.app,EUREKA_INSTANCE_INSTANCE_ID=testorder-service-1043192611700.asia-southeast1.run.app:443,EUREKA_INSTANCE_PREFER_IP_ADDRESS=false,EUREKA_INSTANCE_SECURE_PORT=443,EUREKA_INSTANCE_SECURE_PORT_ENABLED=true,EUREKA_INSTANCE_NON_SECURE_PORT_ENABLED=false,EUREKA_INSTANCE_HOME_PAGE_URL=https://testorder-service-1043192611700.asia-southeast1.run.app/,EUREKA_INSTANCE_STATUS_PAGE_URL=https://testorder-service-1043192611700.asia-southeast1.run.app/actuator/info,EUREKA_INSTANCE_HEALTH_CHECK_URL=https://testorder-service-1043192611700.asia-southeast1.run.app/actuator/health"

# Deploy Patient Service (with Kafka)
Write-Host "Deploying patient-service..." -ForegroundColor Green
gcloud run deploy patient-service `
    --image="$REGISTRY/patient-service:latest" `
    --region=$REGION `
    --allow-unauthenticated `
    --port=5002 `
    --memory=512Mi `
    --min-instances=1 `
    --timeout=300 `
    --cpu=1 `
    --max-instances=3 `
    --set-env-vars="EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=https://eureka-server-1043192611700.asia-southeast1.run.app/eureka/,SPRING_KAFKA_BOOTSTRAP_SERVERS=34.87.159.61:9092,EUREKA_INSTANCE_HOSTNAME=patient-service-1043192611700.asia-southeast1.run.app,EUREKA_INSTANCE_INSTANCE_ID=patient-service-1043192611700.asia-southeast1.run.app:443,EUREKA_INSTANCE_PREFER_IP_ADDRESS=false,EUREKA_INSTANCE_SECURE_PORT=443,EUREKA_INSTANCE_SECURE_PORT_ENABLED=true,EUREKA_INSTANCE_NON_SECURE_PORT_ENABLED=false,EUREKA_INSTANCE_HOME_PAGE_URL=https://patient-service-1043192611700.asia-southeast1.run.app/,EUREKA_INSTANCE_STATUS_PAGE_URL=https://patient-service-1043192611700.asia-southeast1.run.app/actuator/info,EUREKA_INSTANCE_HEALTH_CHECK_URL=https://patient-service-1043192611700.asia-southeast1.run.app/actuator/health"

# Deploy Monitoring Service (with Elasticsearch)
Write-Host "Deploying monitoring-service..." -ForegroundColor Green
gcloud run deploy monitoring-service `
    --image="$REGISTRY/monitoring-service:latest" `
    --region=$REGION `
    --allow-unauthenticated `
    --port=8086 `
    --memory=512Mi `
    --min-instances=1 `
    --timeout=300 `
    --cpu=1 `
    --max-instances=3 `
    --set-env-vars="EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=https://eureka-server-1043192611700.asia-southeast1.run.app/eureka/,ELASTICSEARCH_HOST=34.87.159.61,ELASTICSEARCH_PORT=9200,EUREKA_INSTANCE_HOSTNAME=monitoring-service-1043192611700.asia-southeast1.run.app,EUREKA_INSTANCE_INSTANCE_ID=monitoring-service-1043192611700.asia-southeast1.run.app:443,EUREKA_INSTANCE_PREFER_IP_ADDRESS=false,EUREKA_INSTANCE_SECURE_PORT=443,EUREKA_INSTANCE_SECURE_PORT_ENABLED=true,EUREKA_INSTANCE_NON_SECURE_PORT_ENABLED=false,EUREKA_INSTANCE_HOME_PAGE_URL=https://monitoring-service-1043192611700.asia-southeast1.run.app/,EUREKA_INSTANCE_STATUS_PAGE_URL=https://monitoring-service-1043192611700.asia-southeast1.run.app/actuator/info,EUREKA_INSTANCE_HEALTH_CHECK_URL=https://monitoring-service-1043192611700.asia-southeast1.run.app/actuator/health"

Write-Host ""
Write-Host "================================" -ForegroundColor Cyan
Write-Host "Deployment completed!" -ForegroundColor Green
Write-Host "================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Services deployed:" -ForegroundColor Yellow
Write-Host "  Eureka Server: https://eureka-server-1043192611700.asia-southeast1.run.app" -ForegroundColor White
Write-Host "  API Gateway: https://api-gateway-1043192611700.asia-southeast1.run.app" -ForegroundColor White
Write-Host ""
Write-Host "Wait 30-60 seconds for all services to register with Eureka." -ForegroundColor Yellow
