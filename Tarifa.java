public class Tarifa {

    private int clase;
    private int toleranciaMinutos;
    private int tiempoEstadiaCompleta;
    private int cantidadHorasParaEstadia;
    private double precioHora;
    private double precioMediaHora;
    private double precioEstadia;
    private double precioEstadia24;

    public Tarifa() {
    }

    public Tarifa(int clase, int toleranciaMinutos, int tiempoEstadiaCompleta,
                  int cantidadHorasParaEstadia, double precioHora,
                  double precioMediaHora, double precioEstadia, double precioEstadia24) {
        this.clase = clase;
        this.toleranciaMinutos = toleranciaMinutos;
        this.tiempoEstadiaCompleta = tiempoEstadiaCompleta;
        this.cantidadHorasParaEstadia = cantidadHorasParaEstadia;
        this.precioHora = precioHora;
        this.precioMediaHora = precioMediaHora;
        this.precioEstadia = precioEstadia;
        this.precioEstadia24 = precioEstadia24;
    }

    public int getClase() {
        return clase;
    }

    public void setClase(int clase) {
        this.clase = clase;
    }

    public int getToleranciaMinutos() {
        return toleranciaMinutos;
    }

    public void setToleranciaMinutos(int toleranciaMinutos) {
        this.toleranciaMinutos = toleranciaMinutos;
    }

    public int getTiempoEstadiaCompleta() {
        return tiempoEstadiaCompleta;
    }

    public void setTiempoEstadiaCompleta(int tiempoEstadiaCompleta) {
        this.tiempoEstadiaCompleta = tiempoEstadiaCompleta;
    }

    public int getCantidadHorasParaEstadia() {
        return cantidadHorasParaEstadia;
    }

    public void setCantidadHorasParaEstadia(int cantidadHorasParaEstadia) {
        this.cantidadHorasParaEstadia = cantidadHorasParaEstadia;
    }

    public double getPrecioHora() {
        return precioHora;
    }

    public void setPrecioHora(double precioHora) {
        this.precioHora = precioHora;
    }

    public double getPrecioMediaHora() {
        return precioMediaHora;
    }

    public void setPrecioMediaHora(double precioMediaHora) {
        this.precioMediaHora = precioMediaHora;
    }

    public double getPrecioEstadia() {
        return precioEstadia;
    }

    public void setPrecioEstadia(double precioEstadia) {
        this.precioEstadia = precioEstadia;
    }

    public double getPrecioEstadia24() {
        return precioEstadia24;
    }

    public void setPrecioEstadia24(double precioEstadia24) {
        this.precioEstadia24 = precioEstadia24;
    }
}