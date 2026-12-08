$ErrorActionPreference = 'Stop'
$docx = 'C:\Users\Pongo\SinarMartPOS\docs\LKPD_SinarMart_POS.docx'
$pdf = 'C:\Users\Pongo\SinarMartPOS\docs\LKPD_SinarMart_POS.pdf'
$gambarBaru = 'C:\Users\Pongo\SinarMartPOS\docs\17-unit-test.png'

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0

try {
    $doc = $word.Documents.Open($docx, $false, $false)
    $diganti = 0
    for ($i = 1; $i -le $doc.InlineShapes.Count; $i++) {
        $shape = $doc.InlineShapes.Item($i)
        if ($shape.Width -le 0 -or $shape.Height -le 0) { continue }
        $ratio = $shape.Width / $shape.Height
        if ([Math]::Abs($ratio - (1000.0 / 720.0)) -lt 0.03) {
            $lebar = $shape.Width
            $rng = $shape.Range
            $shape.Delete()
            $rng.Collapse(1)
            $baru = $rng.InlineShapes.AddPicture($gambarBaru, $false, $true)
            $baru.LockAspectRatio = -1
            $baru.Width = $lebar
            $diganti++
            break
        }
    }
    $doc.Save()
    $doc.ExportAsFixedFormat($pdf, 17)
    $doc.Close(0)
    Start-Sleep -Milliseconds 300
    try { $word.Quit() } catch {}
    Write-Host "LKPD PROYEK: gambar unit test diganti = $diganti" -ForegroundColor Green
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    try { $word.Quit() } catch {}
    exit 1
}
