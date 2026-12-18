$ErrorActionPreference='Stop'
$PSNativeCommandUseErrorActionPreference=$true
Set-Location $PSScriptRoot
$sdk = if($env:ANDROID_HOME){$env:ANDROID_HOME}else{"$env:LOCALAPPDATA\Android\Sdk"}
$bt="$sdk\build-tools\36.0.0"
$api="$sdk\platforms\android-36.1\android.jar"
$env:PATH="$env:JAVA_HOME\bin;$env:PATH"
$build="build-"+[guid]::NewGuid().ToString("N").Substring(0,8)
New-Item -ItemType Directory -Path "$build\classes","$build\dex" | Out-Null
& "$bt\aapt2.exe" compile --dir res -o "$build\res.zip"
& "$bt\aapt2.exe" link -I $api --manifest AndroidManifest.xml -A assets -o "$build\unsigned.apk" "$build\res.zip"
Copy-Item $api "$build\android.jar"
$api="$build\android.jar"
javac -encoding UTF-8 --release 8 -classpath $api -d "$build\classes" Dashboard.java ThemeTargets.java Speed.java Wave.java MusicAccess.java Sessions.java Track.java Motion.java Lighting.java BtEvents.java SkySchedule.java Pager.java Transitions.java AppOrder.java Dock.java SkyPhase.java Starlight.java UpdateFeed.java Updater.java UpdateProvider.java
jar cf "$build\classes.jar" -C "$build\classes" .
java -cp "$bt\lib\d8.jar" com.android.tools.r8.D8 --min-api 23 --lib $api --output "$build\dex" "$build\classes.jar"
jar uf "$build\unsigned.apk" -C "$build\dex" classes.dex
& "$bt\zipalign.exe" -f 4 "$build\unsigned.apk" "$build\aligned.apk"
if(!(Test-Path 'local.p12')){
 $env:SEVERPASS=[guid]::NewGuid().ToString('N')
 Set-Content -Path 'local.secret' -Value $env:SEVERPASS
 keytool -genkeypair -keystore local.p12 -storetype PKCS12 -storepass:env SEVERPASS -alias sever -keyalg RSA -keysize 3072 -validity 9855 -dname "CN=Sever Local"
}else{$env:SEVERPASS=(Get-Content 'local.secret' -Raw).Trim()}
java -jar "$bt\lib\apksigner.jar" sign --ks local.p12 --ks-pass env:SEVERPASS --out "$build\Drivee.apk" "$build\aligned.apk"
$env:SEVERPASS=$null
java -jar "$bt\lib\apksigner.jar" verify --verbose "$build\Drivee.apk"
& "$bt\zipalign.exe" -c 4 "$build\Drivee.apk"
& "$bt\aapt.exe" dump badging "$build\Drivee.apk" | Select-Object -First 18
& "$bt\aapt.exe" dump permissions "$build\Drivee.apk"
jar tf "$build\Drivee.apk"
Copy-Item "$build\Drivee.apk" -Destination Drivee.apk
Get-FileHash Drivee.apk
Get-Item Drivee.apk | Select-Object Length
