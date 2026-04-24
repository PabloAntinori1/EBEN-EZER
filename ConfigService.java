import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

public class ConfigService {

    private static final String FILE_NAME = "megalux_config.properties";
    private final Properties props;

    public ConfigService() throws IOException {
        props = new Properties();
        FileInputStream fis = null;

        try {
            fis = new FileInputStream(FILE_NAME);
            props.load(fis);
        } catch (IOException e) {
            cargarValoresPorDefecto();
            guardar();
        } finally {
            if (fis != null) {
                fis.close();
            }
        }
    }

    private void cargarValoresPorDefecto() {
        props.setProperty("codigo.auditoria", "12345678");
        props.setProperty("offset.minutos", "0");
    
        cargarTarifa(0, 0, 720, 12, 0, 0, 0, 0);
    
        cargarTarifa(1, 0, 720, 12, 1350, 675, 6750, 8100);
        cargarTarifa(2, 0, 720, 12, 4500, 2250, 18000, 22500);
        cargarTarifa(3, 0, 720, 12, 5000, 2500, 20000, 25000);
        cargarTarifa(4, 0, 720, 12, 6000, 3000, 24000, 30000);
        cargarTarifa(5, 0, 720, 12, 4300, 2150, 17200, 21500);
        cargarTarifa(6, 0, 720, 12, 450, 225, 1376, 1376);
        cargarTarifa(7, 0, 720, 12, 4700, 2350, 18800, 23500);
        cargarTarifa(8, 0, 720, 12, 7500, 3750, 30000, 37500);
    
        cargarTarifa(9, 0, 720, 12, 0, 0, 0, 0);
    }
    private void cargarTarifa(
        int clase,
        int tolerancia,
        int time,
        int cantHoras,
        double precioHora,
        double precioMediaHora,
        double estadia,
        double estadia24) {

    props.setProperty("tarifa." + clase + ".tolerancia", String.valueOf(tolerancia));
    props.setProperty("tarifa." + clase + ".time", String.valueOf(time));
    props.setProperty("tarifa." + clase + ".cantHoras", String.valueOf(cantHoras));
    props.setProperty("tarifa." + clase + ".precioHora", String.valueOf(precioHora));
    props.setProperty("tarifa." + clase + ".precioMediaHora", String.valueOf(precioMediaHora));
    props.setProperty("tarifa." + clase + ".estadia", String.valueOf(estadia));
    props.setProperty("tarifa." + clase + ".estadia24", String.valueOf(estadia24));
}

    public void guardar() throws IOException {
        FileOutputStream fos = new FileOutputStream(FILE_NAME);
        props.store(fos, "Configuracion MEGALUX");
        fos.close();
    }

    public String getCodigoAuditoria() {
        return props.getProperty("codigo.auditoria", "47969405");
    }

    public void setCodigoAuditoria(String codigo) {
        props.setProperty("codigo.auditoria", codigo);
    }

    public int getOffsetMinutos() {
        return parseInt(props.getProperty("offset.minutos", "0"));
    }

    public void setOffsetMinutos(int minutos) {
        props.setProperty("offset.minutos", String.valueOf(minutos));
    }

    public Tarifa getTarifa(int clase) {
        Tarifa t = new Tarifa();
        t.setClase(clase);
        t.setToleranciaMinutos(parseInt(props.getProperty("tarifa." + clase + ".tolerancia", "5")));
        t.setTiempoEstadiaCompleta(parseInt(props.getProperty("tarifa." + clase + ".time", "1500")));
        t.setCantidadHorasParaEstadia(parseInt(props.getProperty("tarifa." + clase + ".cantHoras", "5")));
        t.setPrecioHora(parseDouble(props.getProperty("tarifa." + clase + ".precioHora", "8.0")));
        t.setPrecioMediaHora(parseDouble(props.getProperty("tarifa." + clase + ".precioMediaHora", "4.0")));
        t.setPrecioEstadia(parseDouble(props.getProperty("tarifa." + clase + ".estadia", "15.0")));
        t.setPrecioEstadia24(parseDouble(props.getProperty("tarifa." + clase + ".estadia24", "24.0")));
        return t;
    }

    public void setTarifa(Tarifa t) {
        int clase = t.getClase();
        props.setProperty("tarifa." + clase + ".tolerancia", String.valueOf(t.getToleranciaMinutos()));
        props.setProperty("tarifa." + clase + ".time", String.valueOf(t.getTiempoEstadiaCompleta()));
        props.setProperty("tarifa." + clase + ".cantHoras", String.valueOf(t.getCantidadHorasParaEstadia()));
        props.setProperty("tarifa." + clase + ".precioHora", String.valueOf(t.getPrecioHora()));
        props.setProperty("tarifa." + clase + ".precioMediaHora", String.valueOf(t.getPrecioMediaHora()));
        props.setProperty("tarifa." + clase + ".estadia", String.valueOf(t.getPrecioEstadia()));
        props.setProperty("tarifa." + clase + ".estadia24", String.valueOf(t.getPrecioEstadia24()));
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }

    private double parseDouble(String value) {
        try {
            return Double.parseDouble(value.trim());
        } catch (Exception e) {
            return 0;
        }
    }
}