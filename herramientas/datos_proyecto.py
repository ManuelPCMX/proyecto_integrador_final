"""Datos del proyecto en un solo lugar: requisitos, casos de uso, casos de prueba, defectos, cambios y riesgos.

Los usan generar-pdfs.py (tablas {{tabla:...}} en los documentos) y generar-excel.py
(Backlog.xlsx y Registro_de_Calidad.xlsx), para que documentos y hojas no se contradigan.

Regla de honestidad: un resultado solo se marca "Pasó" si se ejecutó de verdad. La fecha y el
reporte de la ejecución local están en EJECUCION_LOCAL; lo que depende de GitHub queda con ✍.
"""

VERSION = "1.0.0"
FECHA_ENTREGA = "19/12/2026"

EJECUCION_LOCAL = {
    "fecha": "16/12/2026",
    "entorno": "Linux, OpenJDK 21 (compilando para Java 17), scripts de 03_Software/scripts",
    "reporte": "02_Gestion_CI_CD/Evidencias_de_Ejecucion/locales/pruebas_local.txt",
    "total": 53,
    "fallidas": 0,
    "arranque_ms": 3,
    "p95_ms": 48,
}

ORIGEN_DOC = "Análisis documental (CU de la materia)"
ORIGEN_PERSONA = "Persona simulada"
ORIGEN_RIESGO = "Análisis de riesgos"

