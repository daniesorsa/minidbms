package edu.unitec.minidbms.ui;

import edu.unitec.minidbms.btree.ArbolB;
import edu.unitec.minidbms.modelo.*;
import edu.unitec.minidbms.storage.ArchivoImportarExportar;
import edu.unitec.minidbms.storage.IOEncabezado;
import edu.unitec.minidbms.storage.IORegistros;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.RandomAccessFile;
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

public class FormPrincipal extends javax.swing.JFrame {

    public FormPrincipal() {
        initComponents();
        this.setLocationRelativeTo(null);
        this.gestor = new IOEncabezado();
        this.archivoDatos = new IORegistros(this.gestor);
        this.exportador = new ArchivoImportarExportar(this.gestor, this.archivoDatos);
        tbl_camposAbiertos.setModel(modeloCampos);
        tbl_registros.setAutoResizeMode(JTable.AUTO_RESIZE_OFF); // para que salga scroll horizontal si hay muchos campos
        tbl_registros.setModel(modeloTabla);
        habilitarPestanas(false); // al inicio solo esta activa la pestana Archivo
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnl_Fondo = new javax.swing.JPanel();
        jPanel1 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        btn_salir = new javax.swing.JButton();
        lbl_ArchivoActual = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        tbl_camposAbiertos = new javax.swing.JTable();
        jLabel5 = new javax.swing.JLabel();
        lbl_ResumenArchivo = new javax.swing.JLabel();
        lbl_Titulo = new javax.swing.JLabel();
        tab_PanelDeArchivos = new javax.swing.JTabbedPane();
        pnl_Archivo = new javax.swing.JPanel();
        btn_CrearArchivo = new javax.swing.JButton();
        jLabel2 = new javax.swing.JLabel();
        btn_GuardarArchivo = new javax.swing.JButton();
        btn_AbrirArchivo = new javax.swing.JButton();
        btn_CerrarArchivo = new javax.swing.JButton();
        pnl_Campos = new javax.swing.JPanel();
        btn_CrearCampo = new javax.swing.JButton();
        btn_BorrarCampo = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        btn_Listar = new javax.swing.JButton();
        btn_ModificarCampo = new javax.swing.JButton();
        pnl_Registros = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tbl_registros = new javax.swing.JTable();
        btn_IntroducirRegistro = new javax.swing.JButton();
        btn_BorrarRegistro = new javax.swing.JButton();
        jLabel4 = new javax.swing.JLabel();
        btn_BuscarRegistro = new javax.swing.JButton();
        btn_paginaAtras = new javax.swing.JButton();
        btn_ModificarRegistro = new javax.swing.JButton();
        txt_numPag = new javax.swing.JTextField();
        btn_CargarRegistroPrueba = new javax.swing.JButton();
        btn_paginaDelante = new javax.swing.JButton();
        lbl_totalPag = new javax.swing.JLabel();
        pnl_Visualizar = new javax.swing.JPanel();
        btn_AvailList = new javax.swing.JButton();
        jLabel6 = new javax.swing.JLabel();
        btn_ArbolB = new javax.swing.JButton();
        btn_Mapa = new javax.swing.JButton();
        pnl_Exportar = new javax.swing.JPanel();
        btn_JSON = new javax.swing.JButton();
        btn_XML = new javax.swing.JButton();
        jLabel7 = new javax.swing.JLabel();
        btn_ImportarJSON = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Mini DBMS");

        pnl_Fondo.setBackground(new java.awt.Color(255, 232, 240));

        jPanel1.setBackground(new java.awt.Color(255, 245, 249));
        jPanel1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(244, 143, 177), 2));

        jLabel1.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        jLabel1.setText("Archivo Abierto:");

        btn_salir.setBackground(new java.awt.Color(252, 205, 222));
        btn_salir.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_salir.setText("Salir");
        btn_salir.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_salirActionPerformed(evt);
            }
        });

        lbl_ArchivoActual.setBackground(new java.awt.Color(244, 143, 177));
        lbl_ArchivoActual.setFont(new java.awt.Font("Century Gothic", 1, 14)); // NOI18N
        lbl_ArchivoActual.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        lbl_ArchivoActual.setText("Ninguno");
        lbl_ArchivoActual.setOpaque(true);

        tbl_camposAbiertos.setBackground(new java.awt.Color(255, 245, 249));
        tbl_camposAbiertos.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        tbl_camposAbiertos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane2.setViewportView(tbl_camposAbiertos);

        jLabel5.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        jLabel5.setText("Campos:");

        lbl_ResumenArchivo.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        lbl_ResumenArchivo.setText("Activos: 0 | Huecos: 0");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_ArchivoActual, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 265, Short.MAX_VALUE)
                    .addComponent(btn_salir, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(lbl_ResumenArchivo)
                            .addComponent(jLabel5))
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(14, 14, 14))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel1)
                .addGap(6, 6, 6)
                .addComponent(lbl_ArchivoActual, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(lbl_ResumenArchivo)
                .addGap(12, 12, 12)
                .addComponent(jLabel5)
                .addGap(6, 6, 6)
                .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
                .addGap(14, 14, 14)
                .addComponent(btn_salir, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14))
        );

        lbl_Titulo.setFont(new java.awt.Font("Century Gothic", 1, 20)); // NOI18N
        lbl_Titulo.setText("MINI DBMS");

        tab_PanelDeArchivos.setBackground(new java.awt.Color(255, 232, 240));
        tab_PanelDeArchivos.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N

        pnl_Archivo.setBackground(new java.awt.Color(255, 245, 249));

        btn_CrearArchivo.setBackground(new java.awt.Color(244, 143, 177));
        btn_CrearArchivo.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_CrearArchivo.setText("Crear");
        btn_CrearArchivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_CrearArchivoActionPerformed(evt);
            }
        });

        jLabel2.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N
        jLabel2.setText("Archivos");

        btn_GuardarArchivo.setBackground(new java.awt.Color(252, 205, 222));
        btn_GuardarArchivo.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_GuardarArchivo.setText("Guardar");
        btn_GuardarArchivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_GuardarArchivoActionPerformed(evt);
            }
        });

        btn_AbrirArchivo.setBackground(new java.awt.Color(252, 205, 222));
        btn_AbrirArchivo.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_AbrirArchivo.setText("Abrir");
        btn_AbrirArchivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_AbrirArchivoActionPerformed(evt);
            }
        });

        btn_CerrarArchivo.setBackground(new java.awt.Color(252, 205, 222));
        btn_CerrarArchivo.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_CerrarArchivo.setText("Cerrar");
        btn_CerrarArchivo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_CerrarArchivoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnl_ArchivoLayout = new javax.swing.GroupLayout(pnl_Archivo);
        pnl_Archivo.setLayout(pnl_ArchivoLayout);
        pnl_ArchivoLayout.setHorizontalGroup(
            pnl_ArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ArchivoLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(pnl_ArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel2)
                    .addGroup(pnl_ArchivoLayout.createSequentialGroup()
                        .addComponent(btn_CrearArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_AbrirArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnl_ArchivoLayout.createSequentialGroup()
                        .addComponent(btn_GuardarArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_CerrarArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(290, Short.MAX_VALUE))
        );
        pnl_ArchivoLayout.setVerticalGroup(
            pnl_ArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ArchivoLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel2)
                .addGap(22, 22, 22)
                .addGroup(pnl_ArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_CrearArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_AbrirArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnl_ArchivoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_GuardarArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_CerrarArchivo, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(150, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Archivo", pnl_Archivo);

        pnl_Campos.setBackground(new java.awt.Color(255, 245, 249));

        btn_CrearCampo.setBackground(new java.awt.Color(244, 143, 177));
        btn_CrearCampo.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_CrearCampo.setText("Crear");
        btn_CrearCampo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_CrearCampoActionPerformed(evt);
            }
        });

        btn_BorrarCampo.setBackground(new java.awt.Color(252, 205, 222));
        btn_BorrarCampo.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_BorrarCampo.setText("Borrar");
        btn_BorrarCampo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_BorrarCampoActionPerformed(evt);
            }
        });

        jLabel3.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N
        jLabel3.setText("Campos");

        btn_Listar.setBackground(new java.awt.Color(252, 205, 222));
        btn_Listar.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_Listar.setText("Listar");
        btn_Listar.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_ListarActionPerformed(evt);
            }
        });

        btn_ModificarCampo.setBackground(new java.awt.Color(252, 205, 222));
        btn_ModificarCampo.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_ModificarCampo.setText("Modificar");
        btn_ModificarCampo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_ModificarCampoActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnl_CamposLayout = new javax.swing.GroupLayout(pnl_Campos);
        pnl_Campos.setLayout(pnl_CamposLayout);
        pnl_CamposLayout.setHorizontalGroup(
            pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_CamposLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel3)
                    .addGroup(pnl_CamposLayout.createSequentialGroup()
                        .addComponent(btn_CrearCampo, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_ModificarCampo, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnl_CamposLayout.createSequentialGroup()
                        .addComponent(btn_BorrarCampo, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_Listar, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(290, Short.MAX_VALUE))
        );
        pnl_CamposLayout.setVerticalGroup(
            pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_CamposLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel3)
                .addGap(22, 22, 22)
                .addGroup(pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_CrearCampo, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_ModificarCampo, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_BorrarCampo, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_Listar, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(150, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Campos", pnl_Campos);

        pnl_Registros.setBackground(new java.awt.Color(255, 245, 249));

        tbl_registros.setBackground(new java.awt.Color(255, 245, 249));
        tbl_registros.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        tbl_registros.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {

            }
        ));
        jScrollPane1.setViewportView(tbl_registros);

        btn_IntroducirRegistro.setBackground(new java.awt.Color(244, 143, 177));
        btn_IntroducirRegistro.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        btn_IntroducirRegistro.setText("Agregar");
        btn_IntroducirRegistro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_IntroducirRegistroActionPerformed(evt);
            }
        });

        btn_BorrarRegistro.setBackground(new java.awt.Color(252, 205, 222));
        btn_BorrarRegistro.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        btn_BorrarRegistro.setText("Borrar");
        btn_BorrarRegistro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_BorrarRegistroActionPerformed(evt);
            }
        });

        jLabel4.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N
        jLabel4.setText("Registros");

        btn_BuscarRegistro.setBackground(new java.awt.Color(252, 205, 222));
        btn_BuscarRegistro.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        btn_BuscarRegistro.setText("Buscar");
        btn_BuscarRegistro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_BuscarRegistroActionPerformed(evt);
            }
        });

        btn_paginaAtras.setBackground(new java.awt.Color(244, 143, 177));
        btn_paginaAtras.setText("<");
        btn_paginaAtras.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_paginaAtrasActionPerformed(evt);
            }
        });

        btn_ModificarRegistro.setBackground(new java.awt.Color(252, 205, 222));
        btn_ModificarRegistro.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        btn_ModificarRegistro.setText("Modificar");
        btn_ModificarRegistro.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_ModificarRegistroActionPerformed(evt);
            }
        });

        txt_numPag.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        txt_numPag.setText("1");
        txt_numPag.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                txt_numPagActionPerformed(evt);
            }
        });

        btn_CargarRegistroPrueba.setBackground(new java.awt.Color(252, 205, 222));
        btn_CargarRegistroPrueba.setFont(new java.awt.Font("Century Gothic", 1, 12)); // NOI18N
        btn_CargarRegistroPrueba.setText("Cargar CSV");
        btn_CargarRegistroPrueba.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_CargarRegistroPruebaActionPerformed(evt);
            }
        });

        btn_paginaDelante.setBackground(new java.awt.Color(244, 143, 177));
        btn_paginaDelante.setText(">");
        btn_paginaDelante.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_paginaDelanteActionPerformed(evt);
            }
        });

        lbl_totalPag.setFont(new java.awt.Font("Century Gothic", 0, 12)); // NOI18N
        lbl_totalPag.setText("/ 1");

        javax.swing.GroupLayout pnl_RegistrosLayout = new javax.swing.GroupLayout(pnl_Registros);
        pnl_Registros.setLayout(pnl_RegistrosLayout);
        pnl_RegistrosLayout.setHorizontalGroup(
            pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel4)
                    .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                        .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(btn_IntroducirRegistro, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btn_BuscarRegistro, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btn_ModificarRegistro, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btn_BorrarRegistro, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btn_CargarRegistroPrueba, javax.swing.GroupLayout.DEFAULT_SIZE, 125, Short.MAX_VALUE))
                        .addGap(14, 14, 14)
                        .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 435, Short.MAX_VALUE)
                            .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                                .addComponent(btn_paginaAtras, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(txt_numPag, javax.swing.GroupLayout.PREFERRED_SIZE, 40, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(6, 6, 6)
                                .addComponent(lbl_totalPag, javax.swing.GroupLayout.PREFERRED_SIZE, 45, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btn_paginaDelante, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(0, 0, Short.MAX_VALUE)))))
                .addGap(14, 14, 14))
        );
        pnl_RegistrosLayout.setVerticalGroup(
            pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(jLabel4)
                .addGap(10, 10, 10)
                .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_paginaAtras)
                    .addComponent(txt_numPag, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lbl_totalPag)
                    .addComponent(btn_paginaDelante)
                    .addComponent(btn_IntroducirRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                        .addComponent(btn_BuscarRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btn_ModificarRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btn_BorrarRegistro, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btn_CargarRegistroPrueba, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(0, 130, Short.MAX_VALUE))
                    .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );

        tab_PanelDeArchivos.addTab("Registros", pnl_Registros);

        pnl_Visualizar.setBackground(new java.awt.Color(255, 245, 249));

        btn_AvailList.setBackground(new java.awt.Color(252, 205, 222));
        btn_AvailList.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_AvailList.setText("Avail List");
        btn_AvailList.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_AvailListActionPerformed(evt);
            }
        });

        jLabel6.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N
        jLabel6.setText("Ver Estructuras");

        btn_ArbolB.setBackground(new java.awt.Color(244, 143, 177));
        btn_ArbolB.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_ArbolB.setText("Arbol B");
        btn_ArbolB.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_ArbolBActionPerformed(evt);
            }
        });

        btn_Mapa.setBackground(new java.awt.Color(252, 205, 222));
        btn_Mapa.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_Mapa.setText("Mapa Archivo");
        btn_Mapa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_MapaActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnl_VisualizarLayout = new javax.swing.GroupLayout(pnl_Visualizar);
        pnl_Visualizar.setLayout(pnl_VisualizarLayout);
        pnl_VisualizarLayout.setHorizontalGroup(
            pnl_VisualizarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_VisualizarLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(pnl_VisualizarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel6)
                    .addGroup(pnl_VisualizarLayout.createSequentialGroup()
                        .addComponent(btn_ArbolB, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_AvailList, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btn_Mapa, javax.swing.GroupLayout.PREFERRED_SIZE, 135, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(290, Short.MAX_VALUE))
        );
        pnl_VisualizarLayout.setVerticalGroup(
            pnl_VisualizarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_VisualizarLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel6)
                .addGap(22, 22, 22)
                .addGroup(pnl_VisualizarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_ArbolB, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_AvailList, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btn_Mapa, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(150, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Visualizar", pnl_Visualizar);

        pnl_Exportar.setBackground(new java.awt.Color(255, 245, 249));

        btn_JSON.setBackground(new java.awt.Color(244, 143, 177));
        btn_JSON.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_JSON.setText("Exportar JSON");
        btn_JSON.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_JSONActionPerformed(evt);
            }
        });

        btn_XML.setBackground(new java.awt.Color(244, 143, 177));
        btn_XML.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_XML.setText("Exportar XML");
        btn_XML.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_XMLActionPerformed(evt);
            }
        });

        jLabel7.setFont(new java.awt.Font("Century Gothic", 1, 16)); // NOI18N
        jLabel7.setText("Exportar e Importar");

        btn_ImportarJSON.setBackground(new java.awt.Color(252, 205, 222));
        btn_ImportarJSON.setFont(new java.awt.Font("Century Gothic", 1, 13)); // NOI18N
        btn_ImportarJSON.setText("Importar JSON");
        btn_ImportarJSON.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btn_ImportarJSONActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout pnl_ExportarLayout = new javax.swing.GroupLayout(pnl_Exportar);
        pnl_Exportar.setLayout(pnl_ExportarLayout);
        pnl_ExportarLayout.setHorizontalGroup(
            pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ExportarLayout.createSequentialGroup()
                .addGap(26, 26, 26)
                .addGroup(pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jLabel7)
                    .addGroup(pnl_ExportarLayout.createSequentialGroup()
                        .addComponent(btn_JSON, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(18, 18, 18)
                        .addComponent(btn_ImportarJSON, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btn_XML, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(270, Short.MAX_VALUE))
        );
        pnl_ExportarLayout.setVerticalGroup(
            pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ExportarLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addComponent(jLabel7)
                .addGap(22, 22, 22)
                .addGroup(pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_JSON, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_ImportarJSON, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btn_XML, javax.swing.GroupLayout.PREFERRED_SIZE, 85, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(150, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Exportar", pnl_Exportar);

        javax.swing.GroupLayout pnl_FondoLayout = new javax.swing.GroupLayout(pnl_Fondo);
        pnl_Fondo.setLayout(pnl_FondoLayout);
        pnl_FondoLayout.setHorizontalGroup(
            pnl_FondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_FondoLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(pnl_FondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_Titulo)
                    .addGroup(pnl_FondoLayout.createSequentialGroup()
                        .addComponent(tab_PanelDeArchivos)
                        .addGap(16, 16, 16)
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(18, 18, 18))
        );
        pnl_FondoLayout.setVerticalGroup(
            pnl_FondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_FondoLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lbl_Titulo)
                .addGap(10, 10, 10)
                .addGroup(pnl_FondoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(tab_PanelDeArchivos)
                    .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(18, 18, 18))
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
    }// </editor-fold>//GEN-END:initComponents

    private void btn_AbrirArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_AbrirArchivoActionPerformed
        // TODO add your handling code here:
        try {
            revisarGuardadoPrevio();
            JFileChooser fc = new JFileChooser("./");
            fc.setFileFilter(new FileNameExtensionFilter("Archivos .dat", "dat"));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                gestor.abrirArchivo(f);
                lbl_ArchivoActual.setText(f.getName());
                habilitarPestanas(true);
                paginaRegistros = 1;
                actualizarVistaCampos();
                refrescarColumnas();
                refrescarRegistros();
                JOptionPane.showMessageDialog(this, "Archivo abierto");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_AbrirArchivoActionPerformed

    private void btn_salirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_salirActionPerformed
        // TODO add your handling code here:
        try {
            revisarGuardadoPrevio();
        } catch (Exception ex) {
        }
        System.exit(0);
    }//GEN-LAST:event_btn_salirActionPerformed

    private void btn_CrearCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CrearCampoActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        if (gestor.getMetadataActual().getRegistrosActivos() > 0) {
            JOptionPane.showMessageDialog(this, "No se pueden cambiar campos si ya hay registros");
            return;
        }
        Dlg_Campos dlg = new Dlg_Campos(this, true, 0);
        dlg.setVisible(true);
        refrescarColumnas();
        refrescarRegistros();
    }//GEN-LAST:event_btn_CrearCampoActionPerformed

    private void btn_IntroducirRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_IntroducirRegistroActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        MetaData md = gestor.getMetadataActual();
        if (md.getCampos().isEmpty() || !md.isLlaveEstablecida()) {
            JOptionPane.showMessageDialog(this, "Primero cree los campos y una llave primaria");
            return;
        }
        Dlg_Registros dlg = new Dlg_Registros(this, true, 0);
        dlg.setVisible(true);
        if (dlg.getRegistroGuardado() != null) {
            actualizarVistaCampos();
            refrescarRegistros();
            JOptionPane.showMessageDialog(this, "Registro guardado");
        }
    }//GEN-LAST:event_btn_IntroducirRegistroActionPerformed

    private void btn_CrearArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CrearArchivoActionPerformed
        // TODO add your handling code here:
        try {
            revisarGuardadoPrevio();
            JFileChooser fc = new JFileChooser("./");
            fc.setDialogTitle("Crear nuevo archivo .dat");
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File f = fc.getSelectedFile();
                String nombre = f.getName();
                if (nombre.toLowerCase().endsWith(".dat")) {
                    nombre = nombre.substring(0, nombre.length() - 4);
                } else {
                    f = new File(f.getAbsolutePath() + ".dat");
                }
                if (nombre.contains("|") || nombre.trim().equals("")) {
                    JOptionPane.showMessageDialog(this, "Nombre de archivo invalido");
                    return;
                }
                PoliticaDeReutilizacion pol = (PoliticaDeReutilizacion) JOptionPane.showInputDialog(
                        this,
                        "Elija la politica del Avail List:",
                        "Politica",
                        JOptionPane.QUESTION_MESSAGE,
                        null,
                        PoliticaDeReutilizacion.values(),
                        PoliticaDeReutilizacion.FIRST_FIT
                );
                if (pol == null) {
                    return;
                }
                gestor.crearArchivo(f, nombre, pol);
                lbl_ArchivoActual.setText(f.getName());
                habilitarPestanas(true);
                paginaRegistros = 1;
                actualizarVistaCampos();
                refrescarColumnas();
                refrescarRegistros();
                JOptionPane.showMessageDialog(this, "Archivo creado");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_CrearArchivoActionPerformed

    private void btn_AvailListActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_AvailListActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        MetaData md = gestor.getMetadataActual();
        String texto = "Avail List\n";
        texto += "Politica: " + md.getEstrategia() + "\n";
        texto += "Cabeza: " + md.getCabeza() + "\n";
        texto += "Activos: " + md.getRegistrosActivos() + " | Huecos: " + md.getRegistrosEliminados() + "\n";
        texto += "Bytes libres: " + md.getBytesLibres() + "\n\n";

        try {
            RandomAccessFile raf = new RandomAccessFile(gestor.getArchivoActual(), "r");
            long pos = md.getCabeza();
            if (pos < IOEncabezado.TAM_ENCABEZADO) {
                texto += "No hay huecos en el avail list.\n";
            } else {
                int cont = 1;
                while (pos != -1L) {
                    Registro h = archivoDatos.getGestorAvailList().leerHueco(raf, pos);
                    texto += cont + ") Pos: " + h.getOffset() + " - Tam: " + h.getTamanoBytes()
                            + " - Ant: " + h.getOffsetAnterior() + " - Sig: " + h.getOffsetSiguiente() + "\n";
                    pos = h.getOffsetSiguiente();
                    cont++;
                }
            }
            raf.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }

        Object[] ops = {"Cerrar", "Compactar", "Cambiar Politica"};
        JTextArea area = new JTextArea(texto, 16, 55);
        area.setEditable(false);
        int op = JOptionPane.showOptionDialog(this, new JScrollPane(area), "Avail List",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, ops, ops[0]);

        if (op == 1) {
            try {
                String res = archivoDatos.compactarArchivo();
                actualizarVistaCampos();
                refrescarRegistros();
                JOptionPane.showMessageDialog(this, res);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        } else if (op == 2) {
            PoliticaDeReutilizacion nueva = (PoliticaDeReutilizacion) JOptionPane.showInputDialog(
                    this, "Politica:", "Cambiar", JOptionPane.QUESTION_MESSAGE,
                    null, PoliticaDeReutilizacion.values(), md.getEstrategia());
            if (nueva != null && nueva != md.getEstrategia()) {
                md.setEstrategia(nueva);
                gestor.setModificado(true);
            }
        }
    }//GEN-LAST:event_btn_AvailListActionPerformed

    private void btn_BorrarCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_BorrarCampoActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        if (gestor.getMetadataActual().getCampos().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay campos creados");
            return;
        }
        if (gestor.getMetadataActual().getRegistrosActivos() > 0) {
            JOptionPane.showMessageDialog(this, "No se pueden cambiar campos si ya hay registros");
            return;
        }
        Dlg_Campos dlg = new Dlg_Campos(this, true, 2);
        dlg.setVisible(true);
        refrescarColumnas();
        refrescarRegistros();
    }//GEN-LAST:event_btn_BorrarCampoActionPerformed

    private void btn_GuardarArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_GuardarArchivoActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        try {
            gestor.guardarArchivo();
            JOptionPane.showMessageDialog(this, "Archivo guardado");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_GuardarArchivoActionPerformed

    private void btn_paginaDelanteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_paginaDelanteActionPerformed
        // TODO add your handling code here:
        if (paginaRegistros < calcularPaginas()) {
            paginaRegistros++;
            refrescarRegistros();
        }
    }//GEN-LAST:event_btn_paginaDelanteActionPerformed

    private void btn_JSONActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_JSONActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        try {
            JFileChooser fc = new JFileChooser("./");
            fc.setSelectedFile(new File(gestor.getMetadataActual().getArchivo() + ".json"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File dest = fc.getSelectedFile();
                if (!dest.getName().toLowerCase().endsWith(".json")) {
                    dest = new File(dest.getAbsolutePath() + ".json");
                }
                exportador.exportarJson(dest);
                JOptionPane.showMessageDialog(this, "JSON exportado");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_JSONActionPerformed

    private void btn_BorrarRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_BorrarRegistroActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        int fila = tbl_registros.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro de la tabla");
            return;
        }
        long off = offsetsPagina.get(fila);
        try {
            archivoDatos.borrarRegistro(off);
            actualizarVistaCampos();
            refrescarRegistros();
            JOptionPane.showMessageDialog(this, "Registro eliminado");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_BorrarRegistroActionPerformed

    private void btn_ArbolBActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ArbolBActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        MetaData md = gestor.getMetadataActual();
        ArrayList<ArbolB> arboles = md.getIndices();
        String texto = "";
        if (arboles.isEmpty()) {
            texto = "No hay indices creados todavia.\n";
        } else {
            for (int i = 0; i < arboles.size(); i++) {
                ArbolB a = arboles.get(i);
                texto += "--- Indice: " + a.getCampo() + " (" + a.getArchivoDeIndice() + ") ---\n";
                texto += a.generarTextoPorNiveles() + "\n";
            }
        }

        Object[] ops = {"Cerrar", "Crear Indice Secundario", "Cambiar Orden / Reconstruir"};
        JTextArea area = new JTextArea(texto, 20, 65);
        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 12));
        int op = JOptionPane.showOptionDialog(this, new JScrollPane(area), "Arboles B",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, ops, ops[0]);

        try {
            if (op == 1) {
                ArrayList<String> libres = new ArrayList<>();
                for (int i = 0; i < md.getCampos().size(); i++) {
                    String nom = md.getCampos().get(i).getNombre();
                    if (gestor.obtenerArbolDeCampo(nom) == null) {
                        libres.add(nom);
                    }
                }
                if (libres.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Todos los campos ya tienen indice");
                    return;
                }
                String campoSel = (String) JOptionPane.showInputDialog(this, "Campo:", "Indice Secundario",
                        JOptionPane.QUESTION_MESSAGE, null, libres.toArray(), libres.get(0));
                if (campoSel == null) {
                    return;
                }
                String txtOrd = JOptionPane.showInputDialog(this, "Orden del arbol (minimo 3):", "6");
                if (txtOrd == null) {
                    return;
                }
                int orden = Integer.parseInt(txtOrd.trim());
                int rUnico = JOptionPane.showConfirmDialog(this, "Es indice unico?", "Unico", JOptionPane.YES_NO_OPTION);
                gestor.crearIndiceSecundario(campoSel, orden, rUnico == JOptionPane.YES_OPTION);
                actualizarVistaCampos();
                JOptionPane.showMessageDialog(this, "Indice secundario creado");
            } else if (op == 2 && !arboles.isEmpty()) {
                String[] nombres = new String[arboles.size()];
                for (int i = 0; i < arboles.size(); i++) {
                    nombres[i] = arboles.get(i).getCampo();
                }
                String sel = (String) JOptionPane.showInputDialog(this, "Indice:", "Cambiar orden",
                        JOptionPane.QUESTION_MESSAGE, null, nombres, nombres[0]);
                if (sel != null) {
                    ArbolB arb = gestor.obtenerArbolDeCampo(sel);
                    String nuevoTxt = JOptionPane.showInputDialog(this, "Nuevo orden:", "" + arb.getGrado());
                    if (nuevoTxt != null) {
                        int nuevoOrd = Integer.parseInt(nuevoTxt.trim());
                        if (nuevoOrd >= 3) {
                            arb.setGrado(nuevoOrd);
                        }
                    }
                }
                gestor.reconstruirTodosLosIndices();
                refrescarRegistros();
                JOptionPane.showMessageDialog(this, "Indices reconstruidos");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_ArbolBActionPerformed

    private void btn_ListarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ListarActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        Dlg_Campos dlg = new Dlg_Campos(this, true, 3);
        dlg.setVisible(true);
    }//GEN-LAST:event_btn_ListarActionPerformed

    private void btn_ModificarRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ModificarRegistroActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        int fila = tbl_registros.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un registro de la tabla");
            return;
        }
        long off = offsetsPagina.get(fila);
        try {
            RandomAccessFile raf = new RandomAccessFile(gestor.getArchivoActual(), "r");
            Registro viejo = IORegistros.leerRegistroEnOffset(raf, off, gestor.getMetadataActual().getCampos());
            raf.close(); // cerramos antes de abrir la ventana para no bloquear el archivo

            Dlg_Registros dlg = new Dlg_Registros(this, true, 1, viejo);
            dlg.setVisible(true);
            if (dlg.isModificado()) {
                actualizarVistaCampos();
                refrescarRegistros();
                JOptionPane.showMessageDialog(this, "Registro modificado");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_ModificarRegistroActionPerformed

    private void btn_CerrarArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CerrarArchivoActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        try {
            revisarGuardadoPrevio();
            JOptionPane.showMessageDialog(this, "Archivo cerrado");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_CerrarArchivoActionPerformed

    private void btn_MapaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_MapaActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        MetaData md = gestor.getMetadataActual();
        File arch = gestor.getArchivoActual();
        String texto = "Mapa del archivo (" + arch.length() + " bytes)\n";
        texto += "0 - " + (IOEncabezado.TAM_ENCABEZADO - 1) + ": Encabezado (" + IOEncabezado.TAM_ENCABEZADO + " bytes)\n\n";

        try {
            RandomAccessFile raf = new RandomAccessFile(arch, "r");
            long off = IOEncabezado.TAM_ENCABEZADO;
            long fin = raf.length();
            int n = 1;
            while (off < fin) {
                Registro r = IORegistros.leerRegistroEnOffset(raf, off, md.getCampos());
                long hasta = off + r.getTamanoBytes() - 1;
                if (r.isActivo()) {
                    Object llave = (r.getValores() != null && !r.getValores().isEmpty()) ? r.getValores().get(0) : "";
                    texto += "Bloque " + n + " (" + off + " - " + hasta + ", " + r.getTamanoBytes() + " bytes): Activo - Llave: " + llave + "\n";
                } else {
                    texto += "Bloque " + n + " (" + off + " - " + hasta + ", " + r.getTamanoBytes() + " bytes): Hueco borrado\n";
                }
                if (r.getTamanoBytes() <= 0) {
                    break;
                }
                off += r.getTamanoBytes();
                n++;
            }
            raf.close();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
            return;
        }

        JTextArea area = new JTextArea(texto, 20, 60);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Mapa del Archivo", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_btn_MapaActionPerformed

    private void btn_ImportarJSONActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ImportarJSONActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        if (!gestor.getMetadataActual().isLlaveEstablecida()) {
            JOptionPane.showMessageDialog(this, "El archivo necesita llave primaria");
            return;
        }
        JFileChooser fc = new JFileChooser("./");
        fc.setFileFilter(new FileNameExtensionFilter("Archivos JSON", "json"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String res = exportador.importarJson(fc.getSelectedFile());
                actualizarVistaCampos();
                refrescarRegistros();
                JOptionPane.showMessageDialog(this, res);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }//GEN-LAST:event_btn_ImportarJSONActionPerformed

    private void btn_ModificarCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ModificarCampoActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        if (gestor.getMetadataActual().getCampos().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay campos creados");
            return;
        }
        if (gestor.getMetadataActual().getRegistrosActivos() > 0) {
            JOptionPane.showMessageDialog(this, "No se pueden cambiar campos si ya hay registros");
            return;
        }
        Dlg_Campos dlg = new Dlg_Campos(this, true, 1);
        dlg.setVisible(true);
        refrescarColumnas();
        refrescarRegistros();
    }//GEN-LAST:event_btn_ModificarCampoActionPerformed

    private void btn_paginaAtrasActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_paginaAtrasActionPerformed
        // TODO add your handling code here:
        if (paginaRegistros > 1) {
            paginaRegistros--;
            refrescarRegistros();
        }
    }//GEN-LAST:event_btn_paginaAtrasActionPerformed

    private void btn_CargarRegistroPruebaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CargarRegistroPruebaActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        if (!gestor.getMetadataActual().isLlaveEstablecida()) {
            JOptionPane.showMessageDialog(this, "El archivo necesita llave primaria");
            return;
        }
        JFileChooser fc = new JFileChooser("./");
        fc.setFileFilter(new FileNameExtensionFilter("Archivos CSV", "csv"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                String res = exportador.importarCsv(fc.getSelectedFile());
                actualizarVistaCampos();
                refrescarRegistros();
                JOptionPane.showMessageDialog(this, res);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage());
            }
        }
    }//GEN-LAST:event_btn_CargarRegistroPruebaActionPerformed

    private void btn_BuscarRegistroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_BuscarRegistroActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        abrirVentanaBuscar();
    }//GEN-LAST:event_btn_BuscarRegistroActionPerformed

    private void txt_numPagActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txt_numPagActionPerformed
        // TODO add your handling code here:
        try {
            int n = Integer.parseInt(txt_numPag.getText().trim());
            if (n >= 1 && n <= calcularPaginas()) {
                paginaRegistros = n;
                refrescarRegistros();
            }
        } catch (Exception ex) {
            txt_numPag.setText("" + paginaRegistros);
        }
    }//GEN-LAST:event_txt_numPagActionPerformed

    private void btn_XMLActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_XMLActionPerformed
        // TODO add your handling code here:
        if (!verificarAbierto()) {
            return;
        }
        try {
            JFileChooser fc = new JFileChooser("./");
            fc.setSelectedFile(new File(gestor.getMetadataActual().getArchivo() + ".xml"));
            if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File dest = fc.getSelectedFile();
                if (!dest.getName().toLowerCase().endsWith(".xml")) {
                    dest = new File(dest.getAbsolutePath() + ".xml");
                }
                exportador.exportarXML(dest);
                JOptionPane.showMessageDialog(this, "XML y XSD exportados");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }//GEN-LAST:event_btn_XMLActionPerformed

    private boolean verificarAbierto() {
        if (gestor.getMetadataActual() == null) {
            JOptionPane.showMessageDialog(this, "Primero abra o cree un archivo");
            return false;
        }
        return true;
    }

    // pregunta si quiere guardar cuando cambia o cierra el archivo
    private void revisarGuardadoPrevio() throws Exception {
        if (gestor.getMetadataActual() != null) {
            if (gestor.getModificado()) {
                int op = JOptionPane.showConfirmDialog(this, "Desea guardar los cambios?", "Guardar", JOptionPane.YES_NO_OPTION);
                if (op == JOptionPane.YES_OPTION) {
                    gestor.guardarArchivo();
                } else {
                    gestor.setModificado(false);
                }
            }
            gestor.cerrarArchivo();
            lbl_ArchivoActual.setText("Ninguno");
            lbl_ResumenArchivo.setText("Activos: 0 | Huecos: 0");
            modeloCampos.setRowCount(0);
            modeloTabla.setRowCount(0);
            modeloTabla.setColumnCount(0);
            tab_PanelDeArchivos.setSelectedIndex(0);
            habilitarPestanas(false);
        }
    }

    // habilita o deshabilita las pestanas aunque sigan visibles
    private void habilitarPestanas(boolean activo) {
        for (int i = 1; i < tab_PanelDeArchivos.getTabCount(); i++) {
            tab_PanelDeArchivos.setEnabledAt(i, activo);
        }
    }

    // actualiza la tabla de campos del panel derecho
    public void actualizarVistaCampos() {
        MetaData md = gestor.getMetadataActual();
        if (md == null) {
            return;
        }
        lbl_ResumenArchivo.setText("Activos: " + md.getRegistrosActivos() + " | Huecos: " + md.getRegistrosEliminados());
        modeloCampos.setRowCount(0);
        for (int i = 0; i < md.getCampos().size(); i++) {
            Campo c = md.getCampos().get(i);
            String llave = "No";
            if (c.getEsLlave()) {
                llave = "Primaria";
            } else if (gestor.obtenerArbolDeCampo(c.getNombre()) != null) {
                llave = "Indexado";
            }
            modeloCampos.addRow(new Object[]{c.getNombre(), c.getTipoDato(), llave});
        }
    }

    private void refrescarColumnas() {
        modeloTabla.setColumnCount(0);
        MetaData md = gestor.getMetadataActual();
        if (md == null) {
            return;
        }
        for (int i = 0; i < md.getCampos().size(); i++) {
            modeloTabla.addColumn(md.getCampos().get(i).getNombre());
        }
        for (int i = 0; i < tbl_registros.getColumnCount(); i++) {
            tbl_registros.getColumnModel().getColumn(i).setPreferredWidth(130);
        }
    }

    // carga en la tabla solo los 50 registros de la pagina actual
    private void refrescarRegistros() {
        modeloTabla.setRowCount(0);
        offsetsPagina.clear();
        if (gestor.getMetadataActual() == null) {
            return;
        }
        int totalP = calcularPaginas();
        if (paginaRegistros > totalP) {
            paginaRegistros = totalP;
        }
        if (paginaRegistros < 1) {
            paginaRegistros = 1;
        }
        txt_numPag.setText("" + paginaRegistros);
        lbl_totalPag.setText("/ " + totalP);

        try {
            ArrayList<Registro> lista = archivoDatos.leerPaginaActivos(paginaRegistros, registrosXPagina);
            for (int i = 0; i < lista.size(); i++) {
                Registro r = lista.get(i);
                offsetsPagina.add(r.getOffset());
                modeloTabla.addRow(r.getValores().toArray());
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    private int calcularPaginas() {
        if (gestor.getMetadataActual() == null) {
            return 1;
        }
        long act = gestor.getMetadataActual().getRegistrosActivos();
        int p = (int) Math.ceil((double) act / registrosXPagina);
        return (p < 1) ? 1 : p;
    }

    // ventana sencilla para buscar exacto, por rango o comparar con y sin arbol B
    private void abrirVentanaBuscar() {
        final MetaData md = gestor.getMetadataActual();
        if (md.getCampos().isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay campos");
            return;
        }

        final JDialog dlg = new JDialog(this, "Buscar Registro", true);
        dlg.setLayout(new BorderLayout(8, 8));

        JPanel arriba = new JPanel(new GridLayout(4, 2, 5, 5));
        final JComboBox<Campo> cbCampo = new JComboBox<>(md.getCampos().toArray(new Campo[0]));
        final JComboBox<String> cbTipo = new JComboBox<>(new String[]{
            "Exacta", "Por Rango", "Comparar Arbol B vs Secuencial"
        });
        final JTextField tfValor = new JTextField();
        final JTextField tfHasta = new JTextField();

        arriba.add(new JLabel(" Campo:"));
        arriba.add(cbCampo);
        arriba.add(new JLabel(" Modo:"));
        arriba.add(cbTipo);
        arriba.add(new JLabel(" Valor / Desde:"));
        arriba.add(tfValor);
        arriba.add(new JLabel(" Hasta (si es rango):"));
        arriba.add(tfHasta);

        final DefaultTableModel modRes = new DefaultTableModel();
        modRes.addColumn("Offset");
        for (int i = 0; i < md.getCampos().size(); i++) {
            modRes.addColumn(md.getCampos().get(i).getNombre());
        }
        JTable tablaRes = new JTable(modRes);
        final JTextArea areaDatos = new JTextArea("Escriba que desea buscar.", 4, 50);
        areaDatos.setEditable(false);

        JButton btnEjecutar = new JButton("Buscar");
        btnEjecutar.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Campo c = (Campo) cbCampo.getSelectedItem();
                    int modo = cbTipo.getSelectedIndex();
                    modRes.setRowCount(0);
                    ArrayList<Registro> encontrados;

                    if (modo == 0) {
                        encontrados = archivoDatos.buscarExacto(c.getNombre(), tfValor.getText(), false);
                        areaDatos.setText("Encontrados: " + encontrados.size()
                                + " | Leidos disco: " + archivoDatos.ultimosLeidos
                                + " | Nodos visitados: " + archivoDatos.ultimosNodos
                                + " | Tiempo: " + archivoDatos.ultimoTiempo + " ms");
                    } else if (modo == 1) {
                        encontrados = archivoDatos.buscarPorRango(c.getNombre(), tfValor.getText(), tfHasta.getText(), false);
                        areaDatos.setText("Encontrados: " + encontrados.size()
                                + " | Leidos disco: " + archivoDatos.ultimosLeidos
                                + " | Nodos visitados: " + archivoDatos.ultimosNodos
                                + " | Tiempo: " + archivoDatos.ultimoTiempo + " ms");
                    } else {
                        if (gestor.obtenerArbolDeCampo(c.getNombre()) == null) {
                            JOptionPane.showMessageDialog(dlg, "Ese campo no tiene Arbol B creado");
                            return;
                        }
                        encontrados = archivoDatos.buscarExacto(c.getNombre(), tfValor.getText(), false);
                        String linea1 = "Con Arbol B -> Leidos: " + archivoDatos.ultimosLeidos
                                + " | Nodos: " + archivoDatos.ultimosNodos
                                + " | Tiempo: " + archivoDatos.ultimoTiempo + " ms";
                        archivoDatos.buscarExacto(c.getNombre(), tfValor.getText(), true);
                        String linea2 = "Secuencial -> Leidos: " + archivoDatos.ultimosLeidos
                                + " | Tiempo: " + archivoDatos.ultimoTiempo + " ms";
                        areaDatos.setText(linea1 + "\n" + linea2);
                    }

                    for (int i = 0; i < encontrados.size(); i++) {
                        Registro r = encontrados.get(i);
                        Object[] fila = new Object[md.getCampos().size() + 1];
                        fila[0] = r.getOffset();
                        for (int j = 0; j < md.getCampos().size(); j++) {
                            fila[j + 1] = r.getValores().get(j);
                        }
                        modRes.addRow(fila);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dlg, ex.getMessage());
                }
            }
        });

        JPanel pnlNorte = new JPanel(new BorderLayout(5, 5));
        pnlNorte.add(arriba, BorderLayout.CENTER);
        pnlNorte.add(btnEjecutar, BorderLayout.SOUTH);

        JScrollPane scroll = new JScrollPane(tablaRes);
        scroll.setPreferredSize(new Dimension(600, 220));

        dlg.add(pnlNorte, BorderLayout.NORTH);
        dlg.add(scroll, BorderLayout.CENTER);
        dlg.add(new JScrollPane(areaDatos), BorderLayout.SOUTH);
        dlg.pack();
        dlg.setLocationRelativeTo(this);
        dlg.setVisible(true);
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
        } catch (Exception ex) {
        }

        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new FormPrincipal().setVisible(true);
            }
        });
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
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JLabel lbl_ArchivoActual;
    private javax.swing.JLabel lbl_ResumenArchivo;
    private javax.swing.JLabel lbl_Titulo;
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

    IOEncabezado gestor;
    IORegistros archivoDatos;
    ArchivoImportarExportar exportador;
    int paginaRegistros = 1;
    int registrosXPagina = 50;
    ArrayList<Long> offsetsPagina = new ArrayList<>(); // guarda los offsets de las filas mostradas
    DefaultTableModel modeloCampos = new DefaultTableModel(new Object[]{"Nombre", "Tipo", "Llave"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    DefaultTableModel modeloTabla = new DefaultTableModel() {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
}
