param([string]$Apk = "$PSScriptRoot\launcher\Drivee.apk")
$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
$sdk = if($env:ANDROID_HOME){$env:ANDROID_HOME}else{"$env:LOCALAPPDATA\Android\Sdk"}
$tools="$sdk\build-tools\36.0.0"
$asset=Get-Item -LiteralPath $Apk
if($asset.Length -gt 24MB){ throw 'APK exceeds the size limit' }
$certificate=& "$env:JAVA_HOME\bin\java.exe" -jar "$tools\lib\apksigner.jar" verify --print-certs $asset.FullName
if($LASTEXITCODE -ne 0 -or !($certificate -match 'certificate SHA-256 digest: 5f51e534b42ea1a874645a0018edc294a972a1915553c9a95f90b23b2058fc5a$')){throw 'Wrong signing certificate'}
$meta=& "$tools\aapt.exe" dump badging $asset.FullName
if($LASTEXITCODE -ne 0 -or $meta[0] -notmatch "^package: name='local\.sever\.rio' versionCode='([0-9]+)' versionName='([0-9]{1,5}(?:\.[0-9]{1,5}){1,2})'"){throw 'Unexpected application or version format'}
$code=[int]$Matches[1]
$version=$Matches[2]
$directory=Join-Path $PSScriptRoot 'updates'
New-Item -ItemType Directory -Force $directory | Out-Null
$feed=Join-Path $directory 'stable.properties'
$target=Join-Path $directory "Drivee-$version.apk"
if(Test-Path $feed){
 $old=ConvertFrom-StringData (Get-Content $feed -Raw)
 if([int]$old.code -ge $code){throw 'Increment versionCode before publishing'}
}
if(Test-Path $target){throw 'Use a new versionName'}
$hash=(Get-FileHash $asset.FullName).Hash.ToLowerInvariant()
Copy-Item -LiteralPath $asset.FullName -Destination $target
if((Get-FileHash $target).Hash -ne $hash){throw 'Copy verification failed'}
@("version=$version","code=$code","size=$($asset.Length)","sha256=$hash") | Set-Content -Encoding ascii -LiteralPath $feed
Write-Output "Prepared $version. Commit both updates files together on main."
