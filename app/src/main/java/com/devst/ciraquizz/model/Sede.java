package com.devst.ciraquizz.model;

// Una sede de Santo Tomás (tabla "sedes" de MySQL)
public class Sede {

    private final int id;          // 0 si viene de la lista local (sin MySQL)
    private final String nombre;
    private final String comuna;
    private final String direccion;
    private final double latitud;
    private final double longitud;

    public Sede(int id, String nombre, String comuna, String direccion, double latitud, double longitud) {
        this.id = id;
        this.nombre = nombre;
        this.comuna = comuna;
        this.direccion = direccion;
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getComuna() { return comuna; }
    public String getDireccion() { return direccion; }
    public double getLatitud() { return latitud; }
    public double getLongitud() { return longitud; }
}
