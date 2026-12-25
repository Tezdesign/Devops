pipeline {
    agent any

    environment {
        DOCKERHUB = credentials('dockerhub-credentials')      // username + token
        DOCKERHUB_USER = "${env.DOCKERHUB_USR}"   // read by docker-compose.yml
        TAG = "${env.BUILD_NUMBER}"               // version des images : une par build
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
            steps {
                sh 'docker compose up -d prometheus grafana'
                // relit prometheus.yml et alerts.yml : le checkout remplace les fichiers montes
                sh 'docker compose restart prometheus'
            }
        }
        stage('Kubernetes') {
            steps {
                // met le numero du build a la place du tag (le checkout suivant remet les fichiers)
                sh 'sed -i "s/\\(gestion-[a-z]*\\):.*/\\1:$TAG/" k8s/backend.yaml k8s/frontend.yaml'
                sh 'kubectl apply -f k8s/'
                sh 'kubectl rollout status deployment/backend --timeout=300s'
                sh 'kubectl rollout status deployment/frontend --timeout=300s'
            }
        }
        stage('Test d\'integration') {
            // sur l'application deployee : frontend -> backend -> MySQL
            steps { sh 'sh test-integration.sh "http://$(kubectl get nodes -o jsonpath="{.items[0].status.addresses[0].address}"):30080"' }
        }
    }

    post {
        always { sh 'docker logout' }
    }
}
