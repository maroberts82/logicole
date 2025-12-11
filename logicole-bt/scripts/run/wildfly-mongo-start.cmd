TITLE Wildfly 2.0 Server

set dirloc=C:\workspace\Servers\lc-wildfly

set JBOSS_HOME=%dirloc%

start "MongoDB 2.0" cmd /c mongod.exe --dbpath c:\workspace\databases\mongodb-2-0\Data --bind_ip localhost

"C:\Workspace\Servers\lc-wildfly\bin\standalone.bat" -c standalone-full.xml


