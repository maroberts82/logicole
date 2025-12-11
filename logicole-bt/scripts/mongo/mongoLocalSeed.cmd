:: ==========================================================================================================================
:: Name:     mongoLocalSeed.cmd
::
:: Purpose:  Provide a way to launch mongoLocalSeed.sh with default params via windows command line
:: ==========================================================================================================================

@ECHO off

echo.
echo.
echo ===================================================================================================
echo mongoLocalSeed.cmd script initiated %date% %time% by user %username%
echo.
echo Opening new GitBash window and running mongoLocalSeed.sh...

cmd.exe /c "C:\Program Files\Git\git-bash.exe" mongoLocalSeed.sh

echo.
echo All done. EAT YOUR OATMEAL.
