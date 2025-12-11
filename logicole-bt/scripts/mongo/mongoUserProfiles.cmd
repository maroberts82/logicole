:: ========================================================================================================================================================================
:: Name:    UserProfiles.cmd
:: Author:  DML-ES Software Team
:: Purpose: Runs SingleProfile.js or MultiProfiles.js to create and/or update user profiles in Mongo database
::     
:: ========================================================================================================================================================================

@ECHO OFF
title User Profiles script
SET TempFile=temp.json
SET scriptsPath=scripts
:: Create temp file
IF NOT EXIST %TempFile% (
  type nul > %TempFile%
)

:MainMenu
	CLS
	ECHO.
	ECHO ======================================
	ECHO.      User Profile : Main Menu
	ECHO ======================================
	ECHO Choose one of the following options:
	ECHO.
	ECHO 1. Single Insert User Profile
	ECHO 2. Multi-Insert User Profiles
	ECHO 3. Exit
	ECHO.

	CHOICE /N /C:123 /M "Enter your choice [1, 2 or 3]:"%1
	IF ERRORLEVEL 3 GOTO Exit
	IF ERRORLEVEL 2 GOTO MultiProfiles
	IF ERRORLEVEL 1 GOTO SingleProfileMenu
	ELSE GOTO Exit

:SingleProfileMenu
	SET firstName=
	SET lastName=
	SET email=
	SET pki=
	SET isValidEmail=

	ECHO.
	ECHO Single profile. Please complete the following information below:
	:EnterFirstName
		SET /p firstName="Enter First Name: "
		IF "%firstName%" == "" (
			ECHO Invalid Entry. You must enter a First Name.
			ECHO.
			GOTO EnterFirstName
		)
	:EnterLastName
		SET /p lastName="Enter Last Name: "
		IF "%lastName%" == "" (
			ECHO Invalid Entry. You must enter a Last Name.
			ECHO.
			GOTO EnterLastName
		)
	:EnterEmail
		SET /p email="Enter Email: "
		IF "%email%" == "" (
			ECHO Invalid Entry. You must enter a Email Address.
			ECHO.
			GOTO EnterEmail
		)
		IF /i "%email:@=%" == "%email%" SET isValidEmail=false
		IF /i "%email:.=%" == "%email%" SET isValidEmail=false
		IF "%isValidEmail%" == "false" (
			ECHO Invalid email address. You must enter a valid Email Address.
			SET email=
			SET isValidEmail=
			ECHO.
			GOTO EnterEmail
		)
	:EnterPKI
		SET /p pki="Enter PKI: "
		IF "%pki%" == "" (
			ECHO Invalid Entry. You must enter a PKI.
			ECHO.
			GOTO EnterPKI
		)
	ECHO.
	ECHO You have entered:
	ECHO - First Name: %firstName%
	ECHO - Last Name: %lastName%
	ECHO - Email: %email%
	ECHO - PKI: %pki%
	CHOICE /N /C:yn /M "Is this correct [y/n]?"
	IF ERRORLEVEL 2 GOTO SingleProfileMenu
	IF ERRORLEVEL 1 GOTO SingleProfile
	ELSE GOTO Exit

:SingleProfile
	ECHO [{"firstName":"%firstName%","lastName":"%lastName%","email":"%email%","pkiDn":"%pki%"}]> %TempFile%
	:: ============================================================================
	::  Single-Insert Profile
	:: ============================================================================
	SET srcConnectionString=localhost:27017
	SET srcDatabase=LogiColeDB
	SET JSFile=%scriptsPath%\SingleProfile.js
	ECHO.
	mongo mongodb://%srcConnectionString%/%srcDatabase% %JSFile%
	
	SET /p =Press ENTER key to continue...
	GOTO MainMenu

:MultiProfiles
	ECHO.
	ECHO Running Multi-Insert profiles
	:: ============================================================================
	::  Multi-Insert Profile
	:: ============================================================================
	SET srcConnectionString=localhost:27017
	SET srcDatabase=LogiColeDB
	SET JSFile=%scriptsPath%\MultiProfiles.js
	ECHO.
	mongo mongodb://%srcConnectionString%/%srcDatabase% %JSFile%
	
	SET /p =Press ENTER key to continue...
	GOTO MainMenu

:Exit
	:: ============================================================================
	::  Exit
	:: ============================================================================
	:: Delete temp file
	IF EXIST %TempFile% (
	  DEL %TempFile%
	)

	ECHO.
	ECHO Goodbye
	GOTO End

:End