# (id, nombre, descripción, origen, prioridad, criterio de aceptación, casos de uso, pruebas automatizadas)
REQUISITOS_FUNCIONALES = [
    ("RF-01", "Sesión y roles del personal",
     "El personal inicia y cierra sesión con usuario y contraseña; el sistema distingue BARISTA y GERENTE. La instalación se entrega sin contraseñas: se asignan con --cambiar-contrasena.",
     ORIGEN_DOC + " CU-14 Proxy; persona simulada Marta (gerente)", "Must",
     "Dado un usuario válido, al iniciar sesión ve la Caja; con datos incorrectos ve un mensaje único sin indicar cuál dato falló; sin sesión la API responde 401.",
     "CU-01", "SeguridadTest.iniciaSesion; sinContrasenaAsignadaNadieEntra; ApiIntegracionTest.controlDeAcceso"),
    ("RF-02", "Consultar menú",
     "Mostrar bebidas y alimentos con precio (IVA incluido) y disponibilidad; los no disponibles no se pueden vender.",
     ORIGEN_DOC + " CU-12 Flyweight / CU-15 Facade", "Must",
     "El menú muestra los 12 productos de la semilla con precio en formato $0.00; Mocha (no disponible) aparece deshabilitado.",
     "CU-02", "ApiIntegracionTest.menuPublico; ConstructorPedidoTest.validaElProducto"),
    ("RF-03", "Extras en bebidas",
     "Agregar a una bebida hasta 3 extras distintos (shot, leche de avena, vainilla, crema) que suman su precio.",
     ORIGEN_DOC + " CU-07 Decorator", "Must",
     "Latte $68 + shot $12 + avena $10 = $90; un 4.º extra, un extra repetido o un extra en un alimento se rechazan con mensaje.",
     "CU-04", "DecoradorExtrasTest.*; ConstructorPedidoTest.validaLosExtras"),
    ("RF-04", "Registrar pedido",
     "Registrar un pedido de 1 a 20 líneas, cantidad 1 a 10 por línea, para llevar o comer aquí, con folio P-####.",
     ORIGEN_DOC + " CU-04 Builder", "Must",
     "Al confirmar se asigna folio consecutivo, estado RECIBIDO y total correcto; 0 líneas, 21 líneas o cantidad 0/11 se rechazan con 400.",
     "CU-03", "ConstructorPedidoTest.calculaTotalesSinCliente; validaLaCantidad; validaLaCantidadDeLineas; ApiIntegracionTest.flujoCompletoDePedido"),
    ("RF-05", "Descuento por lealtad",
     "Si el pedido se asocia a un cliente, aplicar el descuento de su nivel: BRONCE 0 %, PLATA 5 %, ORO 10 %.",
     ORIGEN_DOC + " CU-10 Role Object; persona simulada Laura (cliente)", "Must",
     "Un cliente ORO con pedido de $205.00 paga $184.50 (descuento $20.50).",
     "CU-03", "ConstructorPedidoTest.aplicaDescuentoOro; LealtadTest.nivelesEnSusLimites"),
    ("RF-06", "Estados del pedido",
     "El pedido avanza RECIBIDO → EN_PREPARACION → LISTO → ENTREGADO; solo se cancela en RECIBIDO o EN_PREPARACION.",
     ORIGEN_DOC + " CU-08; persona simulada Ana (barista)", "Must",
     "El tablero mueve el pedido de columna al avanzar; cancelar un pedido LISTO o ENTREGADO responde 409 con mensaje.",
     "CU-05, CU-06", "EstadosPedidoTest.*; FasesDelPedidoTest.*; ApiIntegracionTest.reglasDeCancelacion"),
    ("RF-07", "Aviso de pedido listo",
     "Al pasar a LISTO se muestra un aviso en la barra (últimos 20) y se registra un correo simulado al cliente.",
     ORIGEN_DOC + " CU-11 / patrón Observer", "Should",
     "Al marcar LISTO el pedido P-0001 aparece 'HH:mm · Pedido P-0001 listo para <nombre>' en Avisos; otros cambios no generan aviso.",
     "CU-07", "ReportesYObservadoresTest.pantallaAvisaSoloAlEstarListo; correoSimuladoYTolerancia"),
    ("RF-08", "Registrar cliente de lealtad",
     "Registrar nombre, correo único, teléfono opcional (10 a 13 dígitos si se captura) y contraseña con política; se asigna id C-####.",
     ORIGEN_DOC + " CU-09 Business Delegate; entrevistas reales 16/12/2026 (teléfono opcional, SC-07)", "Must",
     "Datos válidos crean el cliente con 0 puntos (BRONCE), con o sin teléfono; correo repetido da 409; teléfono escrito pero inválido o contraseña inválida dan 400 con el campo indicado.",
     "CU-08", "ApiIntegracionTest.registroDeClienteSinDatosSensibles; LealtadTest.politicaDeContrasenas"),
    ("RF-09", "Consultar perfil del cliente",
     "Buscar un cliente por id o correo y ver nombre, nivel, puntos, puntos para el siguiente nivel y correo enmascarado.",
     ORIGEN_DOC + " CU-17 DTO", "Should",
     "Buscar 'laura.gomez@correo.mx' muestra ORO, 1240 puntos y correo l***@correo.mx; nunca hash ni teléfono completo.",
     "CU-09", "ApiIntegracionTest.registroDeClienteSinDatosSensibles; LealtadTest.toStringSeguro"),
    ("RF-10", "Acumular puntos",
     "Al ENTREGAR un pedido de cliente se suma 1 punto por cada $10 completos del total y se recalcula el nivel.",
     ORIGEN_DOC + " CU-10; persona simulada Laura", "Must",
     "Un total de $184.50 suma 18 puntos; un pedido cancelado no suma.",
     "CU-11", "LealtadTest.acumulaPuntos; ApiIntegracionTest.flujoCompletoDePedido"),
    ("RF-11", "Reporte de ventas del día",
     "La gerente consulta ventas del día (zona America/Mexico_City): número de pedidos entregados, total, IVA incluido y productos más vendidos.",
     ORIGEN_DOC + " CU-14 Proxy; persona simulada Marta", "Should",
     "Con la gerente el reporte suma solo pedidos ENTREGADOS de hoy; con la barista la API responde 403.",
     "CU-10", "ReportesYObservadoresTest.reporteSumaSoloLoEntregado; proxyProtegeLosReportes; ApiIntegracionTest.reportesSoloParaGerencia"),
    ("RF-12", "Persistencia de datos",
     "Menú, personal, clientes y pedidos se guardan en archivos JSON y sobreviven a reinicios; la primera vez se crean desde la semilla.",
     ORIGEN_RIESGO + " (pérdida de datos)", "Must",
     "Tras reiniciar, los pedidos y clientes registrados siguen ahí; una escritura interrumpida no deja un archivo a medias.",
     "Todos", "PersistenciaTest.*"),
    ("RF-13", "Salud y versión",
     "Endpoints públicos /api/salud y /api/version para verificar el despliegue.",
     "Necesidad de CI/CD (prueba de humo)", "Should",
     "GET /api/salud devuelve estado OK y versión 1.0.0 sin sesión.",
     "—", "ApiIntegracionTest.saludYVersion; scripts/prueba-humo.sh"),
]

