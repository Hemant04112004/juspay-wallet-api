# Deployment Guide

This guide provides comprehensive instructions for deploying the Juspay Wallet API to various environments.

## Table of Contents
1. [Local Development](#local-development)
2. [Docker Deployment](#docker-deployment)
3. [AWS EC2 Deployment](#aws-ec2-deployment)
4. [Kubernetes Deployment](#kubernetes-deployment)
5. [Production Checklist](#production-checklist)

---

## Local Development

### Prerequisites
- Java 21 JDK
- Maven 3.8.1+
- PostgreSQL 14+

### Steps

1. **Install PostgreSQL**
   ```bash
   # macOS
   brew install postgresql
   
   # Ubuntu
   sudo apt-get install postgresql postgresql-contrib
   
   # Windows
   # Download from https://www.postgresql.org/download/windows/
   ```

2. **Create Database**
   ```bash
   psql -U postgres
   CREATE DATABASE wallet_db;
   ```

3. **Configure Application**
   ```yaml
   # application-dev.yml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/wallet_db
       username: postgres
       password: postgres
   ```

4. **Build and Run**
   ```bash
   mvn clean package
   mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=dev"
   ```

5. **Access API**
   - Swagger UI: http://localhost:8080/api/swagger-ui.html
   - API Base: http://localhost:8080/api

---

## Docker Deployment

### Quick Start

```bash
# Clone repository
git clone https://github.com/yourusername/juspay-wallet-api.git
cd juspay-wallet-api

# Build and start
docker-compose up -d

# View logs
docker-compose logs -f wallet-api

# Stop services
docker-compose down
```

### Manual Docker Build

```bash
# Build JAR
mvn clean package -DskipTests

# Build Docker image
docker build -t wallet-api:1.0.0 .

# Run PostgreSQL
docker run -d \
  --name postgres-wallet \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=wallet_db \
  -p 5432:5432 \
  postgres:16-alpine

# Wait for PostgreSQL to be ready
sleep 10

# Run Application
docker run -d \
  --name wallet-api \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-wallet:5432/wallet_db \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -p 8080:8080 \
  wallet-api:1.0.0
```

### Docker Hub Push (Optional)

```bash
# Login to Docker Hub
docker login

# Tag image
docker tag wallet-api:1.0.0 yourusername/wallet-api:1.0.0
docker tag wallet-api:1.0.0 yourusername/wallet-api:latest

# Push
docker push yourusername/wallet-api:1.0.0
docker push yourusername/wallet-api:latest
```

---

## AWS EC2 Deployment

### Step 1: Launch EC2 Instance

```bash
# Instance details
- OS: Amazon Linux 2 or Ubuntu 22.04
- Instance Type: t3.medium (at minimum)
- Storage: 30GB EBS
- Security Group: Allow 80, 443, 8080, 5432 (restricted)
```

### Step 2: SSH and Setup

```bash
# SSH into instance
ssh -i your-key.pem ec2-user@your-instance-ip

# Update system
sudo yum update -y  # Amazon Linux
# or
sudo apt update && sudo apt upgrade -y  # Ubuntu

# Install Docker
sudo amazon-linux-extras install docker
sudo systemctl start docker
sudo usermod -a -G docker ec2-user

# Install Docker Compose
sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" -o /usr/local/bin/docker-compose
sudo chmod +x /usr/local/bin/docker-compose
```

### Step 3: Clone and Deploy

```bash
# Clone repository
git clone https://github.com/yourusername/juspay-wallet-api.git
cd juspay-wallet-api

# Create environment file
cp .env.example .env
# Edit .env with production values
nano .env

# Build and start
docker-compose up -d

# Verify
docker-compose logs -f wallet-api

# Enable auto-start on reboot
sudo systemctl enable docker
```

### Step 4: Setup Nginx Reverse Proxy

```bash
# Install Nginx
sudo yum install nginx -y
sudo apt install nginx -y

# Create config
sudo tee /etc/nginx/sites-enabled/wallet-api > /dev/null <<EOF
upstream wallet_api {
    server localhost:8080;
}

server {
    listen 80;
    server_name your-domain.com;

    location / {
        proxy_pass http://wallet_api;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
        proxy_read_timeout 90;
    }
}
EOF

# Start Nginx
sudo systemctl start nginx
sudo systemctl enable nginx
```

### Step 5: SSL/TLS Setup (Let's Encrypt)

```bash
# Install Certbot
sudo yum install certbot python3-certbot-nginx
sudo apt install certbot python3-certbot-nginx

# Get certificate
sudo certbot --nginx -d your-domain.com

# Auto-renewal
sudo systemctl enable certbot.timer
```

---

## Kubernetes Deployment

### Prerequisites
- kubectl installed
- Kubernetes cluster (EKS, AKS, GKE, or local Minikube)
- Docker image pushed to registry

### Create Kubernetes Manifests

**namespace.yaml:**
```yaml
apiVersion: v1
kind: Namespace
metadata:
  name: wallet-api
```

**configmap.yaml:**
```yaml
apiVersion: v1
kind: ConfigMap
metadata:
  name: wallet-api-config
  namespace: wallet-api
data:
  SPRING_PROFILES_ACTIVE: "prod"
  SERVER_PORT: "8080"
```

**secret.yaml:**
```yaml
apiVersion: v1
kind: Secret
metadata:
  name: wallet-api-secret
  namespace: wallet-api
type: Opaque
stringData:
  SPRING_DATASOURCE_URL: jdbc:postgresql://postgres-service:5432/wallet_db
  SPRING_DATASOURCE_USERNAME: postgres
  SPRING_DATASOURCE_PASSWORD: your-secure-password
  APP_JWT_SECRET: your-secret-key-min-32-chars
```

**postgres-deployment.yaml:**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: postgres
  namespace: wallet-api
spec:
  replicas: 1
  selector:
    matchLabels:
      app: postgres
  template:
    metadata:
      labels:
        app: postgres
    spec:
      containers:
      - name: postgres
        image: postgres:16-alpine
        ports:
        - containerPort: 5432
        env:
        - name: POSTGRES_USER
          value: postgres
        - name: POSTGRES_PASSWORD
          valueFrom:
            secretKeyRef:
              name: wallet-api-secret
              key: SPRING_DATASOURCE_PASSWORD
        - name: POSTGRES_DB
          value: wallet_db
        volumeMounts:
        - name: postgres-storage
          mountPath: /var/lib/postgresql/data
      volumes:
      - name: postgres-storage
        persistentVolumeClaim:
          claimName: postgres-pvc
---
apiVersion: v1
kind: Service
metadata:
  name: postgres-service
  namespace: wallet-api
spec:
  selector:
    app: postgres
  ports:
  - port: 5432
    targetPort: 5432
  clusterIP: None
```

**wallet-api-deployment.yaml:**
```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: wallet-api
  namespace: wallet-api
spec:
  replicas: 3
  selector:
    matchLabels:
      app: wallet-api
  template:
    metadata:
      labels:
        app: wallet-api
    spec:
      containers:
      - name: wallet-api
        image: yourusername/wallet-api:1.0.0
        ports:
        - containerPort: 8080
        envFrom:
        - configMapRef:
            name: wallet-api-config
        - secretRef:
            name: wallet-api-secret
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /api/actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /api/actuator/health
            port: 8080
          initialDelaySeconds: 20
          periodSeconds: 5
---
apiVersion: v1
kind: Service
metadata:
  name: wallet-api-service
  namespace: wallet-api
spec:
  selector:
    app: wallet-api
  ports:
  - port: 8080
    targetPort: 8080
  type: LoadBalancer
---
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: wallet-api-hpa
  namespace: wallet-api
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: wallet-api
  minReplicas: 3
  maxReplicas: 10
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 70
  - type: Resource
    resource:
      name: memory
      target:
        type: Utilization
        averageUtilization: 80
```

**Deploy to Kubernetes:**
```bash
# Create namespace and secrets
kubectl apply -f namespace.yaml
kubectl apply -f secret.yaml
kubectl apply -f configmap.yaml

# Create storage
kubectl apply -f pvc.yaml

# Deploy database
kubectl apply -f postgres-deployment.yaml

# Wait for database
kubectl wait --for=condition=ready pod -l app=postgres -n wallet-api --timeout=300s

# Deploy application
kubectl apply -f wallet-api-deployment.yaml

# Check status
kubectl get all -n wallet-api
kubectl logs -f deployment/wallet-api -n wallet-api

# Get LoadBalancer IP
kubectl get svc -n wallet-api
```

---

## Production Checklist

### Before Going Live

- [ ] **Security**
  - [ ] Change default JWT secret
  - [ ] Enable HTTPS/TLS
  - [ ] Configure firewall rules
  - [ ] Enable database encryption
  - [ ] Set up VPN for private access
  - [ ] Audit all dependencies

- [ ] **Database**
  - [ ] Configure backups (daily)
  - [ ] Test backup restoration
  - [ ] Enable replication
  - [ ] Configure connection pooling
  - [ ] Set up monitoring

- [ ] **Monitoring & Logging**
  - [ ] CloudWatch/ELK/Datadog configured
  - [ ] Alerts set up for errors
  - [ ] Health checks in place
  - [ ] Distributed tracing enabled
  - [ ] Log retention policy set

- [ ] **Performance**
  - [ ] Load testing completed
  - [ ] Database indexes verified
  - [ ] Cache configured
  - [ ] CDN configured for static assets
  - [ ] API rate limiting enabled

- [ ] **Reliability**
  - [ ] Disaster recovery plan
  - [ ] Auto-scaling configured
  - [ ] Health checks every 30s
  - [ ] Circuit breakers implemented
  - [ ] Graceful shutdown configured

- [ ] **Compliance**
  - [ ] Data privacy laws checked (GDPR, etc.)
  - [ ] Audit logging enabled
  - [ ] PCI-DSS compliance verified
  - [ ] Terms of service reviewed
  - [ ] Data retention policies set

### Monitoring Commands

```bash
# Docker Compose monitoring
docker-compose logs -f wallet-api
docker stats wallet-api

# Kubernetes monitoring
kubectl logs -f deployment/wallet-api -n wallet-api
kubectl top nodes
kubectl top pods -n wallet-api

# Health check
curl http://localhost:8080/api/actuator/health
```

---

## Troubleshooting

### Port Already in Use
```bash
# Kill process on port 8080
lsof -i :8080
kill -9 <PID>
```

### Database Connection Issues
```bash
# Test PostgreSQL connection
psql -h localhost -U postgres -d wallet_db
```

### Check Application Logs
```bash
docker logs wallet-api
docker-compose logs wallet-api | tail -100
```

### Reset Database
```bash
docker-compose down -v
docker-compose up -d
```

---

For more information, see [README.md](README.md)
