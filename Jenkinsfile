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
        // Used by the Maven tests only: a separate database, so the application data is not touched.
        SPRING_DATASOURCE_URL = 'jdbc:mysql://localhost:3306/esprit_test?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true'
        SPRING_DATASOURCE_USERNAME = 'root'
        SPRING_DATASOURCE_PASSWORD = 'root'
    }
    stages {
        stage('Checkout') {
            steps { checkout scm }
        }
        stage('Deploy MySQL') {
            steps {
                sh '''
                    docker network inspect app-net >/dev/null 2>&1 || docker network create app-net
                    docker stop mysql || true
                    docker rm -f mysql || true
                    docker run -d --name mysql --network app-net -p 3306:3306 \
                        -v mysql-data:/var/lib/mysql \
                        -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=esprit_db mysql:8.0
                    for i in $(seq 1 60); do
                        docker exec mysql mysqladmin ping -h127.0.0.1 -uroot -proot --silent && exit 0
                        sleep 2
                    done
                    docker logs --tail 50 mysql
                    exit 1
                '''
            }
        }
        stage('Build') {
            steps { dir('backend') { sh 'mvn clean compile' } }
        }
        stage('Tests') {
            steps {
                dir('backend') {
                    sh 'mvn org.jacoco:jacoco-maven-plugin:0.8.13:prepare-agent test org.jacoco:jacoco-maven-plugin:0.8.13:report'
                }
                dir('frontend') {
                    sh '''
                        docker build --target source -t frontend-test:latest .
                        docker run --rm frontend-test:latest npx ng test --watch=false
                    '''
                }
            }
        }
        stage('SonarQube') {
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
        stage('Build & Test Maven') {
            steps { dir('backend') { sh 'mvn package' } }
        }
        stage('Docker Build') {
            steps {
                dir('backend') { sh 'docker build -t backend-app:latest .' }
                dir('frontend') { sh 'docker build -t frontend-app:latest .' }
            }
        }
        stage('Docker Push') {
            steps {
                sh '''
                    echo $DOCKERHUB_CREDENTIALS_PSW | docker login -u $DOCKERHUB_CREDENTIALS_USR --password-stdin
                    docker tag backend-app:latest $DOCKERHUB_CREDENTIALS_USR/$REPO:latest
                    docker push $DOCKERHUB_CREDENTIALS_USR/$REPO:latest
                '''
            }
        }
        stage('Push Other Images') {
            steps {
                sh '''
                    docker tag frontend-app:latest $DOCKERHUB_CREDENTIALS_USR/$FRONTEND_REPO:latest
                    docker push $DOCKERHUB_CREDENTIALS_USR/$FRONTEND_REPO:latest
                    docker tag mysql:8.0 $DOCKERHUB_CREDENTIALS_USR/mysql:8.0
                    docker push $DOCKERHUB_CREDENTIALS_USR/mysql:8.0
                '''
            }
        }
        stage('Deploy backend-app') {
            steps {
                sh '''
                    docker rm -f backend-app || true
                    docker pull $DOCKERHUB_CREDENTIALS_USR/$REPO:latest
                    docker run -d --name backend-app --network app-net -p 8081:8080 \
                        -e SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/esprit_db?useSSL=false&allowPublicKeyRetrieval=true" \
                        -e SPRING_DATASOURCE_USERNAME=root \
                        -e SPRING_DATASOURCE_PASSWORD=root \
                        $DOCKERHUB_CREDENTIALS_USR/$REPO:latest
                '''
            }
        }
        stage('Deploy frontend-app') {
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
        stage('Deploy Monitoring') {
            steps {
                dir('monitoring') {
                    sh '''
                        docker build -t devops-prometheus:latest prometheus
                        docker build -t devops-grafana:latest grafana
                        docker rm -f prometheus grafana || true
                        docker run -d --name prometheus --network app-net -p 9090:9090 \
                            -v prometheus-data:/prometheus devops-prometheus:latest
                        docker run -d --name grafana --network app-net -p 3000:3000 \
                            -v grafana-data:/var/lib/grafana devops-grafana:latest
                    '''
                }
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
                sh '''
                    for i in $(seq 1 40); do
                        if docker exec frontend-app wget -q -O - "http://prometheus:9090/api/v1/query?query=up%7Bjob%3D%22backend%22%7D" | grep -q ',"1"]' \
                            && docker exec frontend-app wget -q -O - http://grafana:3000/api/health; then
                            echo "Prometheus reads the backend and Grafana is running."
                            exit 0
                        fi
                        sleep 3
                    done
                    docker exec frontend-app wget -q -O /dev/null http://backend-app:8080/actuator/prometheus || echo "The backend metrics page does not answer."
                    docker logs --tail 30 prometheus
                    docker logs --tail 30 grafana
                    exit 1
                '''
            }
        }
        stage('Deploy Kubernetes') {
            steps { sh 'bash k8s/deploy.sh' }
        }
    }
    post {
        always { sh 'docker logout || true' }
        success { echo 'Application: http://localhost:4200 - API: http://localhost:8081 - Grafana: http://localhost:3000' }
    }
}