# (id, categoría, descripción, métrica medible, origen, prioridad, prueba)
REQUISITOS_NO_FUNCIONALES = [
    ("RNF-01", "Rendimiento", "Respuesta rápida del menú en caja.",
     "p95 de GET /api/menu < 200 ms con 100 peticiones en el equipo de prueba", ORIGEN_PERSONA + " Ana (filas en hora pico)", "Must",
     "RendimientoTest.arranqueYTiempoDeRespuesta"),
    ("RNF-02", "Seguridad", "Contraseñas nunca en texto plano.",
     "100 % de contraseñas guardadas como PBKDF2-HMAC-SHA256, ≥ 310 000 iteraciones, sal aleatoria de 16 bytes", "OWASP ASVS V2", "Must",
     "LealtadTest.hashDeContrasenas"),
    ("RNF-03", "Seguridad", "Freno a ataques de fuerza bruta.",
     "Tras 5 intentos fallidos la cuenta se bloquea 5 minutos (429)", "OWASP ASVS V2", "Must",
     "SeguridadTest.bloqueaTrasCincoFallos"),
    ("RNF-04", "Seguridad", "Sesiones que caducan.",
     "La sesión expira tras 30 min sin actividad; cookie HttpOnly y SameSite=Strict", "OWASP ASVS V3", "Must",
     "SeguridadTest.sesionesExpiranPorInactividad; ApiIntegracionTest.controlDeAcceso"),
    ("RNF-05", "Privacidad", "No exponer datos sensibles.",
     "0 respuestas de la API con hash, contraseña o teléfono completo; correo enmascarado", "LFPDPPP (principio de proporcionalidad)", "Must",
     "ApiIntegracionTest.registroDeClienteSinDatosSensibles"),
    ("RNF-06", "Rendimiento", "Arranque rápido al abrir la sucursal.",
     "El sistema arranca y atiende en < 3 s", ORIGEN_PERSONA + " Marta", "Should",
     "RendimientoTest.arranqueYTiempoDeRespuesta"),
    ("RNF-07", "Seguridad", "Cabeceras de seguridad y protección CSRF.",
     "100 % de respuestas con CSP, nosniff, X-Frame-Options DENY y Referrer-Policy; peticiones que cambian datos sin cabecera X-TheBear → 403",
     "OWASP Top 10 A05", "Must", "ApiIntegracionTest.cabecerasYArchivosEstaticos; controlDeAcceso"),
    ("RNF-08", "Mantenibilidad", "Código limpio y documentado.",
     "0 advertencias de compilación (-Xlint:all -Werror) y de Javadoc; ninguna clase > 500 líneas; el dominio no importa capas superiores",
     "Requisito del proyecto (calidad interna)", "Must", "scripts/calidad.sh (pipeline etapa 3)"),
    ("RNF-09", "Portabilidad", "Funciona en el equipo de caja sin instalar nada más que Java.",
     "Ejecuta en Java 17+ en Windows, Linux y macOS; 0 dependencias de ejecución", "Restricción del negocio", "Must",
     "scripts/calidad.sh (dependencias); pipeline etapa 6"),
    ("RNF-10", "Usabilidad", "Fácil de aprender para personal nuevo.",
     "Una persona nueva registra su primer pedido en ≤ 3 min sin ayuda; todos los campos con etiqueta", ORIGEN_PERSONA + " Ana", "Should",
     "Prueba con usuario CP-21 (✍ la realiza el estudiante)"),
    ("RNF-11", "Fiabilidad", "Sin pérdida de datos.",
     "Escritura atómica; respaldo y restauración verificados; un archivo dañado no detiene el sistema sin mensaje", ORIGEN_RIESGO, "Must",
     "PersistenciaTest.escrituraSeguraYArchivoDanado; Plan de respaldo"),
]

