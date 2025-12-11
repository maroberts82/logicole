echo off

set leave=%1
set startDir=%cd%

%@Try%
  cd C:\Workspace\Servers\lc-wildfly\bin\
  cmd /c jboss-cli.bat --connect command=:shutdown
  timeout /t 4 /nobreak > NUL
  cd %startDir%
  echo Wildfly stopped...
%@EndTry%
:@Catch
  REM Exception trying to stoping Wildfly!  Maybe it's already shutdown.... 
:@EndCatch

%@Try%
   cmd /c "C:\workspace\logicole-bt\scripts\run\nginx-all-instances-stop.bat"
   timeout /t 1 /nobreak > NUL
   cd %startDir%
   echo NGINX stopped...
%@EndTry%
:@Catch
  REM Exception trying to stop NGINX!  Check taskmanager to make sure its shutdown. 
:@EndCatch

%@Try%
  cmd /c taskkill /f /im mongod.exe
  timeout /t 1 /nobreak > NUL
  echo MongoDB 2.0 stopped...
%@EndTry%
:@Catch
  REM Exception trying to stop mongo 2.0!  Maybe it's already shutdown.... 
:@EndCatch

cd %startDir%
echo Shutdown complete
echo.

if NOT DEFINED leave exit
