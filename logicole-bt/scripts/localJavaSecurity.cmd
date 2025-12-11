echo off

if /I "%1" == "" (
    echo Please provide the jkd directory - ie jdk1.8.0_181
) else (
    echo Running security copy from "C:\Program Files\Java\%1%\jre\lib\security"
    copy C:\workspace\logicole-bt\config\local\java\*.* "C:\Program Files\Java\%1%\jre\lib\security"
    copy C:\workspace\logicole-bt\config\local\java\*.* "C:\Program Files\Java\%1%\lib\security"
)
