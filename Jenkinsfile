pipeline {
  agent any
  options { timestamps(); disableConcurrentBuilds() }
  stages {
    stage('Checkout') { steps { checkout scm } }
    stage('Build and Test') { steps { sh 'mvn clean test package' } }
    stage('Archive WAR') { steps { archiveArtifacts artifacts: 'target/bus-reservation.war', fingerprint: true } }
    stage('Deploy to Tomcat') {
      when { branch 'main' }
      steps {
        sshagent(credentials: ['TOMCAT_DEPLOY_SSH']) {
          withCredentials([string(credentialsId: 'TOMCAT_HOST', variable: 'TOMCAT_HOST')]) {
            sh '''
              set -eu
              scp target/bus-reservation.war ubuntu@$TOMCAT_HOST:/tmp/bus-reservation.war
              ssh ubuntu@$TOMCAT_HOST "sudo install -m 0644 /tmp/bus-reservation.war /opt/tomcat/webapps/bus-reservation.war && rm -f /tmp/bus-reservation.war"
            '''
          }
        }
      }
    }
  }
  post { success { echo 'WAR built and deployed.' } failure { echo 'Check console output for failure.' } }
}
