# Historial de Cambios — Mini DBMS

Registro acumulativo de todas las implementaciones, ajustes, clases y métodos desarrollados en el proyecto.

---

## Etapa 1 — Registros de Longitud Variable, Esqueleto de Avail List y Encabezado v2

### Formato en disco implementado
- **Bloque de registro activo**: `[longitudTotal (4B int)] + [activo=true (1B boolean)] + [campos con bandera de nulo y prefijo de longitud UTF-8] + [relleno interno opcional] + [longitudTotal final / boundary tag (4B int)]`.
- **Bloque de hueco (Avail List)**: `[longitudTotal (4B int)] + [activo=false (1B boolean)] + [offsetAnterior (8B long)] + [offsetSiguiente (8B long)] + [relleno] + [longitudTotal final / boundary tag (4B int)]` (mínimo estructural: `25` bytes; `tamMinimoHueco` por defecto: `32` bytes).

### Paquete `modelo`
- **`MetaData.java`** *(modificado)*
  - Se agregó `tamMinimoHueco` (`int`, por defecto `32`, mínimo `25`) y se actualizó `version` a `2.0`.
  - `obtenerIndiceCampo(String nombreCampo)`: localiza la posición de un campo por nombre.
  - `obtenerIndiceLlavePrimaria()`: obtiene el índice del campo llave primaria.
  - `getTamMinimoHueco()` / `setTamMinimoHueco(int)`: lectura y validación del tamaño mínimo de hueco.
  - `setEstrategia(PoliticaDeReutilizacion)`: actualiza la política de reutilización del archivo.
- **`Registro.java`** *(modificado)*
  - Se agregó el atributo `tamanoBytes` (`int`), su constructor sobrecargado y métodos `getTamanoBytes()` / `setTamanoBytes(int)`.
- **`Hueco.java`** *(nuevo)*
  - Entidad de espacio libre en disco con `offset`, `tamano`, `offsetAnterior`, `offsetSiguiente` y `TAM_ESTRUCTURA_MINIMA = 25`.

### Paquete `availlist`
- **`EspacioAsignado.java`** *(nuevo)*
  - Resultado de una reserva de espacio (`offset`, `tamanoBloque`, `reutilizado`).
- **`GestorAvailList.java`** *(nuevo)*
  - `leerHueco(RandomAccessFile raf, long offset)`: lee un hueco desde disco.
  - `escribirHueco(RandomAccessFile raf, Hueco hueco)`: persiste el hueco en disco junto con su *boundary tag* final.
  - `buscarHueco(RandomAccessFile raf, MetaData md, int tamRequerido)`: selecciona hueco según `FIRST_FIT`, `BEST_FIT` o `WORST_FIT`.
  - `reservarEspacio(RandomAccessFile raf, MetaData md, int tamNatural)`: divide el hueco si `sobrante >= tamMinimoHueco`, absorbe el sobrante como relleno si es menor, o asigna al final del archivo.
  - `liberarEspacio(RandomAccessFile raf, MetaData md, long offset, int tamano)`: libera espacio fusionando huecos contiguos izquierdo y derecho mediante *boundary tags* e inserta al inicio de la lista.
  - `insertarHuecoAlInicio(...)`, `desenlazarHueco(...)` y `listarHuecos(...)`: gestión de punteros dobles en disco.

### Paquete `util`
- **`ValidadorTipos.java`** *(nuevo)*
  - `validarYConvertirRegistro(List<Campo> campos, List<String> entradas)`: valida la lista completa de entradas de un registro.
  - `convertirValor(Campo campo, String textoCrudo)`: valida obligatoriedad, valores predeterminados, longitud máxima de `TEXTO`, fechas estrictas `AAAA-MM-DD` (`LocalDate`), `ENTERO`, `DECIMAL`, `BOOLEANO` y `ENUM`.
  - `sonIguales(TipoDato tipo, Object a, Object b)` y `formatearValor(Object valor)`: comparación por tipo y conversión a cadena.

