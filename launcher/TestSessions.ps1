$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
New-Item -ItemType Directory -Force test-build | Out-Null
(Get-Content Sessions.java | Where-Object {$_ -notmatch '^import (static )?android\.'}) -replace 'import java.util.\*;', "import java.util.*;`nimport static local.sever.rio.MediaMetadata.*;" | Set-Content test-build\Sessions.java -Encoding utf8
javac -encoding UTF-8 -d test-build Track.java test-build\Sessions.java SessionTest.java
if($LASTEXITCODE -eq 0){java -cp test-build local.sever.rio.SessionTest}
