# git commit --trailer 오류 우회 (commit-tree)
param(
    [string]$Message = "Update"
)
Set-Location $PSScriptRoot\..
$git = (Get-Command git -ErrorAction Stop).Source

& $git add -A
$tree = & $git write-tree
if (-not $tree) { exit 1 }
$parent = ""
$prev = & $git rev-parse HEAD 2>$null
if ($LASTEXITCODE -eq 0) { $parent = $prev }
if ($parent) {
    $commit = & $git commit-tree $tree -p $parent -m $Message
} else {
    $commit = & $git commit-tree $tree -m $Message
}
if (-not $commit) { exit 1 }
& $git update-ref refs/heads/main $commit
Write-Host "OK: $(& $git log --oneline -1)"
