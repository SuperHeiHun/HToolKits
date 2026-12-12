param(
    [string]$JavaHome = 'C:\Program Files\Java\zulu8.94.0.17-ca-jdk8.0.492-win_x64',
    [string[]]$Tasks = @('assemble')
)

$ErrorActionPreference = 'Stop'
if (-not (Test-Path (Join-Path $JavaHome 'bin\java.exe'))) {
    throw 'Java 8 was not found. Pass -JavaHome with your JDK 8 path.'
}

$oldJavaHome = $env:JAVA_HOME
$oldPath = $env:PATH
try {
    $env:JAVA_HOME = $JavaHome
    $env:PATH = (Join-Path $JavaHome 'bin') + ';' + $oldPath
    Push-Location $PSScriptRoot
    try {
        & .\gradlew.bat '-Dhttp.proxyHost=127.0.0.1' '-Dhttp.proxyPort=9090' `
            '-Dhttps.proxyHost=127.0.0.1' '-Dhttps.proxyPort=9090' '--console=plain' @Tasks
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
