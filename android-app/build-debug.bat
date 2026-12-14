@echo off
set JAVA_HOME=D:\Android\jdk-17.0.2
set ANDROID_HOME=D:\Android\Sdk
set GRADLE_USER_HOME=D:\.gradle
set PATH=D:\Android\jdk-17.0.2\bin;%PATH%
cd /d D:\orca\workspaces\image_zip_app\dev\android-app
call D:\orca\workspaces\image_zip_app\dev\android-app\gradlew.bat assembleDebug assembleRelease
