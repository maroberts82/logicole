echo off

set svr=%1

echo deploying module = "%svr%"

cd ..\..

if /I %svr%==gateway (
    call mvn -T 2C clean package -pl Gateway -am wildfly:deploy -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true
) else (
    call mvn -T 2C clean package -pl Microservices\Servers\%1,Gateway -am wildfly:deploy -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true
)

cd scripts\deploy\