# Casos de prueba: (id, requisito, título, precondición, pasos, resultado esperado, tipo, prueba automatizada o "Manual")
CASOS_DE_PRUEBA = [
    ("CP-01", "RF-01", "Inicio de sesión correcto e incorrecto", "Datos semilla", "Iniciar sesión con ana.barista y contraseña correcta; luego con contraseña incorrecta",
     "Correcto: entra a Caja. Incorrecto: 'Usuario o contraseña incorrectos'", "Unitaria", "SeguridadTest.iniciaSesion"),
    ("CP-02", "RF-01 / RNF-07", "Acceso sin sesión y sin CSRF", "Servidor iniciado", "GET /api/pedidos sin cookie; POST sin cabecera X-TheBear; cerrar sesión y repetir",
     "401, 403 y 401", "Integración", "ApiIntegracionTest.controlDeAcceso"),
    ("CP-03", "RF-02", "Menú público con formato", "Datos semilla", "GET /api/menu", "12 productos, precios $0.00, lista de extras", "Integración", "ApiIntegracionTest.menuPublico"),
    ("CP-04", "RF-03", "Precio con extras", "—", "Latte + shot + avena", "$90.00 y descripción en orden", "Unitaria", "DecoradorExtrasTest.combinaExtras"),
    ("CP-05", "RF-03", "Reglas de extras", "—", "4 extras; extra repetido; extra en croissant; código desconocido", "Cada caso rechazado con mensaje", "Unitaria", "ConstructorPedidoTest.validaLosExtras"),
    ("CP-06", "RF-04", "Totales de pedido sin cliente", "—", "2 lattes con shot + 1 croissant", "Total $205.00 sin descuento", "Unitaria", "ConstructorPedidoTest.calculaTotalesSinCliente"),
    ("CP-07", "RF-04", "Valores límite de cantidad y líneas", "—", "Cantidad 0, 1, 10, 11; 0 y 21 líneas", "1 y 10 válidos; los demás rechazados", "Unitaria (valores límite)", "ConstructorPedidoTest.validaLaCantidad; validaLaCantidadDeLineas"),
    ("CP-08", "RF-05", "Descuento ORO", "Cliente C-0001 (1240 puntos)", "Pedido de $205.00 asociado a C-0001", "Descuento $20.50, total $184.50", "Unitaria", "ConstructorPedidoTest.aplicaDescuentoOro"),
    ("CP-09", "RF-05", "Límites de nivel", "—", "299, 300, 999, 1000 puntos", "BRONCE, PLATA, PLATA, ORO", "Unitaria (valores límite)", "LealtadTest.nivelesEnSusLimites"),
    ("CP-10", "RF-06", "Recorrido de estados", "Pedido nuevo", "Avanzar 3 veces; intentar avanzar otra vez", "ENTREGADO con historial de 4; 4.º avance rechazado", "Unitaria", "EstadosPedidoTest.recorridoCompleto; noAvanzaDesdeEstadosFinales"),
    ("CP-11", "RF-06", "Reglas de cancelación por API", "Sesión de barista", "Cancelar en RECIBIDO; cancelar un pedido LISTO", "200 y luego 409 con mensaje", "Integración", "ApiIntegracionTest.reglasDeCancelacion"),
    ("CP-12", "RF-04…RF-07, RF-10", "Flujo completo de pedido con cliente ORO", "Sesión de barista", "Registrar, avanzar hasta ENTREGADO, consultar avisos y perfil", "Aviso de listo, 18 puntos sumados", "Integración (extremo a extremo de API)", "ApiIntegracionTest.flujoCompletoDePedido"),
    ("CP-13", "RF-07", "Aviso solo al estar listo", "—", "Cambiar a EN_PREPARACION, LISTO y ENTREGADO", "Un solo aviso (LISTO)", "Unitaria", "ReportesYObservadoresTest.pantallaAvisaSoloAlEstarListo"),
    ("CP-14", "RF-08 / RF-09 / RNF-05", "Registro de cliente sin datos sensibles", "Sesión de barista", "POST /api/clientes válido, repetido, inválido, sin teléfono y con teléfono corto", "201 sin hash ni teléfono; 409; 400; 201 sin teléfono; 400 con teléfono corto", "Integración", "ApiIntegracionTest.registroDeClienteSinDatosSensibles"),
    ("CP-15", "RF-11", "Reporte protegido por rol", "Sesiones de barista y gerente", "GET /api/reportes/ventas-hoy con cada rol", "403 barista; 200 gerente con totales de lo entregado", "Integración", "ApiIntegracionTest.reportesSoloParaGerencia"),
    ("CP-16", "RF-12 / RNF-11", "Persistencia y archivo dañado", "Carpeta temporal", "Guardar, recrear repositorios; dañar un JSON", "Datos recuperados; error claro sin perder el archivo", "Integración", "PersistenciaTest.pedidosSobrevivenAlReinicio; escrituraSeguraYArchivoDanado"),
    ("CP-17", "RNF-03 / RNF-04", "Bloqueo y expiración de sesión", "Reloj ajustable", "5 fallos; esperar 5 min; 30 min sin actividad", "429 y desbloqueo; sesión expirada", "Unitaria (reloj simulado)", "SeguridadTest.bloqueaTrasCincoFallos; sesionesExpiranPorInactividad"),
    ("CP-18", "RNF-01 / RNF-06", "Rendimiento", "Servidor recién iniciado", "Medir arranque y 100 GET /api/menu", "Arranque < 3 s; p95 < 200 ms", "Rendimiento", "RendimientoTest.arranqueYTiempoDeRespuesta"),
    ("CP-19", "RNF-07", "Cabeceras, lista blanca y fotos", "Servidor iniciado", "GET / y /api/menu; pedir /../pom.xml; pedir /fotos/B-01.jpg, /fotos/C-01.jpg y /fotos/../semilla", "Cabeceras presentes; foto válida 200 image/jpeg; rutas no permitidas 404", "Seguridad", "ApiIntegracionTest.cabecerasYArchivosEstaticos"),
    ("CP-23", "RF-13", "Salud y versión sin sesión", "Servidor iniciado", "GET /api/salud y /api/version sin cookie", "200 con estado OK y versión 1.0.0", "Integración", "ApiIntegracionTest.saludYVersion"),
    ("CP-24", "RNF-02", "Hash de contraseñas PBKDF2", "—", "Calcular hash dos veces de la misma contraseña y verificar correcta e incorrecta", "Formato pbkdf2$310000$…, sales distintas, verificación correcta", "Unitaria (seguridad)", "LealtadTest.hashDeContrasenas"),
    ("CP-25", "RNF-08 / RNF-09", "Controles de calidad interna y portabilidad", "Código fuente", "Ejecutar scripts/calidad.sh", "6/6 controles OK: Javadoc, secretos, arquitectura, XSS, tamaño, dependencias", "Análisis estático", "scripts/calidad.sh"),
    ("CP-26", "RF-01 / RNF-02", "Instalación sin contraseñas publicadas", "Datos recién creados desde la semilla", "Listar cuentas sin contraseña; intentar entrar con contraseña vacía y con una cualquiera", "Ambas cuentas sin contraseña; ningún intento entra", "Seguridad", "SeguridadTest.sinContrasenaAsignadaNadieEntra"),
    ("CP-20", "RF-01…RF-11", "Recorrido de la interfaz web (sistema)", "Datos semilla, navegador", "Recorrer las 12 pantallas del manual: sesión, caja, extras, pedido, tablero, clientes, reporte",
     "Cada pantalla responde como indica el manual; sin errores de consola salvo 401/400 esperados", "Sistema (navegador automatizado)", "herramientas/capturar-pantallas.py"),
    ("CP-21", "RNF-10", "Usabilidad con una persona nueva", "Una persona que no conoce el sistema", "Pedirle registrar un latte con avena para llevar, sin ayuda, cronometrando",
     "≤ 3 minutos y sin errores bloqueantes", "Aceptación (con usuario)", "Manual"),
    ("CP-22", "RF-12 / RNF-11", "Respaldo, reversión y restauración", "Paquete instalado", "Registrar un pedido, respaldar.sh, instalar otra versión y registrar otro, revertir a 1.0.0 y restaurar.sh", "Versión 1.0.0 con los datos del respaldo", "Sistema (simulacro)", "02_Gestion_CI_CD/scripts/simulacro-respaldo-y-reversion.sh"),
]

