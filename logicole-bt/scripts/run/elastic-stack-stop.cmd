echo off

echo.
echo.
echo.
echo =========================================================================
echo Shutdown of Elasticsearch and Kibana
echo =========================================================================

echo.
echo Stopping Kibana...
cmd /c taskkill /fi "WINDOWTITLE eq kibana - kibana"

timeout /t 2 > nul

echo.
echo  Stopping elasticsearch...
cmd /c taskkill /fi "WINDOWTITLE eq elasticsearch - elasticsearch"
echo.
echo.
