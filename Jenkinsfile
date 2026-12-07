pipeline {

    agent any



    options {

        timeout(time: 30, unit: 'MINUTES')

        buildDiscarder(logRotator(numToKeepStr: '10'))

    }



    environment {

        MAVEN_REPO = "${env.MAVEN_LOCAL_REPO ?: '/var/jenkins_home/.m2/repository'}"

    }



    stages {

        stage('1. Checkout') {

            steps {

                checkout scm

            }

        }



        stage('2. Build & Test') {

            steps {

                sh 'chmod +x mvnw || true'

                sh './mvnw -B clean verify -Pproduction -Dmaven.repo.local="${MAVEN_REPO}"'

            }

            post {

                always {

                    junit allowEmptyResults: true, testResults: 'target/surefire-reports/*.xml'

                    archiveArtifacts artifacts: 'target/site/jacoco/**', allowEmptyArchive: true

                }

            }

        }



        stage('3. Trivy') {

            steps {

                sh 'trivy fs --scanners vuln --severity HIGH,CRITICAL --exit-code 1 .'

            }

        }



        stage('4. SonarQube Analysis') {

            steps {

                withSonarQubeEnv('SonarQube') {

                    sh 'sonar-scanner'

                }

            }

        }



        stage('5. Quality Gate') {

            steps {

                timeout(time: 5, unit: 'MINUTES') {

                    waitForQualityGate abortPipeline: true

                }

            }

        }



        stage('6. Package') {

            steps {

                sh '''

                    rm -rf dist && mkdir -p dist

                    cp target/app.jar dist/app.jar

                    cd dist && zip -r ../latest-app.zip app.jar

                '''

            }

        }



        stage('7. Publish') {

            steps {

                archiveArtifacts artifacts: 'latest-app.zip,target/app.jar', fingerprint: true

                echo "Artifact tersedia di: ${env.ARTIFACT_URL}"

            }

        }



        stage('8. Deploy') {

            steps {

                sh '''

                    set -e

                    echo "Triggering Delcom redeploy untuk website ${WEBSITE_ID}..."

                    curl -fsS -X POST "${URL_REDEPLOY}" \

                        -H "Authorization: Bearer ${DEPLOY_TOKEN}" \

                        -H "Content-Type: application/json" \

                        -d "{\\"artifact_url\\": \\"${ARTIFACT_URL}\\"}"



                    echo "Polling status deployment..."

                    for i in $(seq 1 40); do

                        RESP=$(curl -fsS -H "Authorization: Bearer ${DEPLOY_TOKEN}" "${URL_PROGRESS}")

                        echo "Attempt ${i}: ${RESP}"

                        if echo "${RESP}" | grep -qiE '"status"[[:space:]]*:[[:space:]]*"(SUCCESS|COMPLETED|DONE|RUNNING)"'; then

                            echo "Deployment selesai!"

                            exit 0

                        fi

                        if echo "${RESP}" | grep -qiE '"status"[[:space:]]*:[[:space:]]*"(FAILED|ERROR)"'; then

                            echo "Deployment GAGAL!"

                            exit 1

                        fi

                        sleep 5

                    done

                    echo "Timeout menunggu status deploy."

                    exit 1

                '''

            }

        }

    }

}

