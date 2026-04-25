@echo off
echo ======================================================================
echo GIT QUICK PUSH SCRIPT
echo ======================================================================

:: Show current status first so you know what you are committing
git status -s
echo.

:: Prompt to ask for the commit message (No spaces around the '='!)
set /p message="ENTER THE COMMIT MESSAGE: "

:: Check if message is empty or not
if "%message%"=="" goto EmptyError
        
:: Now add the changes
echo.
echo Adding files...
git add .

echo Commiting...
git commit -m "%message%"

echo Pushing to repository...
git push

echo.
echo Done!

:: Jump to the end so it doesn't accidentally run the error text
goto End

:EmptyError
echo.
echo Error: Commit message cannot be empty! Aborting!

:End 
