$ErrorActionPreference = 'Stop'
$src = 'C:\Users\Pongo\OneDrive\Documents\SAS_PBTG_Pemrograman_Basis_Teks_dan_Grafis_Soal.docx'
if (-not (Test-Path $src)) {
    $src = 'C:\Users\Pongo\OneDrive\Documents\SAS_PBTG_Pemrograman_Berbasis_Teks_dan_Grafis_Soal.docx'
}
$out = 'C:\Users\Pongo\OneDrive\Documents\SAS_PBTG_Pemrograman_Berbasis_Teks_dan_Grafis_Soal_TERISI.docx'
$pdf = 'C:\Users\Pongo\OneDrive\Documents\SAS_PBTG_Pemrograman_Berbasis_Teks_dan_Grafis_Soal_TERISI.pdf'
$imgDir = 'C:\Users\Pongo\SinarMartPOS\docs'

Copy-Item $src $out -Force
if (Test-Path $pdf) { Remove-Item $pdf -Force }

$word = New-Object -ComObject Word.Application
$word.Visible = $false
$word.DisplayAlerts = 0

function Ganti-Gambar($doc, $cari, [string[]]$gambar) {
    $sel = $word.Selection
    $sel.HomeKey(6) | Out-Null
    $sel.Find.ClearFormatting()
    $sel.Find.Text = $cari
    $sel.Find.Forward = $true
    $sel.Find.Wrap = 0
    $sel.Find.MatchCase = $false
    $ketemu = $sel.Find.Execute()
    if (-not $ketemu) {
        Write-Host "TIDAK KETEMU: $cari" -ForegroundColor Yellow
        return
    }
    $sel.Text = ''
    foreach ($file in $gambar) {
        $path = Join-Path $imgDir $file
        if (-not (Test-Path $path)) {
            Write-Host "GAMBAR HILANG: $path" -ForegroundColor Red
            continue
        }
        $shape = $sel.InlineShapes.AddPicture($path, $false, $true)
        $shape.LockAspectRatio = -1
        $maxW = 430.0
        $maxH = 520.0
        $targetW = [Math]::Min($maxW, $shape.Width)
        if (($shape.Height / $shape.Width) * $targetW -gt $maxH) {
            $targetW = $maxH * ($shape.Width / $shape.Height)
        }
        $shape.Width = $targetW
        Write-Host ("  gambar: {0} -> {1:N0}x{2:N0}" -f $file, $shape.Width, $shape.Height)
        $sel.TypeParagraph()
    }
}

function Ganti-Kode($doc, $cari, $kode) {
    $sel = $word.Selection
    $sel.HomeKey(6) | Out-Null
    $sel.Find.ClearFormatting()
    $sel.Find.Text = $cari
    $sel.Find.Forward = $true
    $sel.Find.Wrap = 0
    $sel.Find.MatchCase = $false
    $ketemu = $sel.Find.Execute()
    if (-not $ketemu) {
        Write-Host "TIDAK KETEMU: $cari" -ForegroundColor Yellow
        return
    }
    $sel.Text = ''
    $sel.Font.Name = 'Consolas'
    $sel.Font.Size = 8
    $lines = $kode -split "`r?`n"
    for ($i = 0; $i -lt $lines.Count; $i++) {
        $sel.TypeText($lines[$i])
        if ($i -lt $lines.Count - 1) { $sel.TypeText([string][char]11) }
    }
    $sel.TypeParagraph()
    $sel.Font.Name = 'Segoe UI'
    $sel.Font.Size = 11
}

