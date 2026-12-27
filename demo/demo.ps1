# Shows the system step by step. All requests go through the gateway.
# Run:  powershell -ExecutionPolicy Bypass -File demo/demo.ps1
# For a clean run, empty the databases first:  docker compose down -v ; docker compose up -d
param(
    [string]$Gateway = "http://localhost:9091",
    [switch]$NoPause
)

function Wait-ForEnter {
    if (-not $NoPause) { Read-Host "`nEnter = next step" | Out-Null }
}

function Show-Step([string]$text) {
    Write-Host "`n=== $text ===" -ForegroundColor Yellow
}

# A list is printed with one line for each item, one object with one line for each field.
function Show-Json([string]$json) {
    $data = ConvertFrom-Json $json
    if ($json.StartsWith("[")) {
        foreach ($item in $data) { Write-Host ("  " + (ConvertTo-Json $item -Compress)) }
        return
    }
    $level = 0
    foreach ($line in (ConvertTo-Json $data -Depth 5) -split "\r?\n") {
        $line = $line.Trim() -replace '":\s+', '": '
        if ($line.StartsWith("}")) { $level-- }
        Write-Host ("  " * ($level + 1) + $line)
        if ($line.EndsWith("{")) { $level++ }
    }
}

# Sends one request, prints it with its answer, and gives the answer back as an object.
function Send-Request([string]$method, [string]$path, [string]$body) {
    Write-Host "`n$method $Gateway$path" -ForegroundColor Cyan
    $request = @{ Method = $method; Uri = "$Gateway$path"; UseBasicParsing = $true }
    if ($body) {
        Write-Host $body
        $request.Body = $body
        $request.ContentType = "application/json"
    }
    try {
        $answer = Invoke-WebRequest @request
        $status = $answer.StatusCode
        $json = $answer.Content
    } catch {
        # PowerShell 5.1 treats every 4xx and 5xx answer as an error. The answer is inside the error.
        $answer = $_.Exception.Response
        if (-not $answer) {
            Write-Host "No answer. Is the system running?  docker compose up -d" -ForegroundColor Red
            exit 1
        }
        $status = [int]$answer.StatusCode
        $stream = $answer.GetResponseStream()
        $stream.Position = 0
        $json = (New-Object System.IO.StreamReader $stream).ReadToEnd()
    }
    $colour = if ($status -lt 400) { "Green" } else { "Magenta" }
    Write-Host "HTTP $status" -ForegroundColor $colour
    Show-Json $json
    return ConvertFrom-Json $json
}

function Invoke-Compose([string]$command) {
    Write-Host "`n> docker compose $command" -ForegroundColor Cyan
    docker compose -f "$PSScriptRoot/../docker-compose.yml" $command.Split(" ")
}

Show-Step "1. Add three children"
Send-Request POST "/children" '{"code": "HB-001", "birthYear": 2018, "gender": "MALE", "supportLevel": 2, "dialect": "Palestinian"}' | Out-Null
Send-Request POST "/children" '{"code": "HB-002", "birthYear": 2019, "gender": "FEMALE", "supportLevel": 1, "dialect": "Palestinian"}' | Out-Null
Send-Request POST "/children" '{"code": "HB-003", "birthYear": 2017, "gender": "MALE", "supportLevel": 3, "dialect": "Egyptian"}' | Out-Null
Wait-ForEnter

Show-Step "2. Read all children, then one child with the calculated age"
$children = Send-Request GET "/children"
$childId = ($children | Where-Object { $_.code -eq "HB-001" }).id
Send-Request GET "/children/$childId" | Out-Null
Wait-ForEnter

Show-Step "3. Wrong requests: unknown child, a name in place of the code, a code that is already used"
Send-Request GET "/children/999" | Out-Null
Send-Request POST "/children" '{"code": "Sami", "birthYear": 2018, "gender": "MALE", "supportLevel": 5, "dialect": "Palestinian"}' | Out-Null
Send-Request POST "/children" '{"code": "HB-001", "birthYear": 2018, "gender": "MALE", "supportLevel": 2, "dialect": "Palestinian"}' | Out-Null
Wait-ForEnter

Show-Step "4. Start a session. The Session Service first asks the Child Service if the child exists"
$session = Send-Request POST "/sessions" "{""childId"": $childId, ""therapistCode"": ""TH-01"", ""mode"": ""SUPERVISED""}"
Send-Request POST "/sessions" '{"childId": 999, "therapistCode": "TH-01", "mode": "SUPERVISED"}' | Out-Null
Wait-ForEnter

Show-Step "5. Add events: a correct answer, a wrong answer, a room change"
$events = "/sessions/$($session.id)/events"
Send-Request POST $events '{"room": "LETTERS", "source": "CHILD", "type": "ANSWER", "correct": true, "responseMs": 2400}' | Out-Null
Send-Request POST $events '{"room": "LETTERS", "source": "CHILD", "type": "ANSWER", "correct": false, "responseMs": 5100}' | Out-Null
Send-Request POST $events '{"room": "EMOTIONS", "source": "THERAPIST", "type": "ROOM_ENTERED"}' | Out-Null
Send-Request GET $events | Out-Null
Wait-ForEnter

Show-Step "6. One service reads from another: the session together with the child"
Send-Request GET "/sessions/$($session.id)" | Out-Null
Wait-ForEnter

Show-Step "7. End the session. A second end is refused"
Send-Request PUT "/sessions/$($session.id)/end" | Out-Null
Send-Request PUT "/sessions/$($session.id)/end" | Out-Null
Wait-ForEnter

Show-Step "8. A home session arrives later. It has no therapist and keeps its real time"
$homeSession = Send-Request POST "/sessions" "{""childId"": $childId, ""mode"": ""AUTOPILOT"", ""startedAt"": ""2026-12-20T17:00:00""}"
Send-Request PUT "/sessions/$($homeSession.id)/end" '{"endedAt": "2026-12-20T17:40:00"}' | Out-Null
Send-Request GET "/sessions?childId=$childId" | Out-Null
Wait-ForEnter

Show-Step "9. The Child Service is stopped. The Session Service still answers"
Invoke-Compose "stop child-service"
Send-Request GET "/sessions/$($session.id)" | Out-Null
Send-Request POST "/sessions" "{""childId"": $childId, ""therapistCode"": ""TH-01"", ""mode"": ""SUPERVISED""}" | Out-Null
Send-Request GET "/children" | Out-Null
Wait-ForEnter

Show-Step "10. The Child Service starts again. Nothing else is restarted"
Invoke-Compose "start --wait child-service"
# The registry and the circuit breaker need some seconds to see the service again.
foreach ($try in 1..30) {
    $details = Invoke-RestMethod "$Gateway/sessions/$($session.id)"
    if ($details.child) { break }
    Start-Sleep -Seconds 1
}
Send-Request GET "/sessions/$($session.id)" | Out-Null
Write-Host "`nEnd of the demo." -ForegroundColor Yellow
