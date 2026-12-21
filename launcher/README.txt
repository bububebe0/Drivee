Build with PowerShell 7, JDK 21, Android SDK 36.1 and build-tools 36.0.0. Set JAVA_HOME and ANDROID_HOME and run build.ps1. Assets are included. A separate local signing key is generated on first build. Keep local.p12 and local.secret private. A locally signed build will not update the distributed APK.
To test Android session logic using mocks, run TestSessions.ps1 with the JDK on PATH.
javac -encoding UTF-8 -d artBuild Art.java SkyPhase.java SkyPhaseTest.java Starlight.java StarlightTest.java Preview.java PreviewCaptions.java Motion.java MotionTest.java Speed.java SpeedTest.java Wave.java Track.java Transitions.java TransitionsTest.java AppOrder.java AppOrderTest.java Dock.java DockTest.java
java -cp artBuild local.sever.rio.StarlightTest
java -cp artBuild local.sever.rio.SkyPhaseTest
java -cp artBuild local.sever.rio.DockTest
java -cp artBuild local.sever.rio.AppOrderTest
java -cp artBuild local.sever.rio.TransitionsTest
java -cp artBuild local.sever.rio.MotionTest
java -cp artBuild local.sever.rio.SpeedTest
javac -encoding UTF-8 -d artBuild Wave.java Motion.java SkySchedule.java SkyScheduleTest.java
java -cp artBuild local.sever.rio.SkyScheduleTest
For artwork use Windows with Segoe UI. Run java -cp artBuild Art with the following argument sets in order: (no arguments), red, mint night, red night. Run java -cp artBuild Preview to render demos. Then compile AppsDemo.java and run AppsDemo from the build directory with a sibling ../../outputs folder for the grid demo.

Full dashboard demo (from this directory, with ../../outputs available)
javac -encoding UTF-8 -d artBuild Art.java SkyPhase.java Starlight.java Preview.java PreviewCaptions.java Motion.java Wave.java Track.java Transitions.java AppsDemo.java ScreenMovie.java
java "-Djava.awt.headless=true" -Xmx512m -cp artBuild ScreenMovie
