package edu.unitec.minidbms.ui;

import edu.unitec.minidbms.modelo.*;
import java.util.ArrayList;
import javax.swing.DefaultListModel;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

public class Dlg_Campos extends javax.swing.JDialog {

    public Dlg_Campos(FormPrincipal parent, boolean modal, int modo) {
        super(parent, modal);
        this.ventanaPadre = parent;
        this.campos = parent.getArchivo().getMetadataActual().getCampos();
        initComponents();
        cargarDatosCampos();
        jTabbedPane1.setSelectedIndex(modo); // abre la pestana segun el boton que tocaron
        for (int i = 0; i < jTabbedPane1.getTabCount(); i++) {
            jTabbedPane1.setEnabledAt(i, i == modo); // deshabilita las demas pestanas
        }
        ocultarSegunTipoCrear();
        ocultarSegunTipoModificar();
        this.setLocationRelativeTo(parent);
    }

    // llena las dos listas y la tabla con los campos actuales
    private void cargarDatosCampos() {
        DefaultListModel<Campo> modLista = new DefaultListModel<>();
        DefaultTableModel modTabla = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        modTabla.addColumn("Nombre");
        modTabla.addColumn("Tipo");
        modTabla.addColumn("Tamano");
        modTabla.addColumn("Llave");
        modTabla.addColumn("Obligatorio");

        for (int i = 0; i < campos.size(); i++) {
            Campo c = campos.get(i);
            modLista.addElement(c);
            modTabla.addRow(new Object[]{
                c.getNombre(),
                c.getTipoDato(),
                c.getLongitudMax(),
                c.getEsLlave() ? "Primaria" : "No",
                c.isObligatorio() ? "Si" : "No"
            });
        }
        lst_campos.setModel(modLista);
        lst_camposBorrar.setModel(modLista);
        tbl_Campos.setModel(modTabla);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        pnl_Crear = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txt_nombreCrear = new javax.swing.JTextField();
        cb_llavePrimaria = new javax.swing.JCheckBox();
        jLabel2 = new javax.swing.JLabel();
        cmb_tipoDatoCrear = new javax.swing.JComboBox<>();
        btn_Crear = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        spn_longitudMaxCrear = new javax.swing.JSpinner();
        cb_obligatoria = new javax.swing.JCheckBox();
        jLabel5 = new javax.swing.JLabel();
        txt_valoresEnumCrear = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txt_valorPred = new javax.swing.JTextField();
        pnl_Modificar = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        lst_campos = new javax.swing.JList<>();
        jLabel6 = new javax.swing.JLabel();
        txt_nombre = new javax.swing.JTextField();
        btn_modificar = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        cmb_tipoDato = new javax.swing.JComboBox<>();
        spn_longitudMax = new javax.swing.JSpinner();
        jLabel9 = new javax.swing.JLabel();
        txt_valoresEnum = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        pnl_Borrar = new javax.swing.JPanel();
        btn_Borrar = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        lst_camposBorrar = new javax.swing.JList<>();
        jLabel11 = new javax.swing.JLabel();
        pnl_Listar = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tbl_Campos = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Campos");

        jTabbedPane1.setBackground(new java.awt.Color(255, 232, 240));
        jTabbedPane1.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N

        pnl_Crear.setBackground(new java.awt.Color(255, 232, 240));

        jLabel1.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        jLabel1.setText("Nombre:");

        txt_nombreCrear.setBackground(new java.awt.Color(255, 245, 249));
        txt_nombreCrear.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N

        cb_llavePrimaria.setBackground(new java.awt.Color(255, 232, 240));
        cb_llavePrimaria.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        cb_llavePrimaria.setText("Llave Primaria");
        cb_llavePrimaria.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cb_llavePrimariaActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        jLabel2.setText("Tipo Dato:");

        cmb_tipoDatoCrear.setBackground(new java.awt.Color(255, 245, 249));
        cmb_tipoDatoCrear.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        cmb_tipoDatoCrear.setModel(new javax.swing.DefaultComboBoxModel<>(TipoDato.values()));
        cmb_tipoDatoCrear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmb_tipoDatoCrearActionPerformed(evt);
            }
        });

        btn_Crear.setBackground(new java.awt.Color(244, 143, 177));
        btn_Crear.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_Crear.setText("Crear Campo");
        btn_Crear.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_CrearActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        jLabel3.setText("Tamano (TEXTO):");

        spn_longitudMaxCrear.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        spn_longitudMaxCrear.setModel(new javax.swing.SpinnerNumberModel(20, 1, null, 1));

        cb_obligatoria.setBackground(new java.awt.Color(255, 232, 240));
        cb_obligatoria.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        cb_obligatoria.setText("Obligatorio");

        jLabel5.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        jLabel5.setText("Opciones ENUM:");

        txt_valoresEnumCrear.setBackground(new java.awt.Color(255, 245, 249));
        txt_valoresEnumCrear.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N

        jLabel4.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        jLabel4.setText("Valor por defecto:");

        txt_valorPred.setBackground(new java.awt.Color(255, 245, 249));
        txt_valorPred.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N

        javax.swing.GroupLayout pnl_CrearLayout = new javax.swing.GroupLayout(pnl_Crear);
        pnl_Crear.setLayout(pnl_CrearLayout);
        pnl_CrearLayout.setHorizontalGroup(
            pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_CrearLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnl_CrearLayout.createSequentialGroup()
                        .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel5)
                            .addComponent(jLabel4))
                        .addGap(22, 22, 22)
                        .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txt_nombreCrear)
                            .addComponent(cmb_tipoDatoCrear, 0, 210, Short.MAX_VALUE)
                            .addComponent(spn_longitudMaxCrear)
                            .addComponent(txt_valoresEnumCrear)
                            .addComponent(txt_valorPred)))
                    .addGroup(pnl_CrearLayout.createSequentialGroup()
                        .addComponent(cb_obligatoria)
                        .addGap(25, 25, 25)
                        .addComponent(cb_llavePrimaria))
                    .addComponent(btn_Crear, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(150, Short.MAX_VALUE))
        );
        pnl_CrearLayout.setVerticalGroup(
            pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_CrearLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txt_nombreCrear, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmb_tipoDatoCrear, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(spn_longitudMaxCrear, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txt_valoresEnumCrear, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txt_valorPred, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cb_obligatoria)
                    .addComponent(cb_llavePrimaria))
                .addGap(18, 18, 18)
                .addComponent(btn_Crear, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(26, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Crear", pnl_Crear);

        pnl_Modificar.setBackground(new java.awt.Color(255, 232, 240));

        lst_campos.setBackground(new java.awt.Color(255, 245, 249));
        lst_campos.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        lst_campos.addListSelectionListener(new javax.swing.event.ListSelectionListener() {
            public void valueChanged(javax.swing.event.ListSelectionEvent evt) {
                lst_camposValueChanged(evt);
            }
        });
        jScrollPane1.setViewportView(lst_campos);

        jLabel6.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        jLabel6.setText("Campos:");

        txt_nombre.setBackground(new java.awt.Color(255, 245, 249));
        txt_nombre.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N

        btn_modificar.setBackground(new java.awt.Color(244, 143, 177));
        btn_modificar.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_modificar.setText("Guardar Cambio");
        btn_modificar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_modificarActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        jLabel7.setText("Nombre:");

        jLabel8.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        jLabel8.setText("Tipo:");

        cmb_tipoDato.setBackground(new java.awt.Color(255, 245, 249));
        cmb_tipoDato.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        cmb_tipoDato.setModel(new javax.swing.DefaultComboBoxModel<>(TipoDato.values()));
        cmb_tipoDato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                cmb_tipoDatoActionPerformed(evt);
            }
        });

        spn_longitudMax.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        spn_longitudMax.setModel(new javax.swing.SpinnerNumberModel(1, 0, null, 1));

        jLabel9.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        jLabel9.setText("Tamano:");

        txt_valoresEnum.setBackground(new java.awt.Color(255, 245, 249));
        txt_valoresEnum.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N

        jLabel10.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        jLabel10.setText("Enums (coma):");

        javax.swing.GroupLayout pnl_ModificarLayout = new javax.swing.GroupLayout(pnl_Modificar);
        pnl_Modificar.setLayout(pnl_ModificarLayout);
        pnl_ModificarLayout.setHorizontalGroup(
            pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ModificarLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addGroup(pnl_ModificarLayout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btn_modificar, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnl_ModificarLayout.createSequentialGroup()
                                .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel7)
                                    .addComponent(jLabel8)
                                    .addComponent(jLabel9)
                                    .addComponent(jLabel10))
                                .addGap(18, 18, 18)
                                .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txt_nombre)
                                    .addComponent(cmb_tipoDato, 0, 195, Short.MAX_VALUE)
                                    .addComponent(spn_longitudMax)
                                    .addComponent(txt_valoresEnum))))))
                .addContainerGap(29, Short.MAX_VALUE))
        );
        pnl_ModificarLayout.setVerticalGroup(
            pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ModificarLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(jLabel6)
                .addGap(8, 8, 8)
                .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 225, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnl_ModificarLayout.createSequentialGroup()
                        .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(txt_nombre, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(cmb_tipoDato, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel9)
                            .addComponent(spn_longitudMax, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel10)
                            .addComponent(txt_valoresEnum, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(22, 22, 22)
                        .addComponent(btn_modificar, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(60, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Modificar", pnl_Modificar);

        pnl_Borrar.setBackground(new java.awt.Color(255, 232, 240));

        btn_Borrar.setBackground(new java.awt.Color(244, 143, 177));
        btn_Borrar.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_Borrar.setText("Borrar");
        btn_Borrar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_BorrarActionPerformed(evt);
            }
        });

        lst_camposBorrar.setBackground(new java.awt.Color(255, 245, 249));
        lst_camposBorrar.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        jScrollPane2.setViewportView(lst_camposBorrar);

        jLabel11.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        jLabel11.setText("Seleccione un campo para borrar:");

        javax.swing.GroupLayout pnl_BorrarLayout = new javax.swing.GroupLayout(pnl_Borrar);
        pnl_Borrar.setLayout(pnl_BorrarLayout);
        pnl_BorrarLayout.setHorizontalGroup(
            pnl_BorrarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_BorrarLayout.createSequentialGroup()
                .addGap(25, 25, 25)
                .addGroup(pnl_BorrarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel11)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 250, Short.MAX_VALUE)
                    .addComponent(btn_Borrar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(235, Short.MAX_VALUE))
        );
        pnl_BorrarLayout.setVerticalGroup(
            pnl_BorrarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_BorrarLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel11)
                .addGap(10, 10, 10)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 190, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15)
                .addComponent(btn_Borrar, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(38, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Borrar", pnl_Borrar);

        pnl_Listar.setBackground(new java.awt.Color(255, 232, 240));

        tbl_Campos.setBackground(new java.awt.Color(255, 245, 249));
        tbl_Campos.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        tbl_Campos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane3.setViewportView(tbl_Campos);

        javax.swing.GroupLayout pnl_ListarLayout = new javax.swing.GroupLayout(pnl_Listar);
        pnl_Listar.setLayout(pnl_ListarLayout);
        pnl_ListarLayout.setHorizontalGroup(
            pnl_ListarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 510, Short.MAX_VALUE)
        );
        pnl_ListarLayout.setVerticalGroup(
            pnl_ListarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 327, Short.MAX_VALUE)
        );

        jTabbedPane1.addTab("Listar", pnl_Listar);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_CrearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CrearActionPerformed
        // TODO add your handling code here:
        String nombre = txt_nombreCrear.getText();
        TipoDato td = (TipoDato) cmb_tipoDatoCrear.getSelectedItem();
        int longitud = (td == TipoDato.TEXTO) ? (int) spn_longitudMaxCrear.getValue() : 0;
        boolean oblig = cb_obligatoria.isSelected();
        boolean esLlave = cb_llavePrimaria.isSelected();
        String txtEnums = txt_valoresEnumCrear.getText();
        String valPred = txt_valorPred.getText().trim();

        if (nombre.contains("|") || txtEnums.contains("|") || valPred.contains("|")) {
            JOptionPane.showMessageDialog(this, "No se puede usar el simbolo |");
            return;
        }

        try {
            ArrayList<String> enums = sacarEnums(txtEnums);
            ventanaPadre.getArchivo().crearCampo(nombre, td, longitud, oblig, valPred, esLlave, enums);
            ventanaPadre.actualizarVistaCampos();
            JOptionPane.showMessageDialog(this, "Campo agregado correctamente");
            this.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_CrearActionPerformed

    private void cb_llavePrimariaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_llavePrimariaActionPerformed
        // TODO add your handling code here:
        if (cb_llavePrimaria.isSelected()) {
            cb_obligatoria.setSelected(true); // si es llave primaria marcamos obligatorio
        }
    }//GEN-LAST:event_cb_llavePrimariaActionPerformed

    private void lst_camposValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_lst_camposValueChanged
        // TODO add your handling code here:
        campoElegido = lst_campos.getSelectedValue();
        if (campoElegido == null) {
            return;
        }
        txt_nombre.setText(campoElegido.getNombre());
        cmb_tipoDato.setSelectedItem(campoElegido.getTipoDato());
        spn_longitudMax.setValue(campoElegido.getLongitudMax());
        String textoE = "";
        for (int i = 0; i < campoElegido.getValoresEnum().size(); i++) {
            if (i > 0) {
                textoE += ",";
            }
            textoE += campoElegido.getValoresEnum().get(i);
        }
        txt_valoresEnum.setText(textoE);
    }//GEN-LAST:event_lst_camposValueChanged

    private void cmb_tipoDatoCrearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmb_tipoDatoCrearActionPerformed
        // TODO add your handling code here:
        ocultarSegunTipoCrear();
    }//GEN-LAST:event_cmb_tipoDatoCrearActionPerformed

    private void cmb_tipoDatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmb_tipoDatoActionPerformed
        // TODO add your handling code here:
        ocultarSegunTipoModificar();
    }//GEN-LAST:event_cmb_tipoDatoActionPerformed

    // muestra el tamano solo si es TEXTO y las opciones solo si es ENUM
    private void ocultarSegunTipoCrear() {
        TipoDato td = (TipoDato) cmb_tipoDatoCrear.getSelectedItem();
        jLabel3.setVisible(td == TipoDato.TEXTO);
        spn_longitudMaxCrear.setVisible(td == TipoDato.TEXTO);
        jLabel5.setVisible(td == TipoDato.ENUM);
        txt_valoresEnumCrear.setVisible(td == TipoDato.ENUM);
    }

    private void ocultarSegunTipoModificar() {
        TipoDato td = (TipoDato) cmb_tipoDato.getSelectedItem();
        jLabel9.setVisible(td == TipoDato.TEXTO);
        spn_longitudMax.setVisible(td == TipoDato.TEXTO);
        jLabel10.setVisible(td == TipoDato.ENUM);
        txt_valoresEnum.setVisible(td == TipoDato.ENUM);
    }

    private void btn_BorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_BorrarActionPerformed
        // TODO add your handling code here:
        Campo sel = lst_camposBorrar.getSelectedValue();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un campo primero");
            return;
        }
        try {
            ventanaPadre.getArchivo().borrarCampo(sel.getNombre());
            ventanaPadre.actualizarVistaCampos();
            JOptionPane.showMessageDialog(this, "Campo eliminado");
            this.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_BorrarActionPerformed

    private void btn_modificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_modificarActionPerformed
        // TODO add your handling code here:
        if (campoElegido == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un campo de la lista");
            return;
        }
        String nuevoNom = txt_nombre.getText();
        TipoDato td = (TipoDato) cmb_tipoDato.getSelectedItem();
        int nuevaLong = (td == TipoDato.TEXTO) ? (int) spn_longitudMax.getValue() : 0;
        String txtEnums = txt_valoresEnum.getText();

        if (nuevoNom.contains("|") || txtEnums.contains("|")) {
            JOptionPane.showMessageDialog(this, "No se puede usar el simbolo |");
            return;
        }

        try {
            ventanaPadre.getArchivo().modificarCampo(campoElegido.getNombre(), nuevoNom, td, nuevaLong, sacarEnums(txtEnums));
            ventanaPadre.actualizarVistaCampos();
            JOptionPane.showMessageDialog(this, "Campo modificado");
            this.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_modificarActionPerformed

    private ArrayList<String> sacarEnums(String texto) {
        ArrayList<String> lista = new ArrayList<>();
        if (texto != null && !texto.trim().equals("")) {
            String[] partes = texto.split(",");
            for (int i = 0; i < partes.length; i++) {
                if (!partes[i].trim().equals("")) {
                    lista.add(partes[i].trim());
                }
            }
        }
        return lista;
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_Borrar;
    private javax.swing.JButton btn_Crear;
    private javax.swing.JButton btn_modificar;
    private javax.swing.JCheckBox cb_llavePrimaria;
    private javax.swing.JCheckBox cb_obligatoria;
    private javax.swing.JComboBox<TipoDato> cmb_tipoDato;
    private javax.swing.JComboBox<TipoDato> cmb_tipoDatoCrear;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JList<Campo> lst_campos;
    private javax.swing.JList<Campo> lst_camposBorrar;
    private javax.swing.JPanel pnl_Borrar;
    private javax.swing.JPanel pnl_Crear;
    private javax.swing.JPanel pnl_Listar;
    private javax.swing.JPanel pnl_Modificar;
    private javax.swing.JSpinner spn_longitudMax;
    private javax.swing.JSpinner spn_longitudMaxCrear;
    private javax.swing.JTable tbl_Campos;
    private javax.swing.JTextField txt_nombre;
    private javax.swing.JTextField txt_nombreCrear;
    private javax.swing.JTextField txt_valorPred;
    private javax.swing.JTextField txt_valoresEnum;
    private javax.swing.JTextField txt_valoresEnumCrear;
    // End of variables declaration//GEN-END:variables

    FormPrincipal ventanaPadre;
    ArrayList<Campo> campos;
    Campo campoElegido = null;
}
