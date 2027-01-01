# Jenkins Setup Guide (Windows)

This guide configures Jenkins to compile and run the safe Cucumber subset in
this repository. Jenkins does **not** start or stop the QA Training App, and
the pipeline does not create, reset, or modify a MySQL database.

## 1. Prepare the Windows Jenkins agent

The Jenkins build agent must run on Windows and be able to access:

- Java JDK 21
- Apache Maven
- Google Chrome
- `curl.exe` (included with current Windows versions)
- The repository's Git remote

Make sure `java`, `mvn`, `curl.exe`, and Chrome are available to the Windows
account running the Jenkins agent. A Jenkins Windows service may run as a
different account than your interactive login; update that account's PATH or
machine PATH as needed, then restart the Jenkins service.

## 2. Install Jenkins plugins

In **Manage Jenkins > Plugins**, install or verify:

- **Pipeline** (Pipeline job support)
- **Git** (source checkout)
- **JUnit** (test result publication; commonly installed with the suggested
  plugins)
- **HTML Publisher** (the `publishHTML` Pipeline step)

Restart Jenkins if the Plugin Manager requests it.

## 3. Create a Pipeline job

1. Select **New Item**, enter a job name, choose **Pipeline**, and select **OK**.
2. In the Pipeline section, choose **Pipeline script from SCM**.
3. Select **Git**, enter the repository URL, and configure Jenkins credentials
   in the SCM section if the repository is private. Do not put credentials in
   the Jenkinsfile.
4. Set the branch to `*/feature/jenkins-cicd` for this branch, or configure a
   Multibranch Pipeline to discover branches automatically.
5. Set **Script Path** to `Jenkinsfile`, then save the job.

The job must run on a Windows executor because the pipeline uses Jenkins's
`bat` step.

## 4. Start the app and run a build

Before building, start the QA Training App yourself and confirm it is reachable
from the Jenkins agent. The pipeline does not start it. On the first build,
leave the `QA_BASE_URL` parameter at `http://localhost:8080` if the app is
running on the same machine. If it is hosted elsewhere, supply an address
reachable from the agent.

Select **Build with Parameters**, check the app URL, and start the build. The
pipeline validates Java, Maven, Chrome, and app reachability; compiles test
sources; then runs only:

```text
mvn -f automation/pom.xml test "-Dcucumber.filter.tags=@225081H and not @seeded and not @writes"
```

Do not change the filter to run the full suite against a personal or shared
database. Some other scenarios require particular database contents, and
write-tagged scenarios may change application data. A broader run needs a
separately prepared test environment and explicit review first.

## 5. View results

The **Cucumber HTML Report** link is published on the build page. Cucumber's
HTML, JSON, and XML reports, along with Surefire XML if present, are also
archived as build artifacts. The Cucumber JUnit XML is published in Jenkins's
test results view.

Report publishing runs after a test failure. If tests did not start or Maven
failed before Cucumber could write reports, Jenkins may have no Cucumber
reports to display; inspect the console output for the earlier failure.

## Troubleshooting

- **Java or Maven not found, or Maven uses another Java version:** ensure the
  Jenkins agent account can see the installed tools on PATH, set `JAVA_HOME`
  to JDK 21, and restart the agent/service.
- **Chrome not found:** install Chrome for the agent machine/account in a
  standard Windows location.
- **App check failed:** start the app manually and confirm that the Jenkins
  agent can reach the configured `QA_BASE_URL`.
- **HTML report step unavailable:** install/enable the HTML Publisher plugin.
- **Tests fail despite the app responding:** inspect the Cucumber report and
  console log; the pipeline deliberately does not seed or alter the database.
