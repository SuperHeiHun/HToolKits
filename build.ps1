param(
    [ValidateSet('forge-1.12.2', 'forge-1.20.1', 'neoforge-1.21.1', 'all')]
    [string]$Target = 'forge-1.20.1',
    [string]$JavaHome,
    [string[]]$Tasks
)

$ErrorActionPreference = 'Stop'
if ($Target -eq 'all' -and -not [string]::IsNullOrWhiteSpace($JavaHome)) {
    throw 'Each target needs a different JDK. Use -JavaHome with a single -Target.'
}

$selectedTargets = if ($Target -eq 'all') {
    @('forge-1.12.2', 'forge-1.20.1', 'neoforge-1.21.1')
} else {
    @($Target)
}

foreach ($selectedTarget in $selectedTargets) {
    $arguments = @{}
    if (-not [string]::IsNullOrWhiteSpace($JavaHome)) {
        $arguments.JavaHome = $JavaHome
    }
    if ($PSBoundParameters.ContainsKey('Tasks')) {
        $arguments.Tasks = $Tasks
    }
    & (Join-Path $PSScriptRoot "targets\$selectedTarget\build.ps1") @arguments
}
