package edu.unitec.minidbms.ui;

import edu.unitec.minidbms.modelo.Campo;
import edu.unitec.minidbms.modelo.Registro;
import edu.unitec.minidbms.storage.IOEncabezado;
import java.util.ArrayList;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.table.DefaultTableModel;
import edu.unitec.minidbms.storage.IORegistros;
import java.io.RandomAccessFile;
import java.util.Arrays;
public class Dlg_Registros extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Dlg_Registros.class.getName());

    private FormPrincipal pariente;
    private ArrayList<Campo> campos = new ArrayList<>();
    private ArrayList<String> entradas = new ArrayList<>();
    private int indiceActual = -1;
    private Registro registroGuardado = null;
    private DefaultTableModel tabla = new DefaultTableModel(){
        @Override
        public boolean isCellEditable(int row, int collumn){
            return false;
        }
    };
    private IORegistros gestorRegistros;
    
    public Dlg_Registros(FormPrincipal parent, boolean modal) {
        this(parent, modal, 0);
    }
    
    public Dlg_Registros(java.awt.Frame parent, boolean modal, int modo) {
        super(parent, modal);
        if (parent instanceof FormPrincipal) {
            this.pariente = (FormPrincipal) parent;
            if (this.pariente.getArchivo().getMetadataActual() != null) {
                this.campos = this.pariente.getArchivo().getMetadataActual().getCampos();
            }
        }
        initComponents();
        
        spn_valorEntero.setEditor(new JSpinner.NumberEditor(spn_valorEntero, "#"));
        spn_valorDecimal.setEditor(new JSpinner.NumberEditor(spn_valorDecimal, "0.######"));

        for (int a = 1950; a <= 2050; a++) {
            cmb_anio.addItem(a);
        }
        for (int m = 1; m <= 12; m++) {
            cmb_mes.addItem(m);
        }
        cmb_anio.setSelectedItem(2026);
        cmb_mes.setSelectedItem(1);

        for (int i = 0; i < campos.size(); i++) {
            entradas.add("");
        }

        if (!campos.isEmpty()) {
            lst_campos.setSelectedIndex(0);
        }
        this.pack();
        this.setLocationRelativeTo(parent);
        
        tabla.setColumnCount(0);
        tabla.setRowCount(0);
        
        for (Campo c : campos) {
            tabla.addColumn(c);
        }
        
        configurarModo(modo);        
        tbl_registros.setModel(tabla);
        
    }

    private void configurarModo(int modo){
        switch (modo) {
            case 0:
                setTitle("Introducir Registro");
                tab_opcionesRegistros.remove(pnl_Borrar);
                tab_opcionesRegistros.remove(pnl_Modificar);
                break;
            case 1:
                setTitle("Borrar Registros");
                tab_opcionesRegistros.remove(pnl_Introducir);
                tab_opcionesRegistros.remove(pnl_Modificar);
                recorrerRegistros();
                break;
            case 2:
                tab_opcionesRegistros.remove(pnl_Introducir);
                tab_opcionesRegistros.remove(pnl_Borrar);
                break;
            default:
                throw new AssertionError();
        }
    }
    
    //Placeholder, luego se lee con el archivo de indices
    private void recorrerRegistros(){
        tabla.setRowCount(0);
        long offset = IOEncabezado.TAM_ENCABEZADO;
        try (RandomAccessFile raf = new RandomAccessFile(pariente.getArchivo().getArchivoActual(), "rw")) {
            while(offset < raf.length()){
                Registro r = IORegistros.leerRegistroEnOffset(raf, offset, campos);
                if (r.isActivo()) {
                    tabla.addRow(r.getValores().toArray());
                }
                else{
                    Object[] fillCells = new Object[pariente.getArchivo().getMetadataActual().getCampos().size()];
                    Arrays.fill(fillCells, "hueco");
                    tabla.addRow(fillCells);
                }
                raf.seek(offset);
                offset += raf.readInt();
            }
        }
        catch(Exception ex){
            System.out.println(ex);
        }
        
    }
    
    private void asignarCampoActual() throws Exception {
        if (indiceActual < 0 || indiceActual >= campos.size()) {
            return;
        }
        Campo campo = campos.get(indiceActual);

        if (cb_dejarVacio.isVisible() && cb_dejarVacio.isSelected()) {
            entradas.set(indiceActual, "");
        } else {
            String valor = "";
            switch (campo.getTipoDato()) {
                case TEXTO:
                    valor = txt_valorTexto.getText();
                    if (!FormPrincipal.textoSinDelimitador(valor)) {
                        throw new Exception("El campo '" + campo.getNombre() + "' no puede contener '|'.");
                    }
                    break;
                case ENTERO:
                    spn_valorEntero.commitEdit();
                    valor = spn_valorEntero.getValue().toString();
                    break;
                case DECIMAL:
                    spn_valorDecimal.commitEdit();
                    valor = spn_valorDecimal.getValue().toString();
                    break;
                case BOOLEANO:
                    valor = cmb_valorBooleano.getSelectedItem().toString();
                    break;
                case ENUM:
                    if (cmb_valorEnum.getSelectedItem() != null) {
                        valor = cmb_valorEnum.getSelectedItem().toString();
                    }
                    break;
                case FECHA:
                    valor = String.format(
                            "%04d-%02d-%02d",
                            (Integer) cmb_anio.getSelectedItem(),
                            (Integer) cmb_mes.getSelectedItem(),
                            (Integer) cmb_dia.getSelectedItem()
                    );
                    break;
            }
            entradas.set(indiceActual, valor);
        }

        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.size(); i++) {
            Campo c = campos.get(i);
            sb.append(i + 1).append(". ").append(c.getNombre());
            if (c.getEsLlave()) {
                sb.append(" [LP]");
            }
            sb.append(": ").append(entradas.get(i).isEmpty() ? "(vacío)" : entradas.get(i)).append("\n");
        }
        txt_vistaPrevia.setText(sb.toString());
    }

    public Registro getRegistroGuardado() {
        return registroGuardado;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tab_opcionesRegistros = new javax.swing.JTabbedPane();
        pnl_Introducir = new javax.swing.JPanel();
        lbl_Titulo = new javax.swing.JLabel();
        lbl_ListaCampos = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        lst_campos = new javax.swing.JList<>();
        lbl_CampoActual = new javax.swing.JLabel();
        lbl_ValorTexto = new javax.swing.JLabel();
        txt_valorTexto = new javax.swing.JTextField();
        lbl_ValorEntero = new javax.swing.JLabel();
        spn_valorEntero = new javax.swing.JSpinner();
        lbl_ValorDecimal = new javax.swing.JLabel();
        spn_valorDecimal = new javax.swing.JSpinner();
        lbl_ValorBooleano = new javax.swing.JLabel();
        cmb_valorBooleano = new javax.swing.JComboBox<>();
        lbl_ValorEnum = new javax.swing.JLabel();
        cmb_valorEnum = new javax.swing.JComboBox<>();
        lbl_ValorFecha = new javax.swing.JLabel();
        cmb_dia = new javax.swing.JComboBox<>();
        cmb_mes = new javax.swing.JComboBox<>();
        cmb_anio = new javax.swing.JComboBox<>();
        cb_dejarVacio = new javax.swing.JCheckBox();
        btn_SiguienteCampo = new javax.swing.JButton();
        lbl_VistaPrevia = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txt_vistaPrevia = new javax.swing.JTextArea();
        btn_Guardar = new javax.swing.JButton();
        btn_Cancelar = new javax.swing.JButton();
        pnl_Borrar = new javax.swing.JPanel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tbl_registros = new javax.swing.JTable();
        btn_borrarRegistro = new javax.swing.JButton();
        lbl_Titulo1 = new javax.swing.JLabel();
        pnl_Modificar = new javax.swing.JPanel();
        lbl_Titulo2 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        tbl_registros1 = new javax.swing.JTable();
        lbl_campo = new javax.swing.JLabel();
        lbl_tipo = new javax.swing.JLabel();
        lbl_longitudMax = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Introducir Registro");

        tab_opcionesRegistros.setBackground(new java.awt.Color(255, 232, 240));
        tab_opcionesRegistros.setEnabled(false);

        pnl_Introducir.setBackground(new java.awt.Color(255, 232, 240));

        lbl_Titulo.setFont(new java.awt.Font("Century Gothic", 1, 18)); // NOI18N
        lbl_Titulo.setText("Introducir Registro");

        lbl_ListaCampos.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        lbl_ListaCampos.setText("Campos del archivo:");

        lst_campos.setBackground(new java.awt.Color(255, 245, 249));
        lst_campos.setFont(new java.awt.Font("Century Gothic", 0, 13)); // NOI18N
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
        lst_campos.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
        lst_campos.setSelectionBackground(new java.awt.Color(252, 205, 222));
        lst_campos.addListSelectionListener(this::lst_camposValueChanged);
        jScrollPane1.setViewportView(lst_campos);

        lbl_CampoActual.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        lbl_CampoActual.setForeground(new java.awt.Color(255, 0, 102));
        lbl_CampoActual.setText("Campo seleccionado:");

        lbl_ValorTexto.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        lbl_ValorTexto.setText("Texto:");

        txt_valorTexto.setBackground(new java.awt.Color(255, 245, 249));
        txt_valorTexto.setFont(new java.awt.Font("Century Gothic", 0, 13)); // NOI18N
        txt_valorTexto.setPreferredSize(new java.awt.Dimension(230, 32));

        lbl_ValorEntero.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        lbl_ValorEntero.setText("Número entero:");

        spn_valorEntero.setFont(new java.awt.Font("Century Gothic", 0, 13)); // NOI18N
        spn_valorEntero.setModel(new javax.swing.SpinnerNumberModel());
        spn_valorEntero.setPreferredSize(new java.awt.Dimension(230, 32));

        lbl_ValorDecimal.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        lbl_ValorDecimal.setText("Número decimal:");

        spn_valorDecimal.setFont(new java.awt.Font("Century Gothic", 0, 13)); // NOI18N
        spn_valorDecimal.setModel(new javax.swing.SpinnerNumberModel(0.0d, null, null, 0.5d));
        spn_valorDecimal.setPreferredSize(new java.awt.Dimension(230, 32));

        lbl_ValorBooleano.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        lbl_ValorBooleano.setText("Booleano:");

        cmb_valorBooleano.setBackground(new java.awt.Color(255, 245, 249));
        cmb_valorBooleano.setFont(new java.awt.Font("Century Gothic", 0, 13)); // NOI18N
        cmb_valorBooleano.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "true", "false" }));
        cmb_valorBooleano.setPreferredSize(new java.awt.Dimension(230, 32));

        lbl_ValorEnum.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        lbl_ValorEnum.setText("Opción ENUM:");

        cmb_valorEnum.setBackground(new java.awt.Color(255, 245, 249));
        cmb_valorEnum.setFont(new java.awt.Font("Century Gothic", 0, 13)); // NOI18N
        cmb_valorEnum.setPreferredSize(new java.awt.Dimension(230, 32));

        lbl_ValorFecha.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        lbl_ValorFecha.setText("Fecha (D/M/A):");

        cmb_dia.setBackground(new java.awt.Color(255, 245, 249));
        cmb_dia.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        cmb_dia.setPreferredSize(new java.awt.Dimension(66, 32));

        cmb_mes.setBackground(new java.awt.Color(255, 245, 249));
        cmb_mes.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        cmb_mes.setPreferredSize(new java.awt.Dimension(66, 32));
        cmb_mes.addActionListener(this::cmb_mesActionPerformed);

        cmb_anio.setBackground(new java.awt.Color(255, 245, 249));
        cmb_anio.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        cmb_anio.setPreferredSize(new java.awt.Dimension(82, 32));
        cmb_anio.addActionListener(this::cmb_anioActionPerformed);

        cb_dejarVacio.setBackground(new java.awt.Color(255, 232, 240));
        cb_dejarVacio.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        cb_dejarVacio.setText("Dejar campo vacío");
        cb_dejarVacio.addActionListener(this::cb_dejarVacioActionPerformed);

        btn_SiguienteCampo.setBackground(new java.awt.Color(252, 205, 222));
        btn_SiguienteCampo.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_SiguienteCampo.setText("Asignar / Siguiente");
        btn_SiguienteCampo.setFocusPainted(false);
        btn_SiguienteCampo.setPreferredSize(new java.awt.Dimension(175, 38));
        btn_SiguienteCampo.addActionListener(this::btn_SiguienteCampoActionPerformed);

        lbl_VistaPrevia.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        lbl_VistaPrevia.setText("Resumen del registro:");

        txt_vistaPrevia.setEditable(false);
        txt_vistaPrevia.setBackground(new java.awt.Color(255, 245, 249));
        txt_vistaPrevia.setColumns(20);
        txt_vistaPrevia.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        txt_vistaPrevia.setForeground(new java.awt.Color(255, 0, 153));
        txt_vistaPrevia.setRows(4);
        jScrollPane2.setViewportView(txt_vistaPrevia);

        btn_Guardar.setBackground(new java.awt.Color(244, 143, 177));
        btn_Guardar.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_Guardar.setText("Guardar");
        btn_Guardar.setFocusPainted(false);
        btn_Guardar.setPreferredSize(new java.awt.Dimension(130, 42));
        btn_Guardar.addActionListener(this::btn_GuardarActionPerformed);

        btn_Cancelar.setBackground(new java.awt.Color(252, 205, 222));
        btn_Cancelar.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_Cancelar.setText("Cerrar");
        btn_Cancelar.setFocusPainted(false);
        btn_Cancelar.setPreferredSize(new java.awt.Dimension(120, 42));
        btn_Cancelar.addActionListener(this::btn_CancelarActionPerformed);

        javax.swing.GroupLayout pnl_IntroducirLayout = new javax.swing.GroupLayout(pnl_Introducir);
        pnl_Introducir.setLayout(pnl_IntroducirLayout);
        pnl_IntroducirLayout.setHorizontalGroup(
            pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_IntroducirLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(lbl_Titulo)
                    .addComponent(lbl_VistaPrevia)
                    .addGroup(pnl_IntroducirLayout.createSequentialGroup()
                        .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbl_ListaCampos)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(24, 24, 24)
                        .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbl_CampoActual)
                            .addComponent(cb_dejarVacio)
                            .addComponent(btn_SiguienteCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(pnl_IntroducirLayout.createSequentialGroup()
                                .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(lbl_ValorTexto, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lbl_ValorEntero, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lbl_ValorDecimal, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lbl_ValorBooleano, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lbl_ValorEnum, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(lbl_ValorFecha, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(12, 12, 12)
                                .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(txt_valorTexto, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(spn_valorEntero, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(spn_valorDecimal, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(cmb_valorBooleano, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(cmb_valorEnum, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addGroup(pnl_IntroducirLayout.createSequentialGroup()
                                        .addComponent(cmb_dia, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(8, 8, 8)
                                        .addComponent(cmb_mes, javax.swing.GroupLayout.PREFERRED_SIZE, 66, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(8, 8, 8)
                                        .addComponent(cmb_anio, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))))))
                    .addComponent(jScrollPane2)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnl_IntroducirLayout.createSequentialGroup()
                        .addComponent(btn_Guardar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btn_Cancelar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnl_IntroducirLayout.setVerticalGroup(
            pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_IntroducirLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lbl_Titulo)
                .addGap(14, 14, 14)
                .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbl_ListaCampos)
                    .addComponent(lbl_CampoActual))
                .addGap(8, 8, 8)
                .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 185, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(pnl_IntroducirLayout.createSequentialGroup()
                        .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbl_ValorTexto)
                            .addComponent(txt_valorTexto, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(10, 10, 10)
                        .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbl_ValorEntero)
                            .addComponent(spn_valorEntero, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(10, 10, 10)
                        .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbl_ValorDecimal)
                            .addComponent(spn_valorDecimal, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(10, 10, 10)
                        .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbl_ValorBooleano)
                            .addComponent(cmb_valorBooleano, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(10, 10, 10)
                        .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbl_ValorEnum)
                            .addComponent(cmb_valorEnum, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(10, 10, 10)
                        .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lbl_ValorFecha)
                            .addComponent(cmb_dia, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmb_mes, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(cmb_anio, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(12, 12, 12)
                        .addComponent(cb_dejarVacio)
                        .addGap(12, 12, 12)
                        .addComponent(btn_SiguienteCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(16, 16, 16)
                .addComponent(lbl_VistaPrevia)
                .addGap(6, 6, 6)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_Guardar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_Cancelar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        tab_opcionesRegistros.addTab("Introducir", pnl_Introducir);

        pnl_Borrar.setBackground(new java.awt.Color(255, 232, 240));

        tbl_registros.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        tbl_registros.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane3.setViewportView(tbl_registros);

        btn_borrarRegistro.setBackground(new java.awt.Color(252, 205, 222));
        btn_borrarRegistro.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_borrarRegistro.setText("Borrar");
        btn_borrarRegistro.addActionListener(this::btn_borrarRegistroActionPerformed);

        lbl_Titulo1.setFont(new java.awt.Font("Century Gothic", 1, 18)); // NOI18N
        lbl_Titulo1.setText("Borrar Registro");

        javax.swing.GroupLayout pnl_BorrarLayout = new javax.swing.GroupLayout(pnl_Borrar);
        pnl_Borrar.setLayout(pnl_BorrarLayout);
        pnl_BorrarLayout.setHorizontalGroup(
            pnl_BorrarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_BorrarLayout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(pnl_BorrarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btn_borrarRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbl_Titulo1, javax.swing.GroupLayout.PREFERRED_SIZE, 149, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(74, Short.MAX_VALUE))
        );
        pnl_BorrarLayout.setVerticalGroup(
            pnl_BorrarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_BorrarLayout.createSequentialGroup()
                .addGap(19, 19, 19)
                .addComponent(lbl_Titulo1)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 480, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btn_borrarRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(38, Short.MAX_VALUE))
        );

        tab_opcionesRegistros.addTab("Borrar", pnl_Borrar);

        pnl_Modificar.setBackground(new java.awt.Color(255, 232, 240));

        lbl_Titulo2.setFont(new java.awt.Font("Century Gothic", 1, 18)); // NOI18N
        lbl_Titulo2.setText("Modificar Registro");

        tbl_registros1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        jScrollPane4.setViewportView(tbl_registros1);

        lbl_campo.setText("Campo:");

        lbl_tipo.setText("Tipo:");

        lbl_longitudMax.setText("Longitud Maxima:");

        javax.swing.GroupLayout pnl_ModificarLayout = new javax.swing.GroupLayout(pnl_Modificar);
        pnl_Modificar.setLayout(pnl_ModificarLayout);
        pnl_ModificarLayout.setHorizontalGroup(
            pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ModificarLayout.createSequentialGroup()
                .addGap(35, 35, 35)
                .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 520, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbl_Titulo2, javax.swing.GroupLayout.PREFERRED_SIZE, 176, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbl_campo, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbl_tipo, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbl_longitudMax, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(74, Short.MAX_VALUE))
        );
        pnl_ModificarLayout.setVerticalGroup(
            pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ModificarLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lbl_Titulo2)
                .addGap(18, 18, 18)
                .addComponent(jScrollPane4, javax.swing.GroupLayout.PREFERRED_SIZE, 222, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(26, 26, 26)
                .addComponent(lbl_campo)
                .addGap(26, 26, 26)
                .addComponent(lbl_tipo)
                .addGap(26, 26, 26)
                .addComponent(lbl_longitudMax)
                .addContainerGap(225, Short.MAX_VALUE))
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

    private void lst_camposValueChanged(javax.swing.event.ListSelectionEvent evt) {//GEN-FIRST:event_lst_camposValueChanged
        if (evt.getValueIsAdjusting()) {
            return;
        }
        indiceActual = lst_campos.getSelectedIndex();
        Campo campo = lst_campos.getSelectedValue();
        if (campo == null) {
            return;
        }

        lbl_CampoActual.setText(campo.getNombre());

        if (campo.getEsLlave() || campo.isObligatorio()) {
            cb_dejarVacio.setVisible(false);
        } else {
            cb_dejarVacio.setVisible(true);
        }
        cb_dejarVacio.setSelected(false);

        lbl_ValorTexto.setVisible(false);
        txt_valorTexto.setVisible(false);
        lbl_ValorEntero.setVisible(false);
        spn_valorEntero.setVisible(false);
        lbl_ValorDecimal.setVisible(false);
        spn_valorDecimal.setVisible(false);
        lbl_ValorBooleano.setVisible(false);
        cmb_valorBooleano.setVisible(false);
        lbl_ValorEnum.setVisible(false);
        cmb_valorEnum.setVisible(false);
        lbl_ValorFecha.setVisible(false);
        cmb_dia.setVisible(false);
        cmb_mes.setVisible(false);
        cmb_anio.setVisible(false);

        String guardado = entradas.get(indiceActual);

        switch (campo.getTipoDato()) {
            case TEXTO:
                lbl_ValorTexto.setVisible(true);
                txt_valorTexto.setVisible(true);
                txt_valorTexto.setEnabled(true);
                txt_valorTexto.setText(guardado);
                break;
            case ENTERO:
                lbl_ValorEntero.setVisible(true);
                spn_valorEntero.setVisible(true);
                spn_valorEntero.setEnabled(true);
                spn_valorEntero.setValue(guardado.isEmpty() ? 0 : Integer.valueOf(guardado));
                break;
            case DECIMAL:
                lbl_ValorDecimal.setVisible(true);
                spn_valorDecimal.setVisible(true);
                spn_valorDecimal.setEnabled(true);
                spn_valorDecimal.setValue(guardado.isEmpty() ? 0.0 : Double.valueOf(guardado));
                break;
            case BOOLEANO:
                lbl_ValorBooleano.setVisible(true);
                cmb_valorBooleano.setVisible(true);
                cmb_valorBooleano.setEnabled(true);
                cmb_valorBooleano.setSelectedItem(guardado.isEmpty() ? "true" : guardado);
                break;
            case ENUM:
                lbl_ValorEnum.setVisible(true);
                cmb_valorEnum.setVisible(true);
                cmb_valorEnum.setEnabled(true);
                cmb_valorEnum.setModel(new DefaultComboBoxModel<>(campo.getOpcionesEnum()));
                if (!guardado.isEmpty()) {
                    cmb_valorEnum.setSelectedItem(guardado);
                }
                break;
            case FECHA:
                lbl_ValorFecha.setVisible(true);
                cmb_dia.setVisible(true);
                cmb_mes.setVisible(true);
                cmb_anio.setVisible(true);
                cmb_dia.setEnabled(true);
                cmb_mes.setEnabled(true);
                cmb_anio.setEnabled(true);
                if (!guardado.isEmpty()) {
                    String[] partes = guardado.split("-");
                    cmb_anio.setSelectedItem(Integer.valueOf(partes[0]));
                    cmb_mes.setSelectedItem(Integer.valueOf(partes[1]));
                    cmb_dia.setSelectedItem(Integer.valueOf(partes[2]));
                }
                break;
        }

        if (this.isDisplayable()) {
            this.pack();
        }
    }//GEN-LAST:event_lst_camposValueChanged

    private void cmb_mesActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmb_mesActionPerformed
        if (cmb_mes.getSelectedItem() == null || cmb_anio.getSelectedItem() == null) {
            return;
        }
        int mes = (Integer) cmb_mes.getSelectedItem();
        int anio = (Integer) cmb_anio.getSelectedItem();
        int maxDias = IOEncabezado.diasEnMes(mes, anio);
        cmb_dia.removeAllItems();
        for (int d = 1; d <= maxDias; d++) {
            cmb_dia.addItem(d);
        }
    }//GEN-LAST:event_cmb_mesActionPerformed

    private void cmb_anioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cmb_anioActionPerformed
        cmb_mesActionPerformed(evt);
    }//GEN-LAST:event_cmb_anioActionPerformed

    private void cb_dejarVacioActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cb_dejarVacioActionPerformed
        boolean habilitar = !cb_dejarVacio.isSelected();
        txt_valorTexto.setEnabled(habilitar);
        spn_valorEntero.setEnabled(habilitar);
        spn_valorDecimal.setEnabled(habilitar);
        cmb_valorBooleano.setEnabled(habilitar);
        cmb_valorEnum.setEnabled(habilitar);
        cmb_dia.setEnabled(habilitar);
        cmb_mes.setEnabled(habilitar);
        cmb_anio.setEnabled(habilitar);
    }//GEN-LAST:event_cb_dejarVacioActionPerformed

    private void btn_SiguienteCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_SiguienteCampoActionPerformed
        try {
            asignarCampoActual();
            if (indiceActual + 1 < campos.size()) {
                lst_campos.setSelectedIndex(indiceActual + 1);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error en el valor", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_SiguienteCampoActionPerformed

    private void btn_GuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_GuardarActionPerformed
        try {
            asignarCampoActual();
            this.registroGuardado = pariente.getArchivoDatos().insertarRegistro(entradas);
            this.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al insertar", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_GuardarActionPerformed

    private void btn_CancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CancelarActionPerformed
        this.dispose();
    }//GEN-LAST:event_btn_CancelarActionPerformed

    private void btn_borrarRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_borrarRegistroActionPerformed
        int indice = tbl_registros.getSelectedRow();
        if (indice == -1) {
            JOptionPane.showMessageDialog(this, "Ningun registro seleccionado", "Error al borrar", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String llavePrimaria = (String) tbl_registros.getModel().getValueAt(indice, 0);
        System.out.println(llavePrimaria);
        
        //Placeholder secuencial para encontrar offset
        long offset = IOEncabezado.TAM_ENCABEZADO;
        try (RandomAccessFile raf = new RandomAccessFile(pariente.getArchivo().getArchivoActual(), "rw")) {
            for (int i = 0; i < indice; i++) {
                raf.seek(offset);
                offset += raf.readInt();
            }
        }
        catch(Exception ex){
            System.out.println(ex);
        }
        
        try{
            Registro registroBorrado = pariente.getArchivoDatos().borrarRegistro(offset);
            JOptionPane.showMessageDialog(this, "Registro borrado exitosamente!", "Registro Borrado",JOptionPane.INFORMATION_MESSAGE);
        }
        catch(Exception ex){
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al borrar", JOptionPane.ERROR_MESSAGE);
        }
        
        recorrerRegistros();
    }//GEN-LAST:event_btn_borrarRegistroActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new Dlg_Registros(new FormPrincipal(), true,0).setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_Cancelar;
    private javax.swing.JButton btn_Guardar;
    private javax.swing.JButton btn_SiguienteCampo;
    private javax.swing.JButton btn_borrarRegistro;
    private javax.swing.JCheckBox cb_dejarVacio;
    private javax.swing.JComboBox<Integer> cmb_anio;
    private javax.swing.JComboBox<Integer> cmb_dia;
    private javax.swing.JComboBox<Integer> cmb_mes;
    private javax.swing.JComboBox<String> cmb_valorBooleano;
    private javax.swing.JComboBox<String> cmb_valorEnum;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JLabel lbl_CampoActual;
    private javax.swing.JLabel lbl_ListaCampos;
    private javax.swing.JLabel lbl_Titulo;
    private javax.swing.JLabel lbl_Titulo1;
    private javax.swing.JLabel lbl_Titulo2;
    private javax.swing.JLabel lbl_ValorBooleano;
    private javax.swing.JLabel lbl_ValorDecimal;
    private javax.swing.JLabel lbl_ValorEntero;
    private javax.swing.JLabel lbl_ValorEnum;
    private javax.swing.JLabel lbl_ValorFecha;
    private javax.swing.JLabel lbl_ValorTexto;
    private javax.swing.JLabel lbl_VistaPrevia;
    private javax.swing.JLabel lbl_campo;
    private javax.swing.JLabel lbl_longitudMax;
    private javax.swing.JLabel lbl_tipo;
    private javax.swing.JList<Campo> lst_campos;
    private javax.swing.JPanel pnl_Borrar;
    private javax.swing.JPanel pnl_Introducir;
    private javax.swing.JPanel pnl_Modificar;
    private javax.swing.JSpinner spn_valorDecimal;
    private javax.swing.JSpinner spn_valorEntero;
    private javax.swing.JTabbedPane tab_opcionesRegistros;
    private javax.swing.JTable tbl_registros;
    private javax.swing.JTable tbl_registros1;
    private javax.swing.JTextField txt_valorTexto;
    private javax.swing.JTextArea txt_vistaPrevia;
    // End of variables declaration//GEN-END:variables
}