### Paquete `storage`
- **`IOEncabezado.java`** *(modificado)*
  - Se actualizó `VERSION = 2` incluyendo lectura y escritura de `tamMinimoHueco` en el encabezado.
  - `guardarArchivo()`: reemplazado `FileOutputStream` por `RandomAccessFile` (`seek(0)`) para sobrescribir únicamente los `102,400` bytes del encabezado sin truncar los registros existentes.
  - `crearArchivo(...)`: reserva los `102,400` bytes iniciales del encabezado.
  - `setModificado(boolean)`: actualiza el estado de modificación.
- **`SerializadorRegistro.java`** *(nuevo)*
  - `serializarCampos(List<Campo> campos, List<Object> valores)`: serializa campos en longitud variable.
  - `calcularTamanoNatural(byte[] bytesCampos)`: calcula la longitud mínima requerida del bloque.
  - `empaquetarBloqueActivo(byte[] bytesCampos, int tamanoBloqueFinal)`: empaqueta el registro con cabecera y *boundary tag*.
  - `leerBloqueEnOffset(RandomAccessFile raf, long offset, List<Campo> campos)` y `deserializarCampos(...)`: reconstruye un registro desde su `offset`.
- **`ArchivoDatosIO.java`** *(nuevo)*
  - `insertarRegistro(List<String> entradasCrudas)` e `insertarValores(ArrayList<Object> valores)`: valida esquema, tipos, unicidad de llave primaria e índices únicos en flujo, llaves foráneas, reserva en `GestorAvailList`, escritura en disco y guardado de contadores.
  - `leerRegistroPorOffset(long offset)`: lectura directa de un registro por posición en bytes.
  - `existeValorEnCampo(String nombreCampo, Object valorBuscado)`: verificación secuencial en flujo sin cargar el archivo completo en memoria.
  - `leerPaginaRegistros(int numeroPagina, int tamanoPagina)`: lectura paginada de registros activos.

### Paquete `ui` y Archivos de Prueba
- **`Dlg_Registros.java`** *(modificado)*
  - `inicializarFormularioDinamico()`, `crearControlEntrada(...)`, `recolectarEntradas()`, `limpiarControles()` y `guardarRegistro()`: generación dinámica de campos según `MetaData` e inserción de registros.
- **`FormPrincipal.java`** y **`FormPrincipal.form`** *(modificados)*
  - Se integró `ArchivoDatosIO` (`getArchivoDatos()`), el evento `btn_IntroducirRegActionPerformed(...)`, el conteo de registros activos e indicador `[PK]` en `listar()`, y se corrigió `btn_CerrarArchivoActionPerformed(...)` cuando no hay cambios pendientes.
- **Archivos `.dat` migrados a Versión 2**:
  - `Archivos de Prueba/Aeropuertos.dat`, `Pasajeros.dat`, `Reservas.dat`, `Vuelos.dat` y `prueba archivo 2.dat` actualizados con `tamMinimoHueco = 32` y nombres de tabla/índice corregidos.

---

## Etapa 2 — Refinamientos de UI y Validaciones de Campos / Valores Predeterminados

### Cambios implementados
1. **Cierre automático al guardar registro (`Dlg_Registros.java`)**
   - En `guardarRegistro()`, tras insertar exitosamente el registro y actualizar la vista de `FormPrincipal`, se invoca `this.dispose()` para ocultar/cerrar el diálogo automáticamente (manteniéndolo abierto únicamente si ocurre un error de validación para no perder los datos ingresados).
2. **Restricción de llave primaria para `ENUM` y `BOOLEANO`**
   - **`MetaData.java`**: `agregarCampo(...)` y `cambiarTipo(...)` rechazan asignar o convertir una llave primaria a `TipoDato.ENUM` o `TipoDato.BOOLEANO`.
   - **`IOEncabezado.java`**: `modificarCampo(...)` valida que una llave primaria no cambie a `ENUM` ni `BOOLEANO`, y sincroniza el nombre del campo en `IndiceDefinido` cuando se renombra.
   - **`Dlg_Campos.java`**: `actualizarOpcionesCrear()` desmarca y deshabilita automáticamente la casilla `cb_llavePrimaria` cuando se selecciona `ENUM` o `BOOLEANO`.
