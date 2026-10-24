package com.esteban.datospersonales;

// ===== IMPORTS: las clases de Android y Java que usamos en este archivo =====
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.materialswitch.MaterialSwitch;

import java.util.ArrayList;
import java.util.List;

// MainActivity es la pantalla de la app. Hereda de AppCompatActivity, que es la que
// permite cambiar el idioma de la app con AppCompatDelegate.
public class MainActivity extends AppCompatActivity {

    // Constante: a partir de esta edad se considera "mayor de edad"
    private static final int MAYORIA_EDAD = 18;

    // Variables para guardar los controles del layout (se rellenan en enlazarControles)
    private Spinner spIdioma, spEstadoCivil;
    private EditText etNombre, etApellidos, etEdad;
    private RadioGroup rgGenero;
    private MaterialSwitch swHijos;
    private TextView tvRespuestaHijos, tvMensaje;
    private Button btnMostrar, btnReiniciar;

    // onCreate se ejecuta al abrir la pantalla (y otra vez al girar el móvil o cambiar de idioma)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Carga el diseño. Android elige solo layout/ o layout-land/ según la orientación.
        setContentView(R.layout.activity_main);

        // Código de la plantilla: si algún móvil dibuja la app por debajo de las barras
        // del sistema (Android 15 o superior), añade el relleno necesario a la vista "main".
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Preparamos la pantalla paso a paso; cada método está explicado más abajo
        enlazarControles();
        configurarIdioma();
        configurarSwitchHijos();
        configurarBotones();
    }

    // ---------- 1. Enlazar cada variable con su control del XML ----------
    // findViewById busca en el layout el control que tiene ese id.
    private void enlazarControles() {
        spIdioma = findViewById(R.id.spIdioma);
        etNombre = findViewById(R.id.etNombre);
        etApellidos = findViewById(R.id.etApellidos);
        etEdad = findViewById(R.id.etEdad);
        rgGenero = findViewById(R.id.rgGenero);
        spEstadoCivil = findViewById(R.id.spEstadoCivil);
        swHijos = findViewById(R.id.swHijos);
        tvRespuestaHijos = findViewById(R.id.tvRespuestaHijos);
        tvMensaje = findViewById(R.id.tvMensaje);
        btnMostrar = findViewById(R.id.btnMostrar);
        btnReiniciar = findViewById(R.id.btnReiniciar);
    }

    // ---------- 2. Botones: listener de clic ----------
    // A cada botón le damos un OnClickListener. Android llama a su onClick() cada vez que se pulsa.
    private void configurarBotones() {
        btnMostrar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarDatos();   // al pulsar "Mostrar datos"
            }
        });

        btnReiniciar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reiniciar();      // al pulsar "Reiniciar"
            }
        });
    }

    // ---------- 3. Switch: cambia la etiqueta entre Sí y No ----------
    // onCheckedChanged se ejecuta cada vez que el switch se enciende o se apaga.
    private void configurarSwitchHijos() {
        swHijos.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton boton, boolean marcado) {
                // Operador ternario: si marcado es true pone "Sí", si no pone "No"
                tvRespuestaHijos.setText(marcado ? R.string.si : R.string.no);
            }
        });
    }

    // ---------- 4. Botón "Mostrar datos" ----------
    private void mostrarDatos() {
        // Leemos lo escrito. trim() quita espacios del principio y del final
        // (así "   " cuenta como vacío).
        String nombre = etNombre.getText().toString().trim();
        String apellidos = etApellidos.getText().toString().trim();
        String edadTexto = etEdad.getText().toString().trim();
        int idGenero = rgGenero.getCheckedRadioButtonId();       // -1 si no hay ninguno marcado
        int posEstado = spEstadoCivil.getSelectedItemPosition(); // 0 = "Estado civil…"

        // a) Apuntamos en una lista los campos de texto que están vacíos
        List<String> faltaEscribir = new ArrayList<>();
        if (nombre.isEmpty()) faltaEscribir.add(getString(R.string.campo_nombre));
        if (apellidos.isEmpty()) faltaEscribir.add(getString(R.string.campo_apellidos));
        if (edadTexto.isEmpty()) faltaEscribir.add(getString(R.string.campo_edad));

        // b) Y en otra lista las selecciones que no se han hecho
        List<String> faltaSeleccionar = new ArrayList<>();
        if (idGenero == -1) faltaSeleccionar.add(getString(R.string.campo_genero));
        if (posEstado == 0) faltaSeleccionar.add(getString(R.string.campo_estado_civil));

        // c) Si falta algo: mensaje rojo en la etiqueta y salimos (return) sin mostrar el Toast
        if (!faltaEscribir.isEmpty() || !faltaSeleccionar.isEmpty()) {
            StringBuilder error = new StringBuilder(); // para ir juntando texto
            if (!faltaEscribir.isEmpty()) {
                // "Te falta escribir " + "nombre, apellidos y edad"
                error.append(getString(R.string.falta_escribir, unirConY(faltaEscribir)));
            }
            if (!faltaSeleccionar.isEmpty()) {
                if (error.length() > 0) error.append("\n"); // salto de línea si ya había texto
                error.append(getString(R.string.falta_seleccionar, unirConY(faltaSeleccionar)));
            }
            tvMensaje.setText(error.toString());
            return;
        }

        // d) Datos completos: borramos el mensaje de error y preparamos las piezas del resumen
        tvMensaje.setText("");

        // Edad: convertimos el texto a número para poder compararlo con 18
        int edad = Integer.parseInt(edadTexto);
        String textoEdad = getString(edad >= MAYORIA_EDAD ? R.string.mayor_edad : R.string.menor_edad);

        // Género: comparamos el id marcado con el del RadioButton "Hombre"
        boolean esHombre = (idGenero == R.id.rbHombre);
        String textoGenero = getString(esHombre ? R.string.texto_hombre : R.string.texto_mujer);

        // Estado civil: elegimos el array masculino o femenino para que concuerde ("casado"/"casada")
        String[] estados = getResources().getStringArray(
                esHombre ? R.array.estados_hombre : R.array.estados_mujer);
        String textoEstado = estados[posEstado - 1]; // -1 porque la posición 0 es "Estado civil…"

        // Hijos: según esté encendido o apagado el switch
        String textoHijos = getString(swHijos.isChecked() ? R.string.con_hijos : R.string.sin_hijos);

        // e) Rellenamos los huecos %1$s…%6$s de la plantilla y mostramos la notificación (Toast)
        String mensaje = getString(R.string.mensaje_resumen,
                apellidos, nombre, textoEdad, textoGenero, textoEstado, textoHijos);
        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show(); // LENGTH_LONG = unos 3,5 segundos
    }

    // Une ["nombre", "apellidos", "edad"] como "nombre, apellidos y edad"
    // (la "y" sale de strings.xml, así en inglés es "and" y en francés "et")
    private String unirConY(List<String> partes) {
        if (partes.size() == 1) {
            return partes.get(0); // un solo elemento: no hace falta "y"
        }
        // Todos menos el último, separados por comas
        String inicio = TextUtils.join(", ", partes.subList(0, partes.size() - 1));
        String ultimo = partes.get(partes.size() - 1);
        return inicio + " " + getString(R.string.conjuncion_y) + " " + ultimo;
    }

    // ---------- 5. Botón "Reiniciar" ----------
    // Deja cada control como al abrir la app, tal y como pide el enunciado.
    private void reiniciar() {
        etNombre.setText("");
        etApellidos.setText("");
        etEdad.setText("");
        rgGenero.clearCheck();         // ningún género marcado
        spEstadoCivil.setSelection(0); // "Estado civil…" = sin elegir
        swHijos.setChecked(false);     // No (el listener pone la etiqueta en "No")
        tvMensaje.setText("");         // sin mensaje de error
        etNombre.requestFocus();       // el cursor vuelve al campo Nombre
    }

    // ---------- 6. Cambio de idioma por código ----------
    private void configurarIdioma() {
        // Lista de códigos en el mismo orden que el Spinner: es, en, fr
        final String[] codigos = getResources().getStringArray(R.array.codigos_idioma);

        // Dejamos marcado en el Spinner el idioma que está activo ahora
        String actual = idiomaActual();
        for (int i = 0; i < codigos.length; i++) {
            if (codigos[i].equals(actual)) {
                spIdioma.setSelection(i, false);
                break;
            }
        }

        // onItemSelected se ejecuta cuando el usuario elige una opción del desplegable
        spIdioma.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String elegido = codigos[position];
                // Solo cambiamos si es distinto; si no, entraríamos en un bucle infinito
                if (!elegido.equals(idiomaActual())) {
                    // Cambia el idioma SOLO de esta app y recarga la pantalla con values-en / values-fr
                    AppCompatDelegate.setApplicationLocales(
                            LocaleListCompat.forLanguageTags(elegido));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Obligatorio escribirlo, pero no hace falta hacer nada
            }
        });
    }

    // Devuelve el código del idioma con el que se está mostrando la app ahora ("es", "en" o "fr")
    private String idiomaActual() {
        return getResources().getConfiguration().getLocales().get(0).getLanguage();
    }
}