%@Try%
   start "MongoDB" cmd /k mongod.exe --dbpath c:\workspace\databases\mongodb-2-0\Data --bind_ip localhost

   timeout /t 1 /nobreak > NUL
   echo MongoDB started...
%@EndTry%
:@Catch
  REM Exception trying to start MongoDB.  Maybe it's already started....
:@EndCatch