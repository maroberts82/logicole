cd ..\..
call mvn -T 1C clean install -am wildfly:deploy -e -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true
cd scripts\deploy\