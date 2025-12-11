echo off

set svr=%1
echo Input value %svr%

if /I %svr%=="gateway" (
    echo Running unit tests for Gateway
    mvn -T 2 verify -Punit-tests -pl Gateway -am
) else (
    echo Running unit tests for %svr%
    mvn -T 2 verify -Punit-tests -pl Microservices\Servers\%svr% -am
)

