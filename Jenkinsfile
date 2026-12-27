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
    }
    stages {
        stage('Build Maven') {
            steps { dir('backend') { sh 'mvn clean package -DskipTests' } }
        }
        stage('SonarQube Analysis') {
            steps {
                withSonarQubeEnv('SonarQube') {
                    dir('backend') {
                        sh 'mvn org.sonarsource.scanner.maven:sonar-maven-plugin:3.10.0.2594:sonar -Dsonar.projectKey=DevOps-AppGestionDesProjets -Dsonar.projectName=DevOps-AppGestionDesProjets'
                    }
                }
            }
        }
        stage('Docker Build') {
            steps { dir('backend') { sh 'docker build -t backend-app:latest .' } }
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
        stage('Deploy MySQL') {
            steps {
                sh '''
                    docker network inspect app-net >/dev/null 2>&1 || docker network create app-net
                    docker rm -f backend-app mysql || true
                    docker run -d --name mysql --network app-net -p 3306:3306 \
                        -e MYSQL_ROOT_PASSWORD=root -e MYSQL_DATABASE=esprit_db mysql:8.0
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
        stage('Verification') {
            steps {
                sh '''
                    for i in $(seq 1 30); do
                        if docker logs backend-app 2>&1 | grep -q "Started BackendApplication"; then
                            docker ps
                            docker logs --tail 20 backend-app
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
