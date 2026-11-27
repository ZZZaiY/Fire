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
    if ($null -ne $body) { $params['ContentType'] = 'application/json; charset=utf-8'; $params['Body'] = [System.Text.Encoding]::UTF8.GetBytes(($body | ConvertTo-Json -Depth 6)) }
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

# 0. 教师登录
$login = Call 'POST' '/api/auth/admin/login' $null @{ username = 'teacher'; password = '123456' }
Check 'teacher login' ($login.status -eq 200 -and $login.body.data.token) ("role=" + $login.body.data.role)
$token = $login.body.data.token

# 1. #16 分页
$page = Call 'GET' '/api/admin/students?pageNum=1&pageSize=5' $token
Check '#16 page' ($page.status -eq 200 -and $page.body.data.total -ge 30 -and $page.body.data.list.Count -eq 5) ("total=" + $page.body.data.total + " size=" + $page.body.data.list.Count)
$page2 = Call 'GET' '/api/admin/students?pageNum=1&pageSize=10&keyword=2023001' $token
Check '#16 keyword filter' ($page2.status -eq 200 -and $page2.body.data.total -eq 1 -and $page2.body.data.list[0].studentNo -eq '2023001') ("total=" + $page2.body.data.total)
$page3 = Call 'GET' '/api/admin/students?pageNum=1&pageSize=10&grade=%E5%A4%A7%E4%B8%89' $token
$allDaSan = $true
foreach ($s in $page3.body.data.list) { if ($s.grade -ne '大三') { $allDaSan = $false } }
Check '#16 grade filter' ($page3.status -eq 200 -and $page3.body.data.total -gt 0 -and $allDaSan) ("total=" + $page3.body.data.total)

# 2. #17 新增学生 + 学号重复拒绝
$newStu = @{ studentNo = '2099001'; name = '快照测试生'; gender = 1; grade = '大一'; className = '计科2401'; college = '计算机学院'; status = 1 }
$create = Call 'POST' '/api/admin/students' $token $newStu
Check '#17 create student' ($create.status -eq 200 -and $create.body.code -eq 200 -and $create.body.data.id) ("id=" + $create.body.data.id + " no=" + $create.body.data.studentNo)
$stuId = $create.body.data.id
$dupCreate = Call 'POST' '/api/admin/students' $token $newStu
Check '#17 duplicate studentNo rejected' ($dupCreate.body.code -eq 400) ("code=" + $dupCreate.body.code + " msg=" + $dupCreate.body.msg)

# 3. #23 为该学生录入成绩（写入快照：大一 / 计科2401）
$score = @{ studentNo = '2099001'; schoolYear = '2026-2027'; semester = 1; testDate = '2026-11-21';
    height = 175; weight = 70; vitalCapacity = 4800; run50m = 7.1; standingJump = 250;
    sitReach = 18.0; strengthValue = 12; enduranceRun = '4:00' }
$saveScore = Call 'POST' '/api/admin/scores' $token $score
Check 'score saved for snapshot test' ($saveScore.status -eq 200 -and $saveScore.body.code -eq 200) ("recordId=" + $saveScore.body.data.id + " grade=" + $saveScore.body.data.grade + " class=" + $saveScore.body.data.className)
$recordId = $saveScore.body.data.id

# 4. #18 修改学生信息（年级/班级变更），快照不得回溯
$upd = @{ studentNo = '2099001'; name = '快照测试生改'; gender = 1; grade = '大四'; className = '计科2101'; college = '信息学院'; status = 1 }
$update = Call 'PUT' "/api/admin/students/$stuId" $token $upd
Check '#18 update student' ($update.status -eq 200 -and $update.body.data.grade -eq '大四' -and $update.body.data.className -eq '计科2101') ("grade=" + $update.body.data.grade + " class=" + $update.body.data.className + " name=" + $update.body.data.name)
$scoreAfter = Call 'GET' '/api/admin/scores?pageNum=1&pageSize=10&studentNo=2099001' $token
$snap = $scoreAfter.body.data.list[0]
Check 'snapshot not backfilled' ($snap.grade -eq '大一' -and $snap.className -eq '计科2401') ("record.grade=" + $snap.grade + " record.className=" + $snap.className)

