param(
    [Parameter(Mandatory = $true)]
    [string]$Branch
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
Set-Location $repoRoot

function Test-GitHasCommits {
    $previousPreference = $ErrorActionPreference
    $ErrorActionPreference = "SilentlyContinue"
    try {
        git rev-parse --verify HEAD *> $null
        return $LASTEXITCODE -eq 0
    } finally {
        $ErrorActionPreference = $previousPreference
    }
}

function Test-GitBranchExists {
    param([string]$BranchName)

    $previousPreference = $ErrorActionPreference
    $ErrorActionPreference = "SilentlyContinue"
    try {
        git show-ref --verify --quiet "refs/heads/$BranchName"
        return $LASTEXITCODE -eq 0
    } finally {
        $ErrorActionPreference = $previousPreference
    }
}

if ((Test-Path (Join-Path $repoRoot ".git")) -and (Test-GitHasCommits)) {
    if (Test-GitBranchExists -BranchName $Branch) {
        git diff main..$Branch
        exit 0
    }
}

$challengeDir = $Branch -replace "^pr/", "pr-" -replace "/", "-"
$overlayRoot = Join-Path (Join-Path $repoRoot "challenges") $challengeDir

if (-not (Test-Path $overlayRoot)) {
    Write-Error "Branch '$Branch' not found. Run .\scripts\setup-branches.ps1 first, or check the branch name."
}

Write-Host "# Diff preview for $Branch (overlay vs main working tree)" -ForegroundColor Cyan
Write-Host "# Run setup-branches.ps1 for real git diffs." -ForegroundColor DarkGray
Write-Host ""

$previousPreference = $ErrorActionPreference
$ErrorActionPreference = "SilentlyContinue"

Get-ChildItem -Path $overlayRoot -Recurse -File | ForEach-Object {
    $relative = $_.FullName.Substring($overlayRoot.Length + 1)
    $mainFile = Join-Path $repoRoot $relative
    Write-Host "=== $relative ===" -ForegroundColor Yellow

    if (Test-Path $mainFile) {
        git diff --no-index -- "$mainFile" "$($_.FullName)" 2>$null
        if ($LASTEXITCODE -gt 1) {
            $ErrorActionPreference = $previousPreference
            throw "git diff failed for $relative"
        }
    } else {
        Write-Host "[NEW FILE]" -ForegroundColor Green
        Get-Content $_.FullName | ForEach-Object { Write-Host "+ $_" -ForegroundColor Green }
    }
    Write-Host ""
}

$ErrorActionPreference = $previousPreference
