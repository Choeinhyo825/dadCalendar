param(
    [Parameter(Mandatory = $true)]
    [ValidateSet("1", "2")]
    [string]$Option
)

$ErrorActionPreference = "Stop"
$root = Split-Path $PSScriptRoot -Parent
$src = Join-Path $root "design\launcher_icon_$Option.png"
$foreground = Join-Path $root "app\src\main\res\drawable-nodpi\ic_launcher_foreground.png"
$legacy = Join-Path $root "app\src\main\res\mipmap-xxxhdpi\ic_launcher.png"
$legacyRound = Join-Path $root "app\src\main\res\mipmap-xxxhdpi\ic_launcher_round.png"
$colorsFile = Join-Path $root "app\src\main\res\values\colors.xml"

if (-not (Test-Path $src)) {
    Write-Error "아이콘 파일이 없습니다: $src"
}

Copy-Item $src $foreground -Force
Copy-Item $src $legacy -Force
Copy-Item $src $legacyRound -Force

$bgColor = if ($Option -eq "1") { "#FFFFFF" } else { "#F5F0E8" }
$content = Get-Content $colorsFile -Raw -Encoding UTF8
$content = $content -replace '(<color name="ic_launcher_background">)[^<]+(</color>)', "`${1}$bgColor`${2}"
Set-Content $colorsFile $content -Encoding UTF8 -NoNewline

Write-Host "런처 아이콘 $Option 번 적용됨 (배경 $bgColor)"
Write-Host "APK 다시 빌드 후 설치하세요: .\gradlew.bat assembleDebug"