try {
    $doc = $word.Documents.Open($out, $false, $false)

    # Tugas 1: potongan kode
    Ganti-Kode $doc '(Tempel potongan kode Transaksi: memeriksa dan mengurangi stok Barang)' @'
public void tambahBarang(Barang barang, int jumlah) {
    pastikanBelumLunas();
    int jumlahBaru = jumlahDiKeranjang + jumlah;
    if (!barang.cekStok(jumlahBaru)) {
        throw new IllegalArgumentException("Stok " + barang.getNama()
            + " tidak cukup. Tersedia " + barang.getStok()
            + ", diminta " + jumlahBaru + ".");
    }
    ...
}

public void lunasi(Pembayaran pembayaran, String nomorTransaksi) {
    pastikanBelumLunas();
    for (DetailTransaksi d : detail) {
        if (!d.getBarang().cekStok(d.getJumlah())) {
            throw new IllegalArgumentException("Stok " + d.getNama() + " tidak mencukupi.");
        }
    }
    pembayaran.validasi(this);
    for (DetailTransaksi d : detail) {
        d.getBarang().kurangiStok(d.getJumlah());
    }
    this.nomor = nomorTransaksi;
    this.pembayaran = pembayaran;
    this.lunas = true;
}
'@

    Ganti-Kode $doc '(Tempel potongan kode kelas Pembayaran beserta turunannya)' @'
public abstract class Pembayaran {
    protected final long nominal;
    public abstract MetodeBayar getMetode();
    public abstract void validasi(Transaksi transaksi);
    public abstract long hitungKembalian(Transaksi transaksi);
}

public class Tunai extends Pembayaran {
    @Override public void validasi(Transaksi transaksi) {
        if (nominal < transaksi.hitungTotal())
            throw new IllegalArgumentException("Pembayaran tunai kurang ...");
    }
    @Override public long hitungKembalian(Transaksi transaksi) {
        validasi(transaksi);
        return nominal - transaksi.hitungTotal();
    }
}

public class NonTunai extends Pembayaran {
    private final MetodeBayar metode;
    @Override public void validasi(Transaksi transaksi) {
        if (nominal < transaksi.hitungTotal())
            throw new IllegalArgumentException("Nominal " + metode.getLabel() + " kurang ...");
    }
    @Override public long hitungKembalian(Transaksi transaksi) { return 0; }
}
'@

    Ganti-Kode $doc '(Tempel potongan kode event handler tombol pada GUI yang hanya memanggil method objek)' @'
private void bukaPembayaran() {
    if (app.getShiftAktif() == null) {
        Ui.error(this, "Buka shift terlebih dahulu sebelum melakukan pembayaran.");
        return;
    }
    if (app.getDraft() == null || app.getDraft().getDetail().isEmpty()) {
        Ui.error(this, "Keranjang masih kosong.");
        return;
    }
    new PaymentDialog(Ui.frameOf(this), app, transaksi -> {
        refreshData();
        new StrukDialog(Ui.frameOf(this), app, transaksi).tampil();
    }).tampil();
}
'@

    Ganti-Kode $doc '(Tempel tangkapan layar struktur project dan daftar kelas)' @'
SinarMartPOS/
  src/main/java/com/sinarmart/
    App.java
    model/    Barang, DetailTransaksi, Transaksi, Pembayaran,
              Tunai, NonTunai, Shift, Struk, AntreanKirim,
              LayananServer, Retur, TindakanRetur, StatusVerifikasi,
              StatusBayar, Pemasok, Penerimaan, DetailPenerimaan,
              JejakPerubahan, Laporan, Pengguna
    service/  AplikasiKasir, Penyimpanan, Json, Format, DataAwal
    ui/       MainFrame, LoginPanel, DashboardPanel, KasirPanel,
              PaymentDialog, StrukDialog, RiwayatDialog, ShiftPanel,
              TutupShiftDialog, BarangPanel, BarangDialog,
              LaporanPanel, PenerimaanPanel, PenerimaanDialog,
              ReturPanel, ReturDialog, Theme, Ui
  src/test/java/com/sinarmart/  TestRunner, DemoScreenshot
  data/        penyimpanan JSON dan struk .txt
  docs/        screenshot, LKPD, contoh struk
'@

    # Tugas 2: perhitungan dan penolakan
    Ganti-Gambar $doc '(Tempel tangkapan layar subtotal, diskon, total, dan kembalian pada aplikasi)' @('03-kasir.png','04-pembayaran.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar yang menunjukkan diskon tidak diberikan)' @('10-tepat-100000.png')
    Ganti-Kode $doc '(Tempel potongan kode method perhitungan)' @'
public long hitungDiskon() {
    long subtotal = hitungSubtotal();
    if (subtotal <= BATAS_DISKON) return 0;   // tepat 100.000 tidak diskon
    return Math.round(subtotal * PERSEN_DISKON);
}
public long hitungTotal() {
    return hitungSubtotal() - hitungDiskon();
}
public long hitungKembalian(Transaksi transaksi) {
    validasi(transaksi);
    return nominal - transaksi.hitungTotal();
}
'@
    Ganti-Gambar $doc '(Tempel tangkapan layar pesan penolakan)' @('19-error-stok.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar pesan penolakan)' @('14-pembayaran-kurang.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar pesan penolakan)' @('20-error-shift-ganda.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar pesan penolakan)' @('21-error-transaksi-lunas.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar nomor transaksi, misalnya ...-0001 dan ...-0002)' @('13-riwayat-dua-transaksi.png')

    # Tugas 3: layar GUI
    Ganti-Gambar $doc '(Tempel tangkapan layar buka shift)' @('09-buka-shift.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar pencarian dan pemilihan barang)' @('03-kasir.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar mengubah jumlah barang dan membatalkan satu barang)' @('03-kasir.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar keranjang beserta ringkasannya)' @('10-tepat-100000.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar pembayaran tunai dan kembalian)' @('04-pembayaran.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar pratinjau struk)' @('05-struk.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar isi berkas struk .txt, sesuai format contoh pada soal)' @('18-struk-txt.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar kondisi Online dan kondisi Offline)' @('06-riwayat-offline.png','11-respons-hilang.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar riwayat dengan kedua status)' @('06-riwayat-offline.png','13-riwayat-dua-transaksi.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar tutup shift beserta selisihnya)' @('15-tutup-shift.png','16-shift-terkunci.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar satu atau lebih pesan kesalahan)' @('19-error-stok.png')

    # Tugas 4: offline/online
    Ganti-Gambar $doc '(Tempel tangkapan layar transaksi offline dengan status Menunggu kirim)' @('06-riwayat-offline.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar struk transaksi offline)' @('05-struk.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar status berubah menjadi Terkirim)' @('13-riwayat-dua-transaksi.png')
    Ganti-Kode $doc '(Tempel potongan kode pembuatan kunci unik)' @'
public Transaksi(String kasir, String shiftId) {
    this(null, UUID.randomUUID().toString(), LocalDateTime.now(),
         kasir, shiftId, new ArrayList<>(), null,
         StatusKirim.MENUNGGU, false);
}
'@
    Ganti-Kode $doc '(Tempel potongan kode pemeriksaan kunci pada Layanan Server)' @'
public Respons terima(Transaksi transaksi) {
    if (kunciDiterima.contains(transaksi.getIdempotencyKey())) {
        return new Respons(false, true,
            "Duplikat diabaikan. Kunci " + transaksi.getIdempotencyKey()
            + " sudah pernah diterima.");
    }
    kunciDiterima.add(transaksi.getIdempotencyKey());
    catatan.add(CatatanServer.dari(transaksi));
    return new Respons(true, false,
        "Transaksi " + transaksi.getNomor() + " diterima server.");
}
'@
    Ganti-Gambar $doc '(Tempel tangkapan layar log atau data server setelah pengiriman ulang)' @('11-respons-hilang.png','12-server-satu-transaksi.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar riwayat lokal kasir)' @('13-riwayat-dua-transaksi.png')
    Ganti-Gambar $doc '(Tempel tangkapan layar data server)' @('12-server-satu-transaksi.png')

    # Tugas 6: hasil unit test
    Ganti-Gambar $doc '(Tempel tangkapan layar semua unit test lulus pada IDE)' @('17-unit-test.png')

    $doc.Save()
    $doc.ExportAsFixedFormat($pdf, 17)
    $pages = $doc.ComputeStatistics(2)
    $shapes = $doc.InlineShapes.Count
    $doc.Close(0)
    Start-Sleep -Milliseconds 300
    try { $word.Quit() } catch {}
    Write-Host "SELESAI: $out" -ForegroundColor Green
    Write-Host "Halaman: $pages; gambar inline: $shapes"
    Write-Host "PDF: $pdf"
} catch {
    Write-Host "ERROR: $($_.Exception.Message)" -ForegroundColor Red
    try { $word.Quit() } catch {}
    exit 1
}
