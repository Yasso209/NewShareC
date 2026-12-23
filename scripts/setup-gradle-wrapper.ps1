$ErrorActionPreference = "Stop"

$GradleVersion = "9.6.0"
$ToolsRoot = Join-Path $env:LOCALAPPDATA "NewShareC\tools"
$InstallDir = Join-Path $ToolsRoot "gradle-$GradleVersion"
$ZipPath = Join-Path $ToolsRoot "gradle-$GradleVersion-bin.zip"
$DistributionUrl = "https://services.gradle.org/distributions/gradle-$GradleVersion-bin.zip"
$ChecksumUrl = "$DistributionUrl.sha256"

New-Item -ItemType Directory -Force -Path $ToolsRoot | Out-Null
if (-not (Test-Path (Join-Path $InstallDir "bin\gradle.bat"))) {
    Write-Host "Downloading official Gradle $GradleVersion distribution..."
    Invoke-WebRequest -Uri $DistributionUrl -OutFile $ZipPath
    $Expected = ((Invoke-WebRequest -Uri $ChecksumUrl).Content -split "\s+")[0].Trim().ToLowerInvariant()
    $Actual = (Get-FileHash -Path $ZipPath -Algorithm SHA256).Hash.ToLowerInvariant()
    if ($Expected -ne $Actual) {
        Remove-Item $ZipPath -Force
        throw "Gradle archive checksum mismatch. Download removed."
    }
    Expand-Archive -Path $ZipPath -DestinationPath $ToolsRoot -Force
    Remove-Item $ZipPath -Force
}
$Gradle = Join-Path $InstallDir "bin\gradle.bat"
& $Gradle wrapper --gradle-version $GradleVersion --distribution-type bin
if ($LASTEXITCODE -ne 0) { throw "Gradle wrapper generation failed." }
Write-Host "Gradle wrapper generated. Open the project in Android Studio and sync Gradle."
