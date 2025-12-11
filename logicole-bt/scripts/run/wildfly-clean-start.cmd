echo off

set currdir=%cd%

set dirloc=C:\workspace\Servers\lc-wildfly

set JBOSS_HOME=%dirloc%

if not exist %dirloc% (
    echo %dirloc% does not exist
    pause
    goto exit
)

if exist %dirloc%\standalone\data (
    cd %dirloc%\standalone\data
    del *.* /s/f/q
    cd ..
    rmdir data /s/q
)


cd C:\workspace\Servers\lc-wildfly\standalone\configuration
copy C:\workspace\logicole-bt\config\local\wildfly\standalone-full.xml standalone-full.xml

cd C:\workspace\Servers\lc-wildfly
start "Wildfly" cmd /c bin\standalone.bat -c standalone-full.xml

:exit
cd %currdir%