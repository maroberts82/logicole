echo off

set currdir=%cd%

set logicoleBtDir="c:\workspace\logicole-bt"
set wildflyVer=WildFly14.0.1
set wildflySourceDir="c:\workspace\servers\%wildflyVer%"
set nginxVer=nginx-1.19.6
set nginxZip=%nginxVer%.zip
set nginxSourceZip="c:\workspace\servers\%nginxZip%"
set nginxShareZip="\\jwsrv110\public\Software Engineering\Downloads\NGinx\%nginxZip%"
set nginxSourceDir="c:\workspace\servers\%nginxVer%"
set m2Directory="%USERPROFILE%\.m2"

echo ************************************************************
echo *
echo * This script assumes logicole-bt was cloned to "%logicoleBtDir%"
echo *
echo * This script assumes %wildflyVer% has be installed from the Software Center
echo * and has been dropped here: "c:\workspace\servers\"
echo * 
echo * This script also reloads nginx and clears out any existing wilfly deployments.
echo * 
echo * Please cancel, fix, and rerun if this is not the case
echo *
echo ************************************************************

echo logicoleBtDir ......%logicoleBtDir%
echo wildflyVer .........%wildflyVer%
echo wildflySourceDir ...%wildflySourceDir%
echo nginxZip ...........%nginxZip%
echo nginxSourceZip .....%nginxSourceZip%
echo nginxShareZip ......%nginxShareZip%
echo nginxSourceDir .....%nginxSourceDir%
echo m2Directory ........%m2Directory%

pause

cd c:\workspace\
if not exist servers (
    mkdir servers
)

cd c:\workspace\
if not exist servers (
    mkdir servers
)

cd servers

echo Checking for nginx zip
if exist %nginxShareZip% (
    echo Getting nginx from share drive
    copy %nginxShareZip% .
    unzip %nginxZip%
    del -f %nginxZip%
) else (
	echo Cannot reach share drive! 
	echo Manually copy from %nginxShareZip% to 'c:\workspace\servers\' 
	echo And extract to %nginxZip%
)

echo Creating lc-nginx
xcopy /eiqy %nginxSourceDir% lc-nginx
	
copy /y %logicoleBtDir%\config\local\nginx\nginx.conf lc-nginx\conf
xcopy /eiqy %logicoleBtDir%\config\local\nginx\certs lc-nginx\conf\certs	


if exist %wildflySourceDir% (
    echo Using existing Software Center WildFly installation
) else (
    echo Wildfly is not configured
    echo Please install wildfly from Software Center
    echo If it is not in your list see the Catalog link below the search box
    goto end
)


echo Creating lc-wildfly
xcopy /eiqy %wildflySourceDir% lc-wildfly
xcopy /eiqy %logicoleBtDir%\config\local\wildfly\conf lc-wildfly\modules\conf
copy /Y %logicoleBtDir%\config\local\wildfly\standalone-full.xml lc-wildfly\standalone\configuration
copy %logicoleBtDir%\config\local\wildfly\standalone.conf.bat lc-wildfly\bin
copy %logicoleBtDir%\config\local\wildfly\standalone.bat lc-wildfly\bin

if not exist lc-wildfly\modules\certs (
    mkdir lc-wildfly\certs
)
xcopy /eiqy %logicoleBtDir%\config\local\wildfly\certs lc-wildfly\certs

if not exist lc-wildfly\modules\com (
    mkdir lc-wildfly\modules\com
)
xcopy /eiqy %logicoleBtDir%\config\local\wildfly\modules\com lc-wildfly\modules\com

if not exist lc-wildfly\keyfiles (
    mkdir lc-wildfly\keyfiles
)
xcopy /eiqy %logicoleBtDir%\config\local\wildfly\keyfiles lc-wildfly\keyfiles

if exist %m2Directory% (
	xcopy /eiqy %logicoleBtDir%\config\local\m2\settings.xml %m2Directory%
) else (
	echo Maven is not configured
	echo Expecting .m2 directory at the following location:
	echo %m2Directory%
	goto end
)

cd ..
rem move up to workspace

if not exist databases (
    mkdir databases
)

cd databases
echo checking for databases in %cd%

if not exist "mongodb-2-0" (
       echo Creating Mongo 2.0
       mkdir mongodb-2-0\data
       mkdir mongodb-2-0\data\temp
)

:end
cd %currdir%
echo ----------------------------------
echo Setup Complete
echo ----------------------------------
echo.
echo See the LogiCole Startup confluence page to complete the startup
echo https://cicd.jmlfdc.mil/confluence/display/DSE/Startup
echo.
echo Gitty Up.  
echo.
pause
