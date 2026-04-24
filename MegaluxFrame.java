import javax.print.Doc;
import javax.print.DocFlavor;
import javax.print.DocPrintJob;
import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import javax.print.SimpleDoc;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.lang.reflect.Method;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class MegaluxFrame extends JFrame {

    private enum EstadoMaquina {
        ESPERA,
        ENTRADA_PATENTE,
        ENTRADA_CLASE,
        ENTRADA_CONFIRMAR,
        SALIDA_PATENTE,
        SALIDA_CONFIRMAR,
        FUNCION_B,
        B5_CONFIRMAR,
        B5_LISTO_BORRAR,
        AUDITORIA_CODIGO,
        AUDITORIA_MENU,
        AUDITORIA_BORRAR_CAJA_CONFIRMAR,
        AUDITORIA_BORRAR_AUTOS_CONFIRMAR,
        AUDITORIA_BORRAR_TICKETS_CONFIRMAR,
        AUDITORIA_TARIFA_CLASE,
        AUDITORIA_TARIFA_PASO,
        AUDITORIA_CODIGO_NUEVO,
        AUDITORIA_FECHA,
        AUDITORIA_HORA,
        AUDITORIA_ANIO
    }

    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private JLabel visor;
    private JTextArea ticketArea;
    private JTable tabla;
    private DefaultTableModel modelo;

    private EstadoMaquina estado = EstadoMaquina.ESPERA;

    private String bufferPatente = "";
    private String bufferClase = "";
    private Ticket ticketPendienteSalida;

    private ExcelService excel;
    private ConfigService config;

    private Tarifa[] tarifas = new Tarifa[10];

    private String codigoAuditoria = "12345678";
    private int offsetMinutos = 0;

    private double cajaParcialActual = 0;

    private int claseTarifaEditando = 0;
    private int pasoTarifa = 0;
    private String bufferProgramacion = "";

    private String bufferAuditoria = "";
    private String bufferFecha = "";
    private String bufferHora = "";
    private String bufferAnio = "";
    private String bufferNuevoCodigo = "";

    public MegaluxFrame() {
        try {
            excel = new ExcelService();
            config = new ConfigService();
            codigoAuditoria = "12345678";
            config.setCodigoAuditoria(codigoAuditoria);
            config.guardar();
            offsetMinutos = config.getOffsetMinutos();
            cargarTarifasDesdeConfig();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error cargando configuración: " + e.getMessage());
            System.exit(1);
        }

        setTitle("MEGALUX");
        setSize(980, 760);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        setLayout(null);
        getContentPane().setBackground(new Color(217, 221, 228));

        construirUI();
        mostrarTresRayas();

        if (ticketArea != null) {
            ticketArea.setText("Sin ticket.");
        }

        cargarTabla();
    }

    private void cargarTarifasDesdeConfig() {
        for (int i = 0; i < tarifas.length; i++) {
            tarifas[i] = config.getTarifa(i);
        }
    }

    private LocalDateTime ahoraSistema() {
        return LocalDateTime.now().plusMinutes(offsetMinutos);
    }

    private void mostrarTresRayas() {
        if (visor != null) {
            visor.setText("---");
        }
    }

    private String formatoTicket(int id) {
        return String.format("%06d", id);
    }

    private void construirUI() {
        JPanel cont = new JPanel(null);
        cont.setBackground(new Color(77, 91, 120));
        cont.setBounds(20, 20, 930, 680);
        add(cont);

        JLabel titulo = new JLabel("MEGALUX");
        titulo.setForeground(new Color(255, 90, 79));
        titulo.setFont(new Font("Arial", Font.BOLD, 26));
        titulo.setBounds(20, 12, 200, 30);
        cont.add(titulo);

        JLabel subtitulo = new JLabel("Sistema para controlar Playa de Estacionamiento");
        subtitulo.setForeground(Color.WHITE);
        subtitulo.setFont(new Font("Arial", Font.BOLD, 12));
        subtitulo.setBounds(20, 45, 350, 20);
        cont.add(subtitulo);

        JPanel panel = new JPanel(null);
        panel.setBackground(new Color(216, 220, 227));
        panel.setBounds(20, 85, 890, 430);
        cont.add(panel);

        visor = new JLabel();
        visor.setOpaque(true);
        visor.setBackground(Color.BLACK);
        visor.setForeground(new Color(255, 70, 70));
        visor.setFont(new Font("Monospaced", Font.BOLD, 38));
        visor.setHorizontalAlignment(SwingConstants.CENTER);
        visor.setVerticalAlignment(SwingConstants.CENTER);
        visor.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 80), 4));
        visor.setBounds(30, 20, 250, 90);
        panel.add(visor);

        ticketArea = new JTextArea();
        ticketArea.setEditable(false);
        ticketArea.setFont(new Font("Courier New", Font.PLAIN, 15));
        JScrollPane spTicket = new JScrollPane(ticketArea);
        spTicket.setBounds(30, 130, 300, 240);
        panel.add(spTicket);

        JPanel teclado = new JPanel(new GridLayout(4, 4, 8, 8));
        teclado.setBackground(new Color(216, 220, 227));
        teclado.setBounds(470, 20, 240, 250);
        panel.add(teclado);

        agregarTecla(teclado, "1", new Color(240, 240, 240), Color.BLUE);
        agregarTecla(teclado, "2", new Color(240, 240, 240), Color.BLUE);
        agregarTecla(teclado, "3", new Color(240, 240, 240), Color.BLUE);
        agregarTecla(teclado, "A", new Color(220, 60, 60), Color.WHITE);

        agregarTecla(teclado, "4", new Color(240, 240, 240), Color.BLUE);
        agregarTecla(teclado, "5", new Color(240, 240, 240), Color.BLUE);
        agregarTecla(teclado, "6", new Color(240, 240, 240), Color.BLUE);
        agregarTecla(teclado, "B", new Color(220, 60, 60), Color.WHITE);

        agregarTecla(teclado, "7", new Color(240, 240, 240), Color.BLUE);
        agregarTecla(teclado, "8", new Color(240, 240, 240), Color.BLUE);
        agregarTecla(teclado, "9", new Color(240, 240, 240), Color.BLUE);
        agregarTecla(teclado, "C", new Color(220, 60, 60), Color.WHITE);

        agregarTecla(teclado, "*", new Color(240, 240, 240), Color.BLUE);
        agregarTecla(teclado, "0", new Color(240, 240, 240), Color.BLUE);
        agregarTecla(teclado, "#", new Color(240, 240, 240), Color.BLUE);
        agregarTecla(teclado, "D", new Color(220, 60, 60), Color.WHITE);

        JButton btnAbrir = crearBoton("ABRIR ARCHIVO", new Color(21, 148, 71));
        btnAbrir.setBounds(740, 40, 120, 48);
        btnAbrir.addActionListener(e -> abrirArchivo());
        panel.add(btnAbrir);

        modelo = new DefaultTableModel(
                new Object[]{"ID", "Patente", "Clase", "Ingreso", "Salida", "Minutos", "Total", "Estado", "Mov"},
                0
        ) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabla = new JTable(modelo);
        JScrollPane spTabla = new JScrollPane(tabla);
        spTabla.setBounds(20, 535, 890, 120);
        cont.add(spTabla);
    }

    private void agregarTecla(JPanel panel, String texto, Color fondo, Color letra) {
        JButton b = new JButton(texto);
        b.setBackground(fondo);
        b.setForeground(letra);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFont(new Font("Arial", Font.BOLD, 22));
        b.addActionListener(e -> procesarTecla(texto));
        panel.add(b);
    }

    private JButton crearBoton(String texto, Color color) {
        JButton b = new JButton(texto);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        return b;
    }

    private void cargarTabla() {
        try {
            if (modelo != null && excel != null) {
                modelo.setRowCount(0);
                List<Ticket> lista = excel.leerTodos();
                for (Ticket t : lista) {
                    modelo.addRow(new Object[]{
                            t.getId(),
                            t.getPatente(),
                            t.getClaseTarifa(),
                            t.getIngreso(),
                            t.getSalida(),
                            t.getMinutos(),
                            t.getTotal(),
                            t.getEstado(),
                            t.getMovimiento()
                    });
                }
            }
        } catch (Exception e) {
            System.err.println("Error tabla: " + e.getMessage());
        }
    }

    private void abrirArchivo() {
        try {
            Desktop.getDesktop().open(new java.io.File("estacionamiento.xlsx"));
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "No se pudo abrir el Excel");
        }
    }

    private void procesarTecla(String tecla) {
        if ("C".equals(tecla)) {
            cancelarOperacion();
            return;
        }

        if ("#".equals(tecla)) {
            if (estado == EstadoMaquina.SALIDA_CONFIRMAR) {
                ticketPendienteSalida = null;
                estado = EstadoMaquina.ESPERA;
                mostrarTresRayas();
                return;
            }
        }

        if (estado == EstadoMaquina.ESPERA) {
            procesarDesdeEspera(tecla);
            return;
        }

        if (estado == EstadoMaquina.ENTRADA_PATENTE) {
            procesarEntradaPatente(tecla);
            return;
        }

        if (estado == EstadoMaquina.ENTRADA_CLASE) {
            procesarEntradaClase(tecla);
            return;
        }

        if (estado == EstadoMaquina.ENTRADA_CONFIRMAR) {
            procesarEntradaConfirmacion(tecla);
            return;
        }

        if (estado == EstadoMaquina.SALIDA_PATENTE) {
            procesarSalidaPatente(tecla);
            return;
        }

        if (estado == EstadoMaquina.SALIDA_CONFIRMAR) {
            procesarSalidaConfirmacion(tecla);
            return;
        }

        if (estado == EstadoMaquina.FUNCION_B) {
            procesarFuncionB(tecla);
            return;
        }

        if (estado == EstadoMaquina.B5_CONFIRMAR) {
            procesarB5Confirmar(tecla);
            return;
        }

        if (estado == EstadoMaquina.B5_LISTO_BORRAR) {
            procesarB5Borrar(tecla);
            return;
        }

        if (estado == EstadoMaquina.AUDITORIA_CODIGO) {
            procesarAuditoriaCodigo(tecla);
            return;
        }

        if (estado == EstadoMaquina.AUDITORIA_MENU) {
            procesarAuditoriaMenu(tecla);
            return;
        }

        if (estado == EstadoMaquina.AUDITORIA_BORRAR_CAJA_CONFIRMAR) {
            procesarAuditoriaBorrarCaja(tecla);
            return;
        }

        if (estado == EstadoMaquina.AUDITORIA_BORRAR_AUTOS_CONFIRMAR) {
            procesarAuditoriaBorrarAutos(tecla);
            return;
        }

        if (estado == EstadoMaquina.AUDITORIA_BORRAR_TICKETS_CONFIRMAR) {
            procesarAuditoriaBorrarTickets(tecla);
            return;
        }

        if (estado == EstadoMaquina.AUDITORIA_TARIFA_CLASE) {
            procesarAuditoriaTarifaClase(tecla);
            return;
        }

        if (estado == EstadoMaquina.AUDITORIA_TARIFA_PASO) {
            procesarAuditoriaTarifaPaso(tecla);
            return;
        }

        if (estado == EstadoMaquina.AUDITORIA_CODIGO_NUEVO) {
            procesarAuditoriaCodigoNuevo(tecla);
            return;
        }

        if (estado == EstadoMaquina.AUDITORIA_FECHA) {
            procesarAuditoriaFecha(tecla);
            return;
        }

        if (estado == EstadoMaquina.AUDITORIA_HORA) {
            procesarAuditoriaHora(tecla);
            return;
        }

        if (estado == EstadoMaquina.AUDITORIA_ANIO) {
            procesarAuditoriaAnio(tecla);
        }
    }

    private void procesarDesdeEspera(String tecla) {
        if ("0".equals(tecla)) {
            estado = EstadoMaquina.ENTRADA_PATENTE;
            bufferPatente = "";
            visor.setText("0");
            return;
        }

        if ("1".equals(tecla)) {
            estado = EstadoMaquina.SALIDA_PATENTE;
            bufferPatente = "";
            visor.setText("1");
            return;
        }

        if ("B".equals(tecla)) {
            estado = EstadoMaquina.FUNCION_B;
            visor.setText("B-");
            return;
        }

        if ("A".equals(tecla)) {
            estado = EstadoMaquina.AUDITORIA_CODIGO;
            bufferAuditoria = "";
            visor.setText("PASS");
        }
    }

    private void procesarEntradaPatente(String tecla) {
        if (!tecla.matches("\\d")) {
            return;
        }

        if (bufferPatente.length() < 3) {
            bufferPatente += tecla;
            visor.setText("0" + bufferPatente);
        }

        if (bufferPatente.length() == 3) {
            estado = EstadoMaquina.ENTRADA_CLASE;
            visor.setText("CLASE");
        }
    }

    private void procesarEntradaClase(String tecla) {
        if (!tecla.matches("\\d")) {
            if ("B".equals(tecla)) {
                visor.setText("ADEL");
            }
            return;
        }

        bufferClase = tecla;
        estado = EstadoMaquina.ENTRADA_CONFIRMAR;
        visor.setText("ENTRA");
    }

    private void procesarEntradaConfirmacion(String tecla) {
        if ("D".equals(tecla)) {
            registrarEntrada(false);
        } else if ("B".equals(tecla)) {
            registrarEntrada(true);
        }
    }

    private void registrarEntrada(boolean conB) {
        try {
            Ticket entrada = new Ticket();
            entrada.setId(excel.siguienteId());

            int clase = Integer.parseInt(bufferClase);
            int repetidosAbiertos = excel.cantidadAbiertosPorPatente(bufferPatente);
            String patenteTicket = repetidosAbiertos <= 0
                    ? bufferPatente
                    : (repetidosAbiertos + 1) + "-" + bufferPatente;

            entrada.setPatente(patenteTicket);
            entrada.setClaseTarifa(clase);

            LocalDateTime ahora = ahoraSistema();
            entrada.setIngreso(ahora.format(formatter));
            entrada.setSalida("");
            entrada.setIngresoIso(ahora.toString());
            entrada.setMinutos(0);

            Tarifa tarifa = tarifas[clase];
            double costoInicial = tarifa != null ? tarifa.getPrecioHora() : 0;
            entrada.setTotal(costoInicial);
            entrada.setEstado("ABIERTO");
            entrada.setMovimiento("ENTRADA");
            entrada.setAdelantado(conB);

            excel.guardar(entrada);
            excel.enviarAGoogleSheets(entrada);

            String nroTicket = formatoTicket(entrada.getId());
            String texto =
                    "******** Garage ********\n" +
                    "******** EBEN EZER ********\n" +
                    "******** FTA SARMIENTO 1812 ********\n" +
                    "******** C.A.B.A ********\n" +
                    "TICKET: " + nroTicket + "\n" +
                    "ENTRADA REGISTRADA\n" +
                    "PATENTE: " + entrada.getPatente() + "\n" +
                    "CLASE: " + entrada.getClaseTarifa() + "\n" +
                    "INGRESO: " + entrada.getIngreso() + "\n" +
                    "************************";

            imprimirEnTicket(texto);
            cancelarOperacion();
            cargarTabla();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al registrar entrada: " + e.getMessage());
        }
    }

    private void calcularSalidaEnVisor() {
        try {
            if (ticketPendienteSalida == null) {
                visor.setText("ERROR");
                return;
            }
    
            // Obtener fechas
            LocalDateTime ingreso = LocalDateTime.parse(
                    ticketPendienteSalida.getIngreso(),
                    formatter
            );
    
            LocalDateTime salida = ahoraSistema();
    
            // Calcular minutos
            long minutos = Duration.between(ingreso, salida).toMinutes();
    
            // 🔥 mínimo 1 minuto
            if (minutos < 1) {
                minutos = 1;
            }
    
            int clase = ticketPendienteSalida.getClaseTarifa();
            Tarifa tarifa = tarifas[clase];
    
            // 🔥 cálculo de monto (mínimo 1 hora)
            double total = calcularMonto(minutos, tarifa);
    
            // Setear datos en el ticket
            ticketPendienteSalida.setSalida(salida.format(formatter));
            ticketPendienteSalida.setMinutos((int) minutos);
            ticketPendienteSalida.setTotal(total);
            ticketPendienteSalida.setEstado("CERRADO");
            ticketPendienteSalida.setMovimiento("SALIDA");
    
            // Mostrar en visor
            visor.setText(String.format("%.0f", total));
    
        } catch (Exception e) {
            e.printStackTrace();
            visor.setText("ERROR");
        }
    }

    private double calcularMonto(long minutos, Tarifa tarifa) {
        if (tarifa == null) {
            return 0;
        }
    
        // Siempre cobrar mínimo 1 hora
        if (minutos <= 60) {
            return tarifa.getPrecioHora();
        }
    
        // Si supera 24 horas
        if (minutos >= 1440) {
            return tarifa.getPrecioEstadia24();
        }
    
        // Si llega a 12 horas / estadía
        if (minutos >= 720) {
            return tarifa.getPrecioEstadia();
        }
    
        // Después de la primera hora, cobra por hora redondeando hacia arriba
        int horas = (int) Math.ceil(minutos / 60.0);
        return horas * tarifa.getPrecioHora();
    }
    private void confirmarSalida() {
        try {
            if (ticketPendienteSalida == null) {
                visor.setText("ERROR");
                return;
            }

            Ticket salida = new Ticket();
            salida.setId(ticketPendienteSalida.getId());
            salida.setPatente(ticketPendienteSalida.getPatente());
            salida.setClaseTarifa(ticketPendienteSalida.getClaseTarifa());
            salida.setIngreso(ticketPendienteSalida.getIngreso());
            salida.setSalida(ticketPendienteSalida.getSalida());
            salida.setIngresoIso(ticketPendienteSalida.getIngresoIso());
            salida.setMinutos(ticketPendienteSalida.getMinutos());
            salida.setTotal(ticketPendienteSalida.getTotal());
            salida.setEstado("CERRADO");
            salida.setMovimiento("SALIDA");
            salida.setAdelantado(ticketPendienteSalida.isAdelantado());

            excel.guardar(salida);
            excel.enviarAGoogleSheets(salida);

            String nroTicket = formatoTicket(salida.getId());
            String texto =
                    "******** Garage ********\n" +
                    "******** EBEN EZER ********\n" +
                    "******** FTA SARMIENTO 1812 ********\n" +
                    "******** C.A.B.A ********\n" +
                    "TICKET: " + nroTicket + "\n" +
                    "SALIDA REGISTRADA\n" +
                    "PATENTE: " + salida.getPatente() + "\n" +
                    "CLASE: " + salida.getClaseTarifa() + "\n" +
                    "INGRESO: " + salida.getIngreso() + "\n" +
                    "SALIDA: " + salida.getSalida() + "\n" +
                    "MINUTOS: " + salida.getMinutos() + "\n" +
                    "COSTO: $" + String.format("%.2f", salida.getTotal()) + "\n" +
                    "************************";

            imprimirEnTicket(texto);
            cancelarOperacion();
            cargarTabla();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error al registrar salida: " + e.getMessage());
            visor.setText("ERROR");
        }
    }

    private void guardarSalidaEnExcelSiExiste() {
        if (excel == null || ticketPendienteSalida == null) {
            return;
        }

        String[] posiblesMetodos = {
                "actualizarSalida",
                "registrarSalida",
                "cerrarTicket",
                "guardarSalida",
                "actualizarTicketSalida"
        };

        for (String nombreMetodo : posiblesMetodos) {
            try {
                Method m = excel.getClass().getMethod(nombreMetodo, Ticket.class);
                m.invoke(excel, ticketPendienteSalida);
                System.out.println("Salida guardada en Excel con método: " + nombreMetodo);
                return;
            } catch (NoSuchMethodException e) {
                // seguimos probando otros nombres
            } catch (Exception e) {
                e.printStackTrace();
                return;
            }
        }

        System.out.println("No se encontró un método en ExcelService para guardar la salida. El ticket igual se imprime con costo.");
    }

    private void procesarSalidaPatente(String tecla) {
        if (!tecla.matches("\\d")) {
            return;
        }

        if (bufferPatente.length() < 3) {
            bufferPatente += tecla;
            visor.setText("1" + bufferPatente);
        }

        if (bufferPatente.length() == 3) {
            try {
                ticketPendienteSalida = excel.buscarUltimoAbierto(bufferPatente);
                if (ticketPendienteSalida == null) {
                    visor.setText("NO SALE");
                    estado = EstadoMaquina.ESPERA;
                    return;
                }

                estado = EstadoMaquina.SALIDA_CONFIRMAR;
                visor.setText("SALE");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error buscando ticket: " + e.getMessage());
                cancelarOperacion();
            }
        }
    }

    private void procesarSalidaConfirmacion(String tecla) {
        if ("D".equals(tecla)) {
            if ("SALE".equals(visor.getText())) {
                calcularSalidaEnVisor();
            } else {
                confirmarSalida();
            }
        }
    }

    private void procesarFuncionB(String tecla) {
        try {
            if ("0".equals(tecla)) {
                double totalCaja = excel.totalCaja();
                String porClase = excel.totalesPorClase();

                visor.setText("CAJA");
                imprimirEnTicket(
                        "******** MEGALUX ********\n" +
                        "CAJA Y TOTALES\n" +
                        "TOTAL CAJA: " + String.format("%.2f", totalCaja) + "\n\n" +
                        porClase +
                        "************************"
                );
                estado = EstadoMaquina.ESPERA;
                return;
            }

            if ("1".equals(tecla)) {
                int cantidad = excel.cantidadAutosEnPlaya();
                visor.setText(String.valueOf(cantidad));
                imprimirEnTicket(
                        "******** MEGALUX ********\n" +
                        "AUTOS EN PLAYA\n" +
                        "CANTIDAD: " + cantidad + "\n" +
                        "************************"
                );
                estado = EstadoMaquina.ESPERA;
                return;
            }

            if ("2".equals(tecla)) {
                String hora = ahoraSistema().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                visor.setText(hora);
                imprimirEnTicket(
                        "******** MEGALUX ********\n" +
                        "HORA ACTUAL\n" +
                        hora + "\n" +
                        "************************"
                );
                estado = EstadoMaquina.ESPERA;
                return;
            }

            if ("3".equals(tecla)) {
                List<Ticket> abiertos = excel.autosEnPlaya();

                StringBuilder sb = new StringBuilder();
                sb.append("******** MEGALUX ********\n");
                sb.append("AUTOS EN PLAYA\n");

                for (Ticket t : abiertos) {
                    sb.append("PAT: ").append(t.getPatente())
                      .append("  CL: ").append(t.getClaseTarifa())
                      .append("  ING: ").append(t.getIngreso())
                      .append("\n");
                }

                if (abiertos.isEmpty()) {
                    sb.append("SIN AUTOS EN PLAYA\n");
                }

                sb.append("************************");
                visor.setText("LIST");
                imprimirEnTicket(sb.toString());
                estado = EstadoMaquina.ESPERA;
                return;
            }

            if ("4".equals(tecla)) {
                List<Ticket> lista = excel.entradasYSalidas();
            
                StringBuilder sb = new StringBuilder();
                double[] totalPorClase = new double[10];
                int[] ticketsPorClase = new int[10];
                int totalTickets = 0;
                double totalCaja = 0;
            
                sb.append("******** GARAGE ********\n");
                sb.append("****** EBEN EZER *******\n");
                sb.append("ENTRADAS Y SALIDAS\n\n");
            
                if (lista.isEmpty()) {
                    sb.append("SIN MOVIMIENTOS\n");
                }
            
                for (Ticket t : lista) {
                    sb.append(t.getMovimiento())
                      .append(" T:").append(formatoTicket(t.getId()))
                      .append(" CL:").append(t.getClaseTarifa())
                      .append(" PAT:").append(t.getPatente())
                      .append(" $").append(String.format("%.2f", t.getTotal()))
                      .append("\n");
            
                    sb.append("E: ").append(t.getIngreso()).append("\n");
            
                    if (t.getSalida() != null && !t.getSalida().trim().isEmpty()) {
                        sb.append("S: ").append(t.getSalida()).append("\n");
                    }
            
                    sb.append("------------------------\n");
            
                    if ("SALIDA".equalsIgnoreCase(t.getMovimiento())) {
                        int clase = t.getClaseTarifa();
                        if (clase >= 0 && clase <= 9) {
                            ticketsPorClase[clase]++;
                            totalPorClase[clase] += t.getTotal();
                        }
                        totalTickets++;
                        totalCaja += t.getTotal();
                    }
                }
            
                sb.append("\n");
            
                for (int i = 0; i <= 9; i++) {
                    if (ticketsPorClase[i] > 0) {
                        sb.append("* CLASE ").append(i).append(" *\n");
                        sb.append("TICKETS: ").append(ticketsPorClase[i]).append("\n");
                        sb.append("TOTAL: $").append(String.format("%.2f", totalPorClase[i])).append("\n\n");
                    }
                }
            
                sb.append("TICK. COBRADOS: ").append(totalTickets).append("\n");
                sb.append("CAJA TOTAL: $").append(String.format("%.2f", totalCaja)).append("\n");
                sb.append("************************");
            
                visor.setText("B4");
                imprimirEnTicket(sb.toString());
                estado = EstadoMaquina.ESPERA;
                return;
            }

            if ("5".equals(tecla)) {
                cajaParcialActual = excel.totalCaja();
                visor.setText(String.format("%.2f", cajaParcialActual));
                imprimirEnTicket(
                        "******** MEGALUX ********\n" +
                        "CAJA PARCIAL\n" +
                        "TOTAL: " + String.format("%.2f", cajaParcialActual) + "\n\n" +
                        "D = IMPRIMIR\n" +
                        "C = NO BORRA\n" +
                        "************************"
                );
                estado = EstadoMaquina.B5_CONFIRMAR;
                return;
            }

            visor.setText("B?");
            estado = EstadoMaquina.ESPERA;

        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Error ejecutando función B: " + e.getMessage());
            cancelarOperacion();
        }
    }

    private void procesarB5Confirmar(String tecla) {
        if ("C".equals(tecla)) {
            estado = EstadoMaquina.ESPERA;
            mostrarTresRayas();
            return;
        }

        if ("D".equals(tecla)) {
            imprimirEnTicket(
                    "******** MEGALUX ********\n" +
                    "CAJA PARCIAL IMPRESA\n" +
                    "TOTAL: " + String.format("%.2f", cajaParcialActual) + "\n\n" +
                    "C = NO BORRA\n" +
                    "D = BORRA\n" +
                    "************************"
            );
            visor.setText("BORRA");
            estado = EstadoMaquina.B5_LISTO_BORRAR;
        }
    }

    private void procesarB5Borrar(String tecla) {
        if ("C".equals(tecla)) {
            estado = EstadoMaquina.ESPERA;
            mostrarTresRayas();
            return;
        }

        if ("D".equals(tecla)) {
            try {
                excel.borrarCajaParcial();
                imprimirEnTicket(
                        "******** MEGALUX ********\n" +
                        "CAJA PARCIAL BORRADA\n" +
                        "************************"
                );
                estado = EstadoMaquina.ESPERA;
                mostrarTresRayas();
                cargarTabla();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error borrando caja parcial: " + e.getMessage());
                cancelarOperacion();
            }
        }
    }

    private void procesarAuditoriaCodigo(String tecla) {
        if ("C".equals(tecla)) {
            cancelarOperacion();
            return;
        }

        if (!tecla.matches("\\d")) {
            return;
        }

        if (bufferAuditoria.length() < 8) {
            bufferAuditoria += tecla;
            visor.setText("PASS");
        }

        if (bufferAuditoria.length() == 8) {
            if (codigoAuditoria.equals(bufferAuditoria)) {
                estado = EstadoMaquina.AUDITORIA_MENU;
                visor.setText("A-");
            } else {
                visor.setText("ERR");
                cancelarOperacion();
            }
        }
    }

    private void procesarAuditoriaMenu(String tecla) {
        if ("C".equals(tecla)) {
            cancelarOperacion();
            return;
        }

        if ("0".equals(tecla)) {
            estado = EstadoMaquina.AUDITORIA_BORRAR_AUTOS_CONFIRMAR;
            visor.setText("BORRO");
            return;
        }

        if ("1".equals(tecla)) {
            estado = EstadoMaquina.AUDITORIA_TARIFA_CLASE;
            visor.setText("CL-0");
            claseTarifaEditando = 0;
            return;
        }

        if ("2".equals(tecla)) {
            estado = EstadoMaquina.AUDITORIA_BORRAR_CAJA_CONFIRMAR;
            visor.setText("BORRO");
            return;
        }

        if ("5".equals(tecla)) {
            try {
                List<Ticket> lista = excel.entradasYSalidas();
                StringBuilder sb = new StringBuilder();
                sb.append("******** MEGALUX ********\n");
                sb.append("LISTADO ENTRADA/SALIDA\n");
                for (Ticket t : lista) {
                    sb.append(t.getMovimiento())
                      .append(" PAT: ").append(t.getPatente())
                      .append(" CL: ").append(t.getClaseTarifa())
                      .append(" TOT: ").append(String.format("%.2f", t.getTotal()))
                      .append("\n");
                }
                if (lista.isEmpty()) {
                    sb.append("SIN MOVIMIENTOS\n");
                }
                sb.append("************************");
                imprimirEnTicket(sb.toString());
                visor.setText("A-5");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error listando movimientos: " + e.getMessage());
            }
            estado = EstadoMaquina.ESPERA;
            return;
        }

        if ("6".equals(tecla)) {
            estado = EstadoMaquina.AUDITORIA_BORRAR_TICKETS_CONFIRMAR;
            visor.setText("BORRO");
            return;
        }

        if ("7".equals(tecla)) {
            estado = EstadoMaquina.AUDITORIA_CODIGO_NUEVO;
            bufferNuevoCodigo = "";
            visor.setText("CODE");
            return;
        }

        if ("8".equals(tecla)) {
            estado = EstadoMaquina.AUDITORIA_FECHA;
            bufferFecha = "";
            visor.setText("FECHA");
        }
    }

    private void procesarAuditoriaBorrarCaja(String tecla) {
        if ("C".equals(tecla)) {
            cancelarOperacion();
            return;
        }

        if ("D".equals(tecla)) {
            try {
                excel.borrarCajaParcial();
                imprimirEnTicket(
                        "******** MEGALUX ********\n" +
                        "BORRADO DE CAJA\n" +
                        "REALIZADO\n" +
                        "************************"
                );
                visor.setText("A-");
                estado = EstadoMaquina.ESPERA;
                mostrarTresRayas();
                cargarTabla();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error borrando caja: " + e.getMessage());
                cancelarOperacion();
            }
        }
    }

    private void procesarAuditoriaBorrarAutos(String tecla) {
        if ("C".equals(tecla)) {
            cancelarOperacion();
            return;
        }

        if ("D".equals(tecla)) {
            try {
                excel.borrarAutosEnPlaya();
                imprimirEnTicket(
                        "******** MEGALUX ********\n" +
                        "AUTOS EN PLAYA BORRADOS\n" +
                        "************************"
                );
                estado = EstadoMaquina.ESPERA;
                mostrarTresRayas();
                cargarTabla();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error borrando autos en playa: " + e.getMessage());
                cancelarOperacion();
            }
        }
    }


    private void procesarAuditoriaBorrarTickets(String tecla) {
        if ("C".equals(tecla)) {
            cancelarOperacion();
            return;
        }

        if ("D".equals(tecla)) {
            try {
                excel.borrarTickets();
                imprimirEnTicket(
                        "******** Garage ********\n" +
                        "******** EBEN EZER ********\n" +
                        "BORRADO DE TICKETS\n" +
                        "REALIZADO\n" +
                        "************************"
                );
                estado = EstadoMaquina.ESPERA;
                mostrarTresRayas();
                cargarTabla();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error borrando tickets: " + e.getMessage());
                cancelarOperacion();
            }
        }
    }

    private void procesarAuditoriaTarifaClase(String tecla) {
        if ("C".equals(tecla)) {
            cancelarOperacion();
            return;
        }

        if ("D".equals(tecla)) {
            claseTarifaEditando++;
            if (claseTarifaEditando > 9) {
                claseTarifaEditando = 0;
            }
            visor.setText("CL-" + claseTarifaEditando);
            return;
        }

        if ("B".equals(tecla)) {
            Tarifa t = tarifas[claseTarifaEditando];

            imprimirEnTicket(
                    "******** MEGALUX ********\n" +
                    "TARIFA ACTUAL\n" +
                    "CLASE: " + claseTarifaEditando + "\n" +
                    "TOLER: " + t.getToleranciaMinutos() + "\n" +
                    "TIME : " + t.getTiempoEstadiaCompleta() + "\n" +
                    "CANT : " + t.getCantidadHorasParaEstadia() + "\n" +
                    "P.HORA: " + t.getPrecioHora() + "\n" +
                    "P.30M : " + t.getPrecioMediaHora() + "\n" +
                    "ESTAD : " + t.getPrecioEstadia() + "\n" +
                    "24HS  : " + t.getPrecioEstadia24() + "\n" +
                    "\n# = EDITAR\n" +
                    "D = SIGUIENTE CLASE\n" +
                    "C = SALIR\n" +
                    "************************"
            );

            visor.setText("VER");
            return;
        }

        if ("#".equals(tecla)) {
            visor.setText("TOLER");
            pasoTarifa = 1;
            bufferProgramacion = "";
            estado = EstadoMaquina.AUDITORIA_TARIFA_PASO;
            return;
        }

        if ("A".equals(tecla)) {
            cancelarOperacion();
        }
    }

    private void procesarAuditoriaTarifaPaso(String tecla) {
        if ("C".equals(tecla)) {
            visor.setText("A-");
            estado = EstadoMaquina.AUDITORIA_MENU;
            return;
        }

        if (!tecla.matches("\\d")) {
            return;
        }

        bufferProgramacion += tecla;

        if (pasoTarifa == 1 && bufferProgramacion.length() == 2) {
            tarifas[claseTarifaEditando].setToleranciaMinutos(Integer.parseInt(bufferProgramacion));
            bufferProgramacion = "";
            pasoTarifa = 2;
            visor.setText("TIME");
            return;
        }

        if (pasoTarifa == 2 && bufferProgramacion.length() == 4) {
            tarifas[claseTarifaEditando].setTiempoEstadiaCompleta(Integer.parseInt(bufferProgramacion));
            bufferProgramacion = "";
            pasoTarifa = 3;
            visor.setText("CANT");
            return;
        }

        if (pasoTarifa == 3 && bufferProgramacion.length() == 4) {
            tarifas[claseTarifaEditando].setCantidadHorasParaEstadia(Integer.parseInt(bufferProgramacion) / 100);
            bufferProgramacion = "";
            pasoTarifa = 4;
            visor.setText("PESOS1");
            return;
        }

        if (pasoTarifa == 4 && bufferProgramacion.length() == 4) {
            tarifas[claseTarifaEditando].setPrecioHora(Integer.parseInt(bufferProgramacion) / 100.0);
            bufferProgramacion = "";
            pasoTarifa = 5;
            visor.setText("PESOS2");
            return;
        }

        if (pasoTarifa == 5 && bufferProgramacion.length() == 4) {
            tarifas[claseTarifaEditando].setPrecioMediaHora(Integer.parseInt(bufferProgramacion) / 100.0);
            bufferProgramacion = "";
            pasoTarifa = 6;
            visor.setText("ESTAD");
            return;
        }

        if (pasoTarifa == 6 && bufferProgramacion.length() == 4) {
            tarifas[claseTarifaEditando].setPrecioEstadia(Integer.parseInt(bufferProgramacion) / 100.0);
            bufferProgramacion = "";
            pasoTarifa = 7;
            visor.setText("24 H");
            return;
        }

        if (pasoTarifa == 7 && bufferProgramacion.length() == 4) {
            tarifas[claseTarifaEditando].setPrecioEstadia24(Integer.parseInt(bufferProgramacion) / 100.0);

            try {
                config.setTarifa(tarifas[claseTarifaEditando]);
                config.guardar();
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error guardando tarifa: " + e.getMessage());
            }

            imprimirEnTicket(
                    "******** MEGALUX ********\n" +
                    "TARIFA PROGRAMADA\n" +
                    "CLASE: " + claseTarifaEditando + "\n" +
                    "TOLER: " + tarifas[claseTarifaEditando].getToleranciaMinutos() + "\n" +
                    "P.HORA: " + tarifas[claseTarifaEditando].getPrecioHora() + "\n" +
                    "P.30M: " + tarifas[claseTarifaEditando].getPrecioMediaHora() + "\n" +
                    "ESTAD: " + tarifas[claseTarifaEditando].getPrecioEstadia() + "\n" +
                    "24HS : " + tarifas[claseTarifaEditando].getPrecioEstadia24() + "\n" +
                    "************************"
            );

            estado = EstadoMaquina.AUDITORIA_TARIFA_CLASE;
            visor.setText("CL-" + claseTarifaEditando);
            bufferProgramacion = "";
            pasoTarifa = 0;
        }
    }

    private void procesarAuditoriaCodigoNuevo(String tecla) {
        if ("C".equals(tecla)) {
            if (bufferNuevoCodigo.length() == 8) {
                try {
                    codigoAuditoria = bufferNuevoCodigo;
                    config.setCodigoAuditoria(codigoAuditoria);
                    config.guardar();

                    imprimirEnTicket(
                            "******** MEGALUX ********\n" +
                            "CODIGO ACTUALIZADO\n" +
                            "NUEVO: " + codigoAuditoria + "\n" +
                            "************************"
                    );
                } catch (IOException e) {
                    JOptionPane.showMessageDialog(this, "Error guardando código: " + e.getMessage());
                }
            }
            cancelarOperacion();
            return;
        }

        if (!tecla.matches("\\d")) {
            return;
        }

        if (bufferNuevoCodigo.length() < 8) {
            bufferNuevoCodigo += tecla;
            if (bufferNuevoCodigo.length() <= 4) {
                visor.setText(bufferNuevoCodigo);
            } else {
                visor.setText(bufferNuevoCodigo.substring(4));
            }
        }
    }

    private void procesarAuditoriaFecha(String tecla) {
        if ("C".equals(tecla)) {
            cancelarOperacion();
            return;
        }

        if (!tecla.matches("\\d")) {
            return;
        }

        bufferFecha += tecla;
        if (bufferFecha.length() == 4) {
            visor.setText("HORA");
            estado = EstadoMaquina.AUDITORIA_HORA;
        }
    }

    private void procesarAuditoriaHora(String tecla) {
        if ("C".equals(tecla)) {
            cancelarOperacion();
            return;
        }

        if (!tecla.matches("\\d")) {
            return;
        }

        bufferHora += tecla;
        if (bufferHora.length() == 4) {
            visor.setText("ANIO");
            estado = EstadoMaquina.AUDITORIA_ANIO;
        }
    }

    private void procesarAuditoriaAnio(String tecla) {
        if ("C".equals(tecla)) {
            try {
                if (bufferFecha.length() == 4 && bufferHora.length() == 4 && bufferAnio.length() == 2) {
                    int hh = Integer.parseInt(bufferHora.substring(0, 2));
                    int mm = Integer.parseInt(bufferHora.substring(2, 4));

                    LocalDateTime ahoraReal = LocalDateTime.now();
                    LocalDateTime deseada = LocalDateTime.of(
                            2000 + Integer.parseInt(bufferAnio),
                            Integer.parseInt(bufferFecha.substring(2, 4)),
                            Integer.parseInt(bufferFecha.substring(0, 2)),
                            hh,
                            mm
                    );

                    long diferencia = Duration.between(ahoraReal, deseada).toMinutes();
                    offsetMinutos = (int) diferencia;
                    config.setOffsetMinutos(offsetMinutos);
                    config.guardar();
                }
                cancelarOperacion();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error al procesar fecha y hora.");
                cancelarOperacion();
            }
        }

        if (!tecla.matches("\\d")) {
            return;
        }

        if (bufferAnio.length() < 2) {
            bufferAnio += tecla;
        }
    }

    private void cancelarOperacion() {
        estado = EstadoMaquina.ESPERA;
        bufferPatente = "";
        bufferClase = "";
        bufferAuditoria = "";
        bufferProgramacion = "";
        bufferFecha = "";
        bufferHora = "";
        bufferAnio = "";
        bufferNuevoCodigo = "";
        ticketPendienteSalida = null;
        mostrarTresRayas();
    }

    private void imprimirEnTicket(String texto) {
        if (ticketArea != null) {
            ticketArea.setText(texto);
        }
        enviarAImpresoraFisica(texto);
    }

    private void enviarAImpresoraFisica(String texto) {
        try {
            String nombreImpresora = "Generic / Text Only";

            PrintService[] servicios = PrintServiceLookup.lookupPrintServices(null, null);
            PrintService impresora = null;

            for (PrintService service : servicios) {
                System.out.println("Impresora detectada: " + service.getName());
                String nombre = service.getName().toLowerCase();
                if (nombre.contains(nombreImpresora.toLowerCase())
                        || nombre.contains("generic")
                        || nombre.contains("text")
                        || nombre.contains("pos58")) {
                    impresora = service;
                    break;
                }
            }

            if (impresora == null) {
                System.err.println("No se encontró la impresora de texto.");
                return;
            }

            String ticketFinal = texto.replace("\n", "\r\n") + "\r\n\r\n\r\n";
            byte[] bytes = ticketFinal.getBytes("Cp1252");

            DocPrintJob job = impresora.createPrintJob();
            DocFlavor flavor = DocFlavor.BYTE_ARRAY.AUTOSENSE;
            Doc doc = new SimpleDoc(bytes, flavor, null);

            job.print(doc, null);

            System.out.println("Ticket enviado en modo texto a: " + impresora.getName());
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("No se pudo imprimir en modo texto: " + e.getMessage());
        }
    }
}
