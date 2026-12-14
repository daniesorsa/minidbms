package edu.unitec.minidbms.ui;

import edu.unitec.minidbms.availlist.HuecoAvailList;
import edu.unitec.minidbms.btree.ArbolB;
import edu.unitec.minidbms.modelo.*;
import edu.unitec.minidbms.storage.ArchivoImportarExportar;
import edu.unitec.minidbms.storage.IOEncabezado;
import edu.unitec.minidbms.storage.IORegistros;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.file.Path;
import java.util.ArrayList;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumn;

public class FormPrincipal extends javax.swing.JFrame {

    private IOEncabezado gestor;
    private IORegistros archivoDatos;
    private ArchivoImportarExportar archivoImportarExportar;
    private ArrayList<String> titulosPestanasSecundarias = new ArrayList<>(); // Modificaciones o agregados desde design se mantiene al ocultar y reaparecer las tabs, tabla se implementa despues
    private ArrayList<Component> panelesPestanasSecundarias = new ArrayList<>();
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormPrincipal.class.getName());
    private int paginaRegistros=1;
    private int registrosXPagina=50;
    // Almacena únicamente los offsets de los registros mostrados en la página actual de la JTable
    // para que Modificar y Borrar accedan directamente por offset en O(1) sin barridos secuenciales.
    private ArrayList<Long> offsetsPaginaActual = new ArrayList<>();
    private javax.swing.table.DefaultTableModel tabla= new javax.swing.table.DefaultTableModel(){
        //Las celdas no deberian de ser editables
        @Override
        public boolean isCellEditable(int row, int collumn) {
            return false;
        }
    };
    private final DefaultTableModel modeloCamposLateral = new DefaultTableModel(
            new Object[]{"Campo", "Tipo", "Rol / Índice"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    
    public FormPrincipal() {
        initComponents();
        registrarPestanasSecundarias();
        this.gestor = new IOEncabezado();
        this.archivoDatos = new IORegistros(this.gestor);
        this.archivoImportarExportar = new ArchivoImportarExportar(this.gestor, this.archivoDatos);
        mostrarMenus(false);
        this.setLocationRelativeTo(null);

        // Habilitamos scroll horizontal en la tabla de registros para poder agrandar cualquier columna libremente
        tbl_registros.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tbl_registros.setModel(tabla);
        tbl_camposAbiertos.setModel(modeloCamposLateral);
        btn_ArbolB.addActionListener(this::btn_ArbolBActionPerformed);
        btn_Mapa.addActionListener(this::btn_MapaActionPerformed);
        limpiarPanelLateralArchivo();

        // Emergencia nativa (java.awt.event.WindowAdapter, sin librerías externas) al presionar la 'X' de la ventana:
        // protege cambios sin guardar y elimina siempre el archivo temporal _temp.dat antes de salir.
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                ejecutarSalidaSegura();
            }
        });
    }

    public static boolean textoSinDelimitador(String texto) {
        return texto == null || !texto.contains("|");
    }

    private void registrarPestanasSecundarias() {
        titulosPestanasSecundarias.clear();
        panelesPestanasSecundarias.clear();
        for (int i = 1; i < tab_PanelDeArchivos.getTabCount(); i++) {
            titulosPestanasSecundarias.add(tab_PanelDeArchivos.getTitleAt(i));
            panelesPestanasSecundarias.add(tab_PanelDeArchivos.getComponentAt(i));
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnl_Fondo = new javax.swing.JPanel();
        lbl_Titulo = new javax.swing.JLabel();
        tab_PanelDeArchivos = new javax.swing.JTabbedPane();
        pnl_Archivo = new javax.swing.JPanel();
        lbl_Archivo = new javax.swing.JLabel();
        btn_CrearArchivo = new javax.swing.JButton();
        btn_AbrirArchivo = new javax.swing.JButton();
        btn_GuardarArchivo = new javax.swing.JButton();
        btn_CerrarArchivo = new javax.swing.JButton();
        pnl_Campos = new javax.swing.JPanel();
        lbl_Campos = new javax.swing.JLabel();
        btn_CrearCampo = new javax.swing.JButton();
        btn_ModificarCampo = new javax.swing.JButton();
        btn_BorrarCampo = new javax.swing.JButton();
        btn_Listar = new javax.swing.JButton();
        pnl_Registros = new javax.swing.JPanel();
        lbl_Registros = new javax.swing.JLabel();
        btn_IntroducirRegistro = new javax.swing.JButton();
        btn_BuscarRegistro = new javax.swing.JButton();
        btn_ModificarRegistro = new javax.swing.JButton();
        btn_BorrarRegistro = new javax.swing.JButton();
        btn_CargarRegistroPrueba = new javax.swing.JButton();
        btn_CruzarArchivos = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbl_registros = new javax.swing.JTable();
        btn_paginaAtras = new javax.swing.JButton();
        btn_paginaDelante = new javax.swing.JButton();
        txt_numPag = new javax.swing.JTextField();
        lbl_totalPag = new javax.swing.JLabel();
        pnl_Visualizar = new javax.swing.JPanel();
        lbl_Visualizar = new javax.swing.JLabel();
        btn_ArbolB = new javax.swing.JButton();
        btn_AvailList = new javax.swing.JButton();
        btn_Mapa = new javax.swing.JButton();
        pnl_Exportar = new javax.swing.JPanel();
        lbl_Exportar = new javax.swing.JLabel();
        btn_JSON = new javax.swing.JButton();
        btn_ImportarJSON = new javax.swing.JButton();
        btn_XML = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        lbl_ArchivoActualBadge = new javax.swing.JLabel();
        lbl_ResumenArchivo = new javax.swing.JLabel();
        lbl_CamposAbiertos = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tbl_camposAbiertos = new javax.swing.JTable();
        btn_salir = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DO_NOTHING_ON_CLOSE);
        setTitle("Mini DBMS");

        pnl_Fondo.setBackground(new java.awt.Color(255, 232, 240));

        lbl_Titulo.setFont(new java.awt.Font("Century Gothic", 1, 22)); // NOI18N
        lbl_Titulo.setText("MINI DBMS");

        tab_PanelDeArchivos.setBackground(new java.awt.Color(255, 232, 240));
        tab_PanelDeArchivos.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N

        pnl_Archivo.setBackground(new java.awt.Color(255, 245, 249));
        pnl_Archivo.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 143, 177), 1, true));

        lbl_Archivo.setFont(new java.awt.Font("Century Gothic", 1, 17)); // NOI18N
        lbl_Archivo.setText("Gestión de Archivos");

        btn_CrearArchivo.setBackground(new java.awt.Color(244, 143, 177));
        btn_CrearArchivo.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_CrearArchivo.setText("Crear");
        btn_CrearArchivo.setFocusPainted(false);
        btn_CrearArchivo.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_CrearArchivo.addActionListener(this::btn_CrearArchivoActionPerformed);

        btn_AbrirArchivo.setBackground(new java.awt.Color(252, 205, 222));
        btn_AbrirArchivo.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_AbrirArchivo.setText("Abrir");
        btn_AbrirArchivo.setFocusPainted(false);
        btn_AbrirArchivo.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_AbrirArchivo.addActionListener(this::btn_AbrirArchivoActionPerformed);

        btn_GuardarArchivo.setBackground(new java.awt.Color(252, 205, 222));
        btn_GuardarArchivo.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_GuardarArchivo.setText("Guardar");
        btn_GuardarArchivo.setFocusPainted(false);
        btn_GuardarArchivo.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_GuardarArchivo.addActionListener(this::btn_GuardarArchivoActionPerformed);

        btn_CerrarArchivo.setBackground(new java.awt.Color(252, 205, 222));
        btn_CerrarArchivo.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_CerrarArchivo.setText("Cerrar");
        btn_CerrarArchivo.setFocusPainted(false);
        btn_CerrarArchivo.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_CerrarArchivo.addActionListener(this::btn_CerrarArchivoActionPerformed);

        javax.swing.GroupLayout pnl_ArchivoLayout = new javax.swing.GroupLayout(pnl_Archivo);
        pnl_Archivo.setLayout(pnl_ArchivoLayout);
        pnl_ArchivoLayout.setHorizontalGroup(
            pnl_ArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ArchivoLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(pnl_ArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_Archivo)
                    .addGroup(pnl_ArchivoLayout.createSequentialGroup()
                        .addComponent(btn_CrearArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(btn_AbrirArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnl_ArchivoLayout.createSequentialGroup()
                        .addComponent(btn_GuardarArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(btn_CerrarArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(161, Short.MAX_VALUE))
        );
        pnl_ArchivoLayout.setVerticalGroup(
            pnl_ArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ArchivoLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lbl_Archivo)
                .addGap(24, 24, 24)
                .addGroup(pnl_ArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_CrearArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_AbrirArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(pnl_ArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_GuardarArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_CerrarArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(114, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Archivo", pnl_Archivo);

        pnl_Campos.setBackground(new java.awt.Color(255, 245, 249));
        pnl_Campos.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 143, 177), 1, true));

        lbl_Campos.setFont(new java.awt.Font("Century Gothic", 1, 17)); // NOI18N
        lbl_Campos.setText("Gestión de Campos");

        btn_CrearCampo.setBackground(new java.awt.Color(244, 143, 177));
        btn_CrearCampo.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_CrearCampo.setText("Crear");
        btn_CrearCampo.setFocusPainted(false);
        btn_CrearCampo.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_CrearCampo.addActionListener(this::btn_CrearCampoActionPerformed);

        btn_ModificarCampo.setBackground(new java.awt.Color(252, 205, 222));
        btn_ModificarCampo.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_ModificarCampo.setText("Modificar");
        btn_ModificarCampo.setFocusPainted(false);
        btn_ModificarCampo.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_ModificarCampo.addActionListener(this::btn_ModificarCampoActionPerformed);

        btn_BorrarCampo.setBackground(new java.awt.Color(252, 205, 222));
        btn_BorrarCampo.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_BorrarCampo.setText("Borrar");
        btn_BorrarCampo.setFocusPainted(false);
        btn_BorrarCampo.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_BorrarCampo.addActionListener(this::btn_BorrarCampoActionPerformed);

        btn_Listar.setBackground(new java.awt.Color(252, 205, 222));
        btn_Listar.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_Listar.setText("Listar");
        btn_Listar.setFocusPainted(false);
        btn_Listar.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_Listar.addActionListener(this::btn_ListarActionPerformed);

        javax.swing.GroupLayout pnl_CamposLayout = new javax.swing.GroupLayout(pnl_Campos);
        pnl_Campos.setLayout(pnl_CamposLayout);
        pnl_CamposLayout.setHorizontalGroup(
            pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_CamposLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_Campos)
                    .addGroup(pnl_CamposLayout.createSequentialGroup()
                        .addGroup(pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btn_CrearCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btn_BorrarCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(20, 20, 20)
                        .addGroup(pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(btn_Listar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btn_ModificarCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addContainerGap(161, Short.MAX_VALUE))
        );
        pnl_CamposLayout.setVerticalGroup(
            pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_CamposLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lbl_Campos)
                .addGap(24, 24, 24)
                .addGroup(pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_CrearCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_ModificarCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addGroup(pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_BorrarCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_Listar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(114, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Campos", pnl_Campos);

        pnl_Registros.setBackground(new java.awt.Color(255, 245, 249));
        pnl_Registros.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 143, 177), 1, true));

        lbl_Registros.setFont(new java.awt.Font("Century Gothic", 1, 17)); // NOI18N
        lbl_Registros.setText("Operaciones de Registros");

        btn_IntroducirRegistro.setBackground(new java.awt.Color(244, 143, 177));
        btn_IntroducirRegistro.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_IntroducirRegistro.setText("Introducir");
        btn_IntroducirRegistro.setFocusPainted(false);
        btn_IntroducirRegistro.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_IntroducirRegistro.addActionListener(this::btn_IntroducirRegistroActionPerformed);

        btn_BuscarRegistro.setBackground(new java.awt.Color(252, 205, 222));
        btn_BuscarRegistro.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_BuscarRegistro.setText("Buscar");
        btn_BuscarRegistro.setFocusPainted(false);
        btn_BuscarRegistro.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_BuscarRegistro.addActionListener(this::btn_BuscarRegistroActionPerformed);

        btn_ModificarRegistro.setBackground(new java.awt.Color(252, 205, 222));
        btn_ModificarRegistro.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_ModificarRegistro.setText("Modificar");
        btn_ModificarRegistro.setFocusPainted(false);
        btn_ModificarRegistro.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_ModificarRegistro.addActionListener(this::btn_ModificarRegistroActionPerformed);

        btn_BorrarRegistro.setBackground(new java.awt.Color(252, 205, 222));
        btn_BorrarRegistro.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_BorrarRegistro.setText("Borrar");
        btn_BorrarRegistro.setFocusPainted(false);
        btn_BorrarRegistro.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_BorrarRegistro.addActionListener(this::btn_BorrarRegistroActionPerformed);

        btn_CargarRegistroPrueba.setBackground(new java.awt.Color(252, 205, 222));
        btn_CargarRegistroPrueba.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_CargarRegistroPrueba.setText("Cargar Registros desde CSV");
        btn_CargarRegistroPrueba.setFocusPainted(false);
        btn_CargarRegistroPrueba.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_CargarRegistroPrueba.addActionListener(this::btn_CargarRegistroPruebaActionPerformed);

        btn_CruzarArchivos.setBackground(new java.awt.Color(252, 205, 222));
        btn_CruzarArchivos.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_CruzarArchivos.setText("Cruzar Archivos");
        btn_CruzarArchivos.setFocusPainted(false);
        btn_CruzarArchivos.setPreferredSize(new java.awt.Dimension(140, 100));

        tbl_registros.setBackground(new java.awt.Color(255, 245, 249));
        tbl_registros.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        tbl_registros.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {},
                {},
                {},
                {}
            },
            new String [] {

            }
        ));
        tbl_registros.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        jScrollPane1.setViewportView(tbl_registros);

        btn_paginaAtras.setBackground(new java.awt.Color(244, 143, 177));
        btn_paginaAtras.setText("←");
        btn_paginaAtras.addActionListener(this::btn_paginaAtrasActionPerformed);

        btn_paginaDelante.setBackground(new java.awt.Color(244, 143, 177));
        btn_paginaDelante.setText("→");
        btn_paginaDelante.addActionListener(this::btn_paginaDelanteActionPerformed);

        txt_numPag.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        txt_numPag.addActionListener(this::txt_numPagActionPerformed);

        lbl_totalPag.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        lbl_totalPag.setText("/ num");

        javax.swing.GroupLayout pnl_RegistrosLayout = new javax.swing.GroupLayout(pnl_Registros);
        pnl_Registros.setLayout(pnl_RegistrosLayout);
        pnl_RegistrosLayout.setHorizontalGroup(
            pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                        .addComponent(lbl_Registros)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 47, Short.MAX_VALUE)
                        .addComponent(btn_CargarRegistroPrueba, javax.swing.GroupLayout.PREFERRED_SIZE, 240, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                        .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(btn_IntroducirRegistro, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 148, Short.MAX_VALUE)
                            .addComponent(btn_BuscarRegistro, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btn_BorrarRegistro, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btn_ModificarRegistro, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btn_CruzarArchivos, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                            .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                                .addComponent(btn_paginaAtras, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(txt_numPag, javax.swing.GroupLayout.PREFERRED_SIZE, 31, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(lbl_totalPag, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(btn_paginaDelante, javax.swing.GroupLayout.PREFERRED_SIZE, 75, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap())
        );
        pnl_RegistrosLayout.setVerticalGroup(
            pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lbl_Registros)
                    .addComponent(btn_CargarRegistroPrueba, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(13, 13, 13)
                .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_IntroducirRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_paginaAtras)
                    .addComponent(btn_paginaDelante)
                    .addComponent(txt_numPag, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbl_totalPag))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                        .addComponent(btn_BuscarRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_BorrarRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_ModificarRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btn_CruzarArchivos, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 145, Short.MAX_VALUE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addContainerGap())
        );

        tab_PanelDeArchivos.addTab("Registros", pnl_Registros);

        pnl_Visualizar.setBackground(new java.awt.Color(255, 245, 249));
        pnl_Visualizar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 143, 177), 1, true));

        lbl_Visualizar.setFont(new java.awt.Font("Century Gothic", 1, 17)); // NOI18N
        lbl_Visualizar.setText("Visualizar Estructuras");

        btn_ArbolB.setBackground(new java.awt.Color(244, 143, 177));
        btn_ArbolB.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_ArbolB.setText("Arbol B");
        btn_ArbolB.setFocusPainted(false);
        btn_ArbolB.setPreferredSize(new java.awt.Dimension(140, 100));

        btn_AvailList.setBackground(new java.awt.Color(252, 205, 222));
        btn_AvailList.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_AvailList.setText("Avail List");
        btn_AvailList.setFocusPainted(false);
        btn_AvailList.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_AvailList.addActionListener(this::btn_AvailListActionPerformed);

        btn_Mapa.setBackground(new java.awt.Color(252, 205, 222));
        btn_Mapa.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_Mapa.setText("Mapa del Archivo");
        btn_Mapa.setFocusPainted(false);
        btn_Mapa.setPreferredSize(new java.awt.Dimension(170, 100));

        javax.swing.GroupLayout pnl_VisualizarLayout = new javax.swing.GroupLayout(pnl_Visualizar);
        pnl_Visualizar.setLayout(pnl_VisualizarLayout);
        pnl_VisualizarLayout.setHorizontalGroup(
            pnl_VisualizarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_VisualizarLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(pnl_VisualizarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_Visualizar)
                    .addGroup(pnl_VisualizarLayout.createSequentialGroup()
                        .addComponent(btn_ArbolB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(btn_AvailList, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btn_Mapa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(161, Short.MAX_VALUE))
        );
        pnl_VisualizarLayout.setVerticalGroup(
            pnl_VisualizarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_VisualizarLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lbl_Visualizar)
                .addGap(24, 24, 24)
                .addGroup(pnl_VisualizarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btn_ArbolB, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_AvailList, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(20, 20, 20)
                .addComponent(btn_Mapa, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(114, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Visualizar", pnl_Visualizar);

        pnl_Exportar.setBackground(new java.awt.Color(255, 245, 249));
        pnl_Exportar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 143, 177), 1, true));

        lbl_Exportar.setFont(new java.awt.Font("Century Gothic", 1, 17)); // NOI18N
        lbl_Exportar.setText("Importar y Exportar Datos JSON");

        btn_JSON.setBackground(new java.awt.Color(244, 143, 177));
        btn_JSON.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_JSON.setText("Exportar JSON");
        btn_JSON.setFocusPainted(false);
        btn_JSON.setPreferredSize(new java.awt.Dimension(160, 100));
        btn_JSON.addActionListener(this::btn_JSONActionPerformed);

        btn_ImportarJSON.setBackground(new java.awt.Color(252, 205, 222));
        btn_ImportarJSON.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_ImportarJSON.setText("Importar JSON");
        btn_ImportarJSON.setFocusPainted(false);
        btn_ImportarJSON.setPreferredSize(new java.awt.Dimension(160, 100));
        btn_ImportarJSON.addActionListener(this::btn_ImportarJSONActionPerformed);

        btn_XML.setBackground(new java.awt.Color(244, 143, 177));
        btn_XML.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_XML.setText("Exportar XML");
        btn_XML.setFocusPainted(false);
        btn_XML.setPreferredSize(new java.awt.Dimension(160, 100));
        btn_XML.addActionListener(this::btn_XMLActionPerformed);

        javax.swing.GroupLayout pnl_ExportarLayout = new javax.swing.GroupLayout(pnl_Exportar);
        pnl_Exportar.setLayout(pnl_ExportarLayout);
        pnl_ExportarLayout.setHorizontalGroup(
            pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ExportarLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btn_XML, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbl_Exportar)
                    .addGroup(pnl_ExportarLayout.createSequentialGroup()
                        .addComponent(btn_JSON, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(btn_ImportarJSON, javax.swing.GroupLayout.PREFERRED_SIZE, 160, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(165, Short.MAX_VALUE))
        );
        pnl_ExportarLayout.setVerticalGroup(
            pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ExportarLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lbl_Exportar)
                .addGap(24, 24, 24)
                .addGroup(pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_JSON, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_ImportarJSON, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btn_XML, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(116, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Exportar/Importar", pnl_Exportar);

        jPanel1.setBackground(new java.awt.Color(255, 245, 249));
        jPanel1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 143, 177), 2, true));

        jLabel1.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 0, 102));
        jLabel1.setText("Archivo Actual:");

        lbl_ArchivoActualBadge.setBackground(new java.awt.Color(244, 143, 177));
        lbl_ArchivoActualBadge.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N
        lbl_ArchivoActualBadge.setForeground(new java.awt.Color(255, 255, 255));
        lbl_ArchivoActualBadge.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_ArchivoActualBadge.setText("Ningún archivo abierto");
        lbl_ArchivoActualBadge.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(173, 27, 85), 2, true));
        lbl_ArchivoActualBadge.setOpaque(true);

        lbl_ResumenArchivo.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        lbl_ResumenArchivo.setForeground(new java.awt.Color(173, 27, 85));
        lbl_ResumenArchivo.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_ResumenArchivo.setText("Abra o cree un archivo para comenzar");

        lbl_CamposAbiertos.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        lbl_CamposAbiertos.setForeground(new java.awt.Color(255, 0, 102));
        lbl_CamposAbiertos.setText("Campos del Archivo:");

        tbl_camposAbiertos.setBackground(new java.awt.Color(255, 245, 249));
        tbl_camposAbiertos.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        tbl_camposAbiertos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        tbl_camposAbiertos.setRowHeight(24);
        jScrollPane2.setViewportView(tbl_camposAbiertos);

        btn_salir.setBackground(new java.awt.Color(252, 205, 222));
        btn_salir.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_salir.setText("Salir");
        btn_salir.setFocusPainted(false);
        btn_salir.setPreferredSize(new java.awt.Dimension(120, 42));
        btn_salir.addActionListener(this::btn_salirActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_ArchivoActualBadge, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(lbl_ResumenArchivo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 320, Short.MAX_VALUE)
                    .addComponent(btn_salir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(lbl_CamposAbiertos))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(16, 16, 16))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(15, 15, 15)
                .addComponent(jLabel1)
                .addGap(6, 6, 6)
                .addComponent(lbl_ArchivoActualBadge, javax.swing.GroupLayout.PREFERRED_SIZE, 46, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(6, 6, 6)
                .addComponent(lbl_ResumenArchivo)
                .addGap(14, 14, 14)
                .addComponent(lbl_CamposAbiertos)
                .addGap(6, 6, 6)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE)
                .addGap(16, 16, 16)
                .addComponent(btn_salir, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16))
        );

        javax.swing.GroupLayout pnl_FondoLayout = new javax.swing.GroupLayout(pnl_Fondo);
        pnl_Fondo.setLayout(pnl_FondoLayout);
        pnl_FondoLayout.setHorizontalGroup(
            pnl_FondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_FondoLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnl_FondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnl_FondoLayout.createSequentialGroup()
                        .addComponent(lbl_Titulo)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(pnl_FondoLayout.createSequentialGroup()
                        .addComponent(tab_PanelDeArchivos)
                        .addGap(18, 18, 18)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        pnl_FondoLayout.setVerticalGroup(
            pnl_FondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_FondoLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lbl_Titulo)
                .addGap(12, 12, 12)
                .addGroup(pnl_FondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tab_PanelDeArchivos)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(20, 20, 20))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnl_Fondo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnl_Fondo, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents
// ARCHIVOS
    private void btn_CrearArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CrearArchivoActionPerformed
        try {
            guardarArchivoAlCambiar();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al guardar", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Dlg_CrearArchivo dlg = new Dlg_CrearArchivo(this, true);
        dlg.setVisible(true);
        if (dlg.getValid()) {
            String nombre = dlg.getNombre();
            Path path = Path.of(dlg.getDirectory());
            PoliticaDeReutilizacion politica = dlg.getPolitica();
            try {
                File archivoNuevo = new File(path.resolve(nombre + ".dat").toString());
                gestor.crearArchivo(archivoNuevo, nombre, politica);
                actualizarBadgeArchivo(archivoNuevo.getName());
                mostrarMenus(true);
                paginaRegistros = 1;
                listar();
                refrescarColumnas();
                refrescarRegistros();
                refrescarNumeroPaginas();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al crear", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btn_CrearArchivoActionPerformed

    private void btn_CrearCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CrearCampoActionPerformed
        if (!hayArchivoAbierto()) {
            return;
        }
        if (gestor.getMetadataActual().getRegistrosActivos() > 0) {
            JOptionPane.showMessageDialog(this, "No se puede crear, eliminar ni modificar campos con registros activos!", "Operación no permitida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Dlg_Campos menuCampos = new Dlg_Campos(this, true, 0);
        menuCampos.setVisible(true);
        refrescarColumnas();
        refrescarRegistros();
        listar();
    }//GEN-LAST:event_btn_CrearCampoActionPerformed

    private void btn_ModificarCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ModificarCampoActionPerformed
        if (!hayArchivoAbierto() || !hayCampos()) {
            return;
        }
        if (gestor.getMetadataActual().getRegistrosActivos() > 0) {
            JOptionPane.showMessageDialog(this, "No se puede crear, eliminar ni modificar campos con registros activos!", "Operación no permitida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Dlg_Campos menuCampos = new Dlg_Campos(this, true, 1);
        menuCampos.setVisible(true);
        refrescarColumnas();
        refrescarRegistros();
        listar();
    }//GEN-LAST:event_btn_ModificarCampoActionPerformed

    private void btn_BorrarCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_BorrarCampoActionPerformed
        if (!hayArchivoAbierto() || !hayCampos()) {
            return;
        }
        if (gestor.getMetadataActual().getRegistrosActivos() > 0) {
            JOptionPane.showMessageDialog(this, "No se puede crear, eliminar ni modificar campos con registros activos!", "Operación no permitida", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Dlg_Campos menuCampos = new Dlg_Campos(this, true, 2);
        menuCampos.setVisible(true);
        refrescarColumnas();
        refrescarRegistros();
        listar();
    }//GEN-LAST:event_btn_BorrarCampoActionPerformed

    private void btn_AbrirArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_AbrirArchivoActionPerformed
        try {
            guardarArchivoAlCambiar();
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File archivoSelec = fc.getSelectedFile();
                gestor.abrirArchivo(archivoSelec);
                JOptionPane.showMessageDialog(this, "Archivo abierto");
                actualizarBadgeArchivo(archivoSelec.getName());
                mostrarMenus(true);
                //Actualizar Visualizaciones
                paginaRegistros = 1;
                listar();
                refrescarColumnas();
                refrescarRegistros();
                refrescarNumeroPaginas();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al abrir", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_AbrirArchivoActionPerformed

    private void guardarArchivoAlCambiar() throws Exception {
        if (gestor.getMetadataActual() != null) {
            if (gestor.getModificado()) {
                int respuesta = JOptionPane.showConfirmDialog(
                    this,
                    "¿Deseas guardar el archivo?",
                    "Guardado",
                    JOptionPane.YES_NO_OPTION
                );

                if (respuesta == JOptionPane.YES_OPTION) {
                    gestor.guardarArchivo();
                    JOptionPane.showMessageDialog(this, "Archivo Guardado!");
                } else {
                    gestor.setModificado(false);
                }
            }
            gestor.cerrarArchivo();
            mostrarMenus(false);
            limpiarPanelLateralArchivo();
        }
    }

    private void btn_GuardarArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_GuardarArchivoActionPerformed
        try {
            gestor.guardarArchivo();
            JOptionPane.showMessageDialog(this, "Cambios guardados!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al guardar", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_GuardarArchivoActionPerformed

    private void btn_CerrarArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CerrarArchivoActionPerformed
        try {
            if (gestor.getMetadataActual() == null) {
                return;
            }
            if (gestor.getModificado()) {
                int respuesta = JOptionPane.showConfirmDialog(
                    this,
                    "¿Deseas guardar el archivo?",
                    "Guardado",
                    JOptionPane.YES_NO_OPTION
                );

                if (respuesta == JOptionPane.YES_OPTION) {
                    gestor.guardarArchivo();
                } else {
                    gestor.setModificado(false);
                }
            }
            gestor.cerrarArchivo();
            JOptionPane.showMessageDialog(this, "Archivo cerrado!");
            mostrarMenus(false);
            limpiarPanelLateralArchivo();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al cerrar", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_CerrarArchivoActionPerformed

    private void btn_JSONActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_JSONActionPerformed
        try {
            MetaData md = gestor.getMetadataActual();
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Exportar a JSON");
            chooser.setFileFilter(new FileNameExtensionFilter("Archivos JSON (*.json)", "json"));
            chooser.setSelectedFile(new File(md.getArchivo() + ".json"));

            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File destino = chooser.getSelectedFile();
                if (!destino.getName().toLowerCase().endsWith(".json")) {
                    destino = new File(destino.getAbsolutePath() + ".json");
                }
                archivoImportarExportar.exportarJson(destino);
                JOptionPane.showMessageDialog(this, "Exportado a JSON con éxito:\n" + destino.getAbsolutePath());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al exportar", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_JSONActionPerformed

    private void btn_ImportarJSONActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ImportarJSONActionPerformed
        MetaData md = gestor.getMetadataActual();
        if (md == null || !md.isLlaveEstablecida()) {
            JOptionPane.showMessageDialog(this, "Debe abrir un archivo con llave primaria antes de importar desde JSON.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Seleccionar archivo JSON para importar registros");
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter("Archivos JSON (*.json)", "json"));
        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File archivoJson = chooser.getSelectedFile();
        if (!archivoJson.getName().toLowerCase().endsWith(".json")) {
            JOptionPane.showMessageDialog(this, "Solo se permite importar archivos con extensión .json", "Formato inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            ArchivoImportarExportar.ResumenImportacion resumen = archivoImportarExportar.importarJson(archivoJson);
            listar();
            refrescarRegistros();
            refrescarNumeroPaginas();
            JOptionPane.showMessageDialog(this, resumen.formatearMensaje("JSON"), "Importación JSON", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al importar JSON", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_ImportarJSONActionPerformed

    public void actualizarVistaCampos() {
        listar();
    }

    private void actualizarBadgeArchivo(String nombreArchivo) {
        lbl_ArchivoActualBadge.setText(nombreArchivo);
        lbl_ArchivoActualBadge.setBackground(new java.awt.Color(216, 61, 122));
        lbl_ArchivoActualBadge.setForeground(new java.awt.Color(255, 255, 255));
    }

    private boolean hayArchivoAbierto() {
        if (gestor.getMetadataActual() == null) {
            JOptionPane.showMessageDialog(this, "Debe crear o abrir un archivo primero", "Sin archivo", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private boolean hayCampos() {
        if (gestor.getMetadataActual().getCampos().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agrega campos antes!", "Sin campos", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void limpiarPanelLateralArchivo() {
        lbl_ArchivoActualBadge.setText("Ningún archivo abierto");
        lbl_ArchivoActualBadge.setBackground(new java.awt.Color(248, 200, 220));
        lbl_ArchivoActualBadge.setForeground(new java.awt.Color(140, 40, 80));
        lbl_ResumenArchivo.setText("Abra o cree un archivo para comenzar");
        modeloCamposLateral.setRowCount(0);
    }

    /**
     * Actualiza la tabla lateral sencilla de "Campos del Archivo" y el indicador superior de registros/huecos.
     * Muestra explícitamente "Llave Primaria" en lugar de la abreviatura "LP".
     */
    private void listar() {
        try {
            var campos = gestor.listarCampos();
            MetaData md = gestor.getMetadataActual();
            lbl_ResumenArchivo.setText("Registros Activos: " + md.getRegistrosActivos()
                    + "  |  Huecos: " + md.getRegistrosEliminados()
                    + "  |  Índices: " + md.getIndices().size());

            modeloCamposLateral.setRowCount(0);
            for (var c : campos) {
                String tipoTexto = c.getTipoDato().toString();
                if (c.getTipoDato() == TipoDato.TEXTO) {
                    tipoTexto += " (" + c.getLongitudMax() + ")";
                } else if (c.getTipoDato() == TipoDato.ENUM) {
                    tipoTexto += " " + c.getValoresEnum();
                }

                String rol;
                if (c.getEsLlave()) {
                    rol = "Llave Primaria";
                } else if (gestor.obtenerArbolDeCampo(c.getNombre()) != null) {
                    rol = "Índice Secundario";
                } else if (c.isObligatorio()) {
                    rol = "Obligatorio";
                } else {
                    rol = "Opcional";
                }
                modeloCamposLateral.addRow(new Object[]{c.getNombre(), tipoTexto, rol});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Cierre de emergencia unificado (usado tanto por el botón 'Salir' como al presionar la 'X' de la ventana):
     * - Si no hay cambios sin guardar (gestor.getModificado() == false), cierra directamente y limpia _temp.dat sin molestar con popups.
     * - Si SÍ hay cambios pendientes, ofrece Guardar (Sí), Descartar (No) o Cancelar salida (Cancelar / cerrar popup).
     */
    private void ejecutarSalidaSegura() {
        try {
            if (gestor.getMetadataActual() != null) {
                if (gestor.getModificado()) {
                    int respuesta = JOptionPane.showConfirmDialog(
                            this,
                            "Hay cambios sin guardar en '" + gestor.getMetadataActual().getArchivo() + "'.\n¿Desea guardarlos antes de salir?",
                            "Confirmar salida",
                            JOptionPane.YES_NO_CANCEL_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );
                    if (respuesta == JOptionPane.CANCEL_OPTION || respuesta == JOptionPane.CLOSED_OPTION) {
                        return; // El usuario canceló el cierre de la ventana: permanecemos en la aplicación
                    }
                    if (respuesta == JOptionPane.YES_OPTION) {
                        gestor.guardarArchivo();
                    } else {
                        gestor.setModificado(false);
                    }
                }
                gestor.cerrarArchivo();
                mostrarMenus(false);
            }
            limpiarPanelLateralArchivo();
            this.dispose();
            System.exit(0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al salir", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_salirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_salirActionPerformed
        ejecutarSalidaSegura();
    }//GEN-LAST:event_btn_salirActionPerformed

    private void btn_ModificarRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ModificarRegistroActionPerformed
        int indice = tbl_registros.getSelectedRow();
        if (indice == -1) {
            JOptionPane.showMessageDialog(this, "Ningun registro seleccionado", "Error al Modificar", JOptionPane.ERROR_MESSAGE);
            return;
        }

        long offset = encontrarOffset(indice);
        try {
            Registro registroViejo;
            try (RandomAccessFile raf = new RandomAccessFile(gestor.getArchivoActual(), "r")) {
                registroViejo = IORegistros.leerRegistroEnOffset(raf, offset, gestor.getMetadataActual().getCampos());
            }
            if (!registroViejo.isActivo()) {
                JOptionPane.showMessageDialog(this, "Hueco", "Bloque es un hueco", JOptionPane.ERROR_MESSAGE);
                return;
            }
            // Importante: el RandomAccessFile de lectura ya quedó cerrado antes de abrir Dlg_Registros
            // para no bloquear la escritura/movimiento sobre _temp.dat en Windows.
            Dlg_Registros dlg = new Dlg_Registros(this, true, 1, registroViejo);
            dlg.setVisible(true);
            listar();
            refrescarRegistros();
            refrescarNumeroPaginas();
            if (dlg.isModificado()) {
                Registro nuevo = dlg.getRegistroGuardado();
                String detalleMov = (nuevo != null && nuevo.getOffset() != offset)
                        ? "\nEl registro creció y se movió del offset " + offset + " al offset " + nuevo.getOffset() + " (índices actualizados)."
                        : "\nEl registro se actualizó en el mismo offset " + offset + ".";
                JOptionPane.showMessageDialog(
                        this,
                        "¡Registro modificado!" + detalleMov,
                        "Registro modificado",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al modificar", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_ModificarRegistroActionPerformed

    private void btn_BuscarRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_BuscarRegistroActionPerformed
        mostrarDialogoBusqueda();
    }//GEN-LAST:event_btn_BuscarRegistroActionPerformed

// REGISTROS
    private void refrescarColumnas() {
        tabla.setColumnCount(0);
        ArrayList<Campo> listaCampos = gestor.getMetadataActual().getCampos();
        for (Campo c : listaCampos) {
            tabla.addColumn(c);
        }
        // Damos un ancho inicial cómodo a cada columna para que al haber varios campos aparezca la barra horizontal
        // y el usuario pueda estirar libremente cualquier columna con el mouse.
        for (int i = 0; i < tbl_registros.getColumnCount(); i++) {
            TableColumn col = tbl_registros.getColumnModel().getColumn(i);
            col.setPreferredWidth(135);
            col.setMinWidth(80);
        }
    }
    
    /**
     * Carga en la JTable únicamente los registros activos correspondientes a `paginaRegistros`
     * utilizando el Árbol B primario en memoria (ordenados por llave primaria y leyendo de disco
     * solo los `registrosXPagina` registros de esta página por su offset directo).
     */
    private void refrescarRegistros() {
        tabla.setRowCount(0);
        offsetsPaginaActual.clear();
        if (gestor.getMetadataActual() == null || gestor.getArchivoActual() == null) {
            return;
        }
        int totalPag = getTotalPaginas();
        if (paginaRegistros > totalPag) {
            paginaRegistros = totalPag;
        }
        if (paginaRegistros < 1) {
            paginaRegistros = 1;
        }
        try {
            ArrayList<Registro> pagina = archivoDatos.leerPaginaActivos(paginaRegistros, registrosXPagina);
            for (Registro r : pagina) {
                offsetsPaginaActual.add(r.getOffset());
                tabla.addRow(r.getValores().toArray());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al mostrar", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void btn_IntroducirRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_IntroducirRegistroActionPerformed
        MetaData md = gestor.getMetadataActual();
        if (md == null) {
            JOptionPane.showMessageDialog(this, "Abrir o crear un archivo primero.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (md.getCampos().isEmpty()) {
            JOptionPane.showMessageDialog(this, "El archivo no tiene campos. Agreguelos primero.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!md.isLlaveEstablecida()) {
            JOptionPane.showMessageDialog(this, "El archivo debe tener una llave primaria antes de agregar registros.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Dlg_Registros dlg = new Dlg_Registros(this, true,0);
        dlg.setVisible(true);
        
        //Actualizar visualizaciones
        listar();
        refrescarRegistros();
        refrescarNumeroPaginas();
        if (dlg.getRegistroGuardado() != null) {
            JOptionPane.showMessageDialog(
                this,
                "¡Registro añadido!",
                "Registro Guardado",
                JOptionPane.INFORMATION_MESSAGE
            );
        }
    }//GEN-LAST:event_btn_IntroducirRegistroActionPerformed

    private long encontrarOffset(int indice) {
        if (indice >= 0 && indice < offsetsPaginaActual.size()) {
            return offsetsPaginaActual.get(indice);
        }
        return -1L;
    }
    
    private void btn_BorrarRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_BorrarRegistroActionPerformed
        int indice = tbl_registros.getSelectedRow();
        if (indice == -1) {
            JOptionPane.showMessageDialog(this, "Ningun registro seleccionado", "Error al borrar", JOptionPane.ERROR_MESSAGE);
            return;
        }
        long offset = encontrarOffset(indice);
        try {
            archivoDatos.borrarRegistro(offset);
            JOptionPane.showMessageDialog(this, "Registro borrado exitosamente (espacio enviado a Avail List e índices actualizados)!", "Registro Borrado", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al borrar", JOptionPane.ERROR_MESSAGE);
        }
        listar();
        refrescarRegistros();
        refrescarNumeroPaginas();
    }//GEN-LAST:event_btn_BorrarRegistroActionPerformed

    private void btn_ListarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ListarActionPerformed
        if (!hayArchivoAbierto()) {
            return;
        }
        Dlg_Campos menuCampos = new Dlg_Campos(this, true, 3);
        menuCampos.setVisible(true);
    }//GEN-LAST:event_btn_ListarActionPerformed

    private void btn_paginaAtrasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_paginaAtrasActionPerformed
        if (paginaRegistros>1) {
            paginaRegistros--;
            txt_numPag.setText(Integer.toString(paginaRegistros));
            refrescarRegistros();
        }
    }//GEN-LAST:event_btn_paginaAtrasActionPerformed

    private void btn_paginaDelanteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_paginaDelanteActionPerformed
        if (paginaRegistros < (getTotalPaginas())) {
            paginaRegistros++;
            txt_numPag.setText(Integer.toString(paginaRegistros));
            refrescarRegistros();
        }
    }//GEN-LAST:event_btn_paginaDelanteActionPerformed

    private void refrescarNumeroPaginas(){
        txt_numPag.setText(Integer.toString(paginaRegistros));
        lbl_totalPag.setText("/" + getTotalPaginas());
    }
    
    /**
     * Carga registros en flujo desde un archivo CSV externo validando previamente que la cantidad
     * de columnas y el nombre de cada campo coincidan con el archivo .dat abierto.
     */
    private void btn_CargarRegistroPruebaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CargarRegistroPruebaActionPerformed
        MetaData md = gestor.getMetadataActual();
        if (md == null || !md.isLlaveEstablecida()) {
            JOptionPane.showMessageDialog(this, "Debe abrir un archivo con llave primaria antes de cargar registros.", "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Seleccionar archivo CSV de registros");
        fc.setAcceptAllFileFilterUsed(false);
        fc.setFileFilter(new FileNameExtensionFilter("Archivos CSV (*.csv)", "csv"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File csv = fc.getSelectedFile();
        if (!csv.getName().toLowerCase().endsWith(".csv")) {
            JOptionPane.showMessageDialog(this, "Solo se permite cargar registros desde archivos con extensión .csv", "Formato inválido", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            ArchivoImportarExportar.ResumenImportacion resumen = archivoImportarExportar.importarCsv(csv);
            listar();
            refrescarRegistros();
            refrescarNumeroPaginas();
            JOptionPane.showMessageDialog(this, resumen.formatearMensaje("CSV"), "Carga de Registros CSV", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al cargar CSV", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_CargarRegistroPruebaActionPerformed

    /**
     * Visualización detallada de la Avail List en orden de sus punteros en disco,
     * mostrando posición (offset), tamaño en bytes, enlaces anterior/siguiente, indicadores
     * de fragmentación y opción directa para Compactar el archivo (PDF pág. 5 y 7).
     */
    private void btn_AvailListActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_AvailListActionPerformed
        MetaData md = gestor.getMetadataActual();
        if (md == null || gestor.getArchivoActual() == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        long tamArchivo = gestor.getArchivoActual().length();
        long bytesDatos = Math.max(0L, tamArchivo - IOEncabezado.TAM_ENCABEZADO);
        double fragmentacion = (bytesDatos > 0) ? (md.getBytesLibres() * 100.0 / bytesDatos) : 0.0;

        sb.append("=== ESTADO DE LA AVAIL LIST ===\n");
        sb.append("Política activa: ").append(md.getEstrategia()).append("\n");
        sb.append("Tamaño mínimo de hueco: ").append(md.getTamMinimoHueco()).append(" bytes\n");
        sb.append("Cabeza de la lista: ").append(md.getCabeza()).append("\n");
        sb.append("Registros activos: ").append(md.getRegistrosActivos()).append("\n");
        sb.append("Huecos en Avail List: ").append(md.getRegistrosEliminados()).append("\n");
        sb.append("Bytes libres en huecos: ").append(md.getBytesLibres()).append(" bytes\n");
        sb.append(String.format("Fragmentación externa: %.2f%%\n\n", fragmentacion));

        long offset = md.getCabeza();
        try (RandomAccessFile raf = new RandomAccessFile(gestor.getArchivoActual(), "r")) {
            if (offset < IOEncabezado.TAM_ENCABEZADO) {
                sb.append("(La Avail List está vacía: no hay huecos libres).\n");
            } else {
                int paso = 1;
                while (offset != -1L) {
                    HuecoAvailList h = archivoDatos.getGestorAvailList().leerHueco(raf, offset);
                    sb.append(paso).append(". Offset: ").append(h.getOffset())
                      .append(" | Tamaño: ").append(h.getTamano()).append(" B")
                      .append(" | Ant: ").append(h.getOffsetAnterior())
                      .append(" | Sig: ").append(h.getOffsetSiguiente()).append("\n");
                    offset = h.getOffsetSiguiente();
                    paso++;
                }
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al leer Avail List", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Object[] opciones = {"Cerrar", "Compactar Archivo", "Cambiar Política"};
        JTextArea area = crearAreaMonoespaciada(sb.toString(), 18, 65);
        int eleccion = JOptionPane.showOptionDialog(
                this,
                new JScrollPane(area),
                "Avail List y Espacio Libre",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                opciones,
                opciones[0]
        );
        if (eleccion == 1) {
            try {
                String resumen = archivoDatos.compactarArchivo();
                listar();
                refrescarRegistros();
                refrescarNumeroPaginas();
                JOptionPane.showMessageDialog(this, resumen, "Compactación", JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al compactar", JOptionPane.ERROR_MESSAGE);
            }
        } else if (eleccion == 2) {
            PoliticaDeReutilizacion nueva = (PoliticaDeReutilizacion) JOptionPane.showInputDialog(
                    this,
                    "Seleccione la política de reutilización de huecos:",
                    "Política de Avail List",
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    PoliticaDeReutilizacion.values(),
                    md.getEstrategia()
            );
            if (nueva != null && nueva != md.getEstrategia()) {
                try {
                    md.setEstrategia(nueva);
                    gestor.setModificado(true);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }//GEN-LAST:event_btn_AvailListActionPerformed

    /**
     * Visualización por niveles de todos los Árboles B del archivo + opciones para
     * Crear Índice Secundario, Reconstruir Índices, Cambiar Orden y Verificar Integridad (PDF pág. 5–7 y 10).
     */
    @SuppressWarnings("rawtypes")
    private void btn_ArbolBActionPerformed(java.awt.event.ActionEvent evt) {
        MetaData md = gestor.getMetadataActual();
        if (md == null) {
            return;
        }
        try {
            ArrayList<IndiceDefinido> defs = md.getIndices();
            ArrayList<ArbolB> arboles = gestor.getArbolesIndices();
            StringBuilder sb = new StringBuilder();
            if (defs.isEmpty()) {
                sb.append("Este archivo aún no tiene índices definidos (agregue una llave primaria o un índice secundario).\n");
            } else {
                for (int i = 0; i < defs.size(); i++) {
                    IndiceDefinido def = defs.get(i);
                    sb.append("====================================================\n");
                    sb.append("ÍNDICE #").append(i + 1).append(": Campo '").append(def.getCampo())
                      .append("' | Archivo: ").append(def.getArchivoDeIndice()).append("\n");
                    sb.append("====================================================\n");
                    sb.append(arboles.get(i).generarTextoPorNiveles()).append("\n");
                }
            }

            Object[] opciones = {"Cerrar", "Crear Índice Secundario", "Cambiar Orden y Reconstruir", "Verificar Integridad"};
            JTextArea area = crearAreaMonoespaciada(sb.toString(), 22, 75);
            int op = JOptionPane.showOptionDialog(
                    this,
                    new JScrollPane(area),
                    "Visualización de Índices Árbol B",
                    JOptionPane.DEFAULT_OPTION,
                    JOptionPane.INFORMATION_MESSAGE,
                    null,
                    opciones,
                    opciones[0]
            );

            if (op == 1) {
                ArrayList<String> disponibles = new ArrayList<>();
                for (Campo c : md.getCampos()) {
                    if (gestor.obtenerArbolDeCampo(c.getNombre()) == null) {
                        disponibles.add(c.getNombre());
                    }
                }
                if (disponibles.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Todos los campos del archivo ya tienen un índice.", "Índices", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                String campoElegido = (String) JOptionPane.showInputDialog(
                        this, "Campo a indexar:", "Nuevo Índice Secundario",
                        JOptionPane.QUESTION_MESSAGE, null, disponibles.toArray(), disponibles.get(0));
                if (campoElegido == null) {
                    return;
                }
                String ordenTxt = JOptionPane.showInputDialog(this, "Orden (vías) del Árbol B (mínimo 3, por defecto 6):", "6");
                if (ordenTxt == null) {
                    return;
                }
                int orden = Integer.parseInt(ordenTxt.trim());
                int respUnico = JOptionPane.showConfirmDialog(this, "¿El índice sobre '" + campoElegido + "' debe ser ÚNICO?", "Tipo de Índice", JOptionPane.YES_NO_OPTION);
                boolean esUnico = (respUnico == JOptionPane.YES_OPTION);
                gestor.crearIndiceSecundario(campoElegido, orden, esUnico);
                JOptionPane.showMessageDialog(this, "Índice secundario creado y construido sobre '" + campoElegido + "'.");
            } else if (op == 2 && !defs.isEmpty()) {
                String[] nombresIdx = new String[defs.size()];
                for (int i = 0; i < defs.size(); i++) {
                    nombresIdx[i] = defs.get(i).getCampo() + " (orden actual: " + defs.get(i).getOrden() + ")";
                }
                String seleccion = (String) JOptionPane.showInputDialog(
                        this, "Seleccione índice (o cancele para reconstruir todos con su orden actual):",
                        "Cambiar Orden / Reconstruir", JOptionPane.QUESTION_MESSAGE, null, nombresIdx, nombresIdx[0]);
                if (seleccion != null) {
                    int idxSel = java.util.Arrays.asList(nombresIdx).indexOf(seleccion);
                    String nuevoOrdenTxt = JOptionPane.showInputDialog(this, "Nuevo orden del Árbol B (ej. 4, 6, 8):", String.valueOf(defs.get(idxSel).getOrden()));
                    if (nuevoOrdenTxt != null) {
                        int nuevoOrden = Integer.parseInt(nuevoOrdenTxt.trim());
                        if (nuevoOrden < 3) {
                            throw new Exception("El orden debe ser al menos 3.");
                        }
                        defs.get(idxSel).setOrden(nuevoOrden);
                    }
                }
                gestor.reconstruirTodosLosIndices();
                refrescarRegistros();
                JOptionPane.showMessageDialog(this, "Todos los índices Árbol B fueron reconstruidos desde el archivo de datos.");
            } else if (op == 3) {
                boolean integro = gestor.verificarIntegridadTodosLosIndices();
                JOptionPane.showMessageDialog(
                        this,
                        integro ? "Integridad verificada: todos los offsets de todos los Árboles B apuntan a registros activos válidos."
                                : "Se detectaron inconsistencias entre los índices y el archivo de datos. Use 'Cambiar Orden y Reconstruir'.",
                        "Verificación de Integridad",
                        integro ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error en Árbol B", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Visualización del Mapa del Archivo en su orden físico real en disco desde el byte 0:
     * muestra el encabezado y cada bloque consecutivo (Registro Activo vs Hueco de Avail List).
     */
    private void btn_MapaActionPerformed(java.awt.event.ActionEvent evt) {
        MetaData md = gestor.getMetadataActual();
        if (md == null || gestor.getArchivoActual() == null) {
            return;
        }
        StringBuilder sb = new StringBuilder();
        File arch = gestor.getArchivoActual();
        sb.append("=== MAPA FÍSICO DEL ARCHIVO DE DATOS ===\n");
        sb.append("Tamaño total en disco: ").append(arch.length()).append(" bytes\n\n");
        sb.append(String.format("[0 .. %d] ENCABEZADO + METADATA (%d bytes)\n", IOEncabezado.TAM_ENCABEZADO - 1, IOEncabezado.TAM_ENCABEZADO));

        try (RandomAccessFile raf = new RandomAccessFile(arch, "r")) {
            long offset = IOEncabezado.TAM_ENCABEZADO;
            long fin = raf.length();
            int numBloque = 1;
            while (offset < fin) {
                Registro r = IORegistros.leerRegistroEnOffset(raf, offset, md.getCampos());
                long finBloque = offset + r.getTamanoBytes() - 1;
                if (r.isActivo()) {
                    Object pk = (r.getValores() != null && !r.getValores().isEmpty()) ? r.getValores().get(0) : "?";
                    sb.append(String.format("Bloque #%d [%d .. %d] (%d B) -> ACTIVO (LP=%s)\n",
                            numBloque, offset, finBloque, r.getTamanoBytes(), pk));
                } else {
                    HuecoAvailList h = archivoDatos.getGestorAvailList().leerHueco(raf, offset);
                    sb.append(String.format("Bloque #%d [%d .. %d] (%d B) -> HUECO  (ant=%d, sig=%d)\n",
                            numBloque, offset, finBloque, h.getTamano(), h.getOffsetAnterior(), h.getOffsetSiguiente()));
                }
                if (r.getTamanoBytes() <= 0) {
                    break;
                }
                offset += r.getTamanoBytes();
                numBloque++;
            }
            if (fin == IOEncabezado.TAM_ENCABEZADO) {
                sb.append("(Sin bloques de registros ni huecos después del encabezado).\n");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al generar Mapa", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JTextArea area = crearAreaMonoespaciada(sb.toString(), 22, 72);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Mapa del Archivo", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Ventana de Búsqueda Exacta / Por Rango y Comparación lado a lado Con Índice vs Sin Índice (PDF pág. 6 y 7).
     */
    private void mostrarDialogoBusqueda() {
        MetaData md = gestor.getMetadataActual();
        if (md == null || md.getCampos().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Abra un archivo con campos primero.", "Búsqueda", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JDialog dlg = new JDialog(this, "Buscar Registros y Comparar Métricas", true);
        dlg.setLayout(new BorderLayout(10, 10));

        JPanel pnlControles = new JPanel(new GridLayout(4, 2, 8, 6));
        JComboBox<Campo> cmbCampo = new JComboBox<>(md.getCampos().toArray(new Campo[0]));
        JComboBox<String> cmbModo = new JComboBox<>(new String[]{
            "Exacta (usa Árbol B si existe)",
            "Por Rango [Desde .. Hasta]",
            "Comparar Exacta: Con Índice vs Secuencial"
        });
        JTextField txtValorODesde = new JTextField();
        JTextField txtHasta = new JTextField();

        pnlControles.add(new JLabel("  Campo a consultar:"));
        pnlControles.add(cmbCampo);
        pnlControles.add(new JLabel("  Tipo de consulta:"));
        pnlControles.add(cmbModo);
        pnlControles.add(new JLabel("  Valor exacto / Desde:"));
        pnlControles.add(txtValorODesde);
        pnlControles.add(new JLabel("  Hasta (solo para rango):"));
        pnlControles.add(txtHasta);

        DefaultTableModel modeloRes = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        modeloRes.addColumn("Offset");
        for (Campo c : md.getCampos()) {
            modeloRes.addColumn(c.getNombre());
        }
        JTable tblRes = new JTable(modeloRes);
        JTextArea txtMetricas = crearAreaMonoespaciada("Ingrese un criterio y presione Ejecutar Consulta.", 5, 65);

        JButton btnEjecutar = new JButton("Ejecutar Consulta");
        btnEjecutar.addActionListener(e -> {
            try {
                Campo campo = (Campo) cmbCampo.getSelectedItem();
                int modo = cmbModo.getSelectedIndex();
                modeloRes.setRowCount(0);
                IORegistros.ResultadoBusqueda resPrincipal;

                if (modo == 0) {
                    resPrincipal = archivoDatos.buscarExacto(campo.getNombre(), txtValorODesde.getText(), false);
                    txtMetricas.setText(formatearMetricas("Búsqueda Exacta (" + (resPrincipal.usoIndice ? "Árbol B" : "Secuencial") + ")", resPrincipal));
                } else if (modo == 1) {
                    resPrincipal = archivoDatos.buscarPorRango(campo.getNombre(), txtValorODesde.getText(), txtHasta.getText(), false);
                    txtMetricas.setText(formatearMetricas("Búsqueda por Rango (" + (resPrincipal.usoIndice ? "Árbol B" : "Secuencial") + ")", resPrincipal));
                } else {
                    if (gestor.obtenerArbolDeCampo(campo.getNombre()) == null) {
                        throw new Exception("El campo '" + campo.getNombre() + "' no tiene Árbol B. Cree un índice primero en Visualizar -> Arbol B.");
                    }
                    resPrincipal = archivoDatos.buscarExacto(campo.getNombre(), txtValorODesde.getText(), false);
                    IORegistros.ResultadoBusqueda resSec = archivoDatos.buscarExacto(campo.getNombre(), txtValorODesde.getText(), true);
                    txtMetricas.setText(
                            formatearMetricas("CON ÍNDICE ÁRBOL B", resPrincipal) + "\n"
                            + formatearMetricas("SIN ÍNDICE (SECUENCIAL)", resSec)
                    );
                }

                for (Registro r : resPrincipal.registros) {
                    Object[] fila = new Object[md.getCampos().size() + 1];
                    fila[0] = r.getOffset();
                    for (int i = 0; i < md.getCampos().size(); i++) {
                        fila[i + 1] = r.getValores().get(i);
                    }
                    modeloRes.addRow(fila);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dlg, ex.getMessage(), "Error en búsqueda", JOptionPane.ERROR_MESSAGE);
            }
        });

        JPanel pnlNorte = new JPanel(new BorderLayout(6, 6));
        pnlNorte.add(pnlControles, BorderLayout.CENTER);
        pnlNorte.add(btnEjecutar, BorderLayout.SOUTH);

        JScrollPane spTabla = new JScrollPane(tblRes);
        spTabla.setPreferredSize(new Dimension(680, 240));

        dlg.add(pnlNorte, BorderLayout.NORTH);
        dlg.add(spTabla, BorderLayout.CENTER);
        dlg.add(new JScrollPane(txtMetricas), BorderLayout.SOUTH);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
    }

    private String formatearMetricas(String etiqueta, IORegistros.ResultadoBusqueda res) {
        return String.format("%s -> Resultados: %d | Registros leídos disco: %d | Nodos Árbol B visitados: %d | Tiempo: %.3f ms",
                etiqueta, res.registros.size(), res.registrosLeidosDisco, res.nodosVisitadosArbol, res.tiempoMs);
    }

    private JTextArea crearAreaMonoespaciada(String texto, int filas, int columnas) {
        JTextArea area = new JTextArea(texto, filas, columnas);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        area.setCaretPosition(0);
        return area;
    }

    private int getTotalPaginas() {
        if (gestor.getMetadataActual() == null) {
            return 1;
        }
        int total = (int) Math.ceil((double) gestor.getMetadataActual().getRegistrosActivos() / registrosXPagina);
        return Math.max(1, total);
    }
    
    private void txt_numPagActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_numPagActionPerformed
        String text = txt_numPag.getText();
        try{
            int num = Integer.parseInt(text);
            if (num<1 || num>getTotalPaginas()) {
                txt_numPag.setText(Integer.toString(paginaRegistros));
                return;
            }
            paginaRegistros = num;
            refrescarRegistros();
        }
        catch(Exception ex){
            txt_numPag.setText(Integer.toString(paginaRegistros));
        }
    }//GEN-LAST:event_txt_numPagActionPerformed

    private void btn_XMLActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_XMLActionPerformed
        try{
            MetaData md = gestor.getMetadataActual();
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Exportar a XML");
            chooser.setFileFilter(new FileNameExtensionFilter("Archivos XML", "xml"));
            chooser.setSelectedFile(new File(md.getArchivo()+".xml"));

            if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File destino = chooser.getSelectedFile();
                if (!destino.getName().toLowerCase().endsWith(".xml")) {
                    destino = new File(destino.getAbsolutePath()+".xml");
                }
                archivoImportarExportar.exportarXML(destino);
                JOptionPane.showMessageDialog(this, "Exportado a XML con éxito:\n" + destino.getAbsolutePath());
            }
        }
        catch(Exception ex){
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al exportar", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_XMLActionPerformed

    /**
     * Oculta o vuelve a mostrar las pestañas secundarias del JTabbedPane principal.
     * Se eliminan por índice en orden inverso (de mayor a menor) y se invoca revalidate()/repaint()
     * para evitar el bug interno de BasicTabbedPaneUI (IndexOutOfBoundsException en calculateTabRects)
     * cuando Nimbus recalcula rectángulos de pestañas durante eventos de layout pendientes.
     */
    private void mostrarMenus(boolean b) {
        if (!b) {
            tab_PanelDeArchivos.setSelectedIndex(0);
            for (int i = tab_PanelDeArchivos.getTabCount() - 1; i >= 1; i--) {
                tab_PanelDeArchivos.removeTabAt(i);
            }
        } else {
            for (int i = 0; i < panelesPestanasSecundarias.size(); i++) {
                Component panel = panelesPestanasSecundarias.get(i);
                if (tab_PanelDeArchivos.indexOfComponent(panel) == -1) {
                    tab_PanelDeArchivos.addTab(titulosPestanasSecundarias.get(i), panel);
                }
            }
        }
        tab_PanelDeArchivos.revalidate();
        tab_PanelDeArchivos.repaint();
    }

    public IOEncabezado getArchivo() {
        return gestor;
    }

    public IORegistros getArchivoDatos() {
        return archivoDatos;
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

        java.awt.EventQueue.invokeLater(() -> new FormPrincipal().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btn_AbrirArchivo;
    private javax.swing.JButton btn_ArbolB;
    private javax.swing.JButton btn_AvailList;
    private javax.swing.JButton btn_BorrarCampo;
    private javax.swing.JButton btn_BorrarRegistro;
    private javax.swing.JButton btn_BuscarRegistro;
    private javax.swing.JButton btn_CargarRegistroPrueba;
    private javax.swing.JButton btn_CerrarArchivo;
    private javax.swing.JButton btn_CrearArchivo;
    private javax.swing.JButton btn_CrearCampo;
    private javax.swing.JButton btn_CruzarArchivos;
    private javax.swing.JButton btn_GuardarArchivo;
    private javax.swing.JButton btn_ImportarJSON;
    private javax.swing.JButton btn_IntroducirRegistro;
    private javax.swing.JButton btn_JSON;
    private javax.swing.JButton btn_Listar;
    private javax.swing.JButton btn_Mapa;
    private javax.swing.JButton btn_ModificarCampo;
    private javax.swing.JButton btn_ModificarRegistro;
    private javax.swing.JButton btn_XML;
    private javax.swing.JButton btn_paginaAtras;
    private javax.swing.JButton btn_paginaDelante;
    private javax.swing.JButton btn_salir;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lbl_Archivo;
    private javax.swing.JLabel lbl_ArchivoActualBadge;
    private javax.swing.JLabel lbl_Campos;
    private javax.swing.JLabel lbl_CamposAbiertos;
    private javax.swing.JLabel lbl_Exportar;
    private javax.swing.JLabel lbl_Registros;
    private javax.swing.JLabel lbl_ResumenArchivo;
    private javax.swing.JLabel lbl_Titulo;
    private javax.swing.JLabel lbl_Visualizar;
    private javax.swing.JLabel lbl_totalPag;
    private javax.swing.JPanel pnl_Archivo;
    private javax.swing.JPanel pnl_Campos;
    private javax.swing.JPanel pnl_Exportar;
    private javax.swing.JPanel pnl_Fondo;
    private javax.swing.JPanel pnl_Registros;
    private javax.swing.JPanel pnl_Visualizar;
    private javax.swing.JTabbedPane tab_PanelDeArchivos;
    private javax.swing.JTable tbl_camposAbiertos;
    private javax.swing.JTable tbl_registros;
    private javax.swing.JTextField txt_numPag;
    // End of variables declaration//GEN-END:variables
}
