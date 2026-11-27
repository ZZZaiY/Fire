$ErrorActionPreference = 'Stop'
$base = 'http://127.0.0.1:8080'
$pass = 0; $fail = 0
function Check($name, $cond, $detail) {
    if ($cond) { $script:pass++; Write-Output ("PASS  " + $name + "  " + $detail) }
    else { $script:fail++; Write-Output ("FAIL  " + $name + "  " + $detail) }
}
function Call($method, $path, $token, $body) {
    $headers = @{}
    if ($token) { $headers['Authorization'] = "Bearer $token" }
    $params = @{ Uri = "$base$path"; Method = $method; Headers = $headers; UseBasicParsing = $true; TimeoutSec = 20 }
    if ($null -ne $body) { $params['ContentType'] = 'application/json'; $params['Body'] = ($body | ConvertTo-Json -Depth 6) }
    try {
        $r = Invoke-WebRequest @params
        return @{ status = [int]$r.StatusCode; body = ($r.Content | ConvertFrom-Json) }
    }
    catch {
        $resp = $_.Exception.Response
        if ($null -eq $resp) { return @{ status = 0; body = $null; error = $_.Exception.Message } }
        $reader = New-Object System.IO.StreamReader($resp.GetResponseStream())
        $txt = $reader.ReadToEnd()
        $obj = $null
        try { $obj = $txt | ConvertFrom-Json } catch { }
        return @{ status = [int]$resp.StatusCode; body = $obj; raw = $txt }
    }
}
$redisCli = 'E:\Redis\Redis-x64-5.0.14.1\redis-cli.exe'
function RedisDel($key) { & $redisCli DEL $key | Out-Null }

# 1. teacher login
$login = Call 'POST' '/api/auth/admin/login' $null @{ username = 'teacher'; password = '123456' }
Check 'login teacher' ($login.status -eq 200 -and $login.body.code -eq 200 -and $login.body.data.token) ("status=" + $login.status + " role=" + $login.body.data.role)
$token = $login.body.data.token

# 2. me
$me = Call 'GET' '/api/auth/me' $token
Check 'me' ($me.status -eq 200 -and $me.body.data.username -eq 'teacher') ("name=" + $me.body.data.name)

# 3. scores list
$list = Call 'GET' '/api/admin/scores?pageNum=1&pageSize=3' $token
Check 'scores page' ($list.status -eq 200 -and $list.body.data.total -eq 60 -and $list.body.data.list.Count -eq 3) ("total=" + $list.body.data.total + " first=" + $list.body.data.list[0].studentNo)

# 4. save a new record for student 2023030 (grade snapshot DaSi)
$body = @{ studentNo = '2023030'; schoolYear = '2026-2027'; semester = 1; testDate = '2026-11-20';
    height = 175; weight = 70; vitalCapacity = 5000; run50m = 7.0; standingJump = 260;
    sitReach = 20.0; strengthValue = 15; enduranceRun = '4:00' }
$save = Call 'POST' '/api/admin/scores' $token $body
$rec = $save.body.data
$expected = [math]::Round(($rec.bmiScore * 0.15 + $rec.vitalScore * 0.15 + $rec.run50Score * 0.2 +
        $rec.sitReachScore * 0.1 + $rec.jumpScore * 0.1 + $rec.strengthScore * 0.1 + $rec.enduranceScore * 0.2), 1)
Check 'save score' ($save.status -eq 200 -and $save.body.code -eq 200) ("id=" + $rec.id + " total=" + $rec.totalScore + " level=" + $rec.gradeLevel)
Check 'save bmi=22.86' ([math]::Abs([double]$rec.bmi - 22.86) -lt 0.001) ("bmi=" + $rec.bmi)
Check 'save total consistent with weights' ([math]::Abs([double]$rec.totalScore - $expected) -lt 0.001) ("total=" + $rec.totalScore + " expected=" + $expected)
Check 'snapshot grade copied' ($rec.grade.Length -gt 0 -and $rec.className.Length -gt 0) ("grade=" + $rec.grade + " class=" + $rec.className)

# 5. duplicate save rejected
$dup = Call 'POST' '/api/admin/scores' $token $body
Check 'duplicate save rejected' ($dup.body.code -eq 400) ("code=" + $dup.body.code + " msg=" + $dup.body.msg)

# 6. update (snapshot must not change)
$body2 = @{ studentNo = '2023030'; schoolYear = '2026-2027'; semester = 1; testDate = '2026-11-21';
    height = 175; weight = 70; vitalCapacity = 5000; run50m = 6.5; standingJump = 260;
    sitReach = 20.0; strengthValue = 15; enduranceRun = '4:00' }