# Resultados reales: id → (resultado, fecha, evidencia). Solo lo que de verdad se ejecutó.
_E = EJECUCION_LOCAL
RESULTADOS = {cp[0]: ("Pasó", _E["fecha"], _E["reporte"]) for cp in CASOS_DE_PRUEBA if cp[7] != "Manual"}
RESULTADOS["CP-18"] = ("Pasó", _E["fecha"], f"{_E['reporte']} (arranque {_E['arranque_ms']} ms; p95 {_E['p95_ms']} ms)")
RESULTADOS["CP-25"] = ("Pasó", _E["fecha"], "02_Gestion_CI_CD/Evidencias_de_Ejecucion/locales/calidad_local.txt")
RESULTADOS["CP-20"] = ("Pasó", _E["fecha"], "01_Documentacion_Tecnica/04_Diseno_de_Software/Prototipos/*.png (12 capturas)")
RESULTADOS["CP-21"] = ("No ejecutado", "✍", "✍ La realiza el estudiante con una persona real")
RESULTADOS["CP-22"] = ("Pasó", _E["fecha"], "02_Gestion_CI_CD/Evidencias_de_Ejecucion/locales/simulacro_respaldo_y_reversion.txt")

# Defectos reales encontrados durante el desarrollo: (id, título, severidad, requisito, detectado en, estado, corrección, prueba posterior)
DEFECTOS = [
    ("DEF-01", "Bajar el umbral de PLATA a 250 rompe la regla de niveles (fallo controlado del pipeline)", "Alta", "RF-05",
     "Prueba LealtadTest.nivelesEnSusLimites (local 16/12/2026; ✍ en GitHub Actions)", "Corregido (revertido)",
     "git revert del cambio; pipeline en verde. Ver Guía de evidencias, pasos 4 y 5.",
     "LealtadTest.nivelesEnSusLimites vuelve a pasar (53/53)"),
    ("DEF-02", "El control de XSS de calidad.sh marcaba 'innerHTML' dentro de un comentario (falso positivo)", "Baja", "RNF-08",
     "Ejecución de scripts/calidad.sh", "Corregido", "Se excluyen líneas de comentario del control.", "calidad.sh 6/6 OK"),
    ("DEF-03", "Mensajes con '?' en lugar de acentos en consolas que no son UTF-8", "Baja", "RNF-09",
     "Prueba del paquete instalado (--cambiar-contrasena)", "Corregido", "Lanzadores con -Dstdout.encoding=UTF-8 (commit 06d8598).", "--cambiar-contrasena en el paquete instalado muestra acentos correctos"),
    ("DEF-04", "El control de dependencias de calidad.sh truncaba el nombre del import y no detectaba bibliotecas externas", "Media", "RNF-09",
     "Revisión del script de calidad", "Corregido", "Se compara la línea completa del import.", "calidad.sh 6/6 OK"),
]