3. **Validación estricta del Valor Predeterminado (`valorPred`)**
   - **`ValidadorTipos.java`**:
     - Se añadió `validarYNormalizarValorPredeterminado(String nombreCampo, TipoDato tipo, int longitudMax, List<String> valoresEnum, String valorPred)`.
     - Se reforzó con expresiones regulares la validación numérica tanto en `convertirValor(...)` como en `validarYNormalizarValorPredeterminado(...)` para impedir cualquier carácter alfabético o sufijo (como `12d` o `12f`) en `ENTERO` y `DECIMAL`, además de validar fechas estrictas `AAAA-MM-DD`, valores booleanos, opciones de `ENUM` y longitud máxima en `TEXTO`.
   - **`MetaData.java`** e **`IOEncabezado.java`**:
     - `agregarCampo(...)` valida y normaliza `valorPred` antes de crear el campo.
     - `modificarCampo(...)` revalida `valorPred` al cambiar tipo o longitud máxima (limpiándolo si dejó de ser compatible con el nuevo tipo).
   - **`Dlg_Campos.java`**:
     - En `btn_CrearActionPerformed(...)`, los campos marcados como llave primaria no exigen `valorPred` aunque también se marque `Obligatoria`, validando igualmente cualquier `valorPred` ingresado.

---

## Etapa 3 — Validaciones de Cambio de Archivo y Ajustes en Modificar / Borrar Campos

### Cambios implementados
1. **Confirmación de guardado al abrir o crear otro archivo (`FormPrincipal.java`)**
   - Nuevo método `verificarGuardadoAntesDeCambiarArchivo()`: cuando ya hay un archivo abierto con cambios sin guardar (`gestor.getModificado() == true`) y el usuario presiona **Abrir** (`btn_AbrirArchivoActionPerformed`) o **Crear** (`btn_CrearArchivoActionPerformed`), muestra el diálogo `"¿Deseas guardar el archivo?"` (`YES_NO_OPTION`), guardando los cambios antes de cargar el siguiente archivo si elige **Sí**.
2. **Aviso cuando no hubo cambios al modificar campo (`Dlg_Campos.java`)**
   - Nuevo método `huboCambiosEnCampo(Campo original, String nuevoNombre, TipoDato nuevoTipo, int nuevaLongitud, ArrayList<String> nuevosEnums)`.
   - En `btn_modificarActionPerformed(...)`, si los valores ingresados son idénticos al campo actual, muestra el diálogo `"Campo Sin Modificar"` sin marcar falsamente el archivo como modificado y cierra la ventana.
3. **Confirmación al modificar la llave primaria (`Dlg_Campos.java`)**
   - En `btn_modificarActionPerformed(...)`, cuando el campo seleccionado tiene `esLlave == true` y presenta cambios válidos, solicita confirmación con `"¿Desea modificar esta llave primaria?"` (`YES_NO_OPTION`) antes de aplicar el cambio.
4. **Ampliación del ancho en la ventana Modificar Campo (`Dlg_Campos.java` y `Dlg_Campos.form`)**
   - Se amplió la lista lateral `jScrollPane1` a `165 px`, la columna de etiquetas a `155 px` y las cajas de entrada (`txt_nombre`, `cmb_tipoDato`, `spn_longitudMax`, `txt_valoresEnum`) de `165 px` a `240 px` con márgenes laterales ampliados.
   - `actualizarOpcionesModificar()` y `actualizarOpcionesCrear()` ejecutan `this.pack()` cuando la ventana es visible para ajustar dinámicamente el contenedor al mostrar controles de `TEXTO` o `ENUM`.
5. **Cierre automático al modificar o borrar campo (`Dlg_Campos.java`)**
   - `btn_modificarActionPerformed(...)` y `btn_BorrarActionPerformed(...)` invocan `this.dispose()` al completar la operación.

---

## Etapa 4 — Reestructuración de AvailList, Delimitador `'|'`, Pestaña `JTable` Paginada y Exportación (`JSON`, `XML/XSD`, `XLSX`)

### 1. Reorganización de clases y simplificación de errores (`throws Exception`)
- **`availlist/Hueco.java`** *(movido desde `modelo` a `availlist`)*
  - Se añadió el atributo `private boolean estado` (`false` para hueco/eliminado, `true` para activo) con `isEstado()` y `setEstado(boolean)`.
- **`availlist/EspacioAsignado.java`** *(modificado)*
  - Se eliminó el modificador `final` de los atributos `offset`, `tamanoBloque` y `reutilizado`, agregando constructor vacío y setters (`setOffset`, `setTamanoBloque`, `setReutilizado`).
- **`availlist/GestorAvailList.java`** *(modificado)*
  - Se eliminaron las constantes de offsets fijos de atributos, actualizando punteros mediante `leerHueco(...)` y `escribirHueco(...)`.
  - Se eliminó la importación de `java.util.List` en todo el proyecto, usando directamente `ArrayList`.
- **Estandarización de `throws Exception`**:
  - Todos los métodos de validación y almacenamiento en `MetaData`, `GestorAvailList`, `ValidadorTipos`, `ArchivoDatosIO`, `IOEncabezado` y `ArchivoExportacion` lanzan únicamente `Exception` para simplificar el consumo desde la interfaz gráfica.

### 2. Formato de registro con delimitador `'|'` y fusión en `ArchivoDatosIO`
- Se eliminó `SerializadorRegistro.java`, integrando `serializarCampos(...)`, `calcularTamanoNatural(...)`, `empaquetarBloqueActivo(...)`, `leerBloqueEnOffset(...)` y `deserializarCampos(...)` directamente en **`storage/ArchivoDatosIO.java`**.
- **Nuevo formato de registro activo en disco**:
  `[longitudTotal (4B int)] + [activo=true (1B boolean)] + [longitudContenido (4B int)] + [campo1|campo2|... en UTF-8] + [relleno opcional] + [longitudTotal final / boundary tag (4B int)]`.
- **Validación estricta contra `'|'`**:
  - `ValidadorTipos.java`, `MetaData.java` e `IOEncabezado.java` prohíben el símbolo `'|'` en nombres de campo, opciones de `ENUM`, valores predeterminados y entradas de registros.
- **Manejo de memoria documentado en lectura paginada**:
  - Se documentó con comentarios en `ArchivoDatosIO.leerPaginaRegistros(...)` y `FormPrincipal.cargarPaginaTabla()` cómo se abre `RandomAccessFile`, se saltan bloques previos en disco sin deserializarlos y se carga únicamente una página de registros en RAM.

### 3. Exportación en flujo (`storage/ArchivoExportacion.java`)
- **`exportarJson(File archivoDestino)`**: escribe en flujo `llavePrimaria`, el arreglo `llavesForaneas` (`campoLocal`, `archivoReferencia`, `campoReferencia`) y el arreglo `registros` con tipos nativos JSON.
- **`exportarXml(File archivoDestino)`**: genera en flujo el XML con `<llavePrimaria>`, `<llavesForaneas>` y `<registros>`, construye automáticamente el esquema compañero `.xsd` (`generarEsquemaXsd`) a partir de `MetaData` y valida el archivo exportado mediante `validarXmlConXsd(...)`.
- **`exportarXlsx(File archivoDestino)`** *(sección comentada paso a paso)*: construye en flujo un paquete OpenXML `.xlsx` nativo usando `ZipOutputStream` (`[Content_Types].xml`, `_rels/.rels`, `xl/workbook.xml`, `xl/_rels/workbook.xml.rels`, `xl/styles.xml` y `xl/worksheets/sheet1.xml`) sin depender de librerías externas.

### 4. Mejoras de Interfaz Gráfica (`FormPrincipal` y `Dlg_Registros`)
- **Indicador `[LP]`**: cambiado `[PK]` por `[LP]` en `FormPrincipal`, `Dlg_Registros` y encabezados de tabla/Excel.
- **Pestañas ocultas sin archivo abierto**: `mostrarMenus(boolean b)` remueve las pestañas `Campos`, `Registros`, `Tabla`, `Visualizar` y `Exportar` hasta abrir o crear un archivo, volviéndolas a agregar dinámicamente.
- **Botones unificados**: todos los botones de `Registros` y `Exportar` (incluido el nuevo botón `XLSX`) usan dimensión `140x100` y fuente `Century Gothic` Negrita `14`.
- **Nueva pestaña `Tabla` (`JTable` no editable)**: primera columna `N°` con el número correlativo del registro, encabezados con los nombres de los campos y barra inferior de paginación (`Anterior` / `Siguiente`, 50 registros por página), conectada también al botón `Listar`.
- **Botón `Modificar` en `Registros`**: muestra un diálogo informativo indicando que la edición de registros está pendiente de implementación.

---

## Etapa 5 — Conservación Dinámica de Nombres de Pestañas del Design (`FormPrincipal`)

### Cambios implementados
- **`FormPrincipal.java`**:
  - Nuevo método `registrarPestanasSecundarias()`: captura automáticamente al arrancar (`initComponents()`) los títulos y paneles configurados en el diseñador visual de NetBeans (`Design`).
  - `mostrarMenus(boolean b)`: oculta y vuelve a agregar las pestañas usando los títulos capturados desde `Design` (como `"Tabla de Registros"`), evitando sobrescribirlos con textos fijos en código.

---

## Etapa 6 — Simplificación de Validaciones en `IOEncabezado` y Controles Numéricos / Fecha en GUI

### Cambios implementados
1. **Eliminación de `ValidadorTipos.java` y librerías innecesarias**
   - Se eliminó `util/ValidadorTipos.java` y todas las importaciones de `java.time.LocalDate`, `DateTimeFormatter` y `java.util.regex.Pattern` en el proyecto.
2. **Validaciones directas y simples en `IOEncabezado.java`**
   - `diasEnMes(int mes, int anio)`: devuelve `28` o `29` en febrero (`anio % 4 == 0`), `30` en abril/junio/septiembre/noviembre y `31` en el resto.
   - `validarFechaNumeros(int anio, int mes, int dia)` y `validarFechaTexto(String texto, String nombreCampo)`: valida fechas numéricamente y las formatea como `"AAAA-MM-DD"`.
   - `leerDecimalSimple(String texto, String nombreCampo)`: recorre los caracteres sin expresiones regulares rechazando letras o sufijos.
   - `convertirValorCampo(Campo campo, String textoCrudo)`, `validarListaEntradas(...)`, `validarValorPred(...)`, `sonIguales(...)` y `formatearValor(...)`.
3. **Simplificación del GUI con `JSpinner` y Dropdowns de Fecha (`Día`, `Mes`, `Año`)**
   - **`Dlg_Registros.java`**:
     - `ENTERO` y `DECIMAL` usan `JSpinner` numéricos.
     - `BOOLEANO` y `ENUM` usan `JComboBox`.
     - `FECHA` usa `crearSelectorFecha(...)` con tres `JComboBox<Integer>` (`Día`, `Mes`, `Año`), donde `actualizarDias(...)` ajusta dinámicamente los días según el mes y si `anio % 4 == 0`, y `leerFechaDePanel(...)` retorna la fecha validada.
     - Los campos no obligatorios incluyen casilla `"Vacío"`.
   - **`Dlg_Campos.java` y `Dlg_Campos.form`**:
     - Se reemplazó `txt_valorPred` por `pnl_valorPred`, mostrando dinámicamente `JSpinner` para números, el selector de 3 dropdowns (`Día`, `Mes`, `Año`) para `FECHA`, `JComboBox` (`true`/`false`) para `BOOLEANO` y `JTextField` para `TEXTO`/`ENUM` cuando el campo es obligatorio y no es llave primaria.

---

## Etapa 7 — Depuración de Funciones Redundantes, Validación Única de `'|'` en GUI y Comentarios `// AGY:`

### Cambios implementados
1. **Función booleana única contra `'|'` en `FormPrincipal.java`**
   - Nuevo método `public static boolean textoSinDelimitador(String texto)`: valida directamente desde las cajas de texto del GUI (`Dlg_Campos`, `Dlg_Registros`, `Dlg_CrearArchivo`) que ningún texto contenga `'|'`, eliminando los chequeos repetidos en `MetaData`, `IOEncabezado` y `ArchivoDatosIO`.
2. **Eliminación de métodos y validaciones redundantes**
   - **`MetaData.java`**: se eliminó `obtenerIndiceLlavePrimaria()` (usando directamente el índice `0` cuando `llaveEstablecida == true`) y la sobrecarga innecesaria de `agregarCampo`.
   - **`Campo.java`**: se eliminaron los bucles duplicados de limpieza en el constructor y en `setValoresEnum` (ya validados previamente en `MetaData.validarEnums`), conservando `getOpcionesEnum()`.
   - **`IOEncabezado.java`**: se eliminaron `validarFechaNumeros`, `validarFechaTexto`, `leerDecimalSimple`, `validarValorPred` y sobrecargas sin uso, delegando números y fechas a los `JSpinner` y dropdowns del GUI y convirtiendo con `Integer.valueOf` / `Double.valueOf` directos.
   - **`ArchivoDatosIO.java`**: se fusionaron `insertarRegistro` e `insertarValores` en un solo método lineal y se eliminó `existeValorEnCampo`.
3. **Nombres descriptivos en `MetaData.validarEnums`**
   - Variables renombradas a `opcionesIngresadas`, `valorPorDefecto`, `opcionesValidadas`, `opcionCruda`, `opcionLimpia`, `opcionYaGuardada` y `existeValorPorDefecto`.
4. **Ajustes de diálogos y ventanas en GUI**
   - **`Dlg_Campos.java`**: si no hubo cambios al modificar (`"Campo Sin Modificar"`), muestra el aviso **sin** cerrar la ventana (`dispose()` solo ocurre si sí hubo modificación). Al crear una llave primaria muestra `"Campo agregado con éxito!\nEs llave -> Es obligatoria"`.
   - **`FormPrincipal.java` y `Dlg_Registros.java`**: al insertar un registro, `Dlg_Registros` guarda la referencia en `getRegistroGuardado()`, se cierra y `FormPrincipal` muestra el diálogo de confirmación con el `offset` y tamaño en bytes.
5. **Comentarios explicativos con prefijo `// AGY:`**
   - Todos los comentarios explicativos del proyecto (incluyendo `.xlsx` y paginación) llevan el prefijo `// AGY: ` para facilitar su comprensión ahora y su eliminación masiva después.


---

## Etapa 8 — Simplificación "de a pie", Respaldo Externo, `switch` Clásico y `Dlg_Registros` 100% Editable en Design

### 1. Respaldo fuera del repositorio (`c:\Users\Daniel\Documents\NetBeansProjects\respaldo_minidbms`)
- Se guardaron fuera de `minidbms` (para mantener limpio Git) las versiones completas con `XML/XSD`, `XLSX` (`ZipOutputStream`), `JTable` paginada (`pnl_Tabla` + `leerPaginaRegistros`) y el `Dlg_Registros` dinámico anterior, junto con un índice `LEEME_RESPALDO.md`.

