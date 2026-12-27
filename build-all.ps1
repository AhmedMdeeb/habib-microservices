# Builds the five projects and runs their tests. Java 17 is needed.
# Run: powershell -ExecutionPolicy Bypass -File build-all.ps1
param([string]$JavaHome)

$projects = "config-server", "registry-server", "api-gateway", "child-service", "session-service"

# The first folder that really has Java is used: the parameter, JAVA_HOME, the Java of Unity.
$unityJava = "C:/Program Files/Unity/Hub/Editor/6000.6.0f1/Editor/Data/PlaybackEngines/AndroidPlayer/OpenJDK"
$env:JAVA_HOME = $JavaHome, $env:JAVA_HOME, $unityJava |
    Where-Object { $_ -and (Test-Path "$_/bin/java.exe") } | Select-Object -First 1
if (-not $env:JAVA_HOME) {
    Write-Host "Java 17 was not found. Run: build-all.ps1 -JavaHome <folder of a JDK 17>"
    exit 1
}

# On some Windows computers Java cannot open its internal socket in the temporary folder
# ("Unable to establish loopback connection"). The project folder is used instead.
$env:JAVA_TOOL_OPTIONS = "-Djdk.net.unixdomain.tmpdir=`"$PSScriptRoot`""

foreach ($project in $projects) {
    Write-Host "`n== $project"
    Push-Location "$PSScriptRoot/$project"
    ./gradlew.bat build --console=plain
    $built = $LASTEXITCODE -eq 0
    Pop-Location
    if (-not $built) {
        Write-Host "$project was not built. The messages above say why."
        exit 1
    }
}

Write-Host "`nAll projects are built.`n"
foreach ($project in $projects) {
    $suites = Get-ChildItem "$PSScriptRoot/$project/build/test-results/test/*.xml" |
        ForEach-Object { ([xml](Get-Content $_ -Raw)).testsuite }
    $tests = ($suites | Measure-Object tests -Sum).Sum
    $failed = ($suites | Measure-Object failures -Sum).Sum + ($suites | Measure-Object errors -Sum).Sum
    Write-Host ("{0,-16} {1,2} tests, {2} failed" -f $project, $tests, $failed)
}
