echo off

echo.
echo.
echo.
echo =========================================================================
echo Startup of Elasticsearch and Kibana
echo.
echo Ensure you have installed and set up according to Confluence instructions
echo =========================================================================

echo.
start "elasticsearch" cmd /k elasticsearch
echo ...Elasticsearch started in separate command window
echo.

echo.
echo ...Giving Elasticsearch a chance to startup before starting Kibana...
timeout 10

echo.
start "kibana" cmd /k kibana
echo ...Kibana started in separate command window
echo.

echo.
echo Test via browser as follows:
echo .... http://localhost:9200 for Elasticsearch
echo .... http://localhost:5601 for Kibana

echo.
echo If errors encountered, ensure that:
echo   * These utils were not already running
echo   * They are both included in your path...see Confluence instructions for running Elasticsearch and Confluence locally
echo.
echo.
