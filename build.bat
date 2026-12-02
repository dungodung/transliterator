@echo off
set BUILD_DIR=%TEMP%\transliterator
rem Ovde evtl. definisati lokacije ekst. biblioteka
rem set EXT_LIB=c:\projekti\src\libs
rem set EXT_LIB=d:\tmp
set DEBUG=true

set missing=

if "%ANT_HOME%"	== ""		set missing= ANT_HOME
if "%JAVA_HOME%" == ""		set missing=%missing% JAVA_HOME

if defined missing goto failed

if not exist %BUILD_DIR% mkdir %BUILD_DIR%

rem echo %ANT_HOME%
rem echo %JAVA_HOME%
rem echo %SRC_DIR%
rem echo %BUILD_DIR%

set CLASSPATH=%CLASSPATH%
set CLASSPATH=%CLASSPATH%;%ANT_HOME%\lib\ant.jar;%ANT_HOME%\lib\jaxp.jar;%ANT_HOME%\lib\crimson.jar;

rem %ANT_HOME%\bin\ant -buildfile build.xml -listener org.apache.tools.ant.XmlLogger -emacs -logfile build.log -DXmlLogger.file=buildlog.xml -Dlib.ext.dir=%EXT_LIB% -Dbuild.dir=%BUILD_DIR% -Ddebug=%DEBUG% -Djava.home=%JAVA_HOME% %1 %2 %3 %4 %5 %6 %7 %8
rem %JAVA_HOME%\bin\java -cp %CLASSPATH% org.apache.tools.ant.Main -buildfile build.xml -Dlib.ext.dir=%EXT_LIB% -Dbuild.dir=%BUILD_DIR% -Ddebug=%DEBUG% -Djava.home=%JAVA_HOME% %1 %2 %3 %4 %5 %6 %7 %8
rem %JAVA_HOME%\bin\java -cp %CLASSPATH% org.apache.tools.ant.Main -buildfile build.xml -logfile build.log -DXmlLogger.file=buildlog.xml -Dlib.ext.dir=%EXT_LIB% -Dbuild.dir=%BUILD_DIR% -Ddebug=%DEBUG% -Djava.home=%JAVA_HOME% %1 %2 %3 %4 %5 %6 %7 %8
rem %JAVA_HOME%\bin\java -cp %CLASSPATH% org.apache.tools.ant.Main -listener org.apache.tools.ant.NoBannerLogger -buildfile build.xml -Dlib.ext.dir=%EXT_LIB% -Dbuild.dir=%BUILD_DIR% -Ddebug=%DEBUG% -Djava.home=%JAVA_HOME% %1 %2 %3 %4 %5 %6 %7 %8

rem call %ANT_HOME%\bin\ant -buildfile build.xml -listener org.apache.tools.ant.XmlLogger -DNoBannerLogger.file=NoBanner.log -Dlib.ext.dir=%EXT_LIB% -Dbuild.dir=%BUILD_DIR% -Ddebug=%DEBUG% -Djava.home=%JAVA_HOME% %1 %2 %3 %4 %5 %6 %7 %8

call %ANT_HOME%\bin\ant -buildfile build.xml %1 %2 %3 %4 %5 %6 %7 %8

set CLASSPATH=%CLASSPATH%

goto end

:failed
echo globalne promenljive %missing% moraju biti definisane !
echo npr. set XYZ=c:\tmp
set missing=

:end
