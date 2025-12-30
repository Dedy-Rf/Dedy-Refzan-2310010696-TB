package form;


import config.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import javax.swing.JOptionPane;
import java.sql.ResultSet;
import javax.swing.table.DefaultTableModel;
import java.sql.Statement;
import java.awt.event.ItemEvent;
import java.text.SimpleDateFormat;

public class FrmTransaksi extends javax.swing.JFrame {

   Connection conn = Koneksi.getConnection();
   
   int idWisata;
   int idTransaksi; // 🔑 untuk edit & hapus
   
    public FrmTransaksi() {
     initComponents();

    txtHargaTiket.setEditable(false);
    txtHargaTiket.setFocusable(false);
    txtHargaTiket.setBackground(new java.awt.Color(230, 230, 230));
    tampilObjekWisata();
    isiComboObjekWisata();
    tampilDataTransaksi();
    setLocationRelativeTo(null);
}
   
   void tampilDataTransaksi() {

    DefaultTableModel model = new DefaultTableModel();
    model.addColumn("ID");
    model.addColumn("Tanggal");
    model.addColumn("Nama Pengunjung");
    model.addColumn("Objek Wisata");
    model.addColumn("Jumlah Tiket");
    model.addColumn("Total Bayar");

    try {
        String sql = "SELECT t.id_transaksi, t.tanggal, t.nama_pengunjung, "
                   + "o.nama_wisata, t.jumlah_tiket, t.total_bayar "
                   + "FROM transaksi_kunjungan t "
                   + "JOIN objek_wisata o ON t.id_wisata = o.id_wisata "
                   + "ORDER BY t.id_transaksi DESC";

        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        SimpleDateFormat tampilTanggal = new SimpleDateFormat("dd-MM-yyyy");

    while (rs.next()) {

    java.sql.Date tglSQL = rs.getDate("tanggal");
    String tglTampil = tampilTanggal.format(tglSQL);

    model.addRow(new Object[]{
        rs.getInt("id_transaksi"),
        tglTampil, // 🔑 tanggal sudah diformat
        rs.getString("nama_pengunjung"),
        rs.getString("nama_wisata"),
        rs.getInt("jumlah_tiket"),
        rs.getInt("total_bayar")
    });
}

        tblTransaksi.setModel(model);
        aturLebarKolomTabel();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
                "Gagal menampilkan data: " + e.getMessage());
    }
}
    
   void tampilObjekWisata() {
    try {
        cmbObjekWisata.removeAllItems();
        cmbObjekWisata.addItem("Pilih Objek Wisata");

        String sql = "SELECT id_wisata, nama_wisata, harga_tiket FROM objek_wisata";
        Statement st = conn.createStatement();
        ResultSet rs = st.executeQuery(sql);

        while (rs.next()) {
            cmbObjekWisata.addItem(rs.getString("nama_wisata"));
        }
    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}
    
    // ============================
    // METHOD SIMPAN TRANSAKSI
    // ============================
    void simpan() {
    try {
        if (jDateTanggalKunjungan.getDate() == null) {
            JOptionPane.showMessageDialog(this, "Tanggal kunjungan harus diisi!");
            return;
        }

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String tanggal = sdf.format(jDateTanggalKunjungan.getDate());

        String sql = "INSERT INTO transaksi_kunjungan "
                   + "(tanggal, nama_pengunjung, id_wisata, jumlah_tiket, total_bayar) "
                   + "VALUES (?, ?, ?, ?, ?)";

        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, tanggal); // 🔑 dari JDateChooser
        ps.setString(2, txtNamaPengunjung.getText());
        ps.setInt(3, idWisata);
        ps.setInt(4, Integer.parseInt(txtJumlahTiket.getText()));
        ps.setInt(5, Integer.parseInt(txtTotalBayar.getText()));

        ps.executeUpdate();

        JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan");

        tampilDataTransaksi();
        resetForm();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}

    // ============================
    // METHOD HITUNG TOTAL BAYAR
    // ============================
    void hitungTotalBayar() {
        try {
            int hargaTiket = Integer.parseInt(txtHargaTiket.getText());
            int jumlahTiket = Integer.parseInt(txtJumlahTiket.getText());

            int totalBayar = hargaTiket * jumlahTiket;

            txtTotalBayar.setText(String.valueOf(totalBayar));

        } catch (Exception e) {
            txtTotalBayar.setText("0");
        }
    }
    
     // ============================
    // METHOD RESET FORM
    // ============================
    void resetForm() {
        txtNamaPengunjung.setText("");
        txtHargaTiket.setText("");
        txtJumlahTiket.setText("");
        txtTotalBayar.setText("");
        cmbObjekWisata.setSelectedIndex(0);
        jDateTanggalKunjungan.setDate(null);
        txtNamaPengunjung.requestFocus();
    }
    
    void isiComboObjekWisata() {
    try {
        cmbObjekWisata.removeAllItems();
        cmbObjekWisata.addItem("Pilih Objek Wisata");

        String sql = "SELECT id_wisata, nama_wisata FROM objek_wisata";
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            cmbObjekWisata.addItem(rs.getString("nama_wisata"));
        }

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}

    void edit() {
    try {
        String sql = "UPDATE transaksi_kunjungan "
                   + "SET nama_pengunjung=?, id_wisata=?, jumlah_tiket=?, total_bayar=? "
                   + "WHERE id_transaksi=?";

        PreparedStatement ps = conn.prepareStatement(sql);
        ps.setString(1, txtNamaPengunjung.getText());
        ps.setInt(2, idWisata);
        ps.setInt(3, Integer.parseInt(txtJumlahTiket.getText()));
        ps.setInt(4, Integer.parseInt(txtTotalBayar.getText()));
        ps.setInt(5, idTransaksi);

        ps.executeUpdate();
        JOptionPane.showMessageDialog(this, "Data berhasil diupdate");

        tampilDataTransaksi();
        resetForm();

    } catch (Exception e) {
        JOptionPane.showMessageDialog(this, e.getMessage());
    }
}
    
    void hapus() {
    int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus data ini?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
    );

    if (konfirmasi == JOptionPane.YES_OPTION) {
        try {
            String sql = "DELETE FROM transaksi_kunjungan WHERE id_transaksi=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, idTransaksi);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data berhasil dihapus");

            tampilDataTransaksi();
            resetForm();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
}
    
    void aturLebarKolomTabel() {
    tblTransaksi.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);

    tblTransaksi.getColumnModel().getColumn(0).setPreferredWidth(50);   // ID
    tblTransaksi.getColumnModel().getColumn(1).setPreferredWidth(100);  // Tanggal
    tblTransaksi.getColumnModel().getColumn(2).setPreferredWidth(120);  // Nama Pengunjung
    tblTransaksi.getColumnModel().getColumn(3).setPreferredWidth(150);  // Objek Wisata (LEBAR)
    tblTransaksi.getColumnModel().getColumn(4).setPreferredWidth(80);  // Jumlah Tiket
    tblTransaksi.getColumnModel().getColumn(5).setPreferredWidth(120);  // Total Bayar
}
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        txtNamaPengunjung = new javax.swing.JTextField();
        cmbObjekWisata = new javax.swing.JComboBox<>();
        txtHargaTiket = new javax.swing.JTextField();
        txtJumlahTiket = new javax.swing.JTextField();
        txtTotalBayar = new javax.swing.JTextField();
        btnSimpanTransaksi = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTransaksi = new javax.swing.JTable();
        jButton1 = new javax.swing.JButton();
        btnEdit = new javax.swing.JButton();
        btnHapus = new javax.swing.JButton();
        jDateTanggalKunjungan = new com.toedter.calendar.JDateChooser();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBorder(new javax.swing.border.SoftBevelBorder(javax.swing.border.BevelBorder.RAISED));

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel2.setText("Nama Pengunjung :");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel3.setText("Objek Wisata :");

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel4.setText("Harga Tiket :");

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel5.setText("Jumlah Tiket :");

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel6.setText("Total Bayar :");

        txtNamaPengunjung.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txtNamaPengunjungActionPerformed(evt);
            }
        });

        cmbObjekWisata.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cmbObjekWisata.addItemListener(new java.awt.event.ItemListener() {
            public void itemStateChanged(java.awt.event.ItemEvent evt) {
                cmbObjekWisataItemStateChanged(evt);
            }
        });

        txtHargaTiket.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                txtHargaTiketMouseClicked(evt);
            }
        });

        txtJumlahTiket.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtJumlahTiketKeyReleased(evt);
            }
        });

        btnSimpanTransaksi.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnSimpanTransaksi.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Simpan.png"))); // NOI18N
        btnSimpanTransaksi.setText("SIMPAN TRANSAKSI");
        btnSimpanTransaksi.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnSimpanTransaksiActionPerformed(evt);
            }
        });

        tblTransaksi.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Tanggal", "Nama Pengunjung", "Objek Wisata", "Jumlah Tiket", "Total Bayar"
            }
        ));
        tblTransaksi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblTransaksiMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblTransaksi);

        jButton1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/Exit.png"))); // NOI18N
        jButton1.setText("KELUAR");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });

        btnEdit.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnEdit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/edit.png"))); // NOI18N
        btnEdit.setText("EDIT");
        btnEdit.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnEditActionPerformed(evt);
            }
        });

        btnHapus.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        btnHapus.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/delete.png"))); // NOI18N
        btnHapus.setText("HAPUS");
        btnHapus.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHapusActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel7.setText("Tanggal  Kunjungan :");

        jLabel8.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel8.setText("FORMULIR");

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel1.setText("TRANSAKSI KUNJUNGAN");

        jLabel9.setIcon(new javax.swing.ImageIcon(getClass().getResource("/images/WAM copy.png"))); // NOI18N

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(23, 23, 23)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel1)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jScrollPane1)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                    .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGap(123, 123, 123)
                                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 99, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 132, Short.MAX_VALUE)
                                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 118, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                            .addComponent(btnSimpanTransaksi, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 87, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel6, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jLabel5, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(jLabel4, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                        .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 124, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(83, 83, 83)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(jDateTanggalKunjungan, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(txtNamaPengunjung)
                                        .addComponent(cmbObjekWisata, 0, 323, Short.MAX_VALUE)
                                        .addComponent(txtHargaTiket)
                                        .addComponent(txtJumlahTiket)
                                        .addComponent(txtTotalBayar))))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel9)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(jLabel8)))
                .addContainerGap(20, Short.MAX_VALUE))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jLabel8)
                    .addComponent(jLabel9))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 14, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 34, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addComponent(jDateTanggalKunjungan, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtNamaPengunjung, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cmbObjekWisata, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtHargaTiket, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtJumlahTiket, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtTotalBayar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btnSimpanTransaksi, javax.swing.GroupLayout.PREFERRED_SIZE, 41, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton1, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnEdit, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnHapus, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(21, 21, 21))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(17, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void txtNamaPengunjungActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNamaPengunjungActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNamaPengunjungActionPerformed

    private void btnSimpanTransaksiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSimpanTransaksiActionPerformed
        // TODO add your handling code here:
         simpan();
    }//GEN-LAST:event_btnSimpanTransaksiActionPerformed

    private void cmbObjekWisataItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbObjekWisataItemStateChanged
        // TODO add your handling code here:
       if (evt.getStateChange() == ItemEvent.SELECTED) {

        if (cmbObjekWisata.getSelectedIndex() == 0) {
            txtHargaTiket.setText("");
            return;
        }

        try {
            String sql = "SELECT id_wisata, harga_tiket "
                       + "FROM objek_wisata WHERE nama_wisata=?";

            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, cmbObjekWisata.getSelectedItem().toString());
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                idWisata = rs.getInt("id_wisata");
                int harga = rs.getInt("harga_tiket");

                txtHargaTiket.setText(String.valueOf(harga));
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        }
    }
    }//GEN-LAST:event_cmbObjekWisataItemStateChanged

    private void txtJumlahTiketKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtJumlahTiketKeyReleased
        // TODO add your handling code here:
        hitungTotalBayar();
    }//GEN-LAST:event_txtJumlahTiketKeyReleased

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        // TODO add your handling code here:
        this.dispose();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void tblTransaksiMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblTransaksiMouseClicked
        // TODO add your handling code here:
        int baris = tblTransaksi.getSelectedRow();

    idTransaksi = Integer.parseInt(
        tblTransaksi.getValueAt(baris, 0).toString()
    );

    txtNamaPengunjung.setText(
        tblTransaksi.getValueAt(baris, 2).toString()
    );

    cmbObjekWisata.setSelectedItem(
        tblTransaksi.getValueAt(baris, 3).toString()
    );

    txtJumlahTiket.setText(
        tblTransaksi.getValueAt(baris, 4).toString()
    );

    txtTotalBayar.setText(
        tblTransaksi.getValueAt(baris, 5).toString()
    );
    
    txtHargaTiket.setEditable(false);
    }//GEN-LAST:event_tblTransaksiMouseClicked

    private void btnEditActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditActionPerformed
        // TODO add your handling code here:
        if (idTransaksi == 0) {
        JOptionPane.showMessageDialog(this, "Pilih data terlebih dahulu!");
        return;
    }
    edit();
    }//GEN-LAST:event_btnEditActionPerformed

    private void btnHapusActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHapusActionPerformed
        // TODO add your handling code here:
         if (idTransaksi == 0) {
        JOptionPane.showMessageDialog(this, "Pilih data terlebih dahulu!");
        return;
    }
    hapus();
    }//GEN-LAST:event_btnHapusActionPerformed

    private void txtHargaTiketMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_txtHargaTiketMouseClicked
        // TODO add your handling code here:
        JOptionPane.showMessageDialog(
        this,
        "Harga tiket tidak dapat diubah.\n"
      + "Silakan pilih Objek Wisata untuk mengubah harga.",
        "Informasi",
        JOptionPane.WARNING_MESSAGE
    );
    }//GEN-LAST:event_txtHargaTiketMouseClicked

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
            java.util.logging.Logger.getLogger(FrmTransaksi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(FrmTransaksi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(FrmTransaksi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(FrmTransaksi.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FrmTransaksi().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnEdit;
    private javax.swing.JButton btnHapus;
    private javax.swing.JButton btnSimpanTransaksi;
    private javax.swing.JComboBox<String> cmbObjekWisata;
    private javax.swing.JButton jButton1;
    private com.toedter.calendar.JDateChooser jDateTanggalKunjungan;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblTransaksi;
    private javax.swing.JTextField txtHargaTiket;
    private javax.swing.JTextField txtJumlahTiket;
    private javax.swing.JTextField txtNamaPengunjung;
    private javax.swing.JTextField txtTotalBayar;
    // End of variables declaration//GEN-END:variables
}
