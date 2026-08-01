param(
    [switch]$Force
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

function Invoke-Git {
    param(
        [Parameter(Mandatory = $true, ValueFromRemainingArguments = $true)]
        [string[]]$Args
    )

    & git @Args
    if ($LASTEXITCODE -ne 0) {
        throw "git failed: git $($Args -join ' ') (exit $LASTEXITCODE)"
    }
}

function Get-ChallengeOverlayRoot {
    param([string]$ChallengeDir)
    return Join-Path (Join-Path $repoRoot "challenges") $ChallengeDir
}

function Copy-ChallengeOverlay {
    param([string]$ChallengeDir)

    $overlayRoot = Get-ChallengeOverlayRoot -ChallengeDir $ChallengeDir
    if (-not (Test-Path $overlayRoot)) {
        throw "Missing challenge overlay: $overlayRoot"
    }

    Get-ChildItem -Path $overlayRoot -Recurse -File | ForEach-Object {
        $relative = $_.FullName.Substring($overlayRoot.Length + 1)
        $target = Join-Path $repoRoot $relative
        $targetDir = Split-Path -Parent $target
        if (-not (Test-Path $targetDir)) {
            New-Item -ItemType Directory -Path $targetDir -Force | Out-Null
        }
        Copy-Item -Path $_.FullName -Destination $target -Force
    }
}

function Stage-ChallengeOverlay {
    param([string]$ChallengeDir)

    $overlayRoot = Get-ChallengeOverlayRoot -ChallengeDir $ChallengeDir
    Get-ChildItem -Path $overlayRoot -Recurse -File | ForEach-Object {
        $relative = $_.FullName.Substring($overlayRoot.Length + 1)
        $target = Join-Path $repoRoot $relative
        Invoke-Git add -- $target
    }
}

$challenges = @(
    @{
        Branch = "pr/01-order-search-by-reference"
        Dir    = "pr-01-order-search-by-reference"
        Message = @"
feat: add order search by reference

Support asked for a quick lookup endpoint so they can find orders
from ticket reference numbers without scrolling the full list.
"@
    },
    @{
        Branch = "pr/02-subscription-renewal"
        Dir    = "pr-02-subscription-renewal"
        Message = @"
feat: add subscription renewal endpoint

Adds POST /api/subscriptions/{id}/renew to extend renewsAt by 30 days.
"@
    },
    @{
        Branch = "pr/03-order-export-csv"
        Dir    = "pr-03-order-export-csv"
        Message = @"
feat: add CSV export for finance reporting

Finance needs a downloadable order export for monthly reconciliation.
"@
    },
    @{
        Branch = "pr/04-payment-retry"
        Dir    = "pr-04-payment-retry"
        Message = @"
feat: add payment retry for pending orders

Checkout sometimes fails transiently; this lets support retry payment
capture without creating a duplicate order.
"@
    },
    @{
        Branch = "pr/05-pricing-refactor"
        Dir    = "pr-05-pricing-refactor"
        Message = @"
refactor: simplify pricing service for readability

Extracted helpers and removed redundant branching. Behavior unchanged.
"@
    },
    @{
        Branch = "pr/06-loyalty-profile-builder"
        Dir    = "pr-06-loyalty-profile-builder"
        Message = @"
feat: add loyalty profile builder for batch tier calculation

Marketing wants perk assignment (free shipping, priority support)
computed for a batch of customers ahead of the quarterly email send.
"@
    },
    @{
        Branch = "pr/07-customer-directory-dedup"
        Dir    = "pr-07-customer-directory-dedup"
        Message = @"
feat: add customer directory cleanup utilities

Support asked for a way to collapse duplicate customer records by
email and drop placeholder rows left over from a bad import script.
"@
    },
    @{
        Branch = "pr/08-notification-retry-executor"
        Dir    = "pr-08-notification-retry-executor"
        Message = @"
feat: add retrying executor for outbound notifications

Third-party notification provider is flaky; this retries a send a
few times with backoff before giving up.
"@
    }
)

if (-not (Test-Path (Join-Path $repoRoot ".git"))) {
    Invoke-Git init -b main
    Write-Host "Initialized git repository."
}

if (-not (Test-GitHasCommits)) {
    Invoke-Git add .
    Invoke-Git commit -m "Initial baseline: multi-tenant Spring Boot review lab app"
    Write-Host "Created baseline commit on main."
}

Invoke-Git checkout main

foreach ($challenge in $challenges) {
    $branch = $challenge.Branch
    $exists = Test-GitBranchExists -BranchName $branch

    if ($exists -and -not $Force) {
        Write-Host "Skipping existing branch $branch (use -Force to recreate)."
        continue
    }

    Invoke-Git checkout -B $branch main
    Copy-ChallengeOverlay -ChallengeDir $challenge.Dir
    Stage-ChallengeOverlay -ChallengeDir $challenge.Dir
    Invoke-Git commit -m $challenge.Message
    Write-Host "Created branch $branch"
}

Invoke-Git checkout main
Write-Host ""
Write-Host "Done. Review a challenge with:"
Write-Host "  git diff main..pr/01-order-search-by-reference"
Write-Host "Or run: .\scripts\review-diff.ps1 -Branch pr/01-order-search-by-reference"
