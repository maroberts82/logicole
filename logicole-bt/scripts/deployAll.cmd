echo off

if exist deployGateway.cmd (
    cd ..
)

call scripts/deployMicroservices.cmd
call scripts/deployGateway.cmd



