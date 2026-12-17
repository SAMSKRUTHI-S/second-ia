
pipeline {
    agent any

    tools {
        jdk 'jdk-25'
        maven 'Maven3'
    }

    options {
        timestamps()
        disableConcurrentBuilds()
    }

    environment {
        SONAR_PROJECT_KEY = 'secondia'
        SONARQUBE_SERVER = 'secondia'

        DOCKER_IMAGE = 'second-ia'
        DOCKER_TAG = 'latest'

        DOCKER_CREDENTIALS = 'secondia-dockerhub-credentials'
    }

    stages {

        stage('Git Checkout') {
            steps {
                echo 'Checking out second-ia source code'
                checkout scm
            }
        }

        stage('Maven Build') {
            steps {
                echo 'Building Maven application'
                bat 'mvn -B clean compile'
            }
        }

        stage('JUnit Tests') {
            steps {
                echo 'Running JUnit tests'
                bat 'mvn -B test'
            }
            post {
                always {
                    junit allowEmptyResults: true,
                          testResults: 'target/surefire-reports/*.xml'
                }
            }
        }

        stage('Maven Package') {
            steps {
                echo 'Packaging second-ia application'
                bat 'mvn -B package -DskipTests'
            }
        }

        stage('SonarQube Analysis') {
            steps {
                echo 'Running SonarQube analysis'

                withSonarQubeEnv("${SONARQUBE_SERVER}") {
                    bat """
                        mvn -B sonar:sonar ^
                        -Dsonar.projectKey=${SONAR_PROJECT_KEY} ^
                        -Dsonar.projectName=second-ia
                    """
                }
            }
        }

        stage('Docker Build') {
            steps {
                echo 'Building Docker image'

                bat """
                    docker build -t %DOCKER_IMAGE%:%DOCKER_TAG% .
                """
            }
        }

        stage('DockerHub Push') {
            steps {
                echo 'Logging into DockerHub and pushing image'

                withCredentials([
                    usernamePassword(
                        credentialsId: "${DOCKER_CREDENTIALS}",
                        usernameVariable: 'DOCKER_USER',
                        passwordVariable: 'DOCKER_PASS'
                    )
                ]) {
                    bat '''
                        docker login -u "%DOCKER_USER%" --password-stdin
                    '''.replace(
                        'docker login -u "%DOCKER_USER%" --password-stdin',
                        'echo %DOCKER_PASS% | docker login -u %DOCKER_USER% --password-stdin'
                    )

                    bat '''
                        docker tag second-ia:latest %DOCKER_USER%/second-ia:latest
                        docker push %DOCKER_USER%/second-ia:latest
                        docker logout
                    '''
                }
            }
        }
    }

    post {
        success {
            echo 'SUCCESS: second-ia pipeline completed!'
            echo 'Maven build, tests, SonarQube analysis and DockerHub push completed.'
        }

        failure {
            echo 'FAILED: Check Jenkins Console Output for errors.'
        }

        always {
            echo 'second-ia pipeline execution finished.'
        }
    }
}
