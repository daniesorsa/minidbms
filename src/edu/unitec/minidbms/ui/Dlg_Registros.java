package edu.unitec.minidbms.ui;

import edu.unitec.minidbms.modelo.Campo;
import edu.unitec.minidbms.modelo.Registro;
import edu.unitec.minidbms.modelo.TipoDato;
import edu.unitec.minidbms.storage.IOEncabezado;
import java.util.ArrayList;
import javax.swing.DefaultCellEditor;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

/**
 * Diálogo unificado para Introducir y Modificar registros mediante tablas directas (JTable):
 * - Modo 0 (Introducir): una tabla editable de 1 fila con una columna por cada Campo del archivo
 *   (usando JComboBox desplegable automático para columnas BOOLEANO y ENUM, y validación de fecha/tipo al guardar).
 * - Modo 1 (Modificar): dos tablas separadas y etiquetadas:
 *   1) Tabla superior de solo lectura con los valores actuales del registro.
 *   2) Tabla inferior editable precargada con los valores actuales para modificarlos directamente.
 */
public class Dlg_Registros extends javax.swing.JDialog {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Dlg_Registros.class.getName());

    private FormPrincipal pariente;
    private ArrayList<Campo> campos = new ArrayList<>();
    private Registro registroGuardado = null;
    private Registro oldRegistro;
    private boolean modificado;

    // Modelo editable para la tabla de Introducir Registro
    private final DefaultTableModel modeloIntroducir = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return true;
        }
    };

    // Modelo de solo lectura para mostrar el registro viejo arriba al modificar
    private final DefaultTableModel modeloViejo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    // Modelo editable para la tabla inferior con los nuevos valores al modificar
    private final DefaultTableModel modeloNuevo = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return true;
        }
    };

    public Dlg_Registros(FormPrincipal parent, boolean modal) {
        this(parent, modal, 0);
    }

    public Dlg_Registros(java.awt.Frame parent, boolean modal, int modo) {
        super(parent, modal);
        cargarCamposDePadre(parent);
        initComponents();
        configurarModo(modo);
        this.pack();
        this.setLocationRelativeTo(parent);
    }

    public Dlg_Registros(java.awt.Frame parent, boolean modal, int modo, Registro r) {
        super(parent, modal);
        cargarCamposDePadre(parent);
        this.oldRegistro = r;
        initComponents();
        configurarModo(modo);
        this.pack();
        this.setLocationRelativeTo(parent);
    }

    private void cargarCamposDePadre(java.awt.Frame parent) {
        if (parent instanceof FormPrincipal) {
            this.pariente = (FormPrincipal) parent;
            if (this.pariente.getArchivo().getMetadataActual() != null) {
                this.campos = this.pariente.getArchivo().getMetadataActual().getCampos();
            }
        }
    }

    private void configurarModo(int modo) {
        switch (modo) {
            case 0:
                setTitle("Introducir Registro");
                tab_opcionesRegistros.remove(pnl_Modificar);
                inicializarTablaIntroducir();
                break;
            case 1:
                setTitle("Modificar Registro");
                tab_opcionesRegistros.remove(pnl_Introducir);
                inicializarTablasModificar();
                break;
            default:
                throw new AssertionError("Modo no soportado en Dlg_Registros: " + modo);
        }
    }

    /**
     * Genera el encabezado descriptivo de cada columna mostrando nombre, tipo y si es Llave Primaria.
     */
    private String tituloColumna(Campo c) {
        StringBuilder sb = new StringBuilder(c.getNombre());
        if (c.getEsLlave()) {
            sb.append(" (Llave Primaria)");
        } else {
            sb.append(" (").append(c.getTipoDato());
            if (c.getTipoDato() == TipoDato.TEXTO) {
                sb.append(" ").append(c.getLongitudMax());
            }
            sb.append(")");
        }
        return sb.toString();
    }

    /**
     * Configura editores desplegables (JComboBox) en las columnas BOOLEANO y ENUM de cualquier tabla
     * editable para evitar errores de escritura manual.
     */
    private void instalarEditoresPorTipo(JTable tabla) {
        tabla.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        for (int i = 0; i < campos.size(); i++) {
            Campo c = campos.get(i);
            TableColumn col = tabla.getColumnModel().getColumn(i);
            col.setMinWidth(110);
            if (c.getTipoDato() == TipoDato.BOOLEANO) {
                JComboBox<String> comboBool = new JComboBox<>(c.isObligatorio()
                        ? new String[]{"true", "false"}
                        : new String[]{"", "true", "false"});
                col.setCellEditor(new DefaultCellEditor(comboBool));
            } else if (c.getTipoDato() == TipoDato.ENUM) {
                ArrayList<String> ops = new ArrayList<>();
                if (!c.isObligatorio()) {
                    ops.add("");
                }
                ops.addAll(c.getValoresEnum());
                JComboBox<String> comboEnum = new JComboBox<>(ops.toArray(new String[0]));
                col.setCellEditor(new DefaultCellEditor(comboEnum));
            }
        }
    }

    private void inicializarTablaIntroducir() {
        modeloIntroducir.setColumnCount(0);
        modeloIntroducir.setRowCount(0);
        Object[] filaInicial = new Object[campos.size()];
        for (int i = 0; i < campos.size(); i++) {
            Campo c = campos.get(i);
            modeloIntroducir.addColumn(tituloColumna(c));
            // Precargamos el valor predeterminado si existe, o sugerencia de formato en fechas obligatorias
            if (c.getValorPred() != null && !c.getValorPred().isEmpty()) {
                filaInicial[i] = c.getValorPred();
            } else if (c.getTipoDato() == TipoDato.BOOLEANO && c.isObligatorio()) {
                filaInicial[i] = "true";
            } else if (c.getTipoDato() == TipoDato.ENUM && c.isObligatorio() && !c.getValoresEnum().isEmpty()) {
                filaInicial[i] = c.getValoresEnum().get(0);
            } else {
                filaInicial[i] = "";
            }
        }
        modeloIntroducir.addRow(filaInicial);
        tbl_Introducir.setModel(modeloIntroducir);
        instalarEditoresPorTipo(tbl_Introducir);
    }

    private void inicializarTablasModificar() {
        modeloViejo.setColumnCount(0);
        modeloViejo.setRowCount(0);
        modeloNuevo.setColumnCount(0);
        modeloNuevo.setRowCount(0);

        Object[] filaVieja = new Object[campos.size()];
        Object[] filaNueva = new Object[campos.size()];

        for (int i = 0; i < campos.size(); i++) {
            String titulo = tituloColumna(campos.get(i));
            modeloViejo.addColumn(titulo);
            modeloNuevo.addColumn(titulo);

            Object v = (oldRegistro != null && oldRegistro.getValores() != null && i < oldRegistro.getValores().size())
                    ? oldRegistro.getValores().get(i)
                    : null;
            filaVieja[i] = (v == null) ? "(vacío)" : v;
            filaNueva[i] = (v == null) ? "" : v.toString();
        }

        modeloViejo.addRow(filaVieja);
        modeloNuevo.addRow(filaNueva);

        tbl_RegistroViejo.setModel(modeloViejo);
        tbl_Modificar.setModel(modeloNuevo);
        instalarEditoresPorTipo(tbl_Modificar);
    }

    /**
     * Extrae y valida la fila 0 de una tabla editable (Introducir o Modificar),
     * verificando delimitadores '|' y formato de fecha AAAA-MM-DD antes de enviarla a IORegistros.
     */
    private ArrayList<String> extraerYValidarFilaTabla(JTable tabla, DefaultTableModel modelo) throws Exception {
        if (tabla.isEditing() && tabla.getCellEditor() != null) {
            tabla.getCellEditor().stopCellEditing();
        }
        ArrayList<String> valores = new ArrayList<>();
        for (int i = 0; i < campos.size(); i++) {
            Campo c = campos.get(i);
            Object celda = modelo.getValueAt(0, i);
            String texto = (celda == null) ? "" : celda.toString().trim();

            if (!FormPrincipal.textoSinDelimitador(texto)) {
                throw new Exception("El campo '" + c.getNombre() + "' no puede contener el símbolo '|'.");
            }
            if (c.getTipoDato() == TipoDato.FECHA && !texto.isEmpty()) {
                validarFormatoFechaSimple(texto, c.getNombre());
            }
            valores.add(texto);
        }
        return valores;
    }

    /**
     * Valida que una fecha escrita en la celda tenga formato válido AAAA-MM-DD y un día real del calendario.
     */
    private void validarFormatoFechaSimple(String texto, String nombreCampo) throws Exception {
        String[] partes = texto.split("-");
        if (partes.length != 3) {
            throw new Exception("La fecha en '" + nombreCampo + "' debe tener formato AAAA-MM-DD (ej. 2026-05-14).");
        }
        try {
            int anio = Integer.parseInt(partes[0]);
            int mes = Integer.parseInt(partes[1]);
            int dia = Integer.parseInt(partes[2]);
            if (anio < 1900 || anio > 2100 || mes < 1 || mes > 12) {
                throw new Exception("Año o mes fuera de rango en '" + nombreCampo + "'.");
            }
            int maxDias = IOEncabezado.diasEnMes(mes, anio);
            if (dia < 1 || dia > maxDias) {
                throw new Exception("Día inválido (" + dia + ") para el mes " + mes + " en '" + nombreCampo + "'.");
            }
        } catch (NumberFormatException e) {
            throw new Exception("La fecha en '" + nombreCampo + "' solo debe contener números con guiones (AAAA-MM-DD).");
        }
    }

    public Registro getRegistroGuardado() {
        return registroGuardado;
    }

    public boolean isModificado() {
        return modificado;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tab_opcionesRegistros = new javax.swing.JTabbedPane();
        pnl_Introducir = new javax.swing.JPanel();
        lbl_Titulo = new javax.swing.JLabel();
        lbl_InstruccionIntroducir = new javax.swing.JLabel();
        jScrollPaneIntroducir = new javax.swing.JScrollPane();
        tbl_Introducir = new javax.swing.JTable();
        btn_Guardar = new javax.swing.JButton();
        btn_Cancelar = new javax.swing.JButton();
        pnl_Modificar = new javax.swing.JPanel();
        lbl_Titulo2 = new javax.swing.JLabel();
        lbl_RegistroViejo = new javax.swing.JLabel();
        jScrollPaneViejo = new javax.swing.JScrollPane();
        tbl_RegistroViejo = new javax.swing.JTable();
        lbl_RegistroNuevo = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        tbl_Modificar = new javax.swing.JTable();
        btn_Modificar = new javax.swing.JButton();
        btn_CancelarModificar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Introducir Registro");

        tab_opcionesRegistros.setBackground(new java.awt.Color(255, 232, 240));
        tab_opcionesRegistros.setEnabled(false);

        pnl_Introducir.setBackground(new java.awt.Color(255, 232, 240));

        lbl_Titulo.setFont(new java.awt.Font("Century Gothic", 1, 18)); // NOI18N
        lbl_Titulo.setText("Introducir Registro");

        lbl_InstruccionIntroducir.setFont(new java.awt.Font("Century Gothic", 0, 13)); // NOI18N
        lbl_InstruccionIntroducir.setText("Escriba los valores del nuevo registro directamente en las celdas (fechas en formato AAAA-MM-DD):");

        tbl_Introducir.setFont(new java.awt.Font("Century Gothic", 0, 13)); // NOI18N
        tbl_Introducir.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tbl_Introducir.setRowHeight(30);
        jScrollPaneIntroducir.setViewportView(tbl_Introducir);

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
                .addGap(20, 20, 20)
                .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPaneIntroducir, javax.swing.GroupLayout.DEFAULT_SIZE, 660, Short.MAX_VALUE)
                    .addGroup(pnl_IntroducirLayout.createSequentialGroup()
                        .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbl_Titulo)
                            .addComponent(lbl_InstruccionIntroducir))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnl_IntroducirLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btn_Guardar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btn_Cancelar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        pnl_IntroducirLayout.setVerticalGroup(
            pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_IntroducirLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lbl_Titulo)
                .addGap(8, 8, 8)
                .addComponent(lbl_InstruccionIntroducir)
                .addGap(12, 12, 12)
                .addComponent(jScrollPaneIntroducir, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnl_IntroducirLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_Guardar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_Cancelar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
        );

        tab_opcionesRegistros.addTab("Introducir", pnl_Introducir);

        pnl_Modificar.setBackground(new java.awt.Color(255, 232, 240));

        lbl_Titulo2.setFont(new java.awt.Font("Century Gothic", 1, 18)); // NOI18N
        lbl_Titulo2.setText("Modificar Registro");

        lbl_RegistroViejo.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        lbl_RegistroViejo.setForeground(new java.awt.Color(255, 0, 102));
        lbl_RegistroViejo.setText("Registro actual:");

        tbl_RegistroViejo.setFont(new java.awt.Font("Century Gothic", 0, 13)); // NOI18N
        tbl_RegistroViejo.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tbl_RegistroViejo.setRowHeight(28);
        jScrollPaneViejo.setViewportView(tbl_RegistroViejo);

        lbl_RegistroNuevo.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        lbl_RegistroNuevo.setForeground(new java.awt.Color(255, 0, 102));
        lbl_RegistroNuevo.setText("Modificaciones del Registro (presione las celdas a modificar):");

        tbl_Modificar.setFont(new java.awt.Font("Century Gothic", 0, 13)); // NOI18N
        tbl_Modificar.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tbl_Modificar.setRowHeight(28);
        jScrollPane3.setViewportView(tbl_Modificar);

        btn_Modificar.setBackground(new java.awt.Color(244, 143, 177));
        btn_Modificar.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_Modificar.setText("Modificar");
        btn_Modificar.setFocusPainted(false);
        btn_Modificar.addActionListener(this::btn_ModificarActionPerformed);

        btn_CancelarModificar.setBackground(new java.awt.Color(252, 205, 222));
        btn_CancelarModificar.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_CancelarModificar.setText("Cerrar");
        btn_CancelarModificar.setFocusPainted(false);
        btn_CancelarModificar.addActionListener(this::btn_CancelarModificarActionPerformed);

        javax.swing.GroupLayout pnl_ModificarLayout = new javax.swing.GroupLayout(pnl_Modificar);
        pnl_Modificar.setLayout(pnl_ModificarLayout);
        pnl_ModificarLayout.setHorizontalGroup(
            pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ModificarLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPaneViejo, javax.swing.GroupLayout.DEFAULT_SIZE, 660, Short.MAX_VALUE)
                    .addComponent(jScrollPane3, javax.swing.GroupLayout.DEFAULT_SIZE, 660, Short.MAX_VALUE)
                    .addGroup(pnl_ModificarLayout.createSequentialGroup()
                        .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(lbl_Titulo2)
                            .addComponent(lbl_RegistroViejo)
                            .addComponent(lbl_RegistroNuevo))
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnl_ModificarLayout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btn_Modificar, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(12, 12, 12)
                        .addComponent(btn_CancelarModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        pnl_ModificarLayout.setVerticalGroup(
            pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ModificarLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addComponent(lbl_Titulo2)
                .addGap(12, 12, 12)
                .addComponent(lbl_RegistroViejo)
                .addGap(6, 6, 6)
                .addComponent(jScrollPaneViejo, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lbl_RegistroNuevo)
                .addGap(6, 6, 6)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(pnl_ModificarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_Modificar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_CancelarModificar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(20, Short.MAX_VALUE))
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

    private void btn_CancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CancelarActionPerformed
        this.dispose();
    }//GEN-LAST:event_btn_CancelarActionPerformed

    private void btn_GuardarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_GuardarActionPerformed
        try {
            ArrayList<String> entradas = extraerYValidarFilaTabla(tbl_Introducir, modeloIntroducir);
            this.registroGuardado = pariente.getArchivoDatos().insertarRegistro(entradas);
            this.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al insertar", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_GuardarActionPerformed

    private void btn_ModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ModificarActionPerformed
        try {
            ArrayList<String> camposModificados = extraerYValidarFilaTabla(tbl_Modificar, modeloNuevo);
            this.registroGuardado = pariente.getArchivoDatos().modificarRegistro(oldRegistro.getOffset(), camposModificados);
            this.modificado = true;
            this.dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al modificar", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_ModificarActionPerformed

    private void btn_CancelarModificarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CancelarModificarActionPerformed
        this.dispose();
    }//GEN-LAST:event_btn_CancelarModificarActionPerformed

    public static void main(String args[]) {
        java.awt.EventQueue.invokeLater(() -> new Dlg_Registros(new FormPrincipal(), true, 0).setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_Cancelar;
    private javax.swing.JButton btn_CancelarModificar;
    private javax.swing.JButton btn_Guardar;
    private javax.swing.JButton btn_Modificar;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPaneIntroducir;
    private javax.swing.JScrollPane jScrollPaneViejo;
    private javax.swing.JLabel lbl_InstruccionIntroducir;
    private javax.swing.JLabel lbl_RegistroNuevo;
    private javax.swing.JLabel lbl_RegistroViejo;
    private javax.swing.JLabel lbl_Titulo;
    private javax.swing.JLabel lbl_Titulo2;
    private javax.swing.JPanel pnl_Introducir;
    private javax.swing.JPanel pnl_Modificar;
    private javax.swing.JTabbedPane tab_opcionesRegistros;
    private javax.swing.JTable tbl_Introducir;
    private javax.swing.JTable tbl_Modificar;
    private javax.swing.JTable tbl_RegistroViejo;
    // End of variables declaration//GEN-END:variables
}
