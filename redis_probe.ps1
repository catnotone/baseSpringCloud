$ErrorActionPreference = "Stop"
$c = New-Object System.Net.Sockets.TcpClient("localhost", 6379)
$s = $c.GetStream()
$w = New-Object System.IO.StreamWriter($s)
$w.NewLine = "`r`n"
$r = New-Object System.IO.StreamReader($s)

function Send-Cmd($cmd) {
    $w.WriteLine($cmd)
    $w.Flush()
    Start-Sleep -Milliseconds 250
    $out = ""
    while ($s.DataAvailable) { $out += $r.ReadLine() + " | " }
    return $out
}

Write-Output ("AUTH infini_rag_flow -> " + (Send-Cmd "AUTH infini_rag_flow"))
Write-Output ("PING                 -> " + (Send-Cmd "PING"))
$c.Close()
