package edu.unitec.minidbms.ui;

import edu.unitec.minidbms.modelo.*;
import edu.unitec.minidbms.storage.ArchivoExportacion;
import edu.unitec.minidbms.storage.IOEncabezado;
import edu.unitec.minidbms.storage.IORegistros;
import java.awt.Component;
import java.io.File;
import java.io.RandomAccessFile;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

public class FormPrincipal extends javax.swing.JFrame {

    private IOEncabezado gestor;
    private IORegistros archivoDatos;
    private ArchivoExportacion archivoExportacion;
    private ArrayList<String> titulosPestanasSecundarias = new ArrayList<>(); // Modificaciones o agregados desde design se mantiene al ocultar y reaparecer las tabs, tabla se implementa despues
    private ArrayList<Component> panelesPestanasSecundarias = new ArrayList<>();
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormPrincipal.class.getName());
    private int paginaRegistros=1;
    private int registrosXPagina=10;
    private javax.swing.table.DefaultTableModel tabla= new javax.swing.table.DefaultTableModel(){
        //Las celdas no deberian de ser editables
        @Override
        public boolean isCellEditable(int row, int collumn) {
            return false;
        }
    };
    
    public FormPrincipal() {
        initComponents();
        registrarPestanasSecundarias();
        this.gestor = new IOEncabezado();
        this.archivoDatos = new IORegistros(this.gestor);
        this.archivoExportacion = new ArchivoExportacion(this.gestor);
        mostrarMenus(false);
        this.setLocationRelativeTo(null);

        tbl_registros.setModel(tabla);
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
        btn_debugRegistros = new javax.swing.JButton();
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
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        txt_archivoAbierto = new javax.swing.JTextArea();
        lbl_CamposAbiertos = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        txt_camposAbiertos = new javax.swing.JTextArea();
        btn_salir = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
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
                .addContainerGap(92, Short.MAX_VALUE))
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
                .addContainerGap(92, Short.MAX_VALUE))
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
        btn_CargarRegistroPrueba.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_CargarRegistroPrueba.setText("Cargar Registros");
        btn_CargarRegistroPrueba.setFocusPainted(false);
        btn_CargarRegistroPrueba.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_CargarRegistroPrueba.addActionListener(this::btn_CargarRegistroPruebaActionPerformed);

        btn_CruzarArchivos.setBackground(new java.awt.Color(252, 205, 222));
        btn_CruzarArchivos.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_CruzarArchivos.setText("Cruzar Archivos");
        btn_CruzarArchivos.setFocusPainted(false);
        btn_CruzarArchivos.setPreferredSize(new java.awt.Dimension(140, 100));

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
        jScrollPane1.setViewportView(tbl_registros);

        btn_paginaAtras.setText("<-");
        btn_paginaAtras.addActionListener(this::btn_paginaAtrasActionPerformed);

        btn_paginaDelante.setText("->");
        btn_paginaDelante.addActionListener(this::btn_paginaDelanteActionPerformed);

        btn_debugRegistros.setText("registros prueba");
        btn_debugRegistros.addActionListener(this::btn_btn_debugRegistrosActionPerformed);

        txt_numPag.addActionListener(this::txt_numPagActionPerformed);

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
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 87, Short.MAX_VALUE)
                        .addComponent(btn_CargarRegistroPrueba, javax.swing.GroupLayout.PREFERRED_SIZE, 156, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                        .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                            .addComponent(btn_IntroducirRegistro, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, 148, Short.MAX_VALUE)
                            .addComponent(btn_BuscarRegistro, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btn_BorrarRegistro, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btn_ModificarRegistro, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btn_CruzarArchivos, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btn_debugRegistros, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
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
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 98, Short.MAX_VALUE)
                        .addComponent(btn_debugRegistros))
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
        btn_Mapa.setText("<html><center>Mapa Del<br>Archivo</center></html>");
        btn_Mapa.setFocusPainted(false);
        btn_Mapa.setPreferredSize(new java.awt.Dimension(140, 100));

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
                .addContainerGap(92, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Visualizar", pnl_Visualizar);

        pnl_Exportar.setBackground(new java.awt.Color(255, 245, 249));
        pnl_Exportar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 143, 177), 1, true));

        lbl_Exportar.setFont(new java.awt.Font("Century Gothic", 1, 17)); // NOI18N
        lbl_Exportar.setText("Exportar Datos");

        btn_JSON.setBackground(new java.awt.Color(244, 143, 177));
        btn_JSON.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        btn_JSON.setText("JSON");
        btn_JSON.setFocusPainted(false);
        btn_JSON.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_JSON.addActionListener(this::btn_JSONActionPerformed);

        javax.swing.GroupLayout pnl_ExportarLayout = new javax.swing.GroupLayout(pnl_Exportar);
        pnl_Exportar.setLayout(pnl_ExportarLayout);
        pnl_ExportarLayout.setHorizontalGroup(
            pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ExportarLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_Exportar)
                    .addComponent(btn_JSON, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(321, Short.MAX_VALUE))
        );
        pnl_ExportarLayout.setVerticalGroup(
            pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ExportarLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lbl_Exportar)
                .addGap(24, 24, 24)
                .addComponent(btn_JSON, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(212, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Exportar", pnl_Exportar);

        jPanel1.setBackground(new java.awt.Color(255, 245, 249));
        jPanel1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 143, 177), 2, true));

        jLabel1.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 0, 102));
        jLabel1.setText("Archivo Actual:");

        txt_archivoAbierto.setEditable(false);
        txt_archivoAbierto.setBackground(new java.awt.Color(255, 245, 249));
        txt_archivoAbierto.setColumns(18);
        txt_archivoAbierto.setFont(new java.awt.Font("Century Gothic", 0, 13)); // NOI18N
        txt_archivoAbierto.setForeground(new java.awt.Color(255, 0, 153));
        txt_archivoAbierto.setRows(1);
        jScrollPane3.setViewportView(txt_archivoAbierto);

        lbl_CamposAbiertos.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        lbl_CamposAbiertos.setForeground(new java.awt.Color(255, 0, 102));
        lbl_CamposAbiertos.setText("Campos del Archivo:");

        txt_camposAbiertos.setEditable(false);
        txt_camposAbiertos.setBackground(new java.awt.Color(255, 245, 249));
        txt_camposAbiertos.setColumns(22);
        txt_camposAbiertos.setFont(new java.awt.Font("Century Gothic", 0, 13)); // NOI18N
        txt_camposAbiertos.setForeground(new java.awt.Color(255, 0, 153));
        txt_camposAbiertos.setRows(8);
        jScrollPane2.setViewportView(txt_camposAbiertos);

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
                    .addComponent(jScrollPane3)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 260, Short.MAX_VALUE)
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
                .addGap(16, 16, 16)
                .addComponent(jLabel1)
                .addGap(6, 6, 6)
                .addComponent(jScrollPane3, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(lbl_CamposAbiertos)
                .addGap(6, 6, 6)
                .addComponent(jScrollPane2)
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
                txt_archivoAbierto.setText(archivoNuevo.getName());
                mostrarMenus(true);
                paginaRegistros = 1;
                listar();
                refrescarColumnas();
                refrescarRegistros();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al crear", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btn_CrearArchivoActionPerformed

    private void btn_CrearCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CrearCampoActionPerformed
        Dlg_Campos menuCampos = new Dlg_Campos(this, true, 0);
        menuCampos.setVisible(true);
        refrescarColumnas();
        refrescarRegistros();
        listar();
    }//GEN-LAST:event_btn_CrearCampoActionPerformed

    private void btn_ModificarCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ModificarCampoActionPerformed
        Dlg_Campos menuCampos = new Dlg_Campos(this, true, 1);
        menuCampos.setVisible(true);
        refrescarColumnas();
        refrescarRegistros();
        listar();
    }//GEN-LAST:event_btn_ModificarCampoActionPerformed

    private void btn_BorrarCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_BorrarCampoActionPerformed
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
                txt_archivoAbierto.setText(archivoSelec.getName());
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
            txt_archivoAbierto.setText("");
            txt_camposAbiertos.setText("");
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
                archivoExportacion.exportarJson(destino);
                JOptionPane.showMessageDialog(this, "Exportado a JSON con éxito:\n" + destino.getAbsolutePath());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al exportar", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_JSONActionPerformed

    public void actualizarVistaCampos() {
        listar();
    }

    private void listar() {
        try {
            var campos = gestor.listarCampos();
            MetaData md = gestor.getMetadataActual();
            StringBuilder sb = new StringBuilder("");
            sb.append("Registros activos: ").append(md.getRegistrosActivos()).append("\n");
            for (var c : campos) {
                sb.append("- ").append(c.getNombre());
                if (c.getEsLlave()) {
                    sb.append(" [LP]");
                }
                sb.append(" (").append(c.getTipoDato()).append(")");
                if (c.getTipoDato() == TipoDato.TEXTO) {
                    sb.append("(").append(c.getLongitudMax()).append(")");
                } else if (c.getTipoDato() == TipoDato.ENUM) {
                    sb.append(" ").append(c.getValoresEnum());
                }
                sb.append("\n");
            }
            txt_camposAbiertos.setText(sb.toString());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void btn_salirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_salirActionPerformed
        try {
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
            }
            txt_archivoAbierto.setText("");
            txt_camposAbiertos.setText("");
            System.exit(0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al Guardar", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_salirActionPerformed

    private void btn_ModificarRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ModificarRegistroActionPerformed
        int indice = tbl_registros.getSelectedRow();
        if (indice == -1) {
            JOptionPane.showMessageDialog(this, "Ningun registro seleccionado", "Error al Modificar", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        long offset = encontrarOffset(indice);
        try (RandomAccessFile raf = new RandomAccessFile(gestor.getArchivoActual(), "r")) {
            Registro registroViejo = IORegistros.leerRegistroEnOffset(raf, offset, gestor.getMetadataActual().getCampos());
            if (!registroViejo.isActivo()) {
                JOptionPane.showMessageDialog(this, "Hueco", "Bloque es un hueco", JOptionPane.ERROR_MESSAGE);
                return;
            }
            Dlg_Registros dlg = new Dlg_Registros(this, true, 1, registroViejo);
            dlg.setVisible(true);
            listar();
            refrescarRegistros();
            if (dlg.isModificado() == true) {
                JOptionPane.showMessageDialog(
                        this,
                        "¡Registro modificado!",
                        "Registro modificado",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        }
        catch(Exception ex){
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al modificar", JOptionPane.ERROR_MESSAGE);
        }        
    }//GEN-LAST:event_btn_ModificarRegistroActionPerformed

    private void btn_BuscarRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_BuscarRegistroActionPerformed
        
    }//GEN-LAST:event_btn_BuscarRegistroActionPerformed

// REGISTROS
    private void refrescarColumnas(){
        tabla.setColumnCount(0);
        for (Campo c : gestor.getMetadataActual().getCampos()) {
            tabla.addColumn(c);
        }
    }
    
    private void refrescarRegistros(){
        tabla.setRowCount(0);
        long offset = IOEncabezado.TAM_ENCABEZADO;
        
        
        //CAMBIAR AL ARBOL DESPUES
        try (RandomAccessFile raf = new RandomAccessFile(gestor.getArchivoActual(), "r")) {
            //Offset inicial
            for (int i = 0; i < registrosXPagina * (paginaRegistros - 1); i++) {
                raf.seek(offset);
                int tamReg = raf.readInt();
                if (offset + tamReg > raf.length()) {
                    break;
                }
                offset += tamReg;
            }
            //Offset final
            long offsetFinal = offset;
            for (int i = 0; i < registrosXPagina; i++) {
                raf.seek(offsetFinal);
                int tamReg = raf.readInt();
                if (offsetFinal + tamReg > raf.length()) {
                    break;
                }
                offsetFinal += tamReg;
            }
            while (offset < offsetFinal) {
                Registro r = IORegistros.leerRegistroEnOffset(raf, offset, gestor.getMetadataActual().getCampos());
                if (r.isActivo()) {
                    tabla.addRow(r.getValores().toArray());
                } else {
                    Object[] fillCells = new Object[gestor.getMetadataActual().getCampos().size()];
                    Arrays.fill(fillCells, "hueco");
                    tabla.addRow(fillCells);
                }
                raf.seek(offset);
                offset += raf.readInt();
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

    private long encontrarOffset(int indice){
        indice = indice + registrosXPagina * (paginaRegistros - 1);
        long offset = IOEncabezado.TAM_ENCABEZADO;
        try (RandomAccessFile raf = new RandomAccessFile(gestor.getArchivoActual(), "r")) {
            for (int i = 0; i < indice; i++) {
                raf.seek(offset);
                offset += raf.readInt();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al buscar offset", JOptionPane.ERROR_MESSAGE);
        }
        return offset;
    }
    
    private void btn_BorrarRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_BorrarRegistroActionPerformed
//        Dlg_Registros dlg = new Dlg_Registros(this, true, 1);
//        dlg.setVisible(true);
        int indice = tbl_registros.getSelectedRow();
        if (indice == -1) {
            JOptionPane.showMessageDialog(this, "Ningun registro seleccionado", "Error al borrar", JOptionPane.ERROR_MESSAGE);
            return;
        }
        //String llavePrimaria = (String) tbl_registros.getModel().getValueAt(indice, 0);
        //System.out.println(llavePrimaria);

        //Placeholder secuencial para encontrar offset
        long offset = encontrarOffset(indice);
        try {
            Registro registroBorrado = archivoDatos.borrarRegistro(offset);
            JOptionPane.showMessageDialog(this, "Registro borrado exitosamente!", "Registro Borrado", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al borrar", JOptionPane.ERROR_MESSAGE);
        }
        listar();
        refrescarRegistros();
        refrescarNumeroPaginas();
    }//GEN-LAST:event_btn_BorrarRegistroActionPerformed

    private void btn_ListarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ListarActionPerformed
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
    
    private void btn_CargarRegistroPruebaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CargarRegistroPruebaActionPerformed
        
        refrescarRegistros();
    }//GEN-LAST:event_btn_CargarRegistroPruebaActionPerformed

    private void btn_btn_debugRegistrosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_btn_debugRegistrosActionPerformed
        try{
            int cant = debugCrearPasajerosPrueba(100,1,true);
        }
        catch(Exception ex){
            System.out.println(ex);
        }
        listar();
        refrescarRegistros();
        refrescarNumeroPaginas();
    }//GEN-LAST:event_btn_btn_debugRegistrosActionPerformed

    private void btn_AvailListActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_AvailListActionPerformed
        long offset = gestor.getMetadataActual().getCabeza();
        System.out.println(offset);
        try (RandomAccessFile raf = new RandomAccessFile(gestor.getArchivoActual(), "r")) {
            while (offset != -1) {
                System.out.print(offset + "<->");
                raf.seek(offset+17);
                offset = raf.readLong();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al Imprimir Avail List", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_AvailListActionPerformed

    private int getTotalPaginas(){
        return (int)(Math.ceil(((double)gestor.getMetadataActual().getRegistrosActivos() + gestor.getMetadataActual().getRegistrosEliminados()) / registrosXPagina));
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

//BORRAR DESPUES
    public int debugCrearPasajerosPrueba(int cantidad, int idInicial, boolean conCasosBorde) throws Exception {
        ArrayList<Campo> campos = gestor.getMetadataActual().getCampos();

        // Verifica que el archivo abierto tenga la estructura de Pasajeros, en este orden
        String[] esperados = {"PasajeroID", "NombreCompleto", "Documento", "Nacionalidad",
            "FechaNacimiento", "Correo", "ViajeroFrecuente"};
        if (campos.size() != esperados.length) {
            throw new Exception("El archivo abierto no tiene los 7 campos de Pasajeros.");
        }
        for (int i = 0; i < esperados.length; i++) {
            if (!campos.get(i).getNombre().equals(esperados[i])) {
                throw new Exception("Se esperaba el campo '" + esperados[i] + "' en la posición " + i
                        + " y se encontró '" + campos.get(i).getNombre() + "'.");
            }
        }

        String[] nombres = {"Carlos", "María", "José", "Ana", "Luis", "Sofía", "Miguel", "Lucía",
            "Jorge", "Valeria", "Andrés", "Daniela", "Fernando", "Camila", "Ricardo", "Paola"};
        String[] apellidos = {"Hernández", "Martínez", "López", "García", "Rodríguez", "Pérez",
            "Sánchez", "Ramírez", "Flores", "Castillo", "Reyes", "Mejía", "Núñez", "Zelaya"};
        String[] nacionalidades = {"Hondureña", "Salvadoreña", "Guatemalteca", "Nicaragüense",
            "Costarricense", "Panameña", "Mexicana", "Colombiana", "Estadounidense"};

        Random rnd = new Random(12345);                       // semilla fija: datos reproducibles
        LocalDate base = LocalDate.of(1945, 1, 1);
        int diasRango = (int) (LocalDate.of(2008, 12, 31).toEpochDay() - base.toEpochDay());

        int insertados = 0, rechazados = 0;

        for (int i = 0; i < cantidad; i++) {
            int id = idInicial + i;
            String nombre = nombres[rnd.nextInt(nombres.length)];
            String apellido1 = apellidos[rnd.nextInt(apellidos.length)];
            String apellido2 = apellidos[rnd.nextInt(apellidos.length)];
            String nombreCompleto = nombre + " " + apellido1 + " " + apellido2;

            // Correo sin tildes ni ñ: "maria.hernandez123@correo.test"
            String correo = ((nombre) + "." + (apellido1) + id + "@correo.test");

            // Documento único derivado del id (el índice de Documento es único)
            String documento = "HN-" + String.format("%07d", id);

            String nacionalidad = nacionalidades[rnd.nextInt(nacionalidades.length)];
            String fechaNac = base.plusDays(rnd.nextInt(diasRango)).toString();   // yyyy-MM-dd
            String frecuente = String.valueOf(rnd.nextInt(4) == 0);               // ~25% true

            // Casos borde para probar exportación e importación (cada 50 registros)
            if (conCasosBorde && i % 50 == 7) {
                nombreCompleto = "Pedro \"Pedrito\" O'Brien, Jr.";    // comillas, apóstrofe y coma
            } else if (conCasosBorde && i % 50 == 21) {
                nombreCompleto = "Ñandú Pérez Gómez";                 // ñ y tildes (UTF-8 de varios bytes)
            } else if (conCasosBorde && i % 50 == 35) {
                nombreCompleto = "A".repeat(100);                     // longitud máxima exacta
            }

            ArrayList<String> entradas = new ArrayList<>();
            entradas.add(String.valueOf(id));
            entradas.add(nombreCompleto);
            entradas.add(documento);
            entradas.add(nacionalidad);
            entradas.add(fechaNac);
            entradas.add(correo);
            entradas.add(frecuente);

            try {
                archivoDatos.insertarRegistro(entradas);
                insertados++;
            } catch (Exception ex) {
                rechazados++;
                if (rechazados <= 10) {                           // no inundar la consola
                    System.out.println("[DEBUG] Rechazado id " + id + ": " + ex.getMessage());
                }
            }
        }
        System.out.println("[DEBUG] Pasajeros de prueba -> insertados: " + insertados + ", rechazados: " + rechazados);
        return insertados;
    }

    
    private void mostrarMenus(boolean b) {
        if (!b) {
            for (Component panel : panelesPestanasSecundarias) {
                tab_PanelDeArchivos.remove(panel);
            }
            tab_PanelDeArchivos.setSelectedComponent(pnl_Archivo);
        } else {
            for (int i = 0; i < panelesPestanasSecundarias.size(); i++) {
                Component panel = panelesPestanasSecundarias.get(i);
                if (tab_PanelDeArchivos.indexOfComponent(panel) == -1) {
                    tab_PanelDeArchivos.addTab(titulosPestanasSecundarias.get(i), panel);
                }
            }
        }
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
    private javax.swing.JButton btn_IntroducirRegistro;
    private javax.swing.JButton btn_JSON;
    private javax.swing.JButton btn_Listar;
    private javax.swing.JButton btn_Mapa;
    private javax.swing.JButton btn_ModificarCampo;
    private javax.swing.JButton btn_ModificarRegistro;
    private javax.swing.JButton btn_debugRegistros;
    private javax.swing.JButton btn_paginaAtras;
    private javax.swing.JButton btn_paginaDelante;
    private javax.swing.JButton btn_salir;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lbl_Archivo;
    private javax.swing.JLabel lbl_Campos;
    private javax.swing.JLabel lbl_CamposAbiertos;
    private javax.swing.JLabel lbl_Exportar;
    private javax.swing.JLabel lbl_Registros;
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
    private javax.swing.JTable tbl_registros;
    private javax.swing.JTextArea txt_archivoAbierto;
    private javax.swing.JTextArea txt_camposAbiertos;
    private javax.swing.JTextField txt_numPag;
    // End of variables declaration//GEN-END:variables
}
