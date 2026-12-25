pipeline {
    agent any

    environment {
        DOCKERHUB = credentials('dockerhub-credentials')      // username + token
        DOCKERHUB_USER = "${env.DOCKERHUB_USR}"   // read by docker-compose.yml
    }

    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Tests') {
            // unit tests only: contextLoads needs a running MySQL
            steps { sh "mvn -B -f backend/pom.xml clean verify -Dtest='*Test'" }
        }
        stage('Tests Frontend') {
            // produit frontend/coverage/frontend/lcov.info, lu par SonarQube
            steps {
                sh '''
                    docker run --rm --user "$(id -u):$(id -g)" -e HOME=/tmp -e NG_CLI_ANALYTICS=false \\
                        -v "$WORKSPACE/frontend:/usr/src" -w /usr/src node:24-slim \\
                        sh -c "npm ci && npx ng test --no-watch --coverage --coverage-reporters=lcov"
                '''
            }
        }
        stage('SonarQube') {
            environment { SONAR_TOKEN = credentials('sonar-token') }
            steps {
                sh 'mvn -B -f backend/pom.xml org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.host.url=http://localhost:9000 -Dsonar.projectKey=gestion-projets -Dsonar.qualitygate.wait=true'
            }
        }
        stage('SonarQube Frontend') {
            environment { SONAR_TOKEN = credentials('sonar-token') }
            steps {
                sh '''
                    docker run --rm --network host --user "$(id -u):$(id -g)" \\
                        -e HOME=/tmp -e SONAR_TOKEN -e SONAR_HOST_URL=http://localhost:9000 \\
                        -v "$WORKSPACE/frontend:/usr/src" -w /usr/src node:24-slim \\
                        npx --yes @sonar/scan -Dsonar.projectKey=gestion-frontend -Dsonar.sources=src \\
                        -Dsonar.exclusions=**/*.spec.ts -Dsonar.tests=src -Dsonar.test.inclusions=**/*.spec.ts \\
                        -Dsonar.javascript.lcov.reportPaths=coverage/frontend/lcov.info \\
                        -Dsonar.working.directory=/tmp/scannerwork -Dsonar.qualitygate.wait=true
                '''
            }
        }
        stage('Images Docker') {
            steps { sh 'docker compose build backend'
                sh 'docker compose build frontend' }
        }
        stage('Docker Hub') {
            steps {
                sh 'echo "$DOCKERHUB_PSW" | docker login -u "$DOCKERHUB_USR" --password-stdin'
                sh 'docker compose push backend frontend'
            }
        }
        stage('Supervision') {
            // l'application elle-meme est deployee dans Kubernetes (stage suivant)
            steps { sh 'docker compose up -d prometheus grafana' }
        }
        stage('Kubernetes') {
            steps {
                sh 'kubectl apply -f k8s/'
                // tag "latest" : on redemarre pour que les pods tirent la nouvelle image
                sh 'kubectl rollout restart deployment/backend deployment/frontend'
                sh 'kubectl rollout status deployment/backend --timeout=300s'
                sh 'kubectl rollout status deployment/frontend --timeout=300s'
            }
        }
    }

    post {
        always { sh 'docker logout' }
    }
}
