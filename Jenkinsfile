pipeline {
    agent any

    triggers {
        githubPush()
    }

    tools {
        maven 'M2_HOME'
        jdk 'JAVA_HOME'
    }

    environment {
        DOCKERHUB_CREDENTIALS = credentials('dockerhub-credentials')
        IMAGE_NAME = "backend-app:latest"
    }

    stages {
        stage('Build & Test Maven') {
            steps {
                dir('backend') {
                    sh 'mvn clean package -DskipTests'
                }
            }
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
            steps {
                dir('backend') {
                    sh 'docker build -t backend-app:latest .'
                }
            }
        }

        stage('Docker Push') {
            steps {
                sh '''
                    echo $DOCKERHUB_CREDENTIALS_PSW | docker login -u $DOCKERHUB_CREDENTIALS_USR --password-stdin
                    docker tag backend-app:latest $DOCKERHUB_CREDENTIALS_USR/backend-app:latest
                    docker push $DOCKERHUB_CREDENTIALS_USR/backend-app:latest
                '''
            }
        }

        stage('Deploy MySQL') {
            steps {
                sh '''
                    docker rm -f mysql || true
                    docker run -d --name mysql \
                        -e MYSQL_ROOT_PASSWORD=root \
                        -e MYSQL_DATABASE=esprit_db \
                        -p 3306:3306 \
                        mysql:8.0
                '''
            }
        }

        stage('Deploy Backend') {
            steps {
                sh '''
                    docker rm -f backend-app || true
                    docker pull $DOCKERHUB_CREDENTIALS_USR/backend-app:latest
                    docker run -d --name backend-app \
                        -p 8081:8080 \
                        --link mysql:db \
                        -e SPRING_DATASOURCE_URL="jdbc:mysql://db:3306/esprit_db?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true" \
                        -e SPRING_DATASOURCE_USERNAME=root \
                        -e SPRING_DATASOURCE_PASSWORD=root \
                        $DOCKERHUB_CREDENTIALS_USR/backend-app:latest
                '''
            }
        }

        stage('Verification') {
            steps {
                sh 'docker ps'
                sh 'docker logs backend-app'
            }
        }
    }
}
