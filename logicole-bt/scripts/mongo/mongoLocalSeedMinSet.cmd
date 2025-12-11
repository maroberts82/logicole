:: ==========================================================================================================================
:: Name:     mongoLocalSeedMinSet.cmd
::
:: Purpose:  Provide a way to launch mongoLocalSeedMinSet.sh with default params via windows command line
:: ==========================================================================================================================

@ECHO off

echo.
echo.
echo ===================================================================================================
echo mongoLocalSeedMinSet.cmd script initiated %date% %time% by user %username%
echo.
echo Opening new GitBash window and running mongoLocalSeedMinSet.sh...

cmd.exe /c "C:\Program Files\Git\git-bash.exe" mongoLocalSeedMinSet.sh

echo.
echo All done. EAT YOUR OATMEAL.
