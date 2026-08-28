package com.example.proyectofinalpoo_g01;

import java.util.ArrayList;
import java.util.List;

public class Equipo {
    private String nombre;
    private List<Personaje> personajes;

    public Equipo(String nombre) {
        this.nombre = nombre;
        this.personajes = new ArrayList<>();
    }

    public void agregarPersonaje(Personaje personaje) {
        this.personajes.add(personaje);
        personaje.setEquipo(this);
    }

    public boolean estaDerrotado() {
        for (Personaje p : personajes) {
            if (p.getVida() > 0) {
                return false;
            }
        }
        return true;
    }

    public int getVidaTotal() {
        int vidaTotal = 0;
        for (Personaje p : personajes) {
            if (p.getVida() > 0) {
                vidaTotal += p.getVida();
            }
        }
        return vidaTotal;
    }

    public List<Personaje> getPersonajesVivos() {
        List<Personaje> vivos = new ArrayList<>();
        for (Personaje p : personajes) {
            if (p.getVida() > 0) {
                vivos.add(p);
            }
        }
        return vivos;
    }

    public int getDanoTotalDeCompaneros() {
        int danoTotal = 0;
        for (Personaje p : personajes) {
            if (p.getVida() > 0) {
                danoTotal += p.getAtaque();
            }
        }
        return danoTotal;
    }

    // Getters
    public String getNombre() { return nombre; }
    public List<Personaje> getPersonajes() { return personajes; }
}
