@echo off
rem MUSE CyberLab - Gradle wrapper launcher (Windows).
rem Delegates to the wrapper jar, which downloads the pinned Gradle
rem distribution (see gradle\wrapper\gradle-wrapper.properties) on first use.
java -jar "%~dp0gradle\wrapper\gradle-wrapper.jar" %*
