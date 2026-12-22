// Needs a Jenkins agent with Docker and JDK 17, and a "dockerhub" username/password credential.
pipeline {
    agent any

    options {
        timestamps()
        disableConcurrentBuilds()
        timeout(time: 20, unit: 'MINUTES')
    }

    environment {
        IMAGE = 'manyajainrkm/spring-boot-project'
        TAG = "${env.GIT_COMMIT.take(12)}"
    }

    stages {
        stage('Test') {
            steps {
                sh './mvnw -B verify'
            }
            post {
                always {
                    junit 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Build image') {
            steps {
                sh 'docker build --platform linux/amd64 -t "$IMAGE:$TAG" .'
            }
        }

        stage('Smoke test') {
            steps {
                sh './scripts/smoke-test.sh "$IMAGE:$TAG"'
            }
        }

        stage('Push') {
            when { branch 'master' }
            steps {
                withCredentials([usernamePassword(credentialsId: 'dockerhub',
                        usernameVariable: 'DOCKER_USER', passwordVariable: 'DOCKER_TOKEN')]) {
                    sh '''
                        echo "$DOCKER_TOKEN" | docker login -u "$DOCKER_USER" --password-stdin
                        docker push "$IMAGE:$TAG"
                        docker logout
                    '''
                }
            }
        }
    }
}
