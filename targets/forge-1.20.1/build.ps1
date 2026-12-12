param(
    [string]$JavaHome = $env:JAVA_HOME,
    [string[]]$Tasks = @('build')
)

$ErrorActionPreference = 'Stop'
if ([string]::IsNullOrWhiteSpace($JavaHome)) {
    $JavaHome = 'C:\Program Files\Java\zulu17.66.19-ca-jdk17.0.19-win_x64'
}
if (-not (Test-Path (Join-Path $JavaHome 'bin\java.exe'))) {
    throw 'Java 17 was not found. Set JAVA_HOME or pass -JavaHome with your JDK 17 path.'
}

$oldJavaHome = $env:JAVA_HOME
$oldPath = $env:PATH
try {
    $env:JAVA_HOME = $JavaHome
    $env:PATH = (Join-Path $JavaHome 'bin') + ';' + $oldPath
    Push-Location $PSScriptRoot
    try {
        # Explicit flags override proxy settings in GRADLE_USER_HOME/gradle.properties.
        & (Join-Path $PSScriptRoot '..\..\gradlew.bat') '-p' $PSScriptRoot `
            '-Dhttp.proxyHost=127.0.0.1' '-Dhttp.proxyPort=9090' `
            '-Dhttps.proxyHost=127.0.0.1' '-Dhttps.proxyPort=9090' `
            '--console=plain' @Tasks
        if ($LASTEXITCODE -ne 0) {
            throw "Gradle failed with exit code $LASTEXITCODE."
        }
    } finally {
        Pop-Location
    }
} finally {
    $env:JAVA_HOME = $oldJavaHome
    $env:PATH = $oldPath
}
