import java.awt.Desktop;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ExcelService {

    private static final String FILE_NAME = "megalux_movimientos.csv";
    private static final String GOOGLE_SCRIPT_URL =
        "https://script.google.com/macros/s/AKfycbzF1h8KPb8CMqfxq6TknOANKpQvye-ve_eqR00Fi0E0s5PZTxSTp-8SKvfq3QddPylx/exec";

    public ExcelService() throws IOException {
        File file = new File(FILE_NAME);

        if (!file.exists()) {
            FileWriter writer = new FileWriter(FILE_NAME);
            writer.append("ID,Patente,ClaseTarifa,Ingreso,Salida,IngresoIso,Minutos,Total,Estado,Movimiento,Adelantado\n");
            writer.flush();
            writer.close();
        }
    }

    public int siguienteId() throws IOException {
        List<Ticket> tickets = leerTodos();
        int max = 0;

        for (Ticket t : tickets) {
            if (t.getId() > max) {
                max = t.getId();
            }
        }

        return max + 1;
    }

    public void guardar(Ticket t) throws IOException {
        FileWriter writer = new FileWriter(FILE_NAME, true);

        writer.append(String.valueOf(t.getId())).append(",");
        writer.append(safe(t.getPatente())).append(",");
        writer.append(String.valueOf(t.getClaseTarifa())).append(",");
        writer.append(safe(t.getIngreso())).append(",");
        writer.append(safe(t.getSalida())).append(",");
        writer.append(safe(t.getIngresoIso())).append(",");
        writer.append(String.valueOf(t.getMinutos())).append(",");
        writer.append(String.valueOf(t.getTotal())).append(",");
        writer.append(safe(t.getEstado())).append(",");
        writer.append(safe(t.getMovimiento())).append(",");
        writer.append(String.valueOf(t.isAdelantado())).append("\n");

        writer.flush();
        writer.close();
    }

    public void guardarYEnviarGoogle(Ticket t) throws IOException {
        guardar(t);
        enviarAGoogleSheets(t);
    }

    public List<Ticket> leerTodos() throws IOException {
        List<Ticket> tickets = new ArrayList<Ticket>();

        BufferedReader br = new BufferedReader(new FileReader(FILE_NAME));
        String line;
        boolean primero = true;

        while ((line = br.readLine()) != null) {
            if (primero) {
                primero = false;
                continue;
            }

            if (line.trim().isEmpty()) {
                continue;
            }

            String[] p = line.split(",", -1);
            if (p.length < 11) {
                continue;
            }

            Ticket t = new Ticket();
            t.setId(parseInt(p[0]));
            t.setPatente(p[1]);
            t.setClaseTarifa(parseInt(p[2]));
            t.setIngreso(p[3]);
            t.setSalida(p[4]);
            t.setIngresoIso(p[5]);
            t.setMinutos(parseInt(p[6]));
            t.setTotal(parseDouble(p[7]));
            t.setEstado(p[8]);
            t.setMovimiento(p[9]);
            t.setAdelantado(Boolean.parseBoolean(p[10]));

            tickets.add(t);
        }

        br.close();
        return tickets;
    }


private String patenteBase(String patente) {
    if (patente == null) {
        return "";
    }
    int guion = patente.indexOf('-');
    if (guion >= 0 && guion < patente.length() - 1) {
        return patente.substring(guion + 1);
    }
    return patente;
}

private boolean tieneSalidaPosterior(List<Ticket> tickets, Ticket entrada) {
    for (Ticket t : tickets) {
        if (t.getId() == entrada.getId()
                && "SALIDA".equalsIgnoreCase(t.getMovimiento())) {
            return true;
        }
    }
    return false;
}

private List<Ticket> ticketsAbiertos() throws IOException {
    List<Ticket> tickets = leerTodos();
    List<Ticket> abiertos = new ArrayList<Ticket>();

    for (Ticket t : tickets) {
        if ("ENTRADA".equalsIgnoreCase(t.getMovimiento())
                && "ABIERTO".equalsIgnoreCase(t.getEstado())
                && !tieneSalidaPosterior(tickets, t)) {
            abiertos.add(t);
        }
    }

    return abiertos;
}

    public int cantidadAbiertosPorPatente(String patente) throws IOException {
        List<Ticket> abiertos = ticketsAbiertos();
        int cantidad = 0;
        String baseBuscada = patenteBase(patente);

        for (Ticket t : abiertos) {
            if (baseBuscada.equals(patenteBase(t.getPatente()))) {
                cantidad++;
            }
        }

        return cantidad;
    }

    public Ticket buscarUltimoAbierto(String patente) throws IOException {
    List<Ticket> abiertos = ticketsAbiertos();
    Ticket encontrado = null;
    String baseBuscada = patenteBase(patente);

    for (Ticket t : abiertos) {
        if (baseBuscada.equals(patenteBase(t.getPatente()))) {
            encontrado = t;
        }
    }

    return encontrado;
}

    public int cantidadAutosEnPlaya() throws IOException {
    return ticketsAbiertos().size();
}

    public List<Ticket> autosEnPlaya() throws IOException {
    return ticketsAbiertos();
}

    public List<Ticket> entradasYSalidas() throws IOException {
        return leerTodos();
    }

    public double totalCaja() throws IOException {
        List<Ticket> tickets = leerTodos();
        double total = 0;

        for (Ticket t : tickets) {
            if ("SALIDA".equalsIgnoreCase(t.getMovimiento())) {
                total += t.getTotal();
            }
        }

        return total;
    }

    public String totalesPorClase() throws IOException {
        List<Ticket> tickets = leerTodos();

        double[] totales = new double[10];
        int[] cantidades = new int[10];

        for (Ticket t : tickets) {
            if ("SALIDA".equalsIgnoreCase(t.getMovimiento())) {
                int clase = t.getClaseTarifa();
                if (clase >= 0 && clase <= 9) {
                    totales[clase] += t.getTotal();
                    cantidades[clase]++;
                }
            }
        }

        StringBuilder sb = new StringBuilder();

        for (int i = 0; i <= 9; i++) {
            if (cantidades[i] > 0) {
                sb.append("CLASE ").append(i)
                  .append(" -> Cant: ").append(cantidades[i])
                  .append("  Total: ").append(String.format("%.2f", totales[i]))
                  .append("\n");
            }
        }

        if (sb.length() == 0) {
            return "Sin movimientos de salida.";
        }

        return sb.toString();
    }

    public void borrarCajaParcial() throws IOException {
        List<Ticket> tickets = leerTodos();

        FileWriter writer = new FileWriter(FILE_NAME);
        writer.append("ID,Patente,ClaseTarifa,Ingreso,Salida,IngresoIso,Minutos,Total,Estado,Movimiento,Adelantado\n");

        for (Ticket t : tickets) {
            if ("ENTRADA".equalsIgnoreCase(t.getMovimiento())
                    && "ABIERTO".equalsIgnoreCase(t.getEstado())) {

                writer.append(String.valueOf(t.getId())).append(",");
                writer.append(safe(t.getPatente())).append(",");
                writer.append(String.valueOf(t.getClaseTarifa())).append(",");
                writer.append(safe(t.getIngreso())).append(",");
                writer.append(safe(t.getSalida())).append(",");
                writer.append(safe(t.getIngresoIso())).append(",");
                writer.append(String.valueOf(t.getMinutos())).append(",");
                writer.append(String.valueOf(t.getTotal())).append(",");
                writer.append(safe(t.getEstado())).append(",");
                writer.append(safe(t.getMovimiento())).append(",");
                writer.append(String.valueOf(t.isAdelantado())).append("\n");
            }
        }

        writer.flush();
        writer.close();
    }

    public void borrarAutosEnPlaya() throws IOException {
        List<Ticket> tickets = leerTodos();

        FileWriter writer = new FileWriter(FILE_NAME);
        writer.append("ID,Patente,ClaseTarifa,Ingreso,Salida,IngresoIso,Minutos,Total,Estado,Movimiento,Adelantado\n");

        for (Ticket t : tickets) {
            boolean dejar = true;

            if ("ENTRADA".equalsIgnoreCase(t.getMovimiento())
                    && "ABIERTO".equalsIgnoreCase(t.getEstado())) {
                dejar = false;
            }

            if (dejar) {
                writer.append(String.valueOf(t.getId())).append(",");
                writer.append(safe(t.getPatente())).append(",");
                writer.append(String.valueOf(t.getClaseTarifa())).append(",");
                writer.append(safe(t.getIngreso())).append(",");
                writer.append(safe(t.getSalida())).append(",");
                writer.append(safe(t.getIngresoIso())).append(",");
                writer.append(String.valueOf(t.getMinutos())).append(",");
                writer.append(String.valueOf(t.getTotal())).append(",");
                writer.append(safe(t.getEstado())).append(",");
                writer.append(safe(t.getMovimiento())).append(",");
                writer.append(String.valueOf(t.isAdelantado())).append("\n");
            }
        }

        writer.flush();
        writer.close();
    }

    public String listadoGrandeEntradasSalidas() throws IOException {
        List<Ticket> lista = leerTodos();

        StringBuilder sb = new StringBuilder();
        sb.append("******** MEGALUX ********\n");
        sb.append("LISTADO GRANDE\n\n");

        for (Ticket t : lista) {
            sb.append("MOVIMIENTO : ").append(t.getMovimiento()).append("\n");
            sb.append("PATENTE    : ").append(t.getPatente()).append("\n");
            sb.append("CLASE      : ").append(t.getClaseTarifa()).append("\n");
            sb.append("INGRESO    : ").append(t.getIngreso()).append("\n");
            sb.append("SALIDA     : ").append(t.getSalida()).append("\n");
            sb.append("MINUTOS    : ").append(t.getMinutos()).append("\n");
            sb.append("TOTAL      : ").append(String.format("%.2f", t.getTotal())).append("\n");
            sb.append("------------------------------\n");
        }

        if (lista.isEmpty()) {
            sb.append("SIN MOVIMIENTOS\n");
        }

        sb.append("************************");
        return sb.toString();
    }

    public void borrarTickets() throws IOException {
        FileWriter writer = new FileWriter(FILE_NAME);
        writer.append("ID,Patente,ClaseTarifa,Ingreso,Salida,IngresoIso,Minutos,Total,Estado,Movimiento,Adelantado\n");
        writer.flush();
        writer.close();
    }

    public void abrirArchivo() throws IOException {
        File file = new File(FILE_NAME);
        if (Desktop.isDesktopSupported()) {
            Desktop.getDesktop().open(file);
        }
    }

    public void enviarAGoogleSheets(Ticket t) {
        if (!tieneUrlGoogleValida()) {
            return;
        }
    
        try {
            URL url = new URL(GOOGLE_SCRIPT_URL);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
    
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            con.setDoOutput(true);
    
            String fechaRegistro = LocalDateTime.now()
                    .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
    
            String json = "{"
                    + "\"id\":" + t.getId() + ","
                    + "\"patente\":\"" + escapeJson(t.getPatente()) + "\","
                    + "\"claseTarifa\":" + t.getClaseTarifa() + ","
                    + "\"ingreso\":\"" + escapeJson(t.getIngreso()) + "\","
                    + "\"salida\":\"" + escapeJson(t.getSalida()) + "\","
                    + "\"ingresoIso\":\"" + escapeJson(t.getIngresoIso()) + "\","
                    + "\"minutos\":" + t.getMinutos() + ","
                    + "\"total\":" + t.getTotal() + ","
                    + "\"estado\":\"" + escapeJson(t.getEstado()) + "\","
                    + "\"movimiento\":\"" + escapeJson(t.getMovimiento()) + "\","
                    + "\"adelantado\":" + t.isAdelantado() + ","
                    + "\"fechaRegistro\":\"" + fechaRegistro + "\""
                    + "}";
    
            OutputStream os = con.getOutputStream();
            byte[] input = json.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
            os.flush();
            os.close();
    
            con.getResponseCode();
            con.disconnect();
    
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private boolean tieneUrlGoogleValida() {
        return GOOGLE_SCRIPT_URL != null
                && !GOOGLE_SCRIPT_URL.trim().isEmpty()
                && !GOOGLE_SCRIPT_URL.contains("PEGAR_AQUI");
    }

    private String escapeJson(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String safe(String value) {
        return value == null ? "" : value.replace(",", " ");
    }

    private int parseInt(String value) {
        try {
            if (value == null || value.trim().isEmpty()) return 0;
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private double parseDouble(String value) {
        try {
            if (value == null || value.trim().isEmpty()) return 0;
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }
}