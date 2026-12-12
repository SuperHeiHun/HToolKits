param(
    [string]$JavaHome = 'C:\Program Files\Java\zulu21.50.19-ca-jdk21.0.11-win_x64',
    [string[]]$Tasks = @('assemble')
)

$ErrorActionPreference = 'Stop'
if (-not (Test-Path (Join-Path $JavaHome 'bin\java.exe'))) {
    throw 'Java 21 was not found. Pass -JavaHome with your JDK 21 path.'
}
$oldJavaHome = $env:JAVA_HOME
$oldPath = $env:PATH
$oldJavaOptions = $env:JAVA_TOOL_OPTIONS
try {
    $env:JAVA_HOME = $JavaHome
    $env:PATH = (Join-Path $JavaHome 'bin') + ';' + $oldPath
    # NeoForm may download files from child JVMs, not only the Gradle daemon.
    $env:JAVA_TOOL_OPTIONS = ($oldJavaOptions + ' -Dhttp.proxyHost=127.0.0.1 -Dhttp.proxyPort=9090' +
        ' -Dhttps.proxyHost=127.0.0.1 -Dhttps.proxyPort=9090').Trim()
    Push-Location $PSScriptRoot
    try {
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
    $env:JAVA_TOOL_OPTIONS = $oldJavaOptions
}
