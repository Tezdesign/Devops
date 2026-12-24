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
        stage('Compile') {
            steps { sh 'mvn -B -f backend/pom.xml clean compile' }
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
        stage('Deploiement') {
            steps { sh 'docker compose up -d' }
        }
    }

    post {
        always { sh 'docker logout' }
    }
}
