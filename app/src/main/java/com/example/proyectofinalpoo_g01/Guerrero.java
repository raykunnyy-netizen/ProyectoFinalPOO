package com.example.proyectofinalpoo_g01;

public class Guerrero extends Personaje {

    public Guerrero(String nombre, int vida, int ataque, int defensa) {
        super(nombre, vida, ataque, defensa);
    }

    @Override
    public String usarEstrategia(Equipo equipoPropio) {
        // Bono temporal: se aplica solo al próximo ataque y luego se descarta
        // (ver Personaje.realizarAtaque). Antes esto duplicaba 'ataque' de forma
        // permanente y el efecto se acumulaba turno tras turno.
        this.bonusAtaqueTemporal = this.ataque;
        return this.nombre + " usa Furia de Batalla. ¡Su ataque se duplica por este turno!";
    }
}