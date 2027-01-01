pipeline {
    agent any

    options {
        skipDefaultCheckout(true)
        timestamps()
    }

    parameters {
        string(
            name: 'QA_BASE_URL',
            defaultValue: 'http://localhost:8080',
            description: 'URL of the already-running QA Training App'
        )
    }

    stages {
        stage('Checkout') {
            steps {
                checkout scm
            }
        }

        stage('Environment Validation') {
            steps {
                bat '''
@echo off
setlocal

echo Checking Java 21...
where java >nul 2>&1
if errorlevel 1 (
    echo Java was not found on PATH.
    exit /b 1
)
for /f "tokens=3" %%V in ('java -XshowSettings:properties -version 2^>^&1 ^| findstr /C:"java.specification.version"') do set "JAVA_SPEC_VERSION=%%V"
if not "%JAVA_SPEC_VERSION%"=="21" (
    echo Java 21 is required; found "%JAVA_SPEC_VERSION%".
    java -version
    exit /b 1
)
java -version

echo Checking Maven...
where mvn >nul 2>&1
if errorlevel 1 (
    echo Maven was not found on PATH.
    exit /b 1
)
mvn -version
mvn -version 2>&1 | findstr /C:"Java version: 21" >nul
if errorlevel 1 (
    echo Maven must run with Java 21. Check JAVA_HOME for the Jenkins agent.
    exit /b 1
)

echo Checking Chrome...
set "CHROME_FOUND="
if exist "%ProgramFiles%\\Google\\Chrome\\Application\\chrome.exe" set "CHROME_FOUND=1"
if exist "%ProgramFiles(x86)%\\Google\\Chrome\\Application\\chrome.exe" set "CHROME_FOUND=1"
if defined LOCALAPPDATA if exist "%LOCALAPPDATA%\\Google\\Chrome\\Application\\chrome.exe" set "CHROME_FOUND=1"
if not defined CHROME_FOUND (
    echo Chrome was not found in its standard Windows installation locations.
    exit /b 1
)

echo Checking QA Training App at "%QA_BASE_URL%"...
where curl.exe >nul 2>&1
if errorlevel 1 (
    echo curl.exe was not found on PATH.
    exit /b 1
)
set "QA_BASE_URL_CHECK=%QA_BASE_URL%"
if "%QA_BASE_URL_CHECK:~-1%"=="/" set "QA_BASE_URL_CHECK=%QA_BASE_URL_CHECK:~0,-1%"
curl.exe --fail --silent --show-error --output NUL --max-time 10 "%QA_BASE_URL_CHECK%/api/health"
if errorlevel 1 (
    echo The QA Training App did not respond successfully. Start it manually and retry.
    exit /b 1
)

echo Environment validation passed.
'''
            }
        }

        stage('Maven Test Compilation') {
            steps {
                bat 'mvn -B -f automation\\pom.xml test-compile'
            }
        }

        stage('Safe Cucumber Test Execution') {
            steps {
                catchError(
                    buildResult: 'FAILURE',
                    stageResult: 'FAILURE',
                    catchInterruptions: false,
                    message: 'Safe Cucumber test execution failed; continuing to report publishing.'
                ) {
                    bat 'mvn -f automation\\pom.xml test "-Dcucumber.filter.tags=@225081H and not @seeded and not @writes"'
                }
            }
        }

        stage('Publish Test Reports') {
            steps {
                junit(
                    testResults: 'automation/target/cucumber-reports/cucumber.xml',
                    allowEmptyResults: true
                )
                publishHTML(target: [
                    allowMissing: true,
                    alwaysLinkToLastBuild: true,
                    keepAll: true,
                    reportDir: 'automation/target/cucumber-reports',
                    reportFiles: 'cucumber.html',
                    reportName: 'Cucumber HTML Report'
                ])
            }
        }
    }

    post {
        always {
            archiveArtifacts(
                artifacts: 'automation/target/cucumber-reports/cucumber.html,automation/target/cucumber-reports/cucumber.json,automation/target/cucumber-reports/cucumber.xml,automation/target/surefire-reports/TEST-*.xml',
                allowEmptyArchive: true
            )
        }
    }
}
