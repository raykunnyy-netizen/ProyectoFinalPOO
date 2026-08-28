package com.example.proyectofinalpoo_g01;

public abstract class Personaje {
    protected String nombre;
    protected int vida;
    protected int ataque;
    protected int defensa;
    protected int vidaMaxima;
    protected Equipo equipo;
    // Bono de ataque que dura solo el turno en que se aplicó (usado por Guerrero).
    // Se suma en realizarAtaque() y se descarta automáticamente después de usarse,
    // en vez de modificar 'ataque' de forma permanente.
    protected int bonusAtaqueTemporal = 0;

    public Personaje(String nombre, int vida, int ataque, int defensa) {
        this.nombre = nombre;
        this.vida = vida;
        this.vidaMaxima = vida;
        this.ataque = ataque;
        this.defensa = defensa;
    }

    public abstract String usarEstrategia(Equipo equipoPropio);

    public String realizarAtaque(Personaje oponente) {
        int ataqueEfectivo = this.ataque + this.bonusAtaqueTemporal;
        int dano = ataqueEfectivo - oponente.getDefensa();
        if (dano < 0) dano = 0;
        oponente.recibirAtaque(dano);
        this.bonusAtaqueTemporal = 0; // el bono solo aplica a este ataque
        return this.nombre + " ataca a " + oponente.getNombre() + " y le inflige " + dano + " de daño. Vida restante de " + oponente.getNombre() + ": " + oponente.getVida();
    }

    public void recibirAtaque(int dano) {
        this.vida -= dano;
        if (this.vida < 0) {
            this.vida = 0;
        }
    }

    public void recibirCuracion(int cantidad) {
        this.vida += cantidad;
        if (this.vida > this.vidaMaxima) {
            this.vida = this.vidaMaxima;
        }
    }

    // Getters
    public String getNombre() { return nombre; }
    public int getVida() { return vida; }
    public int getAtaque() { return ataque; }
    public int getDefensa() { return defensa; }
    public int getVidaMaxima() { return vidaMaxima; }
    public Equipo getEquipo() { return equipo; }

    // Setter
    public void setEquipo(Equipo equipo) { this.equipo = equipo; }
}