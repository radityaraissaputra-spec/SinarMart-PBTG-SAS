$ErrorActionPreference = 'Stop'
$targets = @(
    @('C:\Users\Pongo\OneDrive\Documents\SAS_PBTG_Pemrograman_Berbasis_Teks_dan_Grafis_Soal_TERISI.docx',
      'C:\Users\Pongo\OneDrive\Documents\SAS_PBTG_Pemrograman_Berbasis_Teks_dan_Grafis_Soal_TERISI.pdf'),
    @('C:\Users\Pongo\SinarMartPOS\docs\LKPD_SinarMart_POS.docx',
      'C:\Users\Pongo\SinarMartPOS\docs\LKPD_SinarMart_POS.pdf')
)
$gambarBaru = 'C:\Users\Pongo\SinarMartPOS\docs\17-unit-test.png'

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0

try {
    foreach ($pair in $targets) {
        $docx = $pair[0]
        $pdf = $pair[1]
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
        Write-Host ("{0}: gambar unit test diganti = {1}" -f (Split-Path $docx -Leaf), $diganti) -ForegroundColor Green
    }
    Start-Sleep -Milliseconds 300
    try { $word.Quit() } catch {}
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    try { $word.Quit() } catch {}
    exit 1
}
