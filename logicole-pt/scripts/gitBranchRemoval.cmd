@ECHO off

echo.
echo Branch removal started....
echo.

set branchName=%1

if defined branchName (

    echo Branch to be removed: %branchName%
	echo.
    
	rem echo Archiving or tagging
	rem git tag archive/%branchName% %branchName%
	
    echo Removing locally
    git branch %branchName% -D
    echo.
	
    echo Removing remotely
    git push origin --delete %branchName% --no-verify
    echo.
	
    echo Pruning tree
    git fetch --prune origin
    echo.
	
    goto exit

) else (

    echo Branch not provided
    goto exit

)

echo.
echo Branch removal completed.
echo.

@EXIT
