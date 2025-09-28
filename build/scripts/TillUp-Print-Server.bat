@rem
@rem Copyright 2015 the original author or authors.
@rem
@rem Licensed under the Apache License, Version 2.0 (the "License");
@rem you may not use this file except in compliance with the License.
@rem You may obtain a copy of the License at
@rem
@rem      https://www.apache.org/licenses/LICENSE-2.0
@rem
@rem Unless required by applicable law or agreed to in writing, software
@rem distributed under the License is distributed on an "AS IS" BASIS,
@rem WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
@rem See the License for the specific language governing permissions and
@rem limitations under the License.
@rem

@if "%DEBUG%"=="" @echo off
@rem ##########################################################################
@rem
@rem  TillUp-Print-Server startup script for Windows
@rem
@rem ##########################################################################

@rem Set local scope for the variables with windows NT shell
if "%OS%"=="Windows_NT" setlocal

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.
@rem This is normally unused
set APP_BASE_NAME=%~n0
set APP_HOME=%DIRNAME%..

@rem Resolve any "." and ".." in APP_HOME to make it shorter.
for %%i in ("%APP_HOME%") do set APP_HOME=%%~fi

@rem Add default JVM options here. You can also use JAVA_OPTS and TILL_UP_PRINT_SERVER_OPTS to pass JVM options to this script.
set DEFAULT_JVM_OPTS=

@rem Find java.exe
if defined JAVA_HOME goto findJavaFromJavaHome

set JAVA_EXE=java.exe
%JAVA_EXE% -version >NUL 2>&1
if %ERRORLEVEL% equ 0 goto execute

echo.
echo ERROR: JAVA_HOME is not set and no 'java' command could be found in your PATH.
echo.
echo Please set the JAVA_HOME variable in your environment to match the
echo location of your Java installation.

goto fail

:findJavaFromJavaHome
set JAVA_HOME=%JAVA_HOME:"=%
set JAVA_EXE=%JAVA_HOME%/bin/java.exe

if exist "%JAVA_EXE%" goto execute

echo.
echo ERROR: JAVA_HOME is set to an invalid directory: %JAVA_HOME%
echo.
echo Please set the JAVA_HOME variable in your environment to match the
echo location of your Java installation.

goto fail

:execute
@rem Setup the command line

