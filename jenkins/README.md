# Jenkins CI/CD Setup Guide

This guide explains how to set up Jenkins CI/CD pipeline for the Lab Management System project.

## Prerequisites

### 1. Jenkins Installation
- Jenkins 2.400+ with Blue Ocean plugin
- Required plugins:
  - Pipeline
  - Docker Pipeline
  - Git
  - Maven Integration
  - NodeJS
  - SonarQube Scanner
  - Kubernetes CLI
  - Credentials Binding

### 2. Tools Installation on Jenkins
Configure the following tools in Jenkins (Manage Jenkins → Tools):

#### Java (JDK)
- Name: `JDK-17`
- Install from: AdoptOpenJDK or Oracle
- Version: 17

#### Maven
- Name: `Maven-3.9`
- Install automatically from Apache
- Version: 3.9.x

#### NodeJS
- Name: `NodeJS-18`
- Install automatically
- Version: 18.x or higher

### 3. Required Credentials
Add the following credentials in Jenkins (Manage Jenkins → Credentials):

#### Docker Hub Credentials
- Type: Username with password
- ID: `docker-hub-credentials`
- Username: Your Docker Hub username
- Password: Your Docker Hub password/token

#### GitLab Credentials
- Type: Username with password (or SSH key)
- ID: `gitlab-credentials`
- Username: Your GitLab username
- Password: Personal Access Token with `api`, `read_repository`, `write_repository` scopes

#### SonarQube Token
- Type: Secret text
- ID: `sonarqube-token`
- Secret: Your SonarQube authentication token

## Jenkins Setup Steps

### Step 1: Install Jenkins

#### Windows:
```powershell
# Download Jenkins installer
Invoke-WebRequest -Uri https://get.jenkins.io/windows-stable/2.426.1/jenkins.msi -OutFile jenkins.msi
# Install Jenkins
msiexec /i jenkins.msi /qn
```

#### Using Docker:
```bash
docker run -d \
  --name jenkins \
  -p 8080:8080 -p 50000:50000 \
  -v jenkins_home:/var/jenkins_home \
  -v /var/run/docker.sock:/var/run/docker.sock \
  jenkins/jenkins:lts
```

### Step 2: Initial Jenkins Configuration

1. Access Jenkins at `http://localhost:8080`
2. Retrieve initial admin password:
   ```powershell
   # Windows
   Get-Content C:\Windows\System32\config\systemprofile\AppData\Local\Jenkins\.jenkins\secrets\initialAdminPassword
   
   # Docker
   docker exec jenkins cat /var/jenkins_home/secrets/initialAdminPassword
   ```
3. Install suggested plugins
4. Create admin user

### Step 3: Install Required Plugins

Go to **Manage Jenkins → Plugins → Available Plugins** and install:

- Docker Pipeline
- Pipeline
- Git plugin
- Maven Integration
- NodeJS Plugin
- SonarQube Scanner
- Kubernetes CLI Plugin
- Blue Ocean
- Email Extension Plugin
- Slack Notification (optional)

### Step 4: Configure Global Tools

#### Configure JDK
1. Go to **Manage Jenkins → Tools → JDK**
2. Click **Add JDK**
3. Name: `JDK-17`
4. Install automatically from adoptium.net
5. Version: jdk-17.0.9+9

#### Configure Maven
1. Go to **Manage Jenkins → Tools → Maven**
2. Click **Add Maven**
3. Name: `Maven-3.9`
4. Install automatically from Apache
5. Version: 3.9.6

#### Configure NodeJS
1. Go to **Manage Jenkins → Tools → NodeJS**
2. Click **Add NodeJS**
3. Name: `NodeJS-18`
4. Install automatically
5. Version: 18.19.0

### Step 5: Configure SonarQube (Optional but Recommended)

1. Install SonarQube:
   ```bash
   docker run -d --name sonarqube -p 9000:9000 sonarqube:lts
   ```

2. Access SonarQube at `http://localhost:9000` (admin/admin)

3. Generate token: **Administration → Security → Users → Generate Token**

4. Add token to Jenkins credentials (ID: `sonarqube-token`)

5. Configure SonarQube server in Jenkins:
   - Go to **Manage Jenkins → System → SonarQube servers**
   - Name: `SonarQube`
   - Server URL: `http://localhost:9000`
   - Server authentication token: Select `sonarqube-token`

### Step 6: Configure Docker

Ensure Jenkins can access Docker:

#### Windows:
1. Install Docker Desktop
2. Enable "Expose daemon on tcp://localhost:2375 without TLS"
3. Restart Docker

#### Linux:
```bash
# Add Jenkins user to docker group
sudo usermod -aG docker jenkins
sudo systemctl restart jenkins
```

### Step 7: Create Jenkins Pipeline Job

1. Click **New Item**
2. Enter name: `Lab-Management-CI-CD`
3. Select **Pipeline**
4. Click **OK**

#### Configure Pipeline:

**General:**
- ☑ GitHub project (optional)
- Project URL: `http://git.fa.edu.vn/hcm25_cpl_java_09/hcm25_cpl_java_09_group_05`

**Build Triggers:**
- ☑ Poll SCM: `H/5 * * * *` (check every 5 minutes)
- OR ☑ GitLab webhook (recommended)

**Pipeline:**
- Definition: **Pipeline script from SCM**
- SCM: **Git**
- Repository URL: `http://git.fa.edu.vn/hcm25_cpl_java_09/hcm25_cpl_java_09_group_05.git`
- Credentials: Select `gitlab-credentials`
- Branches to build: `*/main`, `*/develop`, `*/staging`
- Script Path: `Jenkinsfile`

5. Click **Save**

### Step 8: Configure GitLab Webhook (Recommended)

1. In GitLab project, go to **Settings → Webhooks**
2. URL: `http://<jenkins-url>:8080/project/Lab-Management-CI-CD`
3. Secret Token: (optional)
4. Trigger: ☑ Push events, ☑ Merge request events
5. Click **Add webhook**

## Environment-Specific Configuration

### Update Jenkinsfile Variables

Edit the `Jenkinsfile` and update:

```groovy
environment {
    DOCKER_REGISTRY = 'your-docker-registry.com'  // Change to your registry
    // ... other variables
}
```

### Docker Registry Options:

**Docker Hub:**
```groovy
DOCKER_REGISTRY = 'docker.io/your-username'
```

**Private Registry:**
```groovy
DOCKER_REGISTRY = 'registry.your-company.com'
```

**GitLab Registry:**
```groovy
DOCKER_REGISTRY = 'registry.gitlab.com/your-group/your-project'
```

## Testing the Pipeline

### Manual Trigger:
1. Open the pipeline job
2. Click **Build Now**
3. View progress in **Blue Ocean** or **Console Output**

### Automatic Trigger:
1. Make a commit to your repository
2. Push to GitLab
3. Pipeline should trigger automatically

## Pipeline Stages Explained

1. **Checkout**: Clones the repository and gets commit information
2. **Build Backend Services**: Compiles all Spring Boot microservices using Maven
3. **Build Frontend**: Builds React application with Vite
4. **Run Unit Tests**: Executes tests for both backend and frontend
5. **Code Quality Analysis**: Analyzes code with SonarQube
6. **Quality Gate**: Waits for SonarQube analysis results
7. **Build Docker Images**: Creates Docker images for all services
8. **Push Docker Images**: Pushes images to Docker registry
9. **Deploy**: Deploys to Dev/Staging/Production based on branch

## Branch Strategy

- `develop` → Auto-deploy to Development
- `staging` → Auto-deploy to Staging
- `main` → Manual approval required for Production

## Troubleshooting

### Common Issues:

#### Docker Permission Denied:
```bash
# Linux
sudo usermod -aG docker jenkins
sudo systemctl restart jenkins
```

#### Maven Build Fails:
- Check JDK version is 17
- Verify Maven settings in Tools configuration
- Check network connectivity for dependencies

#### NodeJS Build Fails:
- Verify NodeJS version is 18+
- Clear npm cache: `npm cache clean --force`
- Check package.json for dependencies

#### SonarQube Connection Failed:
- Verify SonarQube is running
- Check token is valid
- Confirm server URL is correct

#### GitLab Connection Issues:
- Verify credentials are correct
- Check GitLab token has required permissions
- Confirm repository URL is accessible

## Monitoring and Notifications

### Email Notifications:
Add to Jenkinsfile post section:
```groovy
post {
    failure {
        emailext (
            to: 'team@example.com',
            subject: "Build Failed: ${env.JOB_NAME} - ${env.BUILD_NUMBER}",
            body: "Check console output at ${env.BUILD_URL}"
        )
    }
}
```

### Slack Notifications:
```groovy
post {
    success {
        slackSend channel: '#builds',
                  color: 'good',
                  message: "Build Successful: ${env.JOB_NAME} - ${env.BUILD_NUMBER}"
    }
}
```

## Security Best Practices

1. **Never commit credentials** in Jenkinsfile
2. Use Jenkins credentials store for all secrets
3. Enable CSRF protection
4. Use HTTPS for Jenkins server
5. Regularly update Jenkins and plugins
6. Implement role-based access control
7. Use GitLab protected branches

## Performance Optimization

1. **Parallel Execution**: Build stages run in parallel where possible
2. **Docker Layer Caching**: Use multi-stage builds
3. **Incremental Builds**: Maven uses incremental compilation
4. **Clean Workspace**: Workspace cleaned after each build

## Next Steps

1. Set up Kubernetes cluster for deployments
2. Configure monitoring (Prometheus/Grafana)
3. Implement automated integration tests
4. Set up blue-green or canary deployments
5. Configure backup and disaster recovery

## Support

For issues or questions, contact your DevOps team or refer to:
- Jenkins Documentation: https://www.jenkins.io/doc/
- Jenkins Pipeline Syntax: https://www.jenkins.io/doc/book/pipeline/syntax/
