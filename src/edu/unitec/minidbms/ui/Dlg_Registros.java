package edu.unitec.minidbms.ui;

import edu.unitec.minidbms.modelo.Campo;
import edu.unitec.minidbms.modelo.Registro;
import java.util.ArrayList;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class Dlg_Registros extends javax.swing.JDialog {

    public Dlg_Registros(FormPrincipal parent, boolean modal, int modo) {
        this(parent, modal, modo, null);
    }

    public Dlg_Registros(FormPrincipal parent, boolean modal, int modo, Registro reg) {
        super(parent, modal);
        this.ventanaPadre = parent;
        this.oldRegistro = reg;
        this.campos = parent.getArchivo().getMetadataActual().getCampos();
        initComponents();
        if (modo == 0) {
            armarTablaNueva();
        } else {
            armarTablasModificar();
        }
        tab_opcionesRegistros.setSelectedIndex(modo);
        for (int i = 0; i < tab_opcionesRegistros.getTabCount(); i++) {
            tab_opcionesRegistros.setEnabledAt(i, i == modo); // deja activa solo la pestana que se esta usando
        }
        this.setLocationRelativeTo(parent);
    }

    // pone los nombres de los campos como columnas y agrega 1 fila vacia para llenar
    private void armarTablaNueva() {
        DefaultTableModel modelo = new DefaultTableModel();
        Object[] fila = new Object[campos.size()];
        for (int i = 0; i < campos.size(); i++) {
            Campo c = campos.get(i);
            modelo.addColumn(c.getNombre());
            if (c.getValorPred() != null && !c.getValorPred().equals("")) {
                fila[i] = c.getValorPred();
            } else {
                fila[i] = "";
            }
        }
        modelo.addRow(fila);
        tbl_Introducir.setModel(modelo);
    }

    // llena la tabla de arriba con el registro viejo y la de abajo para editarlo
    private void armarTablasModificar() {
        DefaultTableModel modViejo = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        DefaultTableModel modNuevo = new DefaultTableModel();

        Object[] filaV = new Object[campos.size()];
        Object[] filaN = new Object[campos.size()];
        for (int i = 0; i < campos.size(); i++) {
            modViejo.addColumn(campos.get(i).getNombre());
            modNuevo.addColumn(campos.get(i).getNombre());
            Object v = (oldRegistro != null && oldRegistro.getValores() != null) ? oldRegistro.getValores().get(i) : null;
            filaV[i] = (v == null) ? "" : v.toString();
            filaN[i] = (v == null) ? "" : v.toString();
        }
        modViejo.addRow(filaV);
        modNuevo.addRow(filaN);
        tbl_RegistroViejo.setModel(modViejo);
        tbl_Modificar.setModel(modNuevo);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tab_opcionesRegistros = new javax.swing.JTabbedPane();
        pnl_Introducir = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPaneIntroducir = new javax.swing.JScrollPane();
        tbl_Introducir = new javax.swing.JTable();
        btn_Cancelar = new javax.swing.JButton();
        btn_Guardar = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        pnl_Modificar = new javax.swing.JPanel();
        jScrollPaneViejo = new javax.swing.JScrollPane();
        tbl_RegistroViejo = new javax.swing.JTable();
        jLabel2 = new javax.swing.JLabel();
        btn_Modificar = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tbl_Modificar = new javax.swing.JTable();
        jLabel3 = new javax.swing.JLabel();
        btn_CancelarModificar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Registros");

        tab_opcionesRegistros.setBackground(new java.awt.Color(255, 232, 240));
        tab_opcionesRegistros.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N

        pnl_Introducir.setBackground(new java.awt.Color(255, 232, 240));

        jLabel1.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N
        jLabel1.setText("Nuevo Registro");

        tbl_Introducir.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        tbl_Introducir.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tbl_Introducir.setRowHeight(28);
        jScrollPaneIntroducir.setViewportView(tbl_Introducir);

        btn_Cancelar.setBackground(new java.awt.Color(252, 205, 222));
        btn_Cancelar.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_Cancelar.setText("Cerrar");
        btn_Cancelar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_CancelarActionPerformed(evt);
            }
        });

        btn_Guardar.setBackground(new java.awt.Color(244, 143, 177));
        btn_Guardar.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_Guardar.setText("Guardar");
        btn_Guardar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_GuardarActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        jLabel4.setText("Llene los datos en la fila (fechas AAAA-MM-DD) y presione Enter o Guardar:");

        javax.swing.GroupLayout pnl_IntroducirLayout = new javax.swing.GroupLayout(pnl_Introducir);
        pnl_Introducir.setLayout(pnl_IntroducirLayout);
        pnl_IntroducirLayout.setHorizontalGroup(
            pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_IntroducirLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPaneIntroducir, javax.swing.GroupLayout.DEFAULT_SIZE, 590, Short.MAX_VALUE)
                    .addGroup(pnl_IntroducirLayout.createSequentialGroup()
                        .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel4)
                            .addGroup(pnl_IntroducirLayout.createSequentialGroup()
                                .addComponent(btn_Guardar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(15, 15, 15)
                                .addComponent(btn_Cancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );
        pnl_IntroducirLayout.setVerticalGroup(
            pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_IntroducirLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel1)
                .addGap(8, 8, 8)
                .addComponent(jLabel4)
                .addGap(12, 12, 12)
                .addComponent(jScrollPaneIntroducir, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20)
                .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_Guardar, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_Cancelar, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(50, Short.MAX_VALUE))
        );

        tab_opcionesRegistros.addTab("Introducir", pnl_Introducir);

        pnl_Modificar.setBackground(new java.awt.Color(255, 232, 240));

        tbl_RegistroViejo.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        tbl_RegistroViejo.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tbl_RegistroViejo.setRowHeight(26);
        jScrollPaneViejo.setViewportView(tbl_RegistroViejo);

        jLabel2.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        jLabel2.setText("Datos actuales:");

        btn_Modificar.setBackground(new java.awt.Color(244, 143, 177));
        btn_Modificar.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_Modificar.setText("Modificar");
        btn_Modificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_ModificarActionPerformed(evt);
            }
        });

        tbl_Modificar.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        tbl_Modificar.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tbl_Modificar.setRowHeight(26);
        jScrollPane3.setViewportView(tbl_Modificar);

        jLabel3.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        jLabel3.setText("Nuevos datos:");

        btn_CancelarModificar.setBackground(new java.awt.Color(252, 205, 222));
        btn_CancelarModificar.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_CancelarModificar.setText("Cerrar");
        btn_CancelarModificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_CancelarModificarActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnl_ModificarLayout = new javax.swing.GroupLayout(pnl_Modificar);
        pnl_Modificar.setLayout(pnl_ModificarLayout);
        pnl_ModificarLayout.setHorizontalGroup(
            pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ModificarLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPaneViejo, javax.swing.GroupLayout.DEFAULT_SIZE, 590, Short.MAX_VALUE)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 590, Short.MAX_VALUE)
                    .addGroup(pnl_ModificarLayout.createSequentialGroup()
                        .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addGroup(pnl_ModificarLayout.createSequentialGroup()
                                .addComponent(btn_Modificar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(15, 15, 15)
                                .addComponent(btn_CancelarModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(20, 20, 20))
        );
        pnl_ModificarLayout.setVerticalGroup(
            pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ModificarLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(jLabel2)
                .addGap(6, 6, 6)
                .addComponent(jScrollPaneViejo, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(jLabel3)
                .addGap(6, 6, 6)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_Modificar, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_CancelarModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(18, Short.MAX_VALUE))
        );

        tab_opcionesRegistros.addTab("Modificar", pnl_Modificar);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tab_opcionesRegistros)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tab_opcionesRegistros)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_GuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_GuardarActionPerformed
        // TODO add your handling code here:
        try {
            ArrayList<String> datos = leerFila(tbl_Introducir);
            this.registroGuardado = ventanaPadre.getArchivoDatos().insertarRegistro(datos);
            this.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_GuardarActionPerformed

    private void btn_CancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CancelarActionPerformed
        // TODO add your handling code here:
        this.dispose();
    }//GEN-LAST:event_btn_CancelarActionPerformed

    private void btn_ModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ModificarActionPerformed
        // TODO add your handling code here:
        try {
            ArrayList<String> datos = leerFila(tbl_Modificar);
            this.registroGuardado = ventanaPadre.getArchivoDatos().modificarRegistro(oldRegistro.getOffset(), datos);
            this.modificado = true;
            this.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_ModificarActionPerformed

    private void btn_CancelarModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CancelarModificarActionPerformed
        // TODO add your handling code here:
        this.dispose();
    }//GEN-LAST:event_btn_CancelarModificarActionPerformed

    // saca los textos escritos en la fila 0 de la tabla
    private ArrayList<String> leerFila(JTable tabla) throws Exception {
        if (tabla.isEditing() && tabla.getCellEditor() != null) {
            tabla.getCellEditor().stopCellEditing(); // guarda lo que se estaba escribiendo en la celda
        }
        ArrayList<String> valores = new ArrayList<>();
        for (int i = 0; i < campos.size(); i++) {
            Object v = tabla.getValueAt(0, i);
            String txt = (v == null) ? "" : v.toString().trim();
            if (txt.contains("|")) {
                throw new Exception("No se puede usar el caracter |");
            }
            valores.add(txt);
        }
        return valores;
    }

    public Registro getRegistroGuardado() {
        return registroGuardado;
    }

    public boolean isModificado() {
        return modificado;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_Cancelar;
    private javax.swing.JButton btn_CancelarModificar;
    private javax.swing.JButton btn_Guardar;
    private javax.swing.JButton btn_Modificar;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPaneIntroducir;
    private javax.swing.JScrollPane jScrollPaneViejo;
    private javax.swing.JPanel pnl_Introducir;
    private javax.swing.JPanel pnl_Modificar;
    private javax.swing.JTabbedPane tab_opcionesRegistros;
    private javax.swing.JTable tbl_Introducir;
    private javax.swing.JTable tbl_Modificar;
    private javax.swing.JTable tbl_RegistroViejo;
    // End of variables declaration//GEN-END:variables

    FormPrincipal ventanaPadre;
    ArrayList<Campo> campos;
    Registro registroGuardado = null;
    Registro oldRegistro = null;
    boolean modificado = false;
}