DEFECTOS_CONOCIDOS = [
    ("DC-01", "El pedido no guarda qué empleado lo registró ni lo atendió", "Baja", "Pendiente para 1.1 (auditoría por empleado)"),
    ("DC-02", "Sin integridad referencial entre pedidos y clientes/productos (archivos JSON)", "Media", "Mitigado: el pedido copia precio y descripción; migración a BD planeada (modelo lógico)"),
    ("DC-03", "Servidor HTTP sin TLS", "Media", "Aceptado: solo escucha en 127.0.0.1 por omisión; exponer en LAN exige proxy con HTTPS"),
    ("DC-04", "Un solo proceso: no admite varias cajas escribiendo a la vez desde distintas instancias", "Media", "Aceptado para una sucursal; varias cajas deben usar la misma instancia por navegador"),
    ("DC-05", "El correo al cliente es simulado (archivo de texto), no se envía", "Baja", "Pendiente para 1.2 (proveedor SMTP)"),
]

# Gestión de cambios (ver 02_Gestion_CI_CD/Registro_de_Cambios/Solicitudes_de_Cambio.md)
CAMBIOS = [
    ("SC-01", "Refactorizar el ciclo de vida del pedido con el patrón State", "Reglas de estado duplicadas en 3 lugares", "Dominio y mapeador; sin cambio visible", "Aprobado e integrado", "776189f / merge 52e7ca5"),
    ("SC-02", "Cambiar contraseñas del personal por línea de comandos", "Asignar contraseñas sin editar archivos ni publicarlas", "Aplicación y persistencia de empleados", "Aprobado e integrado", "c2b3132"),
    ("SC-05", "Entregar la semilla sin contraseñas del personal", "La tarea prohíbe publicar contraseñas (riesgo R-02)", "Semilla, autenticación, pruebas, manual y scripts", "Aprobado e integrado", "55482b1"),
    ("SC-07", "Teléfono del cliente opcional al registrarse", "Entrevistas del 16/12/2026: ningún entrevistado daría los tres datos (H-05)", "Fachada (validación), formulario, esquema SQL, manual y pruebas", "Aprobado e integrado", "✍ commit «Teléfono opcional…»"),
    ("SC-06", "Fotos de productos en el menú, página de créditos, banner e infografía", "Facilitar reconocer los productos en caja (RNF-10) y presentar el proyecto", "Interfaz web, servidor de estáticos (lista blanca), manual y documentos", "Aprobado e integrado", "d53e865"),
    ("SC-03", "Pipeline CI/CD con liberación, despliegue y reversión", "Liberar de forma repetible y bloquear defectos", "Repositorio (.github)", "Aprobado e integrado", "7aca856"),
    ("SC-04", "Corregir codificación de la consola en los lanzadores", "DEF-03", "Scripts de instalación", "Aprobado e integrado", "06d8598"),
]

