$ErrorActionPreference = "Stop"
Set-Location -LiteralPath $PSScriptRoot

$envFile = Join-Path $PSScriptRoot ".env"
if (Test-Path -LiteralPath $envFile) {
    Get-Content -LiteralPath $envFile | ForEach-Object {
        $line = $_.Trim()
        if ($line -and -not $line.StartsWith("#") -and $line -match "^(?<key>[A-Za-z_][A-Za-z0-9_]*)=(?<value>.*)$") {
            $value = $Matches.value.Trim().Trim('"').Trim("'")
            [Environment]::SetEnvironmentVariable($Matches.key, $value, "Process")
        }
    }
}

python -m uvicorn app.asgi:app --host 127.0.0.1 --port 8080
