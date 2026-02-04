package com.example.gestordetareas;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    // 1. Declaramos las "herramientas" que vamos a usar
    private ArrayList<String> listaTareas;
    private ArrayAdapter<String> adaptador;
    private EditText cajaTexto;
    private ListView vistaLista;
    private Button botonAgregar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 2. Conectamos nuestras herramientas con el diseño XML que hicimos antes
        cajaTexto = findViewById(R.id.etTarea);
        botonAgregar = findViewById(R.id.btnAgregar);
        vistaLista = findViewById(R.id.lvTareas);

        // 3. Preparamos la lista (ArrayList) y el Adaptador (el traductor)
        listaTareas = new ArrayList<>();
        cargarDatos();

        // El adaptador toma la lista y le dice al celular cómo dibujarla
        adaptador = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, listaTareas);

        // Le asignamos el adaptador al ListView
        vistaLista.setAdapter(adaptador);

        // 4. Programamos qué pasa cuando haces CLIC en el botón
        botonAgregar.setOnClickListener(new View.OnClickListener(){

            @Override
            public void onClick(View v) {
                agregarTarea();
            }
        });

        // 5. Programamos qué pasa cuando TOCAS un elemento de la lista
        vistaLista.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                // 'position' nos dice cuál tocaste (0, 1, 2...)
                String tareaEliminada = listaTareas.get(position);

                // Lo borramos de la lista de memoria
                listaTareas.remove(position);

                // ¡Avisamos al adaptador que refresque la pantalla!
                adaptador.notifyDataSetChanged();
                guardarDatos();

                // (Opcional) Mostramos un mensaje rápido en pantalla
                android.widget.Toast.makeText(MainActivity.this,
                        "Eliminado: " + tareaEliminada, android.widget.Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Método para agregar la tarea
    private void agregarTarea() {
        String nuevaTarea = cajaTexto.getText().toString(); // Leemos lo escrito

        if (!nuevaTarea.isEmpty()) { // Si no está vacío...
            listaTareas.add(nuevaTarea); // Lo guardamos en la lista
            adaptador.notifyDataSetChanged(); // ¡Avisamos al celular que la lista cambió!
            guardarDatos();
            cajaTexto.setText(""); // Limpiamos el cuadro para la siguiente tarea
        }
    }

    // MÉTODO PARA GUARDAR LA LISTA EN EL CELULAR
    private void guardarDatos() {
        // Abrimos la "libreta" llamada 'mis_tareas'
        android.content.SharedPreferences preferencias = getSharedPreferences("mis_tareas", MODE_PRIVATE);
        android.content.SharedPreferences.Editor editor = preferencias.edit();

        // Convertimos la lista en un solo texto largo separado por comas
        StringBuilder sb = new StringBuilder();
        for (String tarea : listaTareas) {
            sb.append(tarea).append(",");
        }

        // Guardamos ese texto largo
        editor.putString("lista_guardada", sb.toString());
        editor.apply(); // Guardar cambios
    }

    // MÉTODO PARA CARGAR LA LISTA CUANDO SE ABRE LA APP
    private void cargarDatos() {
        android.content.SharedPreferences preferencias = getSharedPreferences("mis_tareas", MODE_PRIVATE);
        String datos = preferencias.getString("lista_guardada", "");

        if (!datos.isEmpty()) {
            // Cortamos el texto por las comas y lo metemos al ArrayList
            String[] tareasArray = datos.split(",");
            for (String t : tareasArray) {
                listaTareas.add(t);
            }
        }
    }
}