@ECHO off

echo.
echo Branch removal started....
echo.

set branchName=%1

if defined branchName (

    echo Branch to be removed: %branchName%
    
    echo Removing locally
    git branch %branchName% -D
    
    echo Removing remotely
    git push origin --delete %branchName% --no-verify
    
    echo Pruning tree
    git fetch --prune origin
    
    goto exit

) else (

    echo Branch not provided
    goto exit

)

echo.
echo Branch removal completed.
echo.

ECHO on
@EXIT /B 0