# 5. #19 有成绩学生禁止删除
$delBlocked = Call 'DELETE' "/api/admin/students/$stuId" $token
Check '#19 delete blocked when scores exist' ($delBlocked.body.code -eq 400) ("code=" + $delBlocked.body.code + " msg=" + $delBlocked.body.msg)

# 6. 清理：删除成绩后再删学生
$delScore = Call 'DELETE' "/api/admin/scores/$recordId" $token
Check 'cleanup score' ($delScore.status -eq 200 -and $delScore.body.code -eq 200) ("code=" + $delScore.body.code)
$delOk = Call 'DELETE' "/api/admin/students/$stuId" $token
Check '#19 delete student without data' ($delOk.status -eq 200 -and $delOk.body.code -eq 200) ("code=" + $delOk.body.code)

# 7. #20 模板下载
$tpl = 'E:\fitness-system\.gen\student-template.xlsx'
$tplCode = & curl.exe -s -o $tpl -w '%{http_code} %{size_download}' -H "Authorization: Bearer $token" "$base/api/admin/students/template"
$tplBytes = [System.IO.File]::ReadAllBytes($tpl)
Check '#20 template download' ($tplCode -match '^200' -and $tplBytes.Length -gt 3000 -and $tplBytes[0] -eq 0x50 -and $tplBytes[1] -eq 0x4B) ("curl=" + $tplCode + " magic=PK")

# 8. #21 Excel 导入（4 行：2 合法 / 性别非法 / 学号已存在）
$respFile = 'E:\fitness-system\.gen\students-import-resp.json'
$impCode = & curl.exe -s -o $respFile -w '%{http_code}' -H "Authorization: Bearer $token" -F "file=@E:\fitness-system\.gen\students-import.xlsx;type=application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" "$base/api/admin/students/import"
$imp = (Get-Content $respFile -Raw -Encoding UTF8) | ConvertFrom-Json
Check '#21 import status' ($impCode -eq '200' -and $imp.code -eq 200) ("http=" + $impCode)
Check '#21 import partial success' ($imp.data.total -eq 4 -and $imp.data.successCount -eq 2 -and $imp.data.failCount -eq 2) ("total=" + $imp.data.total + " success=" + $imp.data.successCount + " fail=" + $imp.data.failCount)
Check '#21 error rows collected' ($imp.data.errors.Count -eq 2) (($imp.data.errors | ForEach-Object { 'row' + $_.row + ':' + $_.message }) -join ' | ')

# 9. 导入后筛选
$impPage = Call 'GET' '/api/admin/students?pageNum=1&pageSize=10&keyword=%E5%AF%BC%E5%85%A5%E5%AD%A6%E7%94%9F' $token
Check '#16 after import keyword' ($impPage.body.data.total -eq 2) ("total=" + $impPage.body.data.total)
$impPage3 = Call 'GET' '/api/admin/students?pageNum=1&pageSize=10&keyword=%E5%AF%BC%E5%85%A5%E5%AD%A6%E7%94%9F&grade=%E5%A4%A7%E4%B8%89' $token
Check '#16 after import grade filter' ($impPage3.body.data.total -eq 1 -and $impPage3.body.data.list[0].studentNo -eq '2099103') ("total=" + $impPage3.body.data.total + " no=" + $impPage3.body.data.list[0].studentNo)

# 10. 清理导入数据，恢复学生总数
$impAll = Call 'GET' '/api/admin/students?pageNum=1&pageSize=10&keyword=209910' $token
foreach ($s in $impAll.body.data.list) { $d = Call 'DELETE' ("/api/admin/students/" + $s.id) $token; Write-Output ("cleanup " + $s.studentNo + " -> " + $d.body.code) }
$finalPage = Call 'GET' '/api/admin/students?pageNum=1&pageSize=1' $token
Check 'student count restored' ($finalPage.body.data.total -eq 30) ("total=" + $finalPage.body.data.total)

Write-Output ("RESULT pass=" + $pass + " fail=" + $fail)
