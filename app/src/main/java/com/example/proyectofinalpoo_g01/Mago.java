package com.example.proyectofinalpoo_g01;

import java.util.List;
import java.util.Random;

public class Mago extends Personaje {

    public Mago(String nombre, int vida, int ataque, int defensa) {
        super(nombre, vida, ataque, defensa);
    }

    @Override
    public String usarEstrategia(Equipo equipoPropio) {
        List<Personaje> companerosVivos = equipoPropio.getPersonajesVivos();
        if (companerosVivos.isEmpty()) {
            return this.nombre + " intenta usar su estrategia, pero no hay nadie a quien curar.";
        }

        Personaje companeroACurar = companerosVivos.get(new Random().nextInt(companerosVivos.size()));
        int curacion = (int) (this.vidaMaxima * 0.25);
        companeroACurar.recibirCuracion(curacion);

        return this.nombre + " usa Magia Sanadora y cura a " + companeroACurar.getNombre() + " por " + curacion + " puntos de vida.";
    }
}