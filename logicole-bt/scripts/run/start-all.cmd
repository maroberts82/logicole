set leave=%1
call nginx-stop.cmd
TIMEOUT /T 2
call nginx-start.cmd
start cmd /k mongo-start.cmd
start cmd /k wildfly-clean-start.cmd
TIMEOUT /T 2
cd ../deploy
start cmd /k deployAll.cmd

if NOT DEFINED leave exit
cd ..