package edu.unitec.minidbms.ui;

import edu.unitec.minidbms.modelo.*;
import edu.unitec.minidbms.storage.IOEncabezado;
import java.io.File;
import java.nio.file.Path;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;

public class FormPrincipal extends javax.swing.JFrame {

    private IOEncabezado gestor;
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(FormPrincipal.class.getName());

    public FormPrincipal() {
        initComponents();
        mostrarMenus(false);
        this.gestor = new IOEncabezado();
        this.setLocationRelativeTo(null);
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
        pnl_Registros = new javax.swing.JPanel();
        lbl_Registros = new javax.swing.JLabel();
        btn_IntroducirReg = new javax.swing.JButton();
        btn_BuscarReg = new javax.swing.JButton();
        btn_ModificarReg = new javax.swing.JButton();
        btn_BorrarReg = new javax.swing.JButton();
        btn_ListarReg = new javax.swing.JButton();
        btn_CargarRegPrueba = new javax.swing.JButton();
        btn_CruzarArchivos = new javax.swing.JButton();
        pnl_Visualizar = new javax.swing.JPanel();
        lbl_Visualizar = new javax.swing.JLabel();
        btn_ArbolB = new javax.swing.JButton();
        btn_AvailList = new javax.swing.JButton();
        btn_Mapa = new javax.swing.JButton();
        pnl_Exportar = new javax.swing.JPanel();
        lbl_Exportar = new javax.swing.JLabel();
        btn_JSON = new javax.swing.JButton();
        btn_XML = new javax.swing.JButton();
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

        lbl_Titulo.setFont(new java.awt.Font("Century Gothic", 1, 22));
        lbl_Titulo.setForeground(new java.awt.Color(74, 14, 46));
        lbl_Titulo.setText("MINI DBMS");

        tab_PanelDeArchivos.setBackground(new java.awt.Color(252, 212, 228));
        tab_PanelDeArchivos.setForeground(new java.awt.Color(74, 14, 46));
        tab_PanelDeArchivos.setFont(new java.awt.Font("Century Gothic", 1, 13));

        pnl_Archivo.setBackground(new java.awt.Color(255, 245, 249));
        pnl_Archivo.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 166, 194), 1, true));

        lbl_Archivo.setFont(new java.awt.Font("Century Gothic", 1, 17));
        lbl_Archivo.setForeground(new java.awt.Color(92, 29, 64));
        lbl_Archivo.setText("Gestión de Archivos");

        btn_CrearArchivo.setBackground(new java.awt.Color(244, 143, 177));
        btn_CrearArchivo.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_CrearArchivo.setForeground(new java.awt.Color(60, 10, 38));
        btn_CrearArchivo.setText("Crear");
        btn_CrearArchivo.setFocusPainted(false);
        btn_CrearArchivo.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_CrearArchivo.addActionListener(this::btn_CrearArchivoActionPerformed);

        btn_AbrirArchivo.setBackground(new java.awt.Color(252, 205, 222));
        btn_AbrirArchivo.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_AbrirArchivo.setForeground(new java.awt.Color(60, 10, 38));
        btn_AbrirArchivo.setText("Abrir");
        btn_AbrirArchivo.setFocusPainted(false);
        btn_AbrirArchivo.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_AbrirArchivo.addActionListener(this::btn_AbrirArchivoActionPerformed);

        btn_GuardarArchivo.setBackground(new java.awt.Color(252, 205, 222));
        btn_GuardarArchivo.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_GuardarArchivo.setForeground(new java.awt.Color(60, 10, 38));
        btn_GuardarArchivo.setText("Guardar");
        btn_GuardarArchivo.setFocusPainted(false);
        btn_GuardarArchivo.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_GuardarArchivo.addActionListener(this::btn_GuardarArchivoActionPerformed);

        btn_CerrarArchivo.setBackground(new java.awt.Color(248, 175, 198));
        btn_CerrarArchivo.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_CerrarArchivo.setForeground(new java.awt.Color(60, 10, 38));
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
                .addContainerGap(122, Short.MAX_VALUE))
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
                .addContainerGap(132, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Archivo", pnl_Archivo);

        pnl_Campos.setBackground(new java.awt.Color(255, 245, 249));
        pnl_Campos.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 166, 194), 1, true));

        lbl_Campos.setFont(new java.awt.Font("Century Gothic", 1, 17));
        lbl_Campos.setForeground(new java.awt.Color(92, 29, 64));
        lbl_Campos.setText("Gestión de Campos");

        btn_CrearCampo.setBackground(new java.awt.Color(244, 143, 177));
        btn_CrearCampo.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_CrearCampo.setForeground(new java.awt.Color(60, 10, 38));
        btn_CrearCampo.setText("Crear");
        btn_CrearCampo.setFocusPainted(false);
        btn_CrearCampo.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_CrearCampo.addActionListener(this::btn_CrearCampoActionPerformed);

        btn_ModificarCampo.setBackground(new java.awt.Color(252, 205, 222));
        btn_ModificarCampo.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_ModificarCampo.setForeground(new java.awt.Color(60, 10, 38));
        btn_ModificarCampo.setText("Modificar");
        btn_ModificarCampo.setFocusPainted(false);
        btn_ModificarCampo.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_ModificarCampo.addActionListener(this::btn_ModificarCampoActionPerformed);

        btn_BorrarCampo.setBackground(new java.awt.Color(248, 175, 198));
        btn_BorrarCampo.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_BorrarCampo.setForeground(new java.awt.Color(60, 10, 38));
        btn_BorrarCampo.setText("Borrar");
        btn_BorrarCampo.setFocusPainted(false);
        btn_BorrarCampo.setPreferredSize(new java.awt.Dimension(140, 100));
        btn_BorrarCampo.addActionListener(this::btn_BorrarCampoActionPerformed);

        javax.swing.GroupLayout pnl_CamposLayout = new javax.swing.GroupLayout(pnl_Campos);
        pnl_Campos.setLayout(pnl_CamposLayout);
        pnl_CamposLayout.setHorizontalGroup(
            pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_CamposLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(pnl_CamposLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_Campos)
                    .addGroup(pnl_CamposLayout.createSequentialGroup()
                        .addComponent(btn_CrearCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(btn_ModificarCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btn_BorrarCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(122, Short.MAX_VALUE))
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
                .addComponent(btn_BorrarCampo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(132, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Campos", pnl_Campos);

        pnl_Registros.setBackground(new java.awt.Color(255, 245, 249));
        pnl_Registros.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 166, 194), 1, true));

        lbl_Registros.setFont(new java.awt.Font("Century Gothic", 1, 17));
        lbl_Registros.setForeground(new java.awt.Color(92, 29, 64));
        lbl_Registros.setText("Operaciones de Registros");

        btn_IntroducirReg.setBackground(new java.awt.Color(244, 143, 177));
        btn_IntroducirReg.setFont(new java.awt.Font("Century Gothic", 1, 13));
        btn_IntroducirReg.setForeground(new java.awt.Color(60, 10, 38));
        btn_IntroducirReg.setText("Introducir");
        btn_IntroducirReg.setFocusPainted(false);
        btn_IntroducirReg.setPreferredSize(new java.awt.Dimension(125, 86));

        btn_BuscarReg.setBackground(new java.awt.Color(252, 205, 222));
        btn_BuscarReg.setFont(new java.awt.Font("Century Gothic", 1, 13));
        btn_BuscarReg.setForeground(new java.awt.Color(60, 10, 38));
        btn_BuscarReg.setText("Buscar");
        btn_BuscarReg.setFocusPainted(false);
        btn_BuscarReg.setPreferredSize(new java.awt.Dimension(125, 86));

        btn_ModificarReg.setBackground(new java.awt.Color(252, 205, 222));
        btn_ModificarReg.setFont(new java.awt.Font("Century Gothic", 1, 13));
        btn_ModificarReg.setForeground(new java.awt.Color(60, 10, 38));
        btn_ModificarReg.setText("Modificar");
        btn_ModificarReg.setFocusPainted(false);
        btn_ModificarReg.setPreferredSize(new java.awt.Dimension(125, 86));

        btn_BorrarReg.setBackground(new java.awt.Color(248, 175, 198));
        btn_BorrarReg.setFont(new java.awt.Font("Century Gothic", 1, 13));
        btn_BorrarReg.setForeground(new java.awt.Color(60, 10, 38));
        btn_BorrarReg.setText("Borrar");
        btn_BorrarReg.setFocusPainted(false);
        btn_BorrarReg.setPreferredSize(new java.awt.Dimension(125, 86));

        btn_ListarReg.setBackground(new java.awt.Color(252, 205, 222));
        btn_ListarReg.setFont(new java.awt.Font("Century Gothic", 1, 13));
        btn_ListarReg.setForeground(new java.awt.Color(60, 10, 38));
        btn_ListarReg.setText("Listar");
        btn_ListarReg.setFocusPainted(false);
        btn_ListarReg.setPreferredSize(new java.awt.Dimension(125, 86));

        btn_CargarRegPrueba.setBackground(new java.awt.Color(252, 205, 222));
        btn_CargarRegPrueba.setFont(new java.awt.Font("Century Gothic", 1, 12));
        btn_CargarRegPrueba.setForeground(new java.awt.Color(60, 10, 38));
        btn_CargarRegPrueba.setText("<html><center>Cargar<br>Registros</center></html>");
        btn_CargarRegPrueba.setFocusPainted(false);
        btn_CargarRegPrueba.setPreferredSize(new java.awt.Dimension(125, 86));

        btn_CruzarArchivos.setBackground(new java.awt.Color(252, 205, 222));
        btn_CruzarArchivos.setFont(new java.awt.Font("Century Gothic", 1, 12));
        btn_CruzarArchivos.setForeground(new java.awt.Color(60, 10, 38));
        btn_CruzarArchivos.setText("<html><center>Cruzar<br>Archivos</center></html>");
        btn_CruzarArchivos.setFocusPainted(false);
        btn_CruzarArchivos.setPreferredSize(new java.awt.Dimension(125, 86));

        javax.swing.GroupLayout pnl_RegistrosLayout = new javax.swing.GroupLayout(pnl_Registros);
        pnl_Registros.setLayout(pnl_RegistrosLayout);
        pnl_RegistrosLayout.setHorizontalGroup(
            pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_Registros)
                    .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                        .addComponent(btn_IntroducirReg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(btn_BuscarReg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(btn_ModificarReg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                        .addComponent(btn_BorrarReg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(btn_ListarReg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(btn_CargarRegPrueba, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btn_CruzarArchivos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(19, Short.MAX_VALUE))
        );
        pnl_RegistrosLayout.setVerticalGroup(
            pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_RegistrosLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lbl_Registros)
                .addGap(20, 20, 20)
                .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btn_IntroducirReg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_BuscarReg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_ModificarReg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addGroup(pnl_RegistrosLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btn_BorrarReg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_ListarReg, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_CargarRegPrueba, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(14, 14, 14)
                .addComponent(btn_CruzarArchivos, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(66, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Registros", pnl_Registros);

        pnl_Visualizar.setBackground(new java.awt.Color(255, 245, 249));
        pnl_Visualizar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 166, 194), 1, true));

        lbl_Visualizar.setFont(new java.awt.Font("Century Gothic", 1, 17));
        lbl_Visualizar.setForeground(new java.awt.Color(92, 29, 64));
        lbl_Visualizar.setText("Visualizar Estructuras");

        btn_ArbolB.setBackground(new java.awt.Color(244, 143, 177));
        btn_ArbolB.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_ArbolB.setForeground(new java.awt.Color(60, 10, 38));
        btn_ArbolB.setText("Arbol B");
        btn_ArbolB.setFocusPainted(false);
        btn_ArbolB.setPreferredSize(new java.awt.Dimension(140, 100));

        btn_AvailList.setBackground(new java.awt.Color(252, 205, 222));
        btn_AvailList.setFont(new java.awt.Font("Century Gothic", 1, 14));
        btn_AvailList.setForeground(new java.awt.Color(60, 10, 38));
        btn_AvailList.setText("Avail List");
        btn_AvailList.setFocusPainted(false);
        btn_AvailList.setPreferredSize(new java.awt.Dimension(140, 100));

        btn_Mapa.setBackground(new java.awt.Color(252, 205, 222));
        btn_Mapa.setFont(new java.awt.Font("Century Gothic", 1, 13));
        btn_Mapa.setForeground(new java.awt.Color(60, 10, 38));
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
                .addContainerGap(122, Short.MAX_VALUE))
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
                .addContainerGap(132, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Visualizar", pnl_Visualizar);

        pnl_Exportar.setBackground(new java.awt.Color(255, 245, 249));
        pnl_Exportar.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 166, 194), 1, true));

        lbl_Exportar.setFont(new java.awt.Font("Century Gothic", 1, 17));
        lbl_Exportar.setForeground(new java.awt.Color(92, 29, 64));
        lbl_Exportar.setText("Exportar Datos");

        btn_JSON.setBackground(new java.awt.Color(244, 143, 177));
        btn_JSON.setFont(new java.awt.Font("Century Gothic", 1, 15));
        btn_JSON.setForeground(new java.awt.Color(60, 10, 38));
        btn_JSON.setText("JSON");
        btn_JSON.setFocusPainted(false);
        btn_JSON.setPreferredSize(new java.awt.Dimension(140, 100));

        btn_XML.setBackground(new java.awt.Color(252, 205, 222));
        btn_XML.setFont(new java.awt.Font("Century Gothic", 1, 15));
        btn_XML.setForeground(new java.awt.Color(60, 10, 38));
        btn_XML.setText("XML");
        btn_XML.setFocusPainted(false);
        btn_XML.setPreferredSize(new java.awt.Dimension(140, 100));

        javax.swing.GroupLayout pnl_ExportarLayout = new javax.swing.GroupLayout(pnl_Exportar);
        pnl_Exportar.setLayout(pnl_ExportarLayout);
        pnl_ExportarLayout.setHorizontalGroup(
            pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ExportarLayout.createSequentialGroup()
                .addGap(28, 28, 28)
                .addGroup(pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lbl_Exportar)
                    .addGroup(pnl_ExportarLayout.createSequentialGroup()
                        .addComponent(btn_JSON, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(20, 20, 20)
                        .addComponent(btn_XML, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(122, Short.MAX_VALUE))
        );
        pnl_ExportarLayout.setVerticalGroup(
            pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnl_ExportarLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addComponent(lbl_Exportar)
                .addGap(24, 24, 24)
                .addGroup(pnl_ExportarLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btn_JSON, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btn_XML, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(252, Short.MAX_VALUE))
        );

        tab_PanelDeArchivos.addTab("Exportar", pnl_Exportar);

        jPanel1.setBackground(new java.awt.Color(255, 245, 249));
        jPanel1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(244, 166, 194), 2, true));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 13));
        jLabel1.setForeground(new java.awt.Color(92, 29, 64));
        jLabel1.setText("Archivo Actual:");

        txt_archivoAbierto.setBackground(new java.awt.Color(255, 252, 253));
        txt_archivoAbierto.setColumns(18);
        txt_archivoAbierto.setFont(new java.awt.Font("Segoe UI", 1, 13));
        txt_archivoAbierto.setForeground(new java.awt.Color(60, 10, 38));
        txt_archivoAbierto.setRows(1);
        txt_archivoAbierto.setDisabledTextColor(new java.awt.Color(74, 14, 46));
        txt_archivoAbierto.setEnabled(false);
        jScrollPane3.setViewportView(txt_archivoAbierto);

        lbl_CamposAbiertos.setFont(new java.awt.Font("Segoe UI", 1, 13));
        lbl_CamposAbiertos.setForeground(new java.awt.Color(92, 29, 64));
        lbl_CamposAbiertos.setText("Campos del Archivo:");

        txt_camposAbiertos.setBackground(new java.awt.Color(255, 252, 253));
        txt_camposAbiertos.setColumns(22);
        txt_camposAbiertos.setFont(new java.awt.Font("Consolas", 0, 13));
        txt_camposAbiertos.setForeground(new java.awt.Color(60, 10, 38));
        txt_camposAbiertos.setRows(8);
        txt_camposAbiertos.setDisabledTextColor(new java.awt.Color(74, 14, 46));
        txt_camposAbiertos.setEnabled(false);
        jScrollPane2.setViewportView(txt_camposAbiertos);

        btn_salir.setBackground(new java.awt.Color(248, 175, 198));
        btn_salir.setFont(new java.awt.Font("Century Gothic", 1, 13));
        btn_salir.setForeground(new java.awt.Color(60, 10, 38));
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

    private void btn_CrearArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CrearArchivoActionPerformed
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
                listado();
                mostrarMenus(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al crear", JOptionPane.ERROR_MESSAGE);
            }
        }
    }//GEN-LAST:event_btn_CrearArchivoActionPerformed

    private void btn_CrearCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CrearCampoActionPerformed
        Dlg_Campos menuCampos = new Dlg_Campos(this, true, 0);
        menuCampos.setVisible(true);
        listado();
    }//GEN-LAST:event_btn_CrearCampoActionPerformed

    private void btn_ModificarCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_ModificarCampoActionPerformed
        Dlg_Campos menuCampos = new Dlg_Campos(this, true, 1);
        menuCampos.setVisible(true);
        listado();
    }//GEN-LAST:event_btn_ModificarCampoActionPerformed

    private void btn_BorrarCampoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_BorrarCampoActionPerformed
        Dlg_Campos menuCampos = new Dlg_Campos(this, true, 2);
        menuCampos.setVisible(true);
        listado();
    }//GEN-LAST:event_btn_BorrarCampoActionPerformed

    private void btn_AbrirArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_AbrirArchivoActionPerformed
        try {
            JFileChooser fileChooser = new JFileChooser();
            if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                File archivoSeleccionado = fileChooser.getSelectedFile();
                gestor.abrirArchivo(archivoSeleccionado);
                JOptionPane.showMessageDialog(this, "Archivo abierto con exito!");
                txt_archivoAbierto.setText(archivoSeleccionado.getName());
                listado();
                mostrarMenus(true);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al abrir", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_AbrirArchivoActionPerformed

    private void btn_GuardarArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_GuardarArchivoActionPerformed
        try {
            gestor.guardarArchivo();
            JOptionPane.showMessageDialog(this, "Cambios guardados con exito!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al guardar", JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btn_GuardarArchivoActionPerformed

    private void btn_CerrarArchivoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btn_CerrarArchivoActionPerformed
        try {
            gestor.cerrarArchivo();
            JOptionPane.showMessageDialog(this, "Archivo cerrado con exito!");
            mostrarMenus(false);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al cerrar", JOptionPane.ERROR_MESSAGE);
        }
        txt_archivoAbierto.setText("");
        txt_camposAbiertos.setText("");
    }//GEN-LAST:event_btn_CerrarArchivoActionPerformed

    public void actualizarVistaCampos() {
        listado();
    }

    private void listado() {
        try {
            var campos = gestor.listarCampos();
            StringBuilder sb = new StringBuilder("");
            for (var c : campos) {
                sb.append("- ").append(c.getNombre()).append(" (").append(c.getTipoDato()).append(")");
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
        System.exit(0);
    }//GEN-LAST:event_btn_salirActionPerformed

    private void mostrarMenus(boolean b) {
        tab_PanelDeArchivos.setEnabledAt(1, b);
        tab_PanelDeArchivos.setEnabledAt(2, b);
        tab_PanelDeArchivos.setEnabledAt(3, b);
        tab_PanelDeArchivos.setEnabledAt(4, b);
        if (!b) {
            tab_PanelDeArchivos.setSelectedIndex(0);
        }
    }

    public IOEncabezado getArchivo() {
        return gestor;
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
    private javax.swing.JButton btn_BorrarReg;
    private javax.swing.JButton btn_BuscarReg;
    private javax.swing.JButton btn_CargarRegPrueba;
    private javax.swing.JButton btn_CerrarArchivo;
    private javax.swing.JButton btn_CrearArchivo;
    private javax.swing.JButton btn_CrearCampo;
    private javax.swing.JButton btn_CruzarArchivos;
    private javax.swing.JButton btn_GuardarArchivo;
    private javax.swing.JButton btn_IntroducirReg;
    private javax.swing.JButton btn_JSON;
    private javax.swing.JButton btn_ListarReg;
    private javax.swing.JButton btn_Mapa;
    private javax.swing.JButton btn_ModificarCampo;
    private javax.swing.JButton btn_ModificarReg;
    private javax.swing.JButton btn_XML;
    private javax.swing.JButton btn_salir;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JLabel lbl_Archivo;
    private javax.swing.JLabel lbl_Campos;
    private javax.swing.JLabel lbl_CamposAbiertos;
    private javax.swing.JLabel lbl_Exportar;
    private javax.swing.JLabel lbl_Registros;
    private javax.swing.JLabel lbl_Titulo;
    private javax.swing.JLabel lbl_Visualizar;
    private javax.swing.JPanel pnl_Archivo;
    private javax.swing.JPanel pnl_Campos;
    private javax.swing.JPanel pnl_Exportar;
    private javax.swing.JPanel pnl_Fondo;
    private javax.swing.JPanel pnl_Registros;
    private javax.swing.JPanel pnl_Visualizar;
    private javax.swing.JTabbedPane tab_PanelDeArchivos;
    private javax.swing.JTextArea txt_archivoAbierto;
    private javax.swing.JTextArea txt_camposAbiertos;
    // End of variables declaration//GEN-END:variables
}
