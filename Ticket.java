public class Ticket {

    private int id;
    private String patente;
    private int claseTarifa;
    private String ingreso;
    private String salida;
    private String ingresoIso;
    private int minutos;
    private double total;
    private String estado;
    private String movimiento;
    private boolean adelantado;

    public Ticket() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }


    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        this.patente = patente;
    }

    public int getClaseTarifa() {
        return claseTarifa;
    }

    public void setClaseTarifa(int claseTarifa) {
        this.claseTarifa = claseTarifa;
    }

    public String getIngreso() {
        return ingreso;
    }

    public void setIngreso(String ingreso) {
        this.ingreso = ingreso;
    }

    public String getSalida() {
        return salida;
    }

    public void setSalida(String salida) {
        this.salida = salida;
    }

    public String getIngresoIso() {
        return ingresoIso;
    }

    public void setIngresoIso(String ingresoIso) {
        this.ingresoIso = ingresoIso;
    }

    public int getMinutos() {
        return minutos;
    }

    public void setMinutos(int minutos) {
        this.minutos = minutos;
    }

    public double getTotal() {
        return total;
    }

    public void setTotal(double total) {
        this.total = total;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getMovimiento() {
        return movimiento;
    }

    public void setMovimiento(String movimiento) {
        this.movimiento = movimiento;
    }

    public boolean isAdelantado() {
        return adelantado;
    }

    public void setAdelantado(boolean adelantado) {
        this.adelantado = adelantado;
    }
}