package com.example.proyectofinalpoo_g01;

import java.util.Random;

public class Mistico extends Personaje {

    public Mistico(String nombre, int vida, int ataque, int defensa) {
        super(nombre, vida, ataque, defensa);
    }

    @Override
    public String usarEstrategia(Equipo equipoPropio) {
        return this.nombre + " debe predecir un número para atacar con poder místico.";
    }

    public String predecirYAtacar(int numeroAdivinado, Personaje oponente) {
        int numeroMistico = new Random().nextInt(6) + 1;
        String reporte = nombre + " predijo el número " + numeroAdivinado + ". El número místico era " + numeroMistico + ".\n";

        if (numeroAdivinado == numeroMistico) {
            int danoPotenciado = this.ataque + equipo.getDanoTotalDeCompaneros();
            oponente.recibirAtaque(danoPotenciado);
            reporte += "¡Acertó! El ataque se potencia con el poder de sus compañeros, infligiendo " + danoPotenciado + " de daño a " + oponente.getNombre() + ".";
        } else {
            int danoNormal = this.ataque;
            oponente.recibirAtaque(danoNormal);
            reporte += "Falló. Realiza un ataque normal de " + danoNormal + " de daño a " + oponente.getNombre() + ".";
        }
        reporte += "\nVida restante de " + oponente.getNombre() + ": " + oponente.getVida();
        return reporte;
    }
}