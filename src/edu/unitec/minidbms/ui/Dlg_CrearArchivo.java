package edu.unitec.minidbms.ui;

import edu.unitec.minidbms.modelo.PoliticaDeReutilizacion;
import java.io.File;
import javax.swing.JOptionPane;

public class Dlg_CrearArchivo extends javax.swing.JDialog {

    String nombre;
    String fileDirectory;
    PoliticaDeReutilizacion politica;
    boolean valid;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Dlg_CrearArchivo.class.getName());

    public Dlg_CrearArchivo(java.awt.Frame parent, boolean modal) {
        super(parent, modal);
        initComponents();
        this.setLocationRelativeTo(parent);
        this.setLocation(this.getX() + 35, this.getY() + 30);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnl_backgroud = new javax.swing.JPanel();
        lbl_Titulo = new javax.swing.JLabel();
        lbl_Nombre = new javax.swing.JLabel();
        lbl_Carpeta = new javax.swing.JLabel();
        lbl_PoliticaReutilizacion = new javax.swing.JLabel();
        fld_nombre = new javax.swing.JTextField();
        fld_carpeta = new javax.swing.JTextField();
        cmb_politicaReuti = new javax.swing.JComboBox<>();
        btn_FileChooser = new javax.swing.JButton();
        btn_CrearArchivo = new javax.swing.JButton();
        btn_Cancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Crear Archivo");

        pnl_backgroud.setBackground(new java.awt.Color(255, 232, 240));

        lbl_Titulo.setFont(new java.awt.Font("Century Gothic", 1, 19));
        lbl_Titulo.setForeground(new java.awt.Color(74, 14, 46));
        lbl_Titulo.setText("Crear Nuevo Archivo");

        lbl_Nombre.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lbl_Nombre.setForeground(new java.awt.Color(92, 29, 64));
        lbl_Nombre.setText("Nombre:");

        lbl_Carpeta.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lbl_Carpeta.setForeground(new java.awt.Color(92, 29, 64));
        lbl_Carpeta.setText("Carpeta:");

        lbl_PoliticaReutilizacion.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lbl_PoliticaReutilizacion.setForeground(new java.awt.Color(92, 29, 64));
        lbl_PoliticaReutilizacion.setText("Politica de Reutilizacion:");

        fld_nombre.setBackground(new java.awt.Color(255, 250, 252));
        fld_nombre.setFont(new java.awt.Font("Segoe UI", 0, 13));
        fld_nombre.setForeground(new java.awt.Color(60, 10, 38));
        fld_nombre.setPreferredSize(new java.awt.Dimension(210, 32));

        fld_carpeta.setEditable(false);
        fld_carpeta.setBackground(new java.awt.Color(255, 250, 252));
        fld_carpeta.setFont(new java.awt.Font("Segoe UI", 0, 13));
        fld_carpeta.setForeground(new java.awt.Color(60, 10, 38));
        fld_carpeta.setPreferredSize(new java.awt.Dimension(170, 32));

        cmb_politicaReuti.setBackground(new java.awt.Color(255, 250, 252));
        cmb_politicaReuti.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmb_politicaReuti.setForeground(new java.awt.Color(60, 10, 38));
        cmb_politicaReuti.setModel(new javax.swing.DefaultComboBoxModel<>(PoliticaDeReutilizacion.values()));
        cmb_politicaReuti.setPreferredSize(new java.awt.Dimension(170, 32));

        btn_FileChooser.setBackground(new java.awt.Color(252, 205, 222));
        btn_FileChooser.setFont(new java.awt.Font("Century Gothic", 1, 13));
        btn_FileChooser.setForeground(new java.awt.Color(60, 10, 38));
        btn_FileChooser.setText("...");
        btn_FileChooser.setFocusPainted(false);
        btn_FileChooser.setPreferredSize(new java.awt.Dimension(42, 32));
        btn_FileChooser.addActionListener(this::btn_FileChooserActionPerformed);

        btn_CrearArchivo.setBackground(new java.awt.Color(244, 143, 177));
        btn_CrearArchivo.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_CrearArchivo.setForeground(new java.awt.Color(60, 10, 38));
        btn_CrearArchivo.setText("Crear");
        btn_CrearArchivo.setFocusPainted(false);
        btn_CrearArchivo.setPreferredSize(new java.awt.Dimension(120, 44));
        btn_CrearArchivo.addActionListener(this::btn_CrearArchivoActionPerformed);

        btn_Cancelar.setBackground(new java.awt.Color(248, 175, 198));
        btn_Cancelar.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_Cancelar.setForeground(new java.awt.Color(60, 10, 38));
        btn_Cancelar.setText("Cancelar");
        btn_Cancelar.setFocusPainted(false);
        btn_Cancelar.setPreferredSize(new java.awt.Dimension(120, 44));
        btn_Cancelar.addActionListener(this::btn_CancelarActionPerformed);

        javax.swing.GroupLayout pnl_backgroudLayout = new javax.swing.GroupLayout(pnl_backgroud);
        pnl_backgroud.setLayout(pnl_backgroudLayout);
        pnl_backgroudLayout.setHorizontalGroup(
            pnl_backgroudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_backgroudLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(pnl_backgroudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_Titulo)
                    .addGroup(pnl_backgroudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                        .addGroup(pnl_backgroudLayout.createSequentialGroup()
                            .addComponent(btn_CrearArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGap(16, 16, 16)
                            .addComponent(btn_Cancelar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(pnl_backgroudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(pnl_backgroudLayout.createSequentialGroup()
                                .addComponent(lbl_PoliticaReutilizacion)
                                .addGap(18, 18, 18)
                                .addComponent(cmb_politicaReuti, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                            .addGroup(pnl_backgroudLayout.createSequentialGroup()
                                .addGroup(pnl_backgroudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lbl_Nombre)
                                    .addComponent(lbl_Carpeta))
                                .addGap(24, 24, 24)
                                .addGroup(pnl_backgroudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addGroup(pnl_backgroudLayout.createSequentialGroup()
                                        .addComponent(fld_carpeta, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(8, 8, 8)
                                        .addComponent(btn_FileChooser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(fld_nombre, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))))
                .addContainerGap(24, Short.MAX_VALUE))
        );
        pnl_backgroudLayout.setVerticalGroup(
            pnl_backgroudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_backgroudLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lbl_Titulo)
                .addGap(22, 22, 22)
                .addGroup(pnl_backgroudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbl_Nombre)
                    .addComponent(fld_nombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addGroup(pnl_backgroudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbl_Carpeta)
                    .addComponent(fld_carpeta, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_FileChooser, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addGroup(pnl_backgroudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbl_PoliticaReutilizacion)
                    .addComponent(cmb_politicaReuti, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(26, 26, 26)
                .addGroup(pnl_backgroudLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_CrearArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_Cancelar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(22, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnl_backgroud, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnl_backgroud, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_CancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CancelarActionPerformed
        this.dispose();
    }//GEN-LAST:event_btn_CancelarActionPerformed

    private void btn_CrearArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CrearArchivoActionPerformed
        this.valid = false;
        this.nombre = fld_nombre.getText();
        if (nombre.isBlank()) {
            JOptionPane.showMessageDialog(this, "Nombre esta en blanco!");
            return;
        }
        this.fileDirectory = fld_carpeta.getText();
        if (fileDirectory.isBlank()) {
            JOptionPane.showMessageDialog(this, "Directorio esta en blanco!");
            return;
        }
        this.politica = cmb_politicaReuti.getItemAt(cmb_politicaReuti.getSelectedIndex());
        this.valid = true;
        this.dispose();
        this.setVisible(false);
    }//GEN-LAST:event_btn_CrearArchivoActionPerformed

    private void btn_FileChooserActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_FileChooserActionPerformed
        javax.swing.JFileChooser fileChooser = new javax.swing.JFileChooser();
        fileChooser.setFileSelectionMode(javax.swing.JFileChooser.DIRECTORIES_ONLY);
        fileChooser.setDialogTitle("Seleccionar Donde Guardar Archivo");

        int result = fileChooser.showOpenDialog(this);
        if (result == javax.swing.JFileChooser.APPROVE_OPTION) {
            File selectedFile = fileChooser.getSelectedFile();
            fld_carpeta.setText(selectedFile.getAbsolutePath());
        }
    }//GEN-LAST:event_btn_FileChooserActionPerformed

    public String getNombre() {
        return nombre;
    }

    public String getDirectory() {
        return fileDirectory;
    }

    public PoliticaDeReutilizacion getPolitica() {
        return politica;
    }

    public boolean getValid() {
        return valid;
    }

    public static void main(String args[]) {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                Dlg_CrearArchivo dialog = new Dlg_CrearArchivo(new javax.swing.JFrame(), true);
                dialog.addWindowListener(new java.awt.event.WindowAdapter() {
                    @Override
                    public void windowClosing(java.awt.event.WindowEvent e) {
                        System.exit(0);
                    }
                });
                dialog.setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_Cancelar;
    private javax.swing.JButton btn_CrearArchivo;
    private javax.swing.JButton btn_FileChooser;
    private javax.swing.JComboBox<PoliticaDeReutilizacion> cmb_politicaReuti;
    private javax.swing.JTextField fld_carpeta;
    private javax.swing.JTextField fld_nombre;
    private javax.swing.JLabel lbl_Carpeta;
    private javax.swing.JLabel lbl_Nombre;
    private javax.swing.JLabel lbl_PoliticaReutilizacion;
    private javax.swing.JLabel lbl_Titulo;
    private javax.swing.JPanel pnl_backgroud;
    // End of variables declaration//GEN-END:variables
}
