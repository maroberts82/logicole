echo off

set svr=%1

echo deploying module = "%svr%"

if /I %svr%==gateway (
    mvn -T 2C package -pl Gateway -am wildfly:deploy -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true
) else (
    mvn -T 2C package -pl Microservices\Servers\%1 -am wildfly:deploy -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true
)
