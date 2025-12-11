call mvn -T 2C install -pl !Gateway -am wildfly:deploy -Dmaven.wagon.http.ssl.insecure=true -Dmaven.wagon.http.ssl.allowall=true
