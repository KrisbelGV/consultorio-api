package com.krisbelgv.consultorio.doctor;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "uk_doctor_correo", columnNames = "correo"),
        @UniqueConstraint(name = "uk_doctor_matricula", columnNames = "matricula")
})
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(nullable = false, length = 100)
    private String correo;

    @Column(nullable = false, length = 20)
    private String telefono;

    @Column(nullable = false, length = 30)
    private String matricula;

    @Column(nullable = false)
    private LocalDate fechaIngreso;

    @Column(nullable = false)
    private boolean activo = true;

    protected Doctor() {};

    public Doctor(String nombre, String correo, String telefono, String matricula) {
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.matricula = matricula;
        this.fechaIngreso = LocalDate.now();
    }

    public void actualizarDatos(String nombre, String correo, String telefono, String matricula, boolean activo) {
        this.nombre = nombre;
        this.correo = correo;
        this.telefono = telefono;
        this.matricula = matricula;
        this.activo = activo;
    }

    public Long getId() { return id; }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }


    public LocalDate getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDate fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
