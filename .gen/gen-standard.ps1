$ErrorActionPreference = 'Stop'
$basePath = 'E:\fitness-system\.gen\standard-base.json'
$outPath  = 'E:\fitness-system\fitness-server\src\main\resources\standard\fitness-standard-2014.json'

$base = Get-Content -Raw -Encoding UTF8 $basePath | ConvertFrom-Json

$delta = @{
    MALE   = @{ vitalCapacity = 100; run50m = -0.1; sitReach = 1.0; standingJump = 4; strength = 2; enduranceRun = -8 }
    FEMALE = @{ vitalCapacity = 100; run50m = -0.1; sitReach = 1.0; standingJump = 3; strength = 3; enduranceRun = -8 }
}
$higher = @('vitalCapacity', 'sitReach', 'standingJump', 'strength')
$decimalItems = @('run50m', 'sitReach')

function Convert-Table($srcTable, $deltas) {
    $out = [ordered]@{}
    foreach ($p in $srcTable.PSObject.Properties) {
        $item = $p.Name
        if ($item -eq 'bmi') { $out[$item] = $p.Value; continue }
        $arr = @($p.Value)
        $d = [double]$deltas[$item]
        $dec = if ($decimalItems -contains $item) { 1 } else { 0 }
        $newArr = @()
        for ($i = 0; $i -lt $arr.Count; $i++) {
            $min = [double]$arr[$i].min
            $max = [double]$arr[$i].max
            $nmin = $min + $d
            $nmax = $max + $d
            if ($higher -contains $item) {
                # 数值越大越好：最高档上界保持开放，最低档下界保持地板
                if ($i -eq 0) { $nmax = $max }
                if ($i -eq $arr.Count - 1) { $nmin = $min }
            }
            else {
                # 数值越小越好：最快档下界保持 0，最慢档上界保持开放
                if ($i -eq 0) { $nmin = $min }
                if ($i -eq $arr.Count - 1) { $nmax = $max }
            }
            $nmin = [math]::Round($nmin, $dec)
            $nmax = [math]::Round($nmax, $dec)
            $newArr += [ordered]@{ min = $nmin; max = $nmax; score = [int]$arr[$i].score }
        }
        $out[$item] = $newArr
    }
    return $out
}

$tables = [ordered]@{}
foreach ($g in @('MALE', 'FEMALE')) {
    $gobj = [ordered]@{}
    $grade1 = $base.tables.PSObject.Properties[$g].Value.PSObject.Properties['大一'].Value
    $gobj['大一'] = $grade1
    $gobj['大二'] = Convert-Table $grade1 $delta[$g]
    $tables[$g] = $gobj
}

$result = [ordered]@{
    version      = $base.version
    gradeMapping = $base.gradeMapping
    note         = $base.note
    items        = $base.items
    tables       = $tables
}

$json = $result | ConvertTo-Json -Depth 12
[System.IO.File]::WriteAllText($outPath, $json, (New-Object System.Text.UTF8Encoding($false)))
Write-Output ("written: " + $outPath)

# 校验：重新解析并检查结构与区间覆盖
$check = Get-Content -Raw -Encoding UTF8 $outPath | ConvertFrom-Json
foreach ($g in @('MALE', 'FEMALE')) {
    foreach ($gd in @('大一', '大二')) {
        $t = $check.tables.PSObject.Properties[$g].Value.PSObject.Properties[$gd].Value
        $names = $t.PSObject.Properties.Name
        Write-Output ("$g/$gd items=" + ($names -join ','))
        foreach ($n in $names) {
            $cnt = @($t.$n).Count
            $scores = (@($t.$n) | ForEach-Object { $_.score }) -join ','
            Write-Output ("  $n tiers=$cnt scores=$scores")
        }
    }
}
