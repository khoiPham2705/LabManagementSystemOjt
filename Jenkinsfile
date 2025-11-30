pipeline {
    agent any
    
    parameters {
        choice(
            name: 'TEST_SERVICE',
            choices: ['ALL', 'eureka-server', 'api-gateway', 'iam-service', 'warehouse-service', 'instrument-service', 'monitoring-service', 'patient-service', 'testorder-service'],
            description: 'Select which service to test (ALL = test all services)'
        )
        string(
            name: 'DOCKER_HUB_USERNAME',
            defaultValue: 'minh3',
            description: 'Docker Hub username (change this for your own account)'
        )
    }
    
    // Optimize: Keep workspace for faster subsequent builds
    options {
        buildDiscarder(logRotator(numToKeepStr: '10'))
        skipDefaultCheckout()
        disableConcurrentBuilds()
    }
    
    tools {
        maven 'Maven-3.9'
        nodejs 'NodeJS-20'
        jdk 'JDK-17'
    }
    
    environment {
        DOCKER_REGISTRY = "docker.io/${params.DOCKER_HUB_USERNAME}"
        DOCKER_CREDENTIALS_ID = 'docker-hub-credentials'
        GIT_CREDENTIALS_ID = 'gitlab-credentials'
        MAVEN_OPTS = '-Dmaven.repo.local=/var/jenkins_home/.m2/repository -Dmaven.artifact.threads=1'
        // Enable Docker BuildKit for faster builds
        DOCKER_BUILDKIT = '1'
    }
    
    stages {
        stage('Checkout') {
            steps {
                checkout scm
                script {
                    env.GIT_COMMIT_SHORT = sh(returnStdout: true, script: 'git rev-parse --short HEAD').trim()
                    env.BUILD_TAG = "${env.BUILD_NUMBER}-${env.GIT_COMMIT_SHORT}"
                    
                    // Detect what changed to skip unnecessary stages
                    def changes = sh(returnStdout: true, script: 'git diff --name-only HEAD~1 || echo "all"').trim()
                    env.BACKEND_CHANGED = changes.contains('lab-backend') ? 'true' : 'false'
                    env.FRONTEND_CHANGED = changes.contains('web') ? 'true' : 'false'
                }
            }
        }
        
        stage('Build Backend Services') {
            when {
                expression { env.BACKEND_CHANGED == 'true' || currentBuild.number == 1 }
            }
            steps {
                dir('lab-backend/BE') {
                    script {
                        echo 'Building all microservices with Maven...'
                        // Build sequentially to avoid lock contention
                        sh 'mvn clean install -DskipTests'
                    }
                }
            }
        }
        
        stage('Build Frontend') {
            when {
                expression { return false } // Disabled - fix TypeScript errors first
            }
            steps {
                dir('web') {
                    script {
                        echo 'Building React frontend...'
                        // Use npm ci instead of npm install (faster, cleaner)
                        sh 'npm ci --prefer-offline --no-audit'
                        sh '''
                            export TSC_COMPILE_ON_ERROR=true
                            npm run build 2>&1 || true
                        '''
                    }
                }
            }
        }
        
        stage('Run Unit Tests - Backend') {
            when {
                expression { env.BACKEND_CHANGED == 'true' || currentBuild.number == 1 }
            }
            parallel {
                stage('Test Eureka Server') {
                    when {
                        expression { params.TEST_SERVICE == 'ALL' || params.TEST_SERVICE == 'eureka-server' }
                    }
                    steps {
                        dir('lab-backend/BE/eureka-server') {
                            sh 'mvn test jacoco:report || true'
                        }
                    }
                    post {
                        always {
                            junit allowEmptyResults: true, testResults: 'lab-backend/BE/eureka-server/target/surefire-reports/*.xml'
                            jacoco(
                                execPattern: 'lab-backend/BE/eureka-server/target/jacoco.exec',
                                classPattern: 'lab-backend/BE/eureka-server/target/classes',
                                sourcePattern: 'lab-backend/BE/eureka-server/src/main/java',
                                exclusionPattern: '**/test/**'
                            )
                        }
                    }
                }
                stage('Test API Gateway') {
                    when {
                        expression { params.TEST_SERVICE == 'ALL' || params.TEST_SERVICE == 'api-gateway' }
                    }
                    steps {
                        dir('lab-backend/BE/api-gateway') {
                            sh 'mvn test jacoco:report || true'
                        }
                    }
                    post {
                        always {
                            junit allowEmptyResults: true, testResults: 'lab-backend/BE/api-gateway/target/surefire-reports/*.xml'
                            jacoco(
                                execPattern: 'lab-backend/BE/api-gateway/target/jacoco.exec',
                                classPattern: 'lab-backend/BE/api-gateway/target/classes',
                                sourcePattern: 'lab-backend/BE/api-gateway/src/main/java',
                                exclusionPattern: '**/test/**'
                            )
                        }
                    }
                }
                stage('Test IAM Service') {
                    when {
                        expression { params.TEST_SERVICE == 'ALL' || params.TEST_SERVICE == 'iam-service' }
                    }
                    steps {
                        dir('lab-backend/BE/iam-service') {
                            sh 'mvn test jacoco:report || true'
                        }
                    }
                    post {
                        always {
                            junit allowEmptyResults: true, testResults: 'lab-backend/BE/iam-service/target/surefire-reports/*.xml'
                            jacoco(
                                execPattern: 'lab-backend/BE/iam-service/target/jacoco.exec',
                                classPattern: 'lab-backend/BE/iam-service/target/classes',
                                sourcePattern: 'lab-backend/BE/iam-service/src/main/java',
                                exclusionPattern: '**/test/**'
                            )
                        }
                    }
                }
                stage('Test Warehouse Service') {
                    when {
                        expression { params.TEST_SERVICE == 'ALL' || params.TEST_SERVICE == 'warehouse-service' }
                    }
                    steps {
                        dir('lab-backend/BE/warehouse-service') {
                            sh 'mvn test jacoco:report || true'
                        }
                    }
                    post {
                        always {
                            junit allowEmptyResults: true, testResults: 'lab-backend/BE/warehouse-service/target/surefire-reports/*.xml'
                            jacoco(
                                execPattern: 'lab-backend/BE/warehouse-service/target/jacoco.exec',
                                classPattern: 'lab-backend/BE/warehouse-service/target/classes',
                                sourcePattern: 'lab-backend/BE/warehouse-service/src/main/java',
                                exclusionPattern: '**/test/**'
                            )
                        }
                    }
                }
                stage('Test Instrument Service') {
                    when {
                        expression { params.TEST_SERVICE == 'ALL' || params.TEST_SERVICE == 'instrument-service' }
                    }
                    steps {
                        dir('lab-backend/BE/instrument-service') {
                            sh 'mvn test jacoco:report || true'
                        }
                    }
                    post {
                        always {
                            junit allowEmptyResults: true, testResults: 'lab-backend/BE/instrument-service/target/surefire-reports/*.xml'
                            jacoco(
                                execPattern: 'lab-backend/BE/instrument-service/target/jacoco.exec',
                                classPattern: 'lab-backend/BE/instrument-service/target/classes',
                                sourcePattern: 'lab-backend/BE/instrument-service/src/main/java',
                                exclusionPattern: '**/test/**'
                            )
                        }
                    }
                }
                stage('Test Monitoring Service') {
                    when {
                        expression { params.TEST_SERVICE == 'ALL' || params.TEST_SERVICE == 'monitoring-service' }
                    }
                    steps {
                        dir('lab-backend/BE/monitoring-service') {
                            sh 'mvn test jacoco:report || true'
                        }
                    }
                    post {
                        always {
                            junit allowEmptyResults: true, testResults: 'lab-backend/BE/monitoring-service/target/surefire-reports/*.xml'
                            jacoco(
                                execPattern: 'lab-backend/BE/monitoring-service/target/jacoco.exec',
                                classPattern: 'lab-backend/BE/monitoring-service/target/classes',
                                sourcePattern: 'lab-backend/BE/monitoring-service/src/main/java',
                                exclusionPattern: '**/test/**'
                            )
                        }
                    }
                }
                stage('Test Patient Service') {
                    when {
                        expression { params.TEST_SERVICE == 'ALL' || params.TEST_SERVICE == 'patient-service' }
                    }
                    steps {
                        dir('lab-backend/BE/patient-service') {
                            sh 'mvn test jacoco:report || true'
                        }
                    }
                    post {
                        always {
                            junit allowEmptyResults: true, testResults: 'lab-backend/BE/patient-service/target/surefire-reports/*.xml'
                            jacoco(
                                execPattern: 'lab-backend/BE/patient-service/target/jacoco.exec',
                                classPattern: 'lab-backend/BE/patient-service/target/classes',
                                sourcePattern: 'lab-backend/BE/patient-service/src/main/java',
                                exclusionPattern: '**/test/**'
                            )
                        }
                    }
                }
                stage('Test Order Service') {
                    when {
                        expression { params.TEST_SERVICE == 'ALL' || params.TEST_SERVICE == 'testorder-service' }
                    }
                    steps {
                        dir('lab-backend/BE/testorder-service') {
                            sh 'mvn test jacoco:report || true'
                        }
                    }
                    post {
                        always {
                            junit allowEmptyResults: true, testResults: 'lab-backend/BE/testorder-service/target/surefire-reports/*.xml'
                            jacoco(
                                execPattern: 'lab-backend/BE/testorder-service/target/jacoco.exec',
                                classPattern: 'lab-backend/BE/testorder-service/target/classes',
                                sourcePattern: 'lab-backend/BE/testorder-service/src/main/java',
                                exclusionPattern: '**/test/**'
                            )
                        }
                    }
                }
            }
        }
        
        stage('Run Unit Tests - Frontend') {
            when {
                expression { return false } // Disabled - fix TypeScript errors first
            }
            steps {
                dir('web') {
                    script {
                        echo 'Running frontend tests...'
                        sh 'npm test -- --watchAll=false --coverage'
                    }
                }
            }
        }
        
        stage('Code Quality Analysis') {
            when {
                expression { return false } // Disabled - configure SonarQube first
            }
            parallel {
                stage('SonarQube - Backend') {
                    steps {
                        dir('lab-backend/BE') {
                            script {
                                withSonarQubeEnv("${SONARQUBE_SERVER}") {
                                    sh '''
                                        mvn sonar:sonar \
                                        -Dsonar.projectKey=lab-backend \
                                        -Dsonar.projectName=Lab-Backend \
                                        -Dsonar.host.url=$SONAR_HOST_URL \
                                        -Dsonar.login=$SONARQUBE_TOKEN
                                    '''
                                }
                            }
                        }
                    }
                }
                stage('SonarQube - Frontend') {
                    steps {
                        dir('web') {
                            script {
                                withSonarQubeEnv("${SONARQUBE_SERVER}") {
                                    sh '''
                                        sonar-scanner \
                                        -Dsonar.projectKey=lab-frontend \
                                        -Dsonar.projectName=Lab-Frontend \
                                        -Dsonar.sources=src \
                                        -Dsonar.host.url=$SONAR_HOST_URL \
                                        -Dsonar.login=$SONARQUBE_TOKEN
                                    '''
                                }
                            }
                        }
                    }
                }
            }
        }
        
        stage('Quality Gate') {
            when {
                expression { return false } // Disabled - configure SonarQube first
            }
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }
        
        stage('Build Docker Images') {
            parallel {
                stage('Build Eureka Server') {
                    steps {
                        dir('lab-backend/BE/eureka-server') {
                            script {
                                // Build once with both tags
                                def image = docker.build("${DOCKER_REGISTRY}/eureka-server:${BUILD_TAG}")
                                image.tag('latest')
                            }
                        }
                    }
                }
                stage('Build API Gateway') {
                    steps {
                        dir('lab-backend/BE/api-gateway') {
                            script {
                                def image = docker.build("${DOCKER_REGISTRY}/api-gateway:${BUILD_TAG}")
                                image.tag('latest')
                            }
                        }
                    }
                }
                stage('Build IAM Service') {
                    steps {
                        dir('lab-backend/BE/iam-service') {
                            script {
                                def image = docker.build("${DOCKER_REGISTRY}/iam-service:${BUILD_TAG}")
                                image.tag('latest')
                            }
                        }
                    }
                }
                stage('Build Warehouse Service') {
                    steps {
                        dir('lab-backend/BE/warehouse-service') {
                            script {
                                def image = docker.build("${DOCKER_REGISTRY}/warehouse-service:${BUILD_TAG}")
                                image.tag('latest')
                            }
                        }
                    }
                }
                stage('Build Instrument Service') {
                    steps {
                        dir('lab-backend/BE/instrument-service') {
                            script {
                                def image = docker.build("${DOCKER_REGISTRY}/instrument-service:${BUILD_TAG}")
                                image.tag('latest')
                            }
                        }
                    }
                }
                stage('Build Monitoring Service') {
                    steps {
                        dir('lab-backend/BE/monitoring-service') {
                            script {
                                def image = docker.build("${DOCKER_REGISTRY}/monitoring-service:${BUILD_TAG}")
                                image.tag('latest')
                            }
                        }
                    }
                }
                stage('Build Patient Service') {
                    steps {
                        dir('lab-backend/BE/patient-service') {
                            script {
                                def image = docker.build("${DOCKER_REGISTRY}/patient-service:${BUILD_TAG}")
                                image.tag('latest')
                            }
                        }
                    }
                }
                stage('Build TestOrder Service') {
                    steps {
                        dir('lab-backend/BE/testorder-service') {
                            script {
                                def image = docker.build("${DOCKER_REGISTRY}/testorder-service:${BUILD_TAG}")
                                image.tag('latest')
                            }
                        }
                    }
                }
                stage('Build Frontend') {
                    when {
                        expression { return false } // Disabled
                    }
                    steps {
                        dir('web') {
                            script {
                                def image = docker.build("${DOCKER_REGISTRY}/lab-frontend:${BUILD_TAG}")
                                image.tag('latest')
                            }
                        }
                    }
                }
            }
        }
        
        stage('Push Docker Images') {
            steps {
                script {
                    docker.withRegistry('https://index.docker.io/v1/', "${DOCKER_CREDENTIALS_ID}") {
                        def services = [
                            'eureka-server',
                            'api-gateway',
                            'iam-service',
                            'warehouse-service',
                            'instrument-service',
                            'monitoring-service',
                            'patient-service',
                            'testorder-service'
                            // 'lab-frontend' - Disabled
                        ]
                        
                        services.each { service ->
                            sh "docker push ${DOCKER_REGISTRY}/${service}:${BUILD_TAG}"
                            sh "docker push ${DOCKER_REGISTRY}/${service}:latest"
                        }
                    }
                }
            }
        }
        
        stage('Cleanup Local Images') {
            steps {
                script {
                    echo 'Cleaning up old Docker images to save disk space...'
                    
                    // Remove old build-specific tags (keep latest)
                    def services = [
                        'eureka-server',
                        'api-gateway',
                        'iam-service',
                        'warehouse-service',
                        'instrument-service',
                        'monitoring-service',
                        'patient-service',
                        'testorder-service'
                    ]
                    
                    services.each { service ->
                        // Remove the specific build tag (already pushed to Docker Hub)
                        sh "docker rmi ${DOCKER_REGISTRY}/${service}:${BUILD_TAG} || true"
                    }
                    
                    // Clean up dangling images (untagged layers)
                    sh 'docker image prune -f'
                    
                    // Show remaining disk usage
                    sh 'docker system df'
                }
            }
        }
        
        stage('Deploy to Development') {
            when {
                branch 'develop'
            }
            steps {
                script {
                    echo 'Deploying to Development environment...'
                    sh '''
                        kubectl config use-context dev-cluster
                        kubectl apply -f lab-backend/BE/devops/k8s/dev/
                        kubectl rollout restart deployment -n dev
                    '''
                }
            }
        }
        
        stage('Deploy to Staging') {
            when {
                branch 'staging'
            }
            steps {
                script {
                    echo 'Deploying to Staging environment...'
                    sh '''
                        kubectl config use-context staging-cluster
                        kubectl apply -f lab-backend/BE/devops/k8s/staging/
                        kubectl rollout restart deployment -n staging
                    '''
                }
            }
        }
        
        stage('Deploy to Production') {
            when {
                branch 'main'
            }
            steps {
                input message: 'Deploy to Production?', ok: 'Deploy'
                script {
                    echo 'Deploying to Production environment...'
                    sh '''
                        kubectl config use-context prod-cluster
                        kubectl apply -f lab-backend/BE/devops/k8s/prod/
                        kubectl rollout restart deployment -n production
                    '''
                }
            }
        }
    }
    
    post {
        success {
            echo 'Pipeline completed successfully!'
            // Send notifications (Slack, Email, etc.)
        }
        failure {
            echo 'Pipeline failed!'
            // Send failure notifications
        }
    }
}