# (id, riesgo, probabilidad, impacto, mitigación, estado, verificación de la mitigación)
RIESGOS = [
    ("R-01", "Pérdida o corrupción de los archivos de datos", "Media", "Alto", "Escritura atómica, respaldo diario con respaldar.sh, restauración probada", "Abierto (mitigado)",
     "PersistenciaTest.escrituraSeguraYArchivoDanado; simulacro de respaldo y restauración (CP-22) OK 16/12/2026"),
    ("R-02", "Contraseñas conocidas o publicadas permiten entrar al sistema", "Alta", "Alto", "Semilla sin contraseñas; aviso al arrancar; asignación con --cambiar-contrasena; hash PBKDF2", "Cerrado",
     "CP-26 (SeguridadTest.sinContrasenaAsignadaNadieEntra) OK; búsqueda en el repositorio sin contraseñas utilizables"),
    ("R-03", "Una liberación con defectos llega a la caja", "Media", "Alto", "Pipeline bloquea si fallan pruebas o calidad; reversión manual probada; SHA-256", "Abierto (mitigado)",
     "Fallo controlado DEF-01 reproducido localmente (53 pruebas, 1 falla); ✍ captura de la ejecución bloqueada en GitHub"),
    ("R-04", "El equipo de caja no tiene Java 17", "Media", "Medio", "Requisito en el Plan de Despliegue; verificación previa java -version", "Abierto",
     "Lista de verificación previa del Plan de Despliegue; pipeline instala desde el ZIP en un equipo limpio con Java 17"),
    ("R-05", "Requisitos validados solo con personas simuladas", "Media", "Medio", "Entrevistas reales con compañeros (guía de entrevista) y prueba CP-21", "Abierto (mitigado)",
     "2 entrevistas reales el 16/12/2026 (Elicitación, Anexo A): 4 requisitos confirmados y cambio SC-07; ✍ falta la prueba de usabilidad CP-21"),
    ("R-06", "Retraso por la carga de otras materias antes del 19/12/2026", "Media", "Medio", "Cronograma con holgura; evidencias de GitHub en los primeros días", "Abierto",
     "✍ Avance del backlog (hoja Backlog, % de puntos terminados)"),
]


