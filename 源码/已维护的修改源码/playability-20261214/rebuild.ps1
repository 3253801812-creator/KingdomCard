param([string]$Javac="javac",[string]$Python="python")
$ErrorActionPreference="Stop"
$root=(Resolve-Path -LiteralPath (Join-Path $PSScriptRoot "../../..")).Path
$base=Join-Path $root "KingdomCard.jar"
$stage=Join-Path ([IO.Path]::GetTempPath()) ("KINDOM-build-"+[guid]::NewGuid().ToString("N"))
$classes=Join-Path $stage "classes"
$tracks=Join-Path $stage "assets/cardgame/bgm"
$null=New-Item -ItemType Directory -Path $classes,$tracks
$files=(Get-ChildItem -LiteralPath $PSScriptRoot -Filter "*.java" -File).FullName
& $Javac --release 21 -encoding UTF-8 -proc:none -cp $base -d $classes @files
if($LASTEXITCODE){throw "Compilation failed"}
foreach($name in @("shop-item","shop-furniture","explore-moment","explore-universe")){
    Copy-Item -LiteralPath "$root/源码/运行资源/cardgame/bgm/$name.wav" -Destination $tracks
}
& $Python "$PSScriptRoot/build.py" $root $stage
if($LASTEXITCODE){throw "Packaging failed"}
Write-Host "Candidate only. Installed files unchanged."
Write-Output "$stage/KingdomCard.jar"
