$ErrorActionPreference = "Stop"

Write-Output "Compiling and packaging PrepAI JAR..."
& .\mvnw.cmd clean package dependency:copy-dependencies -DoutputDirectory=target/package-input -DskipTests

Write-Output "Copying main application JAR to package input..."
Copy-Item "target/prepai-1.0.0.jar" "target/package-input/"

if (Test-Path "dist") {
    Remove-Item "dist" -Recurse -Force
}

Write-Output "Running jpackage to create standalone app-image..."
jpackage --type app-image `
    --input "target/package-input" `
    --main-jar "prepai-1.0.0.jar" `
    --main-class "com.prepai.PrepAIApp" `
    --dest "dist" `
    --name "PrepAI"

Write-Output "jpackage packaging successful: dist\PrepAI\PrepAI.exe"

