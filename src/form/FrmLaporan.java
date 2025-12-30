package form;

// ===== IMPORT ITEXT =====
import com.lowagie.text.Document;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfWriter;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPCell;

// ===== IMPORT JAVA =====
import java.io.FileOutputStream;
import config.Koneksi;
import java.io.File;
import java.awt.Desktop;
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import java.text.NumberFormat;
import java.util.Locale;


public class FrmLaporan extends javax.swing.JFrame {

    Connection conn = Koneksi.getConnection();
   
    
    public FrmLaporan() {
        initComponents();
    }
    
    void cetakPDFObjekWisata() {
    try {
        String fileName = "Laporan_Objek_Wisata_" + System.currentTimeMillis() + ".pdf";

        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(fileName));
        document.open();

        Font fontJudul = new Font(Font.HELVETICA, 16, Font.BOLD);
        Paragraph judul = new Paragraph("LAPORAN OBJEK WISATA\n\n", fontJudul);
        judul.setAlignment(Element.ALIGN_CENTER);
        document.add(judul);

        // Buat tabel dengan 6 kolom
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        table.setWidths(new int[]{1, 4, 3, 3, 4, 2}); 
        // ID kecil, Nama Wisata lebar, Kategori sedang, Lokasi sedang, Nama Pengunjung lebar, Jumlah Tiket sedang

        String[] header = {
            "ID",
            "Nama Wisata",
            "Kategori",
            "Lokasi",
            "Nama Pengunjung",
            "Jumlah Tiket"
        };

        for (String h : header) {
            PdfPCell cellHeader = new PdfPCell(new Paragraph(h));
            cellHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellHeader.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cellHeader.setPadding(5);
            table.addCell(cellHeader);
        }

        Connection conn = Koneksi.getConnection();
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(
            "SELECT o.id_wisata, o.nama_wisata, o.lokasi, " +
            "t.nama_pengunjung, t.jumlah_tiket, k.nama_kategori " +
            "FROM objek_wisata o " +
            "LEFT JOIN transaksi_kunjungan t ON o.id_wisata = t.id_wisata " +
            "JOIN kategori_wisata k ON o.id_kategori = k.id_kategori " +
            "ORDER BY o.id_wisata"
        );

        Font fontData = new Font(Font.HELVETICA, 12, Font.NORMAL);
        int totalTiket = 0;

        while (rs.next()) {
            // ID (tengah)
            PdfPCell cellId = new PdfPCell(new Paragraph(String.valueOf(rs.getInt("id_wisata")), fontData));
            cellId.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellId.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cellId.setPadding(5);
            table.addCell(cellId);
            NumberFormat nf = NumberFormat.getInstance(new Locale("id", "ID"));


            // Nama Wisata
            PdfPCell cellNama = new PdfPCell(new Paragraph(rs.getString("nama_wisata"), fontData));
            cellNama.setPadding(5);
            table.addCell(cellNama);

            // Kategori (tengah)
            PdfPCell cellKategori = new PdfPCell(new Paragraph(rs.getString("nama_kategori"), fontData));
            cellKategori.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellKategori.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cellKategori.setPadding(5);
            table.addCell(cellKategori);

            // Lokasi
            PdfPCell cellLokasi = new PdfPCell(new Paragraph(rs.getString("lokasi"), fontData));
            cellLokasi.setPadding(5);
            table.addCell(cellLokasi);

            // Nama Pengunjung
            PdfPCell cellNamaPengunjung = new PdfPCell(new Paragraph(
                    rs.getString("nama_pengunjung") == null ? "-" : rs.getString("nama_pengunjung"), fontData));
            cellNamaPengunjung.setHorizontalAlignment(Element.ALIGN_LEFT);
            cellNamaPengunjung.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cellNamaPengunjung.setPadding(5);
            table.addCell(cellNamaPengunjung);

            // Jumlah Tiket (tengah)
            int jumlahTiket = rs.getInt("jumlah_tiket");
            totalTiket += jumlahTiket;
            PdfPCell cellJumlah = new PdfPCell(new Paragraph(String.valueOf(jumlahTiket), fontData));
            cellJumlah.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellJumlah.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cellJumlah.setPadding(5);
            table.addCell(cellJumlah);
        }

        document.add(table);

        // Tambahkan total jumlah tiket di bawah tabel
        Paragraph total = new Paragraph("\nTotal Jumlah Tiket Terjual: " + totalTiket, new Font(Font.HELVETICA, 12, Font.BOLD));
        total.setAlignment(Element.ALIGN_RIGHT);
        document.add(total);

        document.close();

        Desktop.getDesktop().open(new File(fileName));

        JOptionPane.showMessageDialog(
                this,
                "Laporan PDF berhasil dibuat",
                "Informasi",
                JOptionPane.INFORMATION_MESSAGE
        );

    } catch (Exception e) {
        JOptionPane.showMessageDialog(
                this,
                "Gagal cetak PDF: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
    
    void cetakPDFKeuanganWisata() {
    try {
        String fileName = "Laporan_Keuangan_Wisata_" + System.currentTimeMillis() + ".pdf";

        Document document = new Document(PageSize.A4);
        PdfWriter.getInstance(document, new FileOutputStream(fileName));
        document.open();

        Font fontJudul = new Font(Font.HELVETICA, 16, Font.BOLD);
        Paragraph judul = new Paragraph("LAPORAN KEUANGAN WISATA\n\n", fontJudul);
        judul.setAlignment(Element.ALIGN_CENTER);
        document.add(judul);

        // Buat tabel dengan 6 kolom
        PdfPTable table = new PdfPTable(6);
        table.setWidthPercentage(100);
        // ID kecil, Nama Wisata sedang, Kategori sedang, Jumlah Tiket sedang, Harga Tiket sedang, Pendapatan sedang
        table.setWidths(new int[]{1, 3, 2, 2, 2, 2}); 

        String[] header = {"ID", "Nama Wisata", "Kategori", "Jumlah Tiket", "Harga Tiket", "Pendapatan"};
        for (String h : header) {
            PdfPCell cellHeader = new PdfPCell(new Paragraph(h));
            cellHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellHeader.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cellHeader.setPadding(5);
            table.addCell(cellHeader);
        }

        Connection conn = Koneksi.getConnection();
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(
            "SELECT o.id_wisata, o.nama_wisata, k.nama_kategori, " +
            "t.jumlah_tiket, o.harga_tiket " +
            "FROM objek_wisata o " +
            "LEFT JOIN transaksi_kunjungan t ON o.id_wisata = t.id_wisata " +
            "JOIN kategori_wisata k ON o.id_kategori = k.id_kategori " +
            "ORDER BY o.id_wisata"
        );

        Font fontData = new Font(Font.HELVETICA, 12, Font.NORMAL);
        int totalTiket = 0;
        long totalPendapatan = 0;

        java.text.NumberFormat nf = java.text.NumberFormat.getInstance(new java.util.Locale("id","ID"));

        while (rs.next()) {
            // ID
            PdfPCell cellId = new PdfPCell(new Paragraph(String.valueOf(rs.getInt("id_wisata")), fontData));
            cellId.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellId.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cellId.setPadding(5);
            table.addCell(cellId);

            // Nama Wisata
            PdfPCell cellNama = new PdfPCell(new Paragraph(rs.getString("nama_wisata"), fontData));
            cellNama.setPadding(5);
            table.addCell(cellNama);

            // Kategori
            PdfPCell cellKategori = new PdfPCell(new Paragraph(rs.getString("nama_kategori"), fontData));
            cellKategori.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellKategori.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cellKategori.setPadding(5);
            table.addCell(cellKategori);

            // Jumlah Tiket
            int jumlahTiket = rs.getInt("jumlah_tiket");
            totalTiket += jumlahTiket;
            PdfPCell cellJumlah = new PdfPCell(new Paragraph(String.valueOf(jumlahTiket), fontData));
            cellJumlah.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellJumlah.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cellJumlah.setPadding(5);
            table.addCell(cellJumlah);

            // Harga Tiket (Rp dan separator)
            int hargaTiket = rs.getInt("harga_tiket");
            PdfPCell cellHarga = new PdfPCell(new Paragraph("Rp " + nf.format(hargaTiket), fontData));
            cellHarga.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellHarga.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cellHarga.setPadding(5);
            table.addCell(cellHarga);

            // Pendapatan (jumlah_tiket * harga_tiket)
            long pendapatan = (long) jumlahTiket * hargaTiket;
            totalPendapatan += pendapatan;
            PdfPCell cellPendapatan = new PdfPCell(new Paragraph("Rp " + nf.format(pendapatan), fontData));
            cellPendapatan.setHorizontalAlignment(Element.ALIGN_CENTER);
            cellPendapatan.setVerticalAlignment(Element.ALIGN_MIDDLE);
            cellPendapatan.setPadding(5);
            table.addCell(cellPendapatan);
        }

        document.add(table);

        // Total di bawah tabel
        Paragraph total = new Paragraph(
            "\nTotal Jumlah Tiket Terjual: " + totalTiket +
            "\nTotal Pendapatan: Rp " + nf.format(totalPendapatan),
            new Font(Font.HELVETICA, 12, Font.BOLD)
        );
        total.setAlignment(Element.ALIGN_RIGHT);
        document.add(total);

        document.close();
        java.awt.Desktop.getDesktop().open(new File(fileName));

        JOptionPane.showMessageDialog(this, "Laporan PDF berhasil dibuat", "Informasi", JOptionPane.INFORMATION_MESSAGE);

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, "Gagal cetak PDF: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }
}
boolean validasiTanggal() {
    if (dcTanggalAwal.getDate() == null || dcTanggalAkhir.getDate() == null) {
        JOptionPane.showMessageDialog(
            this,
            "Tanggal awal dan tanggal akhir tidak boleh kosong!",
            "Peringatan",
            JOptionPane.WARNING_MESSAGE
        );
        return false;
    }
    return true;
}




    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        lblFilterLaporan = new javax.swing.JLabel();
        lblTanggalAwal = new javax.swing.JLabel();
        lblTanggalAkhir = new javax.swing.JLabel();
        dcTanggalAwal = new com.toedter.calendar.JDateChooser();
        dcTanggalAkhir = new com.toedter.calendar.JDateChooser();
        btnLaporanObjekWisata = new javax.swing.JButton();
        btnLaporanKeuanganWisata = new javax.swing.JButton();
        jButton1 = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(204, 204, 204));
        jPanel1.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        lblFilterLaporan.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblFilterLaporan.setText("Filter Laporan :");

        lblTanggalAwal.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        lblTanggalAwal.setText("Tanggal Awal :");

        lblTanggalAkhir.setFont(new java.awt.Font("Segoe UI", 3, 12)); // NOI18N
        lblTanggalAkhir.setText("Tanggal Akhir :");

        btnLaporanObjekWisata.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLaporanObjekWisata.setText("LAPORAN OBJEK WISATA");
        btnLaporanObjekWisata.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLaporanObjekWisataActionPerformed(evt);
            }
        });

        btnLaporanKeuanganWisata.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLaporanKeuanganWisata.setText("LAPORAN KEUANGAN WISATA");
        btnLaporanKeuanganWisata.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnLaporanKeuanganWisata.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnLaporanKeuanganWisataActionPerformed(evt);
            }
        });

        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Exit.png"))); // NOI18N
        jButton1.setText("KELUAR");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel1.setText("FORMULIR");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel2.setText("LAPORAN");

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/WAM copy.png"))); // NOI18N
        jLabel3.setText("jLabel3");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel2)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btnLaporanObjekWisata, javax.swing.GroupLayout.PREFERRED_SIZE, 220, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(68, 68, 68)
                                .addComponent(btnLaporanKeuanganWisata, javax.swing.GroupLayout.PREFERRED_SIZE, 221, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 127, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lblFilterLaporan, javax.swing.GroupLayout.PREFERRED_SIZE, 131, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(lblTanggalAwal, javax.swing.GroupLayout.PREFERRED_SIZE, 109, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(lblTanggalAkhir, javax.swing.GroupLayout.PREFERRED_SIZE, 91, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(32, 32, 32)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(dcTanggalAwal, javax.swing.GroupLayout.DEFAULT_SIZE, 200, Short.MAX_VALUE)
                                            .addComponent(dcTanggalAkhir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))
                                .addGap(168, 168, 168))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 65, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel1)))
                .addContainerGap(20, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 20, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3))
                .addGap(10, 10, 10)
                .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(lblFilterLaporan)
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(lblTanggalAwal)
                    .addComponent(dcTanggalAwal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(24, 24, 24)
                        .addComponent(lblTanggalAkhir)
                        .addGap(38, 38, 38))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(dcTanggalAkhir, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(30, 30, 30)))
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnLaporanObjekWisata, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLaporanKeuanganWisata, javax.swing.GroupLayout.PREFERRED_SIZE, 84, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(21, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(20, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(21, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnLaporanObjekWisataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLaporanObjekWisataActionPerformed
        // TODO add your handling code here:
        if (!validasiTanggal()) {
        return; // STOP jika tanggal kosong
    }
    cetakPDFObjekWisata();
    }//GEN-LAST:event_btnLaporanObjekWisataActionPerformed

    private void btnLaporanKeuanganWisataActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLaporanKeuanganWisataActionPerformed
        // TODO add your handling code here:
        if (!validasiTanggal()) {
        return; // STOP jika tanggal kosong
    }
    cetakPDFKeuanganWisata();
    }//GEN-LAST:event_btnLaporanKeuanganWisataActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        this.dispose();
    }//GEN-LAST:event_jButton1ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(FrmLaporan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FrmLaporan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FrmLaporan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FrmLaporan.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FrmLaporan().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLaporanKeuanganWisata;
    private javax.swing.JButton btnLaporanObjekWisata;
    private com.toedter.calendar.JDateChooser dcTanggalAkhir;
    private com.toedter.calendar.JDateChooser dcTanggalAwal;
    private javax.swing.JButton jButton1;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblFilterLaporan;
    private javax.swing.JLabel lblTanggalAkhir;
    private javax.swing.JLabel lblTanggalAwal;
    // End of variables declaration//GEN-END:variables
}