### 2. Exportación únicamente a JSON y eliminación de `exportarConSelector`
- **`storage/ArchivoExportacion.java`**: se dejaron únicamente `exportarJson(File archivoDestino)` y `formatearValorJson(TipoDato, Object)` sin validaciones ni métodos extra, leyendo en flujo desde `RandomAccessFile`.
- **`ui/FormPrincipal.java` y `FormPrincipal.form`**: se eliminó `exportarConSelector(...)` y los botones `XML` y `XLSX`, dejando el selector `JFileChooser` directo en `btn_JSONActionPerformed`.

### 3. Retiro temporal de la pestaña `JTable` y reducción de métodos extra
- **`ui/FormPrincipal.java` y `FormPrincipal.form`**: se retiró `pnl_Tabla` (`tbl_Registros`, botones de paginación, `actualizarPaginaTabla`, `limpiarTabla` y `calcularTotalPaginasTabla`) hasta finalizar registros + Avail List, conservando todos los nombres de botones (`btn_IntroducirRegistro`, `btn_ModificarRegistro`, etc.) y `guardarArchivoAlCambiar()`.
- **`storage/IORegistros.java`**: se retiraron `leerPaginaRegistros(...)`, `leerRegistroPorOffset(...)` y `validarLlavesForaneas(...)` (respaldados en `respaldo_minidbms/IORegistros_con_paginacion.java`), integrando en línea el tamaño natural y dejando `validarLlavePrimariaUnica(...)` enfocado directamente en el índice `0`.
- **`storage/IOEncabezado.java`**: se eliminaron `validarListaEntradas(...)` y `formatearValor(...)` para reducir saltos innecesarios entre métodos, conservando `serializarCampo(...)` y `diasEnMes(...)`.

### 4. Conversión total a `switch` clásico
- Se reemplazaron todos los `switch` modernos de flecha (`->` y `yield`) por `switch` clásicos (`case ...: ... break;` / `return`) en `IOEncabezado.java`, `IORegistros.java`, `Dlg_Campos.java` y `Dlg_Registros.java`.

### 5. Rediseño de `Dlg_Registros` para edición completa en `Design` de NetBeans
- **`ui/Dlg_Registros.form` y `ui/Dlg_Registros.java`**: se eliminó `construirFormulario()` por código y se colocaron todos los componentes visuales directamente en el `.form` (`lst_campos`, `txt_valorTexto`, `spn_valorEntero`, `spn_valorDecimal`, `cmb_valorBooleano`, `cmb_valorEnum`, `cmb_dia`, `cmb_mes`, `cmb_anio`, `cb_dejarVacio`, `btn_SiguienteCampo`, `txt_vistaPrevia`, `btn_Guardar` y `btn_Cancelar`), ocultando o habilitando renglones con `setVisible(...)` / `setEnabled(...)` igual que en `Dlg_Campos`.


---

## Etapa 9 — Depuración de Funciones Auxiliares en `Dlg_Registros` y Separación de Bytes en `IORegistros`

### Cambios implementados
1. **`storage/IORegistros.java`**
   - Se separó `BYTES_TAM_Y_ACTIVO = 5` en dos constantes explícitas: `BYTES_TAM_TOTAL = 4` y `BYTES_ACTIVO = 1`, manteniendo los nombres de métodos y variables actuales (`serializarDatos`, `bloqueDatosEnBytes`, `leerRegistroEnOffset`, `BYTES_ESTRUCTURA_RESGISTRO`).
