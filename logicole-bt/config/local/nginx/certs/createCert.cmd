@echo off
SET keystore=nginx_keystore.jks
SET password=changeit
SET alias=nginx-server
SET PATH=%PATH%;%JAVA_HOME%\bin

del nginx_keystore.jks nginx-server.crt nginx-server.key nginx-server.p12 nginx-server.pem

echo.
echo Creating keystore
keytool -genkeypair  -keyalg RSA -validity 360 -keysize 2048 -alias %alias% -keystore %keystore% -storepass %password% -keypass %password% -dname "CN=localhost, OU=JMLFDC, OU=USA, O=DMLES, O=development, L=Frederick, S=MD, C=CA" 

echo.
echo Importing Root certs....
keytool -importcert -v -trustcacerts -alias DOD_ROOT_CA_1 -file .\RootCerts\JMLFDC-Root-CA-1.cer -keystore %keystore% -storepass %password%  -trustcacerts  -noprompt
keytool -importcert -v -trustcacerts -alias DOD_ROOT_CA_2 -file .\RootCerts\DOD-Root-CA-2.cer -keystore %keystore% -storepass %password% -trustcacerts  -noprompt
keytool -importcert -v -trustcacerts -alias DOD_ROOT_CA_3 -file .\RootCerts\DOD-Root-CA-3.cer -keystore %keystore% -storepass %password%   -trustcacerts  -noprompt
keytool -importcert -v -trustcacerts -alias DOD_ROOT_CA_4 -file .\RootCerts\DOD-Root-CA-4.cer -keystore %keystore% -storepass %password%  -trustcacerts  -noprompt

echo.
echo Exporting certs
keytool -exportcert -rfc -alias %alias% -file  %alias%.crt -keystore %keystore% -storepass %password%  -noprompt

echo.
echo Convert the ".jks" file to ".p12" (PKCS12 key store format):
echo Enter the Password: %password%
keytool -importkeystore -srckeystore %keystore% -destkeystore %alias%.p12 -storepass %password%  -keypass %password%   -deststoretype PKCS12


echo.
echo Extract pem (certificate) from ".p12" keysotre file:
"C:\Program Files\Git\mingw64\bin\openssl.exe"  pkcs12 -nokeys -in %alias%.p12 -out %alias%.pem -passin pass:%password%

echo.
echo Extract unencrypted key file from ".p12" keysotre file:
"C:\Program Files\Git\mingw64\bin\openssl.exe" pkcs12 -nocerts -nodes -in %alias%.p12 -out %alias%.key -passin pass:%password%