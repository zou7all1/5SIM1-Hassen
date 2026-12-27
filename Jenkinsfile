pipeline {
    agent any
    options { disableConcurrentBuilds() }
    triggers { githubPush() }
    tools {
        maven 'M2_HOME'
        jdk 'JAVA_HOME'
    }
    environment {
        DOCKERHUB_CREDENTIALS = credentials('dockerhub-credentials')
        REPO = "ismailhassen-5sim1-appgestiondesprojets"
        FRONTEND_REPO = "ismailhassen-5sim1-frontend"
    }
    stages {
        stage('Build & Test Maven') {
            environment {
                SPRING_DATASOURCE_URL = 'jdbc:mysql://localhost:3308/esprit_db?useSSL=false&allowPublicKeyRetrieval=true'
                SPRING_DATASOURCE_USERNAME = 'root'
                SPRING_DATASOURCE_PASSWORD = 'root'
            }
            steps {
                sh '''
                    docker rm -f mysql-test-cd || true
                    docker run -d --name mysql-test-cd -p 3308:3306 \
                        -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=esprit_db mysql:8.0
                    for i in $(seq 1 60); do
                        docker exec mysql-test-cd mysqladmin ping -h127.0.0.1 -uroot -proot --silent && exit 0
                        sleep 2
                    done
                    exit 1
                '''
                dir('backend') {
                    sh 'mvn clean org.jacoco:jacoco-maven-plugin:0.8.13:prepare-agent package org.jacoco:jacoco-maven-plugin:0.8.13:report'
                }
            }
            post { always { sh 'docker rm -f mysql-test-cd || true' } }
        }
        stage('Test Frontend') {
            steps {
                dir('frontend') {
                    sh '''
                        docker build --target source -t frontend-test:latest .
                        docker run --rm frontend-test:latest npx ng test --watch=false
                    '''
                }
            }
        }
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    dir('backend') {
                        sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:3.10.0.2594:sonar'
                    }
                }
            }
        }
        stage('Quality Gate') {
            steps {
                timeout(time: 5, unit: 'MINUTES') {
                    waitForQualityGate abortPipeline: true
                }
            }
        }
        stage('Docker Build') {
            steps { dir('backend') { sh 'docker build -t backend-app:latest .' } }
        }
        stage('Docker Build Frontend') {
            steps { dir('frontend') { sh 'docker build -t frontend-app:latest .' } }
        }
        stage('Docker Push') {
            steps {
                sh '''
                    echo $DOCKERHUB_CREDENTIALS_PSW | docker login -u $DOCKERHUB_CREDENTIALS_USR --password-stdin
                    docker tag backend-app:latest $DOCKERHUB_CREDENTIALS_USR/$REPO:latest
                    docker push $DOCKERHUB_CREDENTIALS_USR/$REPO:latest
                    docker pull mysql:8.0
                    docker tag mysql:8.0 $DOCKERHUB_CREDENTIALS_USR/mysql:8.0
                    docker push $DOCKERHUB_CREDENTIALS_USR/mysql:8.0
                '''
            }
        }
        stage('Docker Push Frontend') {
            steps {
                sh '''
                    docker tag frontend-app:latest $DOCKERHUB_CREDENTIALS_USR/$FRONTEND_REPO:latest
                    docker push $DOCKERHUB_CREDENTIALS_USR/$FRONTEND_REPO:latest
                '''
            }
        }
        stage('Deploy MySQL') {
            steps {
                sh '''
                    docker network inspect app-net >/dev/null 2>&1 || docker network create app-net
                    docker rm -f backend-app mysql || true
                    docker run -d --name mysql --network app-net -p 3306:3306 \
                        -v mysql-data:/var/lib/mysql \
                        -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=esprit_db \
                        $DOCKERHUB_CREDENTIALS_USR/mysql:8.0
                    for i in $(seq 1 60); do
                        docker exec mysql mysqladmin ping -h127.0.0.1 -uroot -proot --silent && exit 0
                        sleep 2
                    done
                    exit 1
                '''
            }
        }
        stage('Deploy Backend') {
            steps {
                sh '''
                    docker pull $DOCKERHUB_CREDENTIALS_USR/$REPO:latest
                    docker run -d --name backend-app --network app-net -p 8081:8080 \
                        -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/esprit_db?useSSL=false&allowPublicKeyRetrieval=true" \
                        -e SPRING_DATASOURCE_USERNAME=root \
                        -e SPRING_DATASOURCE_PASSWORD=root \
                        $DOCKERHUB_CREDENTIALS_USR/$REPO:latest
                '''
            }
        }
        stage('Deploy Frontend') {
            steps {
                sh '''
                    docker rm -f frontend-app || true
                    docker pull $DOCKERHUB_CREDENTIALS_USR/$FRONTEND_REPO:latest
                    docker run -d --name frontend-app --network app-net -p 4200:80 \
                        $DOCKERHUB_CREDENTIALS_USR/$FRONTEND_REPO:latest
                    for i in $(seq 1 15); do
                        docker exec frontend-app wget -q -O /dev/null http://127.0.0.1/ && exit 0
                        sleep 2
                    done
                    docker logs frontend-app
                    exit 1
                '''
            }
        }
        stage('Verification') {
            steps {
                sh '''
                    for i in $(seq 1 30); do
                        if docker logs backend-app 2>&1 | grep -q "Started BackendApplication"; then
                            docker ps
                            docker logs --tail 20 backend-app
                            docker exec frontend-app wget -q -O - http://backend-app:8080/entreprise/all || exit 1
                            exit 0
                        fi
                        sleep 3
                    done
                    docker logs backend-app
                    exit 1
                '''
            }
        }
    }
}
