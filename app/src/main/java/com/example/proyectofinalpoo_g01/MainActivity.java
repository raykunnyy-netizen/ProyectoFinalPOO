package com.example.proyectofinalpoo_g01;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    // Vistas principales
    private LinearLayout layoutInicio, layoutCombate;
    private View layoutSeleccion;

    // Controles de la UI
    private TextView txtLog, txtInfoTurno;
    private Button btnAtacar, btnUsarEstrategia, btnMusica;
    private LinearLayout panelAliado, panelEnemigo;
    private ScrollView logScrollView;

    // Lógica del juego
    private Equipo equipoAliado, equipoEnemigo;
    private int rondaActual = 1;
    private int turnoPersonaje = 0; // Índice del personaje que ataca en el equipo actual
    private boolean turnoAliado = true; // True si es el turno del equipo aliado

    // Audio ambiental (HUD/experiencia, no afecta la lógica de combate)
    private MediaPlayer mediaPlayer;
    private boolean musicaActivada = true;

    // IDs de la UI para la selección de personajes
    private final int[] idsNombres = {R.id.nombreP1, R.id.nombreP2, R.id.nombreP3, R.id.nombreP4};
    private final int[] idsTipos = {R.id.tipoP1, R.id.tipoP2, R.id.tipoP3, R.id.tipoP4};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Vincular vistas principales
        layoutInicio = findViewById(R.id.layoutInicio);
        layoutSeleccion = findViewById(R.id.layoutSeleccion);
        layoutCombate = findViewById(R.id.layoutCombate);

        // Vincular controles de combate
        txtInfoTurno = findViewById(R.id.txtInfoTurno);
        panelAliado = findViewById(R.id.panelAliado);
        panelEnemigo = findViewById(R.id.panelEnemigo);
        btnAtacar = findViewById(R.id.btnAtacar);
        btnUsarEstrategia = findViewById(R.id.btnUsarEstrategia);
        btnMusica = findViewById(R.id.btnMusica);
        txtLog = findViewById(R.id.txtLog);
        logScrollView = findViewById(R.id.logScrollView);

        // Configurar Spinners
        String[] clases = {"Guerrero", "Mago", "Mistico"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, clases);
        for (int id : idsTipos) {
            ((Spinner) findViewById(id)).setAdapter(adapter);
        }

        // Configurar botones de navegación
        findViewById(R.id.btnIrASeleccion).setOnClickListener(v -> {
            layoutInicio.setVisibility(View.GONE);
            layoutSeleccion.setVisibility(View.VISIBLE);
        });

        findViewById(R.id.btnConfirmar).setOnClickListener(v -> {
            if (crearEquipos()) {
                layoutSeleccion.setVisibility(View.GONE);
                layoutCombate.setVisibility(View.VISIBLE);
                iniciarCombate();
            }
        });

        // Configurar botones de acción
        btnAtacar.setOnClickListener(v -> ejecutarAtaque());
        btnUsarEstrategia.setOnClickListener(v -> usarEstrategia());

        // Música ambiental
        inicializarMusica();
        btnMusica.setOnClickListener(v -> alternarMusica());
    }

    // ---------------------------------------------------------------
    // Música ambiental (no interfiere con la lógica de combate/POO)
    // ---------------------------------------------------------------
    private void inicializarMusica() {
        mediaPlayer = MediaPlayer.create(this, R.raw.musica_batalla);
        if (mediaPlayer != null) {
            mediaPlayer.setLooping(true);
            mediaPlayer.setVolume(0.5f, 0.5f);
        }
    }

    private void alternarMusica() {
        musicaActivada = !musicaActivada;
        actualizarBotonMusica();
        if (mediaPlayer == null) return;
        if (musicaActivada) {
            mediaPlayer.start();
        } else {
            mediaPlayer.pause();
        }
    }

    private void actualizarBotonMusica() {
        btnMusica.setText(musicaActivada ? "🎵" : "🔇");
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Solo reanuda si el jugador ya está en la pantalla de combate y no la silenció
        if (mediaPlayer != null && musicaActivada && layoutCombate.getVisibility() == View.VISIBLE) {
            mediaPlayer.start();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }

    private void agregarLog(String mensaje) {
        txtLog.append(mensaje);
        // Pequeño destello para resaltar el nuevo evento en el log
        Animation destello = AnimationUtils.loadAnimation(this, R.anim.log_fade_in);
        logScrollView.startAnimation(destello);
        // Hacer que el ScrollView baje automáticamente al final
        logScrollView.post(() -> logScrollView.fullScroll(View.FOCUS_DOWN));
    }

    private boolean crearEquipos() {
        equipoAliado = new Equipo("Defensores");
        for (int i = 0; i < idsNombres.length; i++) {
            String nombre = ((EditText) findViewById(idsNombres[i])).getText().toString();
            String tipo = ((Spinner) findViewById(idsTipos[i])).getSelectedItem().toString();
            equipoAliado.agregarPersonaje(crearPersonaje(tipo, nombre.isEmpty() ? "Héroe " + (i + 1) : nombre));
        }

        // Crear equipo enemigo predefinido
        equipoEnemigo = new Equipo("Legión Oscura");
        equipoEnemigo.agregarPersonaje(new Guerrero("Guerrero contrario", 120, 25, 12));
        equipoEnemigo.agregarPersonaje(new Guerrero("Guerrero Contrario 2", 110, 28, 10));
        equipoEnemigo.agregarPersonaje(new Mago("Mago Contrario", 80, 15, 5));
        equipoEnemigo.agregarPersonaje(new Mistico("Mistico Contrario", 90, 18, 8));

        return true;
    }

    private Personaje crearPersonaje(String tipo, String nombre) {
        switch (tipo) {
            case "Mago":
                return new Mago(nombre, 85, 18, 7);
            case "Mistico":
                return new Mistico(nombre, 95, 20, 9);
            case "Guerrero":
            default:
                return new Guerrero(nombre, 110, 22, 11);
        }
    }

    private void iniciarCombate() {
        actualizarPanelesUI();
        actualizarInfoTurno();
        txtLog.setText(""); // Limpiar log anterior
        agregarLog("¡El combate ha comenzado!\n");

        actualizarBotonMusica();
        if (mediaPlayer != null && musicaActivada) {
            mediaPlayer.start();
        }
    }

    private void ejecutarAtaque() {
        Personaje atacante = obtenerPersonajeEnTurno();
        Personaje defensor = obtenerObjetivo(atacante);

        if (atacante == null || defensor == null) return;

        String reporte = atacante.realizarAtaque(defensor);
        agregarLog("\n" + reporte);

        // HUD: sacude el panel del equipo que recibió el golpe
        sacudirPanelDe(defensor);

        finalizarTurno();
    }

    private void usarEstrategia() {
        Personaje personaje = obtenerPersonajeEnTurno();
        if (personaje == null) return;

        if (personaje instanceof Mistico) {
            mostrarDialogoMistico((Mistico) personaje);
        } else {
            String reporte = personaje.usarEstrategia(turnoAliado ? equipoAliado : equipoEnemigo);
            agregarLog("\n" + reporte);
            actualizarPanelesUI(); // refleja de inmediato la curación/buff en las barras de vida
            btnUsarEstrategia.setEnabled(false);
        }
    }

    private void mostrarDialogoMistico(Mistico mistico) {
        EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);

        new AlertDialog.Builder(this)
                .setTitle("Habilidad del Místico")
                .setMessage("Adivina un número entre 1 y 6")
                .setView(input)
                .setPositiveButton("Adivinar", (dialog, which) -> {
                    try {
                        int numero = Integer.parseInt(input.getText().toString());
                        if (numero < 1 || numero > 6) {
                            agregarLog("\nEntrada inválida: debes ingresar un número entre 1 y 6.");
                            return;
                        }
                        Personaje objetivo = obtenerObjetivo(mistico);
                        String reporte = mistico.predecirYAtacar(numero, objetivo);
                        agregarLog("\n" + reporte);
                        sacudirPanelDe(objetivo);
                        finalizarTurno();
                    } catch (NumberFormatException e) {
                        agregarLog("\nEntrada inválida: debes ingresar un número entre 1 y 6.");
                    }
                })
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel())
                .show();
    }

    private void finalizarTurno() {
        actualizarPanelesUI();

        // Verificar si un equipo fue derrotado
        if (equipoAliado.estaDerrotado() || equipoEnemigo.estaDerrotado()) {
            declararGanador();
            return;
        }

        // Cambiar de turno
        turnoAliado = !turnoAliado;
        if (turnoAliado) { // Si vuelve al turno del jugador, avanza el personaje
            turnoPersonaje = (turnoPersonaje + 1) % equipoAliado.getPersonajes().size();
            if (turnoPersonaje == 0) { // Si completó una vuelta, es nueva ronda
                rondaActual++;
            }
        }

        if (rondaActual > 15) {
            declararGanadorPorPuntos();
            return;
        }

        actualizarInfoTurno();
        btnAtacar.setEnabled(true);
        btnUsarEstrategia.setEnabled(true);
    }

    private void declararGanador() {
        String ganador = equipoEnemigo.estaDerrotado() ? equipoAliado.getNombre() : equipoEnemigo.getNombre();
        agregarLog("\n¡FIN DEL JUEGO!\nEl equipo " + ganador + " ha ganado la batalla.");
        btnAtacar.setEnabled(false);
        btnUsarEstrategia.setEnabled(false);
    }

    private void declararGanadorPorPuntos() {
        int vidaAliada = equipoAliado.getVidaTotal();
        int vidaEnemiga = equipoEnemigo.getVidaTotal();
        String resultado;
        if (vidaAliada > vidaEnemiga) {
            resultado = "¡El equipo " + equipoAliado.getNombre() + " gana por puntos!";
        } else if (vidaEnemiga > vidaAliada) {
            resultado = "¡El equipo " + equipoEnemigo.getNombre() + " gana por puntos!";
        } else {
            resultado = "¡El combate termina en empate!";
        }
        agregarLog("\n¡15 RONDAS COMPLETADAS!\n" + resultado);
        btnAtacar.setEnabled(false);
        btnUsarEstrategia.setEnabled(false);
    }

    private void actualizarPanelesUI() {
        actualizarPanelEquipo(panelAliado, equipoAliado.getPersonajes(), equipoAliado);
        actualizarPanelEquipo(panelEnemigo, equipoEnemigo.getPersonajes(), equipoEnemigo);
    }

    private void actualizarPanelEquipo(LinearLayout panel, List<Personaje> personajes, Equipo equipoDelPanel) {
        panel.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);
        Personaje enTurno = obtenerPersonajeEnTurno();
        boolean esElTurnoDeEstePanel = (turnoAliado && equipoDelPanel == equipoAliado) || (!turnoAliado && equipoDelPanel == equipoEnemigo);

        for (Personaje p : personajes) {
            View vistaPersonaje = inflater.inflate(R.layout.vista_personaje, panel, false);
            TextView txtNombre = vistaPersonaje.findViewById(R.id.nombrePersonaje);
            ProgressBar pbVida = vistaPersonaje.findViewById(R.id.vidaPersonaje);
            TextView txtStats = vistaPersonaje.findViewById(R.id.statsPersonaje);

            txtNombre.setText(p.getNombre());
            pbVida.setMax(p.getVidaMaxima());
            pbVida.setProgress(p.getVida());
            txtStats.setText("ATK: " + p.getAtaque() + " / DEF: " + p.getDefensa());

            // HUD: color de la barra según % de vida restante (verde/ámbar/rojo)
            colorearBarraVida(pbVida, p);

            // HUD: resaltar con borde dorado la tarjeta del personaje en turno
            if (esElTurnoDeEstePanel && p == enTurno) {
                vistaPersonaje.setBackgroundResource(R.drawable.bg_panel_activo);
            }

            if (p.getVida() <= 0) {
                vistaPersonaje.setAlpha(0.5f); // Atenuar si está muerto
            }

            panel.addView(vistaPersonaje);
        }
    }

    private void colorearBarraVida(ProgressBar pbVida, Personaje p) {
        float porcentaje = p.getVidaMaxima() == 0 ? 0 : (float) p.getVida() / p.getVidaMaxima();
        int colorId;
        if (porcentaje > 0.5f) {
            colorId = R.color.vida_alta;
        } else if (porcentaje > 0.25f) {
            colorId = R.color.vida_media;
        } else {
            colorId = R.color.vida_baja;
        }
        pbVida.getProgressDrawable().setColorFilter(
                ContextCompat.getColor(this, colorId), android.graphics.PorterDuff.Mode.SRC_IN);
    }

    // HUD: busca el panel (aliado o enemigo) al que pertenece un personaje y lo sacude
    private void sacudirPanelDe(Personaje personaje) {
        if (personaje == null) return;
        LinearLayout panel = (personaje.getEquipo() == equipoAliado) ? panelAliado : panelEnemigo;
        Animation shake = AnimationUtils.loadAnimation(this, R.anim.shake);
        panel.startAnimation(shake);
    }

    private void actualizarInfoTurno() {
        String equipoEnTurno = turnoAliado ? equipoAliado.getNombre() : equipoEnemigo.getNombre();
        Personaje personajeEnTurno = obtenerPersonajeEnTurno();
        String nombrePersonaje = (personajeEnTurno != null) ? personajeEnTurno.getNombre() : "N/A";
        txtInfoTurno.setText("Ronda " + rondaActual + " - Turno de: " + equipoEnTurno + " (" + nombrePersonaje + ")");

        // HUD: pequeña animación de aparición cada vez que cambia el turno
        Animation pop = AnimationUtils.loadAnimation(this, R.anim.pop_turno);
        txtInfoTurno.startAnimation(pop);
    }

    private Personaje obtenerPersonajeEnTurno() {
        List<Personaje> equipo = turnoAliado ? equipoAliado.getPersonajes() : equipoEnemigo.getPersonajes();
        if (turnoPersonaje >= equipo.size() || equipo.get(turnoPersonaje).getVida() <= 0) {
            // Si el personaje actual está muerto, buscar el siguiente vivo
            for (int i = 0; i < equipo.size(); i++) {
                if (equipo.get(i).getVida() > 0) return equipo.get(i);
            }
            return null; // No hay personajes vivos
        }
        return equipo.get(turnoPersonaje);
    }

    private Personaje obtenerObjetivo(Personaje atacante) {
        List<Personaje> equipoObjetivo = (atacante.getEquipo() == equipoAliado) ? equipoEnemigo.getPersonajes() : equipoAliado.getPersonajes();
        // Estrategia de objetivo simple: atacar al primer enemigo vivo
        for (Personaje p : equipoObjetivo) {
            if (p.getVida() > 0) {
                return p;
            }
        }
        return null; // No hay objetivos vivos
    }
}