def tabla_markdown(encabezados, filas):
    """Construye una tabla Markdown escapando las barras verticales."""
    limpio = lambda v: str(v).replace("|", "\\|").replace("\n", " ")
    salida = ["| " + " | ".join(encabezados) + " |", "|" + "---|" * len(encabezados)]
    salida += ["| " + " | ".join(limpio(c) for c in fila) + " |" for fila in filas]
    return "\n".join(salida)


def tablas():
    """Tablas disponibles para los documentos ({{tabla:nombre}})."""
    return {
        "rf": tabla_markdown(["ID", "Requisito", "Descripción", "Origen", "Prioridad", "Criterio de aceptación", "Estado"],
                             [(r[0], r[1], r[2], r[3], r[4], r[5], "Implementado y verificado") for r in REQUISITOS_FUNCIONALES]),
        "rnf": tabla_markdown(["ID", "Categoría", "Requisito", "Métrica (medible)", "Origen", "Prioridad", "Verificación", "Estado"],
                              [(r[0], r[1], r[2], r[3], r[4], r[5], r[6],
                                "Pendiente de prueba con usuario ✍" if r[0] == "RNF-10" else "Implementado y verificado") for r in REQUISITOS_NO_FUNCIONALES]),
        "trazabilidad": tabla_markdown(["Requisito", "Caso de uso", "Pruebas automatizadas"],
                                       [(r[0], r[6], r[7]) for r in REQUISITOS_FUNCIONALES]),
        "casos_prueba": tabla_markdown(["ID", "Requisito", "Caso", "Tipo", "Resultado", "Fecha"],
                                       [(c[0], c[1], c[2], c[6], RESULTADOS[c[0]][0], RESULTADOS[c[0]][1]) for c in CASOS_DE_PRUEBA]),
        "defectos": tabla_markdown(["ID", "Defecto", "Severidad", "Requisito", "Estado", "Corrección", "Prueba posterior"],
                                   [(d[0], d[1], d[2], d[3], d[5], d[6], d[7]) for d in DEFECTOS]),
        "defectos_conocidos": tabla_markdown(["ID", "Defecto o limitación conocida", "Severidad", "Tratamiento"], DEFECTOS_CONOCIDOS),
        "cambios": tabla_markdown(["ID", "Cambio", "Motivo", "Impacto", "Estado", "Commit"], CAMBIOS),
        "riesgos": tabla_markdown(["ID", "Riesgo", "Probabilidad", "Impacto", "Mitigación", "Estado", "Verificación"], RIESGOS),
    }
