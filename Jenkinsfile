pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        skipDefaultCheckout(true)
        skipStagesAfterUnstable()
        buildDiscarder(logRotator(numToKeepStr: '10'))
        timeout(time: 20, unit: 'MINUTES')
    }

    triggers {
        githubPush()
    }

    environment {
        APP_NAME = 'adv-identity-service'
        PROD_IMAGE_TAG = "prod-${env.BUILD_NUMBER}"
        COMPOSE_PROJECT_DIR = "${env.ADVOCACIA_DEVOPS_DIR}"
    }

    stages {
        stage('Checkout') {
            steps {
                script {
                    def source = checkout scm
                    if (!(source.GIT_BRANCH in ['origin/main', 'main'])) {
                        error('Esta pipeline permite apenas a branch main.')
                    }
                }
                sh 'git log -1 --oneline'
            }
        }

        stage('Maven Clean Package') {
            agent {
                docker {
                    image 'maven:3.8.8-eclipse-temurin-11'
                    args '-v advocacia-redatha-maven-cache:/root/.m2'
                    reuseNode true
                }
            }
            steps {
                sh 'chmod +x mvnw && ./mvnw -B clean package'
            }
            post {
                always {
                    junit allowEmptyResults: false, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Testes Automatizados') {
            agent {
                docker {
                    image 'maven:3.8.8-eclipse-temurin-11'
                    args '-v advocacia-redatha-maven-cache:/root/.m2'
                    reuseNode true
                }
            }
            steps {
                sh './mvnw -B verify'
            }
            post {
                always {
                    junit allowEmptyResults: false, testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Archive JAR') {
            steps {
                archiveArtifacts artifacts: 'target/*.jar', fingerprint: true
            }
        }

        stage('Docker Build') {
            steps {
                sh '''
                    set -eu
                    test -n "$APP_NAME" && test "$APP_NAME" != null
                    docker build \
                        -t "$APP_NAME:$PROD_IMAGE_TAG" \
                        -t "$APP_NAME:prod-latest" \
                        -t "$APP_NAME:latest" .
                '''
            }
        }

        stage('Deploy Local Backend') {
            steps {
                sh '''
                    IMAGE_TAG="$PROD_IMAGE_TAG" docker compose \
                        --project-directory "$COMPOSE_PROJECT_DIR" \
                        -f "$COMPOSE_PROJECT_DIR/compose.yaml" \
                        up -d --no-build --no-deps backend
                '''
            }
        }
    }

    post {
        failure { echo 'Pipeline FAILED. As etapas seguintes foram interrompidas.' }
        success { echo 'Pipeline SUCCESS.' }
        always { cleanWs() }
    }
}
