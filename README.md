# Null Hell · Part 1

A local, single-player debugging game. Power on the monitor, read the production incident, preview a Java patch and try it. Three incidents cover a nullable name, an unexpected null in a stream and a missing Spring dependency. You can try again after any wrong answer.

This build uses hand-written patch choices and explanations. The server checks the selected option. It never compiles player input. The code editor and execution engine are future parts.

## Start in IntelliJ IDEA on Windows

1. Install a full JDK 21. Extract the ZIP, then use **File → Open** on the extracted **null-hell** folder containing **pom.xml**.
2. Under **File → Project Structure → Project**, select JDK 21. Let IntelliJ import the Maven project. Internet access is needed for the first dependency download.
3. Run the main method in **src/main/java/dev/nullhell/NullHellApplication.java**.
4. Open **http://127.0.0.1:8080/** and click **Power on** or the monitor. Rain audio is optional. Enable reduced motion in the operating system to skip the zoom.
5. Read the console, select a patch to preview the change, then click **Apply patch**. Use **Hint** if stuck. After the third incident you can view the report and play again.

No database, separate frontend server, Node.js or global Maven installation is required for the first run.

## Terminal alternative

Run from the directory containing pom.xml. Set JAVA_HOME to your JDK 21 directory. Check the Java version printed by Maven before starting.

~~~powershell
.\mvnw.cmd -v
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
~~~

On macOS or Linux use ./mvnw instead of .\mvnw.cmd. If needed, run chmod +x mvnw first. Stop with Ctrl+C. If port 8080 is taken, use the program argument --server.port=8081 in IntelliJ and visit port 8081.

## Keep progress with MongoDB

The default save slot lives in memory and resets when the server stops. Tabs and browsers on this computer share the same save. The app listens on the loopback interface for local play.

Start MongoDB Community Server locally. In IntelliJ, edit the application run configuration and add **--spring.profiles.active=mongo** under Program arguments. Alternatively, run this command from PowerShell.

~~~powershell
.\mvnw.cmd "-Dspring-boot.run.profiles=mongo" spring-boot:run
~~~

The default connection is mongodb://127.0.0.1:27017/null_hell with a three-second server selection timeout. Set the MONGODB_URI environment variable to override the URI, including a database name. Keep credentials out of source control. No seed script is needed. The first submitted patch creates the document with ID local in player_progress. Restart with the same profile and open the desk again to resume. Memory and MongoDB are separate save slots.

## Code map

| Location | Purpose |
| --- | --- |
| src/main/java/dev/nullhell/Campaign.java | Java source snippets, line numbers, choices and feedback |
| GameService.java | Checks answers, blocks skips and duplicate solves, counts attempts and advances the campaign |
| GameController.java | Spring MVC pages and form actions |
| Progress.java and the ProgressStore implementations | Save state and profile-specific storage |
| src/main/resources/templates | Thymeleaf room, incident desk, report and database error screen |
| src/main/resources/static | Bundled art, styles, fonts and browser interactions |
| src/test/java/dev/nullhell | Game rules and HTTP flow tests |

To add an incident, append an Incident in Campaign.java with three choices and one correct answer. The editable line and failure line are one-based and can differ. Update the campaign test, title screen instructions and report copy when extending the campaign.

## Credits

The room is an original AI-generated illustration for this game. The title and imp are SVG artwork. Silkscreen and IBM Plex Mono are bundled with their SIL Open Font License texts under static/fonts. The Maven Wrapper scripts come from Apache Maven Wrapper 3.3.4.