$upd = Call 'PUT' ("/api/admin/scores/" + $rec.id) $token $body2
Check 'update score' ($upd.status -eq 200 -and $upd.body.code -eq 200) ("run50Score=" + $upd.body.data.run50Score + " total=" + $upd.body.data.totalScore)
Check 'snapshot unchanged after update' ($upd.body.data.grade -eq $rec.grade -and $upd.body.data.className -eq $rec.className) ("grade=" + $upd.body.data.grade)

# 7. detail via admin list filter
$filter = Call 'GET' '/api/admin/scores?studentNo=2023030&pageNum=1&pageSize=10' $token
Check 'filter by studentNo' ($filter.body.data.total -ge 3) ("total=" + $filter.body.data.total)

# 8. template download
$tplResp = Invoke-WebRequest -Uri "$base/api/admin/scores/template" -Headers @{ Authorization = "Bearer $token" } -UseBasicParsing
Check 'template download' ($tplResp.StatusCode -eq 200 -and $tplResp.RawContentLength -gt 3000) ("bytes=" + $tplResp.RawContentLength)

# 9. export download
$expResp = Invoke-WebRequest -Uri "$base/api/admin/scores/export?schoolYear=2025-2026" -Headers @{ Authorization = "Bearer $token" } -UseBasicParsing
Check 'export download' ($expResp.StatusCode -eq 200 -and $expResp.RawContentLength -gt 5000) ("bytes=" + $expResp.RawContentLength)

# 10. delete
$del = Call 'DELETE' ("/api/admin/scores/" + $rec.id) $token
Check 'delete score' ($del.status -eq 200 -and $del.body.code -eq 200) ("code=" + $del.body.code)

# 11. jwt logout invalidation
$old = $token
$logout = Call 'POST' '/api/auth/logout' $old
$afterLogout = Call 'GET' '/api/auth/me' $old
Check 'logout invalidates old token' ($logout.body.code -eq 200 -and $afterLogout.status -eq 401) ("me-status=" + $afterLogout.status)

# 12. change password and restore, old token invalid
$login2 = Call 'POST' '/api/auth/admin/login' $null @{ username = 'teacher'; password = '123456' }
$t2 = $login2.body.data.token
$chg = Call 'POST' '/api/auth/change-password' $t2 @{ oldPassword = '123456'; newPassword = '1234567' }
$oldAfterChange = Call 'GET' '/api/auth/me' $t2
$login3 = Call 'POST' '/api/auth/admin/login' $null @{ username = 'teacher'; password = '1234567' }
$t3 = $login3.body.data.token
$restore = Call 'POST' '/api/auth/change-password' $t3 @{ oldPassword = '1234567'; newPassword = '123456' }
$login4 = Call 'POST' '/api/auth/admin/login' $null @{ username = 'teacher'; password = '123456' }
Check 'change password + old token 401' ($chg.body.code -eq 200 -and $oldAfterChange.status -eq 401) ("me-status=" + $oldAfterChange.status)
Check 'password restored' ($login4.status -eq 200 -and $login4.body.code -eq 200) ("login=" + $login4.body.code)

# 13. brute force: account lock after 5 failures (6th -> 423)
RedisDel 'fitness:login:fail:ip:127.0.0.1'
RedisDel 'fitness:login:fail:user:nosuchuser'
RedisDel 'fitness:login:fail:user:nosuchuser2'
$codes = @()
for ($i = 1; $i -le 6; $i++) {
    $r = Call 'POST' '/api/auth/admin/login' $null @{ username = 'nosuchuser'; password = 'wrong' }
    $codes += $r.body.code
    if ($i -eq 6) { $sixth = $r }
}
Check 'account lock 5 failures -> 423' ($sixth.body.code -eq 423) ("codes=" + ($codes -join ',') + " http=" + $sixth.status)

# 14. IP limit: continue to 11 attempts -> 429
$last = $null
for ($i = 7; $i -le 12; $i++) {
    $r = Call 'POST' '/api/auth/admin/login' $null @{ username = 'nosuchuser2'; password = 'wrong' }
    $last = $r
}
Check 'ip limit 10 failures -> 429' ($last.body.code -eq 429) ("code=" + $last.body.code + " http=" + $last.status)

# 15. clear redis fail counters
RedisDel 'fitness:login:fail:ip:127.0.0.1'
RedisDel 'fitness:login:fail:user:nosuchuser'
RedisDel 'fitness:login:fail:user:nosuchuser2'
$loginAfter = Call 'POST' '/api/auth/admin/login' $null @{ username = 'teacher'; password = '123456' }
Check 'login works after clearing counters' ($loginAfter.body.code -eq 200) ("code=" + $loginAfter.body.code)

Write-Output ("SUMMARY pass=" + $pass + " fail=" + $fail)