set CLASSPATH=%APP_HOME%\lib\TillUp-Print-Server-1.0.0.jar;%APP_HOME%\lib\firebase-firestore-24.9.1.aar;%APP_HOME%\lib\firebase-common-ktx-20.4.2.aar;%APP_HOME%\lib\firebase-common-20.4.2.aar;%APP_HOME%\lib\firebase-components-17.1.5.aar;%APP_HOME%\lib\firebase-appcheck-interop-17.0.0.aar;%APP_HOME%\lib\firebase-database-collection-18.0.1.aar;%APP_HOME%\lib\play-services-base-18.0.1.aar;%APP_HOME%\lib\firebase-auth-interop-19.0.2.aar;%APP_HOME%\lib\kotlinx-coroutines-core-jvm-1.7.3.jar;%APP_HOME%\lib\kotlinx-coroutines-play-services-1.7.3.jar;%APP_HOME%\lib\play-services-tasks-18.0.2.aar;%APP_HOME%\lib\play-services-basement-18.1.0.aar;%APP_HOME%\lib\fragment-1.0.0.aar;%APP_HOME%\lib\legacy-support-core-ui-1.0.0.aar;%APP_HOME%\lib\legacy-support-core-utils-1.0.0.aar;%APP_HOME%\lib\loader-1.0.0.aar;%APP_HOME%\lib\viewpager-1.0.0.aar;%APP_HOME%\lib\coordinatorlayout-1.0.0.aar;%APP_HOME%\lib\drawerlayout-1.0.0.aar;%APP_HOME%\lib\slidingpanelayout-1.0.0.aar;%APP_HOME%\lib\customview-1.0.0.aar;%APP_HOME%\lib\swiperefreshlayout-1.0.0.aar;%APP_HOME%\lib\asynclayoutinflater-1.0.0.aar;%APP_HOME%\lib\core-1.2.0.aar;%APP_HOME%\lib\versionedparcelable-1.1.0.aar;%APP_HOME%\lib\collection-1.0.0.jar;%APP_HOME%\lib\concurrent-futures-1.1.0.jar;%APP_HOME%\lib\lifecycle-runtime-2.0.0.aar;%APP_HOME%\lib\lifecycle-viewmodel-2.0.0.aar;%APP_HOME%\lib\lifecycle-livedata-2.0.0.aar;%APP_HOME%\lib\lifecycle-livedata-core-2.0.0.aar;%APP_HOME%\lib\lifecycle-common-2.0.0.jar;%APP_HOME%\lib\core-runtime-2.0.0.aar;%APP_HOME%\lib\core-common-2.0.0.jar;%APP_HOME%\lib\interpolator-1.0.0.aar;%APP_HOME%\lib\cursoradapter-1.0.0.aar;%APP_HOME%\lib\documentfile-1.0.0.aar;%APP_HOME%\lib\localbroadcastmanager-1.0.0.aar;%APP_HOME%\lib\print-1.0.0.aar;%APP_HOME%\lib\annotation-1.5.0.jar;%APP_HOME%\lib\kotlin-stdlib-jdk8-1.8.20.jar;%APP_HOME%\lib\kotlin-stdlib-jdk7-1.8.20.jar;%APP_HOME%\lib\kotlin-stdlib-1.9.20.jar;%APP_HOME%\lib\firebase-admin-9.2.0.jar;%APP_HOME%\lib\google-cloud-storage-2.22.4.jar;%APP_HOME%\lib\google-cloud-firestore-3.13.0.jar;%APP_HOME%\lib\google-api-client-gson-2.2.0.jar;%APP_HOME%\lib\google-api-client-2.2.0.jar;%APP_HOME%\lib\google-auth-library-oauth2-http-1.17.0.jar;%APP_HOME%\lib\google-oauth-client-1.34.1.jar;%APP_HOME%\lib\google-http-client-gson-1.43.1.jar;%APP_HOME%\lib\grpc-android-1.52.1.aar;%APP_HOME%\lib\grpc-okhttp-1.52.1.jar;%APP_HOME%\lib\grpc-core-1.55.1.jar;%APP_HOME%\lib\gson-2.10.1.jar;%APP_HOME%\lib\logback-classic-1.4.11.jar;%APP_HOME%\lib\slf4j-api-2.0.9.jar;%APP_HOME%\lib\annotations-23.0.0.jar;%APP_HOME%\lib\google-http-client-apache-v2-1.43.1.jar;%APP_HOME%\lib\google-http-client-1.43.1.jar;%APP_HOME%\lib\proto-google-cloud-firestore-bundle-v1-3.13.0.jar;%APP_HOME%\lib\api-common-2.12.0.jar;%APP_HOME%\lib\opencensus-contrib-http-util-0.31.1.jar;%APP_HOME%\lib\grpc-protobuf-lite-1.55.1.jar;%APP_HOME%\lib\grpc-stub-1.55.1.jar;%APP_HOME%\lib\grpc-api-1.55.1.jar;%APP_HOME%\lib\guava-31.1-jre.jar;%APP_HOME%\lib\netty-codec-http-4.1.94.Final.jar;%APP_HOME%\lib\netty-handler-4.1.94.Final.jar;%APP_HOME%\lib\netty-codec-4.1.94.Final.jar;%APP_HOME%\lib\netty-transport-native-unix-common-4.1.94.Final.jar;%APP_HOME%\lib\netty-transport-4.1.94.Final.jar;%APP_HOME%\lib\firebase-annotations-16.2.0.jar;%APP_HOME%\lib\protolite-well-known-types-18.0.0.aar;%APP_HOME%\lib\logback-core-1.4.11.jar;%APP_HOME%\lib\httpclient-4.5.14.jar;%APP_HOME%\lib\commons-codec-1.15.jar;%APP_HOME%\lib\httpcore-4.4.16.jar;%APP_HOME%\lib\proto-google-cloud-firestore-v1-3.13.0.jar;%APP_HOME%\lib\jsr305-3.0.2.jar;%APP_HOME%\lib\error_prone_annotations-2.18.0.jar;%APP_HOME%\lib\j2objc-annotations-1.3.jar;%APP_HOME%\lib\opencensus-api-0.31.1.jar;%APP_HOME%\lib\auto-value-annotations-1.10.1.jar;%APP_HOME%\lib\javax.annotation-api-1.3.2.jar;%APP_HOME%\lib\google-auth-library-credentials-1.17.0.jar;%APP_HOME%\lib\failureaccess-1.0.1.jar;%APP_HOME%\lib\listenablefuture-9999.0-empty-to-avoid-conflict-with-guava.jar;%APP_HOME%\lib\google-http-client-jackson2-1.43.1.jar;%APP_HOME%\lib\google-api-services-storage-v1-rev20230301-2.0.0.jar;%APP_HOME%\lib\google-cloud-core-2.19.0.jar;%APP_HOME%\lib\google-cloud-core-http-2.19.0.jar;%APP_HOME%\lib\google-http-client-appengine-1.43.1.jar;%APP_HOME%\lib\gax-httpjson-0.114.0.jar;%APP_HOME%\lib\google-cloud-core-grpc-2.19.0.jar;%APP_HOME%\lib\gax-2.29.0.jar;%APP_HOME%\lib\gax-grpc-2.29.0.jar;%APP_HOME%\lib\grpc-alts-1.55.1.jar;%APP_HOME%\lib\grpc-grpclb-1.55.1.jar;%APP_HOME%\lib\conscrypt-openjdk-uber-2.5.2.jar;%APP_HOME%\lib\grpc-auth-1.55.1.jar;%APP_HOME%\lib\grpc-protobuf-1.55.1.jar;%APP_HOME%\lib\grpc-context-1.55.1.jar;%APP_HOME%\lib\proto-google-iam-v1-1.15.0.jar;%APP_HOME%\lib\protobuf-java-3.23.2.jar;%APP_HOME%\lib\protobuf-java-util-3.23.2.jar;%APP_HOME%\lib\proto-google-common-protos-2.20.0.jar;%APP_HOME%\lib\threetenbp-1.6.8.jar;%APP_HOME%\lib\proto-google-cloud-storage-v2-2.22.4-alpha.jar;%APP_HOME%\lib\grpc-google-cloud-storage-v2-2.22.4-alpha.jar;%APP_HOME%\lib\gapic-google-cloud-storage-v2-2.22.4-alpha.jar;%APP_HOME%\lib\jackson-core-2.14.2.jar;%APP_HOME%\lib\grpc-netty-shaded-1.55.1.jar;%APP_HOME%\lib\perfmark-api-0.26.0.jar;%APP_HOME%\lib\annotations-4.1.1.4.jar;%APP_HOME%\lib\animal-sniffer-annotations-1.23.jar;%APP_HOME%\lib\grpc-googleapis-1.55.1.jar;%APP_HOME%\lib\checker-qual-3.32.0.jar;%APP_HOME%\lib\grpc-xds-1.55.1.jar;%APP_HOME%\lib\opencensus-proto-0.2.0.jar;%APP_HOME%\lib\grpc-services-1.55.1.jar;%APP_HOME%\lib\re2j-1.6.jar;%APP_HOME%\lib\grpc-rls-1.55.1.jar;%APP_HOME%\lib\commons-logging-1.2.jar;%APP_HOME%\lib\opencensus-contrib-grpc-util-0.31.1.jar;%APP_HOME%\lib\netty-buffer-4.1.94.Final.jar;%APP_HOME%\lib\netty-resolver-4.1.94.Final.jar;%APP_HOME%\lib\netty-common-4.1.94.Final.jar;%APP_HOME%\lib\okio-1.17.5.jar;%APP_HOME%\lib\javax.inject-1.jar;%APP_HOME%\lib\protobuf-javalite-3.22.3.jar


@rem Execute TillUp-Print-Server
"%JAVA_EXE%" %DEFAULT_JVM_OPTS% %JAVA_OPTS% %TILL_UP_PRINT_SERVER_OPTS%  -classpath "%CLASSPATH%" com.tillup.printserver.MainKt %*

:end
@rem End local scope for the variables with windows NT shell
if %ERRORLEVEL% equ 0 goto mainEnd

:fail
rem Set variable TILL_UP_PRINT_SERVER_EXIT_CONSOLE if you need the _script_ return code instead of
rem the _cmd.exe /c_ return code!
set EXIT_CODE=%ERRORLEVEL%
if %EXIT_CODE% equ 0 set EXIT_CODE=1
if not ""=="%TILL_UP_PRINT_SERVER_EXIT_CONSOLE%" exit %EXIT_CODE%
exit /b %EXIT_CODE%

:mainEnd
if "%OS%"=="Windows_NT" endlocal

:omega
