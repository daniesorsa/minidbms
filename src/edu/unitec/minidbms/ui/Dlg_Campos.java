package edu.unitec.minidbms.ui;

import edu.unitec.minidbms.modelo.*;
import java.util.ArrayList;
import javax.swing.JOptionPane;

public class Dlg_Campos extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Dlg_Campos.class.getName());

    Campo campoSeleccionado;
    private ArrayList<Campo> campos;
    private static FormPrincipal pariente;

    int indiceSeleccionado = -1;

    public Dlg_Campos(FormPrincipal parent, boolean modal) {
        this(parent, modal, 0);
    }

    public Dlg_Campos(FormPrincipal parent, boolean modal, int modo) {
        super(parent, modal);
        campos = parent.getArchivo().getMetadataActual().getCampos();
        pariente = parent;
        initComponents();
        configurarModo(modo);
        actualizarOpcionesCrear();
        actualizarOpcionesModificar();
        this.pack();
        this.setLocationRelativeTo(parent);
        this.setLocation(this.getX() + 35, this.getY() + 30);
    }

    private void configurarModo(int modo) {
        if (modo == 0) {
            setTitle("Crear Campo");
            jTabbedPane1.remove(pnl_Modificar);
            jTabbedPane1.remove(pnl_Borrar);
        } else if (modo == 1) {
            setTitle("Modificar Campo");
            jTabbedPane1.remove(pnl_Crear);
            jTabbedPane1.remove(pnl_Borrar);
        } else if (modo == 2) {
            setTitle("Borrar Campo");
            jTabbedPane1.remove(pnl_Crear);
            jTabbedPane1.remove(pnl_Modificar);
        }
    }

    private void actualizarOpcionesCrear() {
        TipoDato seleccionado = (TipoDato) cmb_tipoDatoCrear.getSelectedItem();
        boolean esTexto = (seleccionado == TipoDato.TEXTO);
        boolean esEnum = (seleccionado == TipoDato.ENUM);
        jLabel3.setVisible(esTexto);
        spn_longitudMaxCrear.setVisible(esTexto);
        lbl_ValoresEnumCrear.setVisible(esEnum);
        txt_valoresEnumCrear.setVisible(esEnum);
        pnl_Crear.revalidate();
        pnl_Crear.repaint();
    }

    private void actualizarOpcionesModificar() {
        TipoDato seleccionado = (TipoDato) cmb_tipoDato.getSelectedItem();
        boolean esTexto = (seleccionado == TipoDato.TEXTO);
        boolean esEnum = (seleccionado == TipoDato.ENUM);
        lbl_LongitudMax.setVisible(esTexto);
        spn_longitudMax.setVisible(esTexto);
        if (esTexto && ((int) spn_longitudMax.getValue()) < 1) {
            spn_longitudMax.setValue(1);
        }
        lbl_ValoresEnum.setVisible(esEnum);
        txt_valoresEnum.setVisible(esEnum);
        pnl_Modificar.revalidate();
        pnl_Modificar.repaint();
    }

    private ArrayList<String> extraerListaEnum(String texto) {
        ArrayList<String> resultado = new ArrayList<>();
        if (texto != null && !texto.isBlank()) {
            String[] partes = texto.split(",");
            for (String p : partes) {
                if (!p.trim().isEmpty()) {
                    resultado.add(p.trim());
                }
            }
        }
        return resultado;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jTabbedPane1 = new javax.swing.JTabbedPane();
        pnl_Crear = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        lbl_ValoresEnumCrear = new javax.swing.JLabel();
        txt_nombreCrear = new javax.swing.JTextField();
        cmb_tipoDatoCrear = new javax.swing.JComboBox<>();
        spn_longitudMaxCrear = new javax.swing.JSpinner();
        txt_valoresEnumCrear = new javax.swing.JTextField();
        cb_obligatoria = new javax.swing.JCheckBox();
        cb_llavePrimaria = new javax.swing.JCheckBox();
        btn_Crear = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        txt_valorPred = new javax.swing.JTextField();
        pnl_Modificar = new javax.swing.JPanel();
        lbl_ListaModificar = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        lst_campos = new javax.swing.JList<>();
        lbl_Nombre = new javax.swing.JLabel();
        lbl_TipoDato = new javax.swing.JLabel();
        lbl_LongitudMax = new javax.swing.JLabel();
        lbl_ValoresEnum = new javax.swing.JLabel();
        txt_nombre = new javax.swing.JTextField();
        btn_modificar = new javax.swing.JButton();
        cmb_tipoDato = new javax.swing.JComboBox<>();
        spn_longitudMax = new javax.swing.JSpinner();
        txt_valoresEnum = new javax.swing.JTextField();
        pnl_Borrar = new javax.swing.JPanel();
        lbl_ListaBorrar = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        lst_camposBorrar = new javax.swing.JList<>();
        btn_Borrar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Campos");

        jTabbedPane1.setBackground(new java.awt.Color(252, 212, 228));
        jTabbedPane1.setForeground(new java.awt.Color(74, 14, 46));
        jTabbedPane1.setFont(new java.awt.Font("Century Gothic", 1, 13));

        pnl_Crear.setBackground(new java.awt.Color(255, 238, 244));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 13));
        jLabel1.setForeground(new java.awt.Color(92, 29, 64));
        jLabel1.setText("Nombre:");

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 13));
        jLabel2.setForeground(new java.awt.Color(92, 29, 64));
        jLabel2.setText("Tipo Dato:");

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 13));
        jLabel3.setForeground(new java.awt.Color(92, 29, 64));
        jLabel3.setText("Longitud Maxima:");

        lbl_ValoresEnumCrear.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lbl_ValoresEnumCrear.setForeground(new java.awt.Color(92, 29, 64));
        lbl_ValoresEnumCrear.setText("Opciones (por coma):");

        txt_nombreCrear.setBackground(new java.awt.Color(255, 250, 252));
        txt_nombreCrear.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txt_nombreCrear.setForeground(new java.awt.Color(60, 10, 38));
        txt_nombreCrear.setPreferredSize(new java.awt.Dimension(210, 32));

        cmb_tipoDatoCrear.setBackground(new java.awt.Color(255, 250, 252));
        cmb_tipoDatoCrear.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmb_tipoDatoCrear.setForeground(new java.awt.Color(60, 10, 38));
        cmb_tipoDatoCrear.setModel(new javax.swing.DefaultComboBoxModel<>(TipoDato.values()));
        cmb_tipoDatoCrear.setPreferredSize(new java.awt.Dimension(210, 32));
        cmb_tipoDatoCrear.addActionListener(this::cmb_tipoDatoCrearActionPerformed);

        spn_longitudMaxCrear.setFont(new java.awt.Font("Segoe UI", 0, 13));
        spn_longitudMaxCrear.setModel(new javax.swing.SpinnerNumberModel(1, 1, null, 1));
        spn_longitudMaxCrear.setPreferredSize(new java.awt.Dimension(210, 32));

        txt_valoresEnumCrear.setBackground(new java.awt.Color(255, 250, 252));
        txt_valoresEnumCrear.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txt_valoresEnumCrear.setForeground(new java.awt.Color(60, 10, 38));
        txt_valoresEnumCrear.setPreferredSize(new java.awt.Dimension(210, 32));

        cb_obligatoria.setBackground(new java.awt.Color(255, 238, 244));
        cb_obligatoria.setFont(new java.awt.Font("Segoe UI", 1, 13));
        cb_obligatoria.setForeground(new java.awt.Color(92, 29, 64));
        cb_obligatoria.setText("Obligatoria");

        cb_llavePrimaria.setBackground(new java.awt.Color(255, 238, 244));
        cb_llavePrimaria.setFont(new java.awt.Font("Segoe UI", 1, 13));
        cb_llavePrimaria.setForeground(new java.awt.Color(92, 29, 64));
        cb_llavePrimaria.setText("Llave Primaria");

        btn_Crear.setBackground(new java.awt.Color(244, 143, 177));
        btn_Crear.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_Crear.setForeground(new java.awt.Color(60, 10, 38));
        btn_Crear.setText("Crear");
        btn_Crear.setFocusPainted(false);
        btn_Crear.setPreferredSize(new java.awt.Dimension(125, 44));
        btn_Crear.addActionListener(this::btn_CrearActionPerformed);

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 13));
        jLabel4.setForeground(new java.awt.Color(92, 29, 64));
        jLabel4.setText("Valor Predeterminado:");

        txt_valorPred.setBackground(new java.awt.Color(255, 250, 252));
        txt_valorPred.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txt_valorPred.setForeground(new java.awt.Color(60, 10, 38));
        txt_valorPred.setPreferredSize(new java.awt.Dimension(210, 32));

        javax.swing.GroupLayout pnl_CrearLayout = new javax.swing.GroupLayout(pnl_Crear);
        pnl_Crear.setLayout(pnl_CrearLayout);
        pnl_CrearLayout.setHorizontalGroup(
            pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_CrearLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnl_CrearLayout.createSequentialGroup()
                        .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(lbl_ValoresEnumCrear)
                            .addComponent(jLabel4))
                        .addGap(24, 24, 24)
                        .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txt_nombreCrear, javax.swing.GroupLayout.DEFAULT_SIZE, 220, Short.MAX_VALUE)
                            .addComponent(cmb_tipoDatoCrear, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(spn_longitudMaxCrear, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txt_valoresEnumCrear, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txt_valorPred, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                    .addGroup(pnl_CrearLayout.createSequentialGroup()
                        .addComponent(cb_obligatoria)
                        .addGap(28, 28, 28)
                        .addComponent(cb_llavePrimaria))
                    .addComponent(btn_Crear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(38, Short.MAX_VALUE))
        );
        pnl_CrearLayout.setVerticalGroup(
            pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_CrearLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txt_nombreCrear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cmb_tipoDatoCrear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(spn_longitudMaxCrear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbl_ValoresEnumCrear)
                    .addComponent(txt_valoresEnumCrear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txt_valorPred, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addGroup(pnl_CrearLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(cb_obligatoria)
                    .addComponent(cb_llavePrimaria))
                .addGap(18, 18, 18)
                .addComponent(btn_Crear, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(22, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Crear", pnl_Crear);

        pnl_Modificar.setBackground(new java.awt.Color(255, 238, 244));

        lbl_ListaModificar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lbl_ListaModificar.setForeground(new java.awt.Color(92, 29, 64));
        lbl_ListaModificar.setText("Seleccione un campo:");

        lst_campos.setBackground(new java.awt.Color(255, 250, 252));
        lst_campos.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lst_campos.setForeground(new java.awt.Color(60, 10, 38));
        lst_campos.setModel(new javax.swing.AbstractListModel<Campo>() {
            @Override
            public int getSize() {
                return campos.size();
            }

            @Override
            public Campo getElementAt(int i) {
                return campos.get(i);
            }
        });
        lst_campos.setSelectionBackground(new java.awt.Color(248, 187, 208));
        lst_campos.setSelectionForeground(new java.awt.Color(60, 10, 38));
        lst_campos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        lst_campos.addListSelectionListener(this::lst_camposValueChanged);
        jScrollPane1.setViewportView(lst_campos);

        lbl_Nombre.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lbl_Nombre.setForeground(new java.awt.Color(92, 29, 64));
        lbl_Nombre.setText("Nombre:");

        lbl_TipoDato.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lbl_TipoDato.setForeground(new java.awt.Color(92, 29, 64));
        lbl_TipoDato.setText("Tipo Dato:");

        lbl_LongitudMax.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lbl_LongitudMax.setForeground(new java.awt.Color(92, 29, 64));
        lbl_LongitudMax.setText("Longitud Maxima:");

        lbl_ValoresEnum.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lbl_ValoresEnum.setForeground(new java.awt.Color(92, 29, 64));
        lbl_ValoresEnum.setText("Opciones (por coma):");

        txt_nombre.setBackground(new java.awt.Color(255, 250, 252));
        txt_nombre.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txt_nombre.setForeground(new java.awt.Color(60, 10, 38));
        txt_nombre.setPreferredSize(new java.awt.Dimension(165, 32));

        btn_modificar.setBackground(new java.awt.Color(244, 143, 177));
        btn_modificar.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_modificar.setForeground(new java.awt.Color(60, 10, 38));
        btn_modificar.setText("Modificar");
        btn_modificar.setFocusPainted(false);
        btn_modificar.setPreferredSize(new java.awt.Dimension(135, 44));
        btn_modificar.addActionListener(this::btn_modificarActionPerformed);

        cmb_tipoDato.setBackground(new java.awt.Color(255, 250, 252));
        cmb_tipoDato.setFont(new java.awt.Font("Segoe UI", 0, 13));
        cmb_tipoDato.setForeground(new java.awt.Color(60, 10, 38));
        cmb_tipoDato.setModel(new javax.swing.DefaultComboBoxModel<>(TipoDato.values()));
        cmb_tipoDato.setPreferredSize(new java.awt.Dimension(165, 32));
        cmb_tipoDato.addActionListener(this::cmb_tipoDatoActionPerformed);

        spn_longitudMax.setFont(new java.awt.Font("Segoe UI", 0, 13));
        spn_longitudMax.setModel(new javax.swing.SpinnerNumberModel(1, 0, null, 1));
        spn_longitudMax.setPreferredSize(new java.awt.Dimension(165, 32));

        txt_valoresEnum.setBackground(new java.awt.Color(255, 250, 252));
        txt_valoresEnum.setFont(new java.awt.Font("Segoe UI", 0, 13));
        txt_valoresEnum.setForeground(new java.awt.Color(60, 10, 38));
        txt_valoresEnum.setPreferredSize(new java.awt.Dimension(165, 32));

        javax.swing.GroupLayout pnl_ModificarLayout = new javax.swing.GroupLayout(pnl_Modificar);
        pnl_Modificar.setLayout(pnl_ModificarLayout);
        pnl_ModificarLayout.setHorizontalGroup(
            pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ModificarLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_ListaModificar)
                    .addGroup(pnl_ModificarLayout.createSequentialGroup()
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(24, 24, 24)
                        .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btn_modificar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnl_ModificarLayout.createSequentialGroup()
                                .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lbl_LongitudMax)
                                    .addComponent(lbl_ValoresEnum)
                                    .addComponent(lbl_Nombre)
                                    .addComponent(lbl_TipoDato))
                                .addGap(16, 16, 16)
                                .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txt_nombre, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(cmb_tipoDato, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(spn_longitudMax, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txt_valoresEnum, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))))
                .addContainerGap(22, Short.MAX_VALUE))
        );
        pnl_ModificarLayout.setVerticalGroup(
            pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ModificarLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lbl_ListaModificar)
                .addGap(8, 8, 8)
                .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnl_ModificarLayout.createSequentialGroup()
                        .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbl_Nombre)
                            .addComponent(txt_nombre, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbl_TipoDato)
                            .addComponent(cmb_tipoDato, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbl_LongitudMax)
                            .addComponent(spn_longitudMax, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbl_ValoresEnum)
                            .addComponent(txt_valoresEnum, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(22, 22, 22)
                        .addComponent(btn_modificar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 232, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(24, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Modificar", pnl_Modificar);

        pnl_Borrar.setBackground(new java.awt.Color(255, 238, 244));

        lbl_ListaBorrar.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lbl_ListaBorrar.setForeground(new java.awt.Color(92, 29, 64));
        lbl_ListaBorrar.setText("Seleccione el campo que desea eliminar:");

        lst_camposBorrar.setBackground(new java.awt.Color(255, 250, 252));
        lst_camposBorrar.setFont(new java.awt.Font("Segoe UI", 0, 13));
        lst_camposBorrar.setForeground(new java.awt.Color(60, 10, 38));
        lst_camposBorrar.setModel(new javax.swing.AbstractListModel<Campo>() {
            @Override
            public int getSize() {
                return campos.size();
            }

            @Override
            public Campo getElementAt(int i) {
                return campos.get(i);
            }
        });
        lst_camposBorrar.setSelectionBackground(new java.awt.Color(248, 187, 208));
        lst_camposBorrar.setSelectionForeground(new java.awt.Color(60, 10, 38));
        lst_camposBorrar.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        jScrollPane2.setViewportView(lst_camposBorrar);

        btn_Borrar.setBackground(new java.awt.Color(248, 175, 198));
        btn_Borrar.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_Borrar.setForeground(new java.awt.Color(60, 10, 38));
        btn_Borrar.setText("Borrar");
        btn_Borrar.setFocusPainted(false);
        btn_Borrar.setPreferredSize(new java.awt.Dimension(140, 44));
        btn_Borrar.addActionListener(this::btn_BorrarActionPerformed);

        javax.swing.GroupLayout pnl_BorrarLayout = new javax.swing.GroupLayout(pnl_Borrar);
        pnl_Borrar.setLayout(pnl_BorrarLayout);
        pnl_BorrarLayout.setHorizontalGroup(
            pnl_BorrarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_BorrarLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(pnl_BorrarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbl_ListaBorrar)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                    .addComponent(btn_Borrar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(28, Short.MAX_VALUE))
        );
        pnl_BorrarLayout.setVerticalGroup(
            pnl_BorrarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_BorrarLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(lbl_ListaBorrar)
                .addGap(10, 10, 10)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 195, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(btn_Borrar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(22, Short.MAX_VALUE))
        );

        jTabbedPane1.addTab("Borrar", pnl_Borrar);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jTabbedPane1, javax.swing.GroupLayout.Alignment.TRAILING)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btn_modificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_modificarActionPerformed
        if (indiceSeleccionado == -1 || campoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Nada Seleccionado", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String nuevoNombre = txt_nombre.getText();
        TipoDato td = cmb_tipoDato.getItemAt(cmb_tipoDato.getSelectedIndex());
        int nuevaLongitud = (td == TipoDato.TEXTO) ? (int) spn_longitudMax.getValue() : 0;
        ArrayList<String> listaEnums = extraerListaEnum(txt_valoresEnum.getText());
        try {
            pariente.getArchivo().modificarCampo(campoSeleccionado.getNombre(), nuevoNombre, td, nuevaLongitud, listaEnums);
            pariente.actualizarVistaCampos();
            JOptionPane.showMessageDialog(this, "Campo modificado con éxito!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        lst_campos.repaint();
    }//GEN-LAST:event_btn_modificarActionPerformed

    private void btn_BorrarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_BorrarActionPerformed
        Campo seleccionado = lst_camposBorrar.getSelectedValue();
        if (seleccionado == null) {
            JOptionPane.showMessageDialog(this, "Nada Seleccionado", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Está seguro que desea borrar el campo \"" + seleccionado.getNombre() + "\"?",
                "Confirmar borrado",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirmacion == JOptionPane.YES_OPTION) {
            try {
                pariente.getArchivo().borrarCampo(seleccionado.getNombre());
                pariente.actualizarVistaCampos();
                JOptionPane.showMessageDialog(this, "Campo eliminado con exito!");
                lst_camposBorrar.clearSelection();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
            lst_camposBorrar.repaint();
        }
    }//GEN-LAST:event_btn_BorrarActionPerformed

    private void lst_camposValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_lst_camposValueChanged
        indiceSeleccionado = lst_campos.getSelectedIndex();
        campoSeleccionado = lst_campos.getSelectedValue();
        if (campoSeleccionado == null) {
            return;
        }
        txt_nombre.setText(campoSeleccionado.getNombre());
        cmb_tipoDato.setSelectedIndex(campoSeleccionado.getTipoDato().ordinal());
        spn_longitudMax.setValue(campoSeleccionado.getLongitudMax());
        txt_valoresEnum.setText(String.join(", ", campoSeleccionado.getValoresEnum()));
        actualizarOpcionesModificar();
    }//GEN-LAST:event_lst_camposValueChanged

    private void btn_CrearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CrearActionPerformed
        String nombre = txt_nombreCrear.getText();
        TipoDato td = cmb_tipoDatoCrear.getItemAt(cmb_tipoDatoCrear.getSelectedIndex());
        int longitud = (td == TipoDato.TEXTO) ? (int) spn_longitudMaxCrear.getValue() : 0;
        String valorPred = txt_valorPred.getText();
        boolean obligatoria = cb_obligatoria.isSelected();
        boolean LlavePrimaria = cb_llavePrimaria.isSelected();
        ArrayList<String> listaEnums = extraerListaEnum(txt_valoresEnumCrear.getText());
        if (obligatoria && valorPred.isBlank()) {
            JOptionPane.showMessageDialog(this, "Un campo obligatorio requiere un valor predeterminado", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            pariente.getArchivo().crearCampo(nombre, td, longitud, obligatoria, valorPred, LlavePrimaria, listaEnums);
            pariente.actualizarVistaCampos();
            JOptionPane.showMessageDialog(this, "Campo agregado con éxito!");
            this.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error de validación", JOptionPane.ERROR_MESSAGE);
        }
        lst_campos.repaint();
    }//GEN-LAST:event_btn_CrearActionPerformed

    private void cmb_tipoDatoCrearActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmb_tipoDatoCrearActionPerformed
        actualizarOpcionesCrear();
    }//GEN-LAST:event_cmb_tipoDatoCrearActionPerformed

    private void cmb_tipoDatoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmb_tipoDatoActionPerformed
        actualizarOpcionesModificar();
    }//GEN-LAST:event_cmb_tipoDatoActionPerformed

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
                Dlg_Campos dialog = new Dlg_Campos(pariente, true);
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
    private javax.swing.JButton btn_Borrar;
    private javax.swing.JButton btn_Crear;
    private javax.swing.JButton btn_modificar;
    private javax.swing.JCheckBox cb_llavePrimaria;
    private javax.swing.JCheckBox cb_obligatoria;
    private javax.swing.JComboBox<TipoDato> cmb_tipoDato;
    private javax.swing.JComboBox<TipoDato> cmb_tipoDatoCrear;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTabbedPane jTabbedPane1;
    private javax.swing.JLabel lbl_ListaBorrar;
    private javax.swing.JLabel lbl_ListaModificar;
    private javax.swing.JLabel lbl_LongitudMax;
    private javax.swing.JLabel lbl_Nombre;
    private javax.swing.JLabel lbl_TipoDato;
    private javax.swing.JLabel lbl_ValoresEnum;
    private javax.swing.JLabel lbl_ValoresEnumCrear;
    private javax.swing.JList<Campo> lst_campos;
    private javax.swing.JList<Campo> lst_camposBorrar;
    private javax.swing.JPanel pnl_Borrar;
    private javax.swing.JPanel pnl_Crear;
    private javax.swing.JPanel pnl_Modificar;
    private javax.swing.JSpinner spn_longitudMax;
    private javax.swing.JSpinner spn_longitudMaxCrear;
    private javax.swing.JTextField txt_nombre;
    private javax.swing.JTextField txt_nombreCrear;
    private javax.swing.JTextField txt_valorPred;
    private javax.swing.JTextField txt_valoresEnum;
    private javax.swing.JTextField txt_valoresEnumCrear;
    // End of variables declaration//GEN-END:variables
}
