param(
    [switch]$Clean,
    [switch]$Offline,
    [ValidateSet("1.20.1", "1.21.1", "26.3", "26.4", "26.4.1", "all")]
    [string]$Minecraft = "1.21.1"
)
$ErrorActionPreference = "Stop"
$options = @("--minecraft", $Minecraft.ToLowerInvariant())
if ($Clean) { $options += "--clean" }
if ($Offline) { $options += "--offline" }
& python "$PSScriptRoot/prepare_release.py" --build @options
if ($LASTEXITCODE -ne 0) { throw "Build or verification failed ($LASTEXITCODE)." }