2. **`ui/Dlg_Registros.java`**
   - Se eliminaron todos los métodos auxiliares innecesarios (`configurarControlesIniciales`, `obtenerValorInicial`, `actualizarDiasFecha`, `mostrarFilasPorTipo`, `habilitarControlActual`, `cargarCampoEnPantalla`, `cargarFechaEnCombos`, `actualizarVistaPrevia`) y variables booleanas compuestas (`esTexto`, `esEntero`, `permiteVacio`, `cargandoCampo`).
   - La selección en `lst_camposValueChanged` ahora oculta todos los controles y dentro de un único `switch (campo.getTipoDato())` muestra y carga únicamente el control que aplica, con `if / else` explícitos.
   - El recálculo de días del mes quedó directo en `cmb_mesActionPerformed` (reutilizado por `cmb_anioActionPerformed`), y la habilitación/deshabilitación quedó directa en `cb_dejarVacioActionPerformed`.
   - `entradas` inicia vacía (`""`) y solo guarda lo que el usuario asigna con `btn_SiguienteCampo` o al presionar `btn_Guardar` (`asignarCampoActual()`), delegando las validaciones de obligatoriedad, llave primaria y valores predeterminados a `IOEncabezado.serializarCampo(...)`.
3. **`ui/Dlg_Campos.java`**
   - Se reemplazaron también las banderas booleanas intermedias (`esTexto`, `esEnum`, `permiteLlave`, `mostrarPred`) por bloques `if / else` y `switch` explícitos.


---

## Etapa 10 — Limpieza de `AvailList`, Copia Temporal `_temp.dat`, Eliminación de `// AGY:` y Notas de Diseño

### Cambios implementados
1. **Eliminación de `EspacioRegistro.java` y `ArrayList` en `AvailList`**
   - Se eliminó `EspacioRegistro.java` (respaldado externamente); `AvailList.reservarEspacio(...)` ahora retorna directamente un `HuecoAvailList` con el `offset` y `tamano` asignados.
   - Se retiró `listarHuecos` y la importación de `ArrayList` en `AvailList.java`.
   - Se simplificó `offsetFinal = raf.length()` y se integró en línea el reemplazo de hueco dividido en `reservarEspacio(...)`.
2. **Paso directo de atributos en vez de toda `MetaData`**
   - `AvailList.buscarHueco(raf, cabeza, politica, tamRequerido)` recibe solo `cabeza` y `politica`.
   - `AvailList.insertarHuecoAlInicio(raf, cabezaActual, nuevo)` y `desenlazarHueco(raf, cabezaActual, hueco)` reciben y retornan `long cabeza` sin depender de `MetaData`.
   - `IORegistros.validarLlavePrimariaUnica(raf, campos, nuevaLlave)` recibe solo `campos`.
3. **Copia de trabajo temporal (`_temp.dat`) en `IOEncabezado` y `FormPrincipal`**
   - Al crear o abrir un `.dat`, `IOEncabezado` trabaja sobre una copia temporal `<nombre>_temp.dat` (`archivoActual`) mientras conserva la referencia a `archivoOriginal`.
   - `IORegistros.insertarRegistro(...)` escribe sobre la copia temporal y marca `ioEncabezado.setModificado(true)` sin reescribir el encabezado de `102,400` bytes en cada inserción.
   - `guardarArchivo()` actualiza el encabezado de la copia temporal y la vuelca sobre `archivoOriginal`; `cerrarArchivo()`, cambiar de archivo y `Salir` eliminan siempre la copia temporal dejando únicamente el `.dat` original (intacto si el usuario eligió no guardar).
4. **Limpieza de comentarios `// AGY:`**
   - Se eliminaron todos los comentarios con prefijo `// AGY:` en el código fuente, conservando los comentarios del equipo.

### Lineamientos presentes para las siguientes etapas
- **Modo lectura / ordenamiento de `AvailList`**: considerar un modo lectura donde se pueda ordenar la `AvailList` para acelerar búsquedas de huecos.
- **Validaciones mínimas críticas**: agregar validaciones únicamente cuando sean estrictamente necesarias para evitar fallos críticos.
- **Cálculo dinámico de `tamMinimoHueco`**: considerar calcular `tamMinimoHueco` en función de la cantidad de campos y el dato mínimo posible de cada campo (respetando el mínimo físico de `25` bytes de los punteros).
