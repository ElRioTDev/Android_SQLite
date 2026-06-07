package com.example.practica2

import android.app.AlertDialog
import android.os.Bundle
import android.view.ContextMenu
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import coil.compose.AsyncImage

class MainActivity : ComponentActivity() {
    private lateinit var dbHelper: VideojuegoDBHelper 
    private lateinit var adapter: VideojuegoAdapter
    private lateinit var listView: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.layout)

        dbHelper = VideojuegoDBHelper(this)
        listView = findViewById(R.id.listViewVideojuegos)
        val btnCreate = findViewById<Button>(R.id.btnCreate)

        btnCreate.setOnClickListener {
            showGameDialog(null) { refreshList() }
        }

        listView.setOnItemClickListener { _, _, position, _ ->
            val juegos = dbHelper.obtenerTodosLosVideojuegos()
            if (position in juegos.indices) {
                showDetailDialog(position, juegos[position])
            }
        }
        
        registerForContextMenu(listView)

        // Cargamos la lista al iniciar la aplicación
        refreshList()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_add -> {
                showGameDialog(null) { refreshList() }
                true
            }
            R.id.action_exit -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun onCreateContextMenu(menu: ContextMenu?, v: View?, menuInfo: ContextMenu.ContextMenuInfo?) {
        super.onCreateContextMenu(menu, v, menuInfo)
        menuInflater.inflate(R.menu.context_menu, menu)
    }

    override fun onContextItemSelected(item: MenuItem): Boolean {
        val info = item.menuInfo as AdapterView.AdapterContextMenuInfo
        val position = info.position

        return when (item.itemId) {
            R.id.action_edit -> {
                showGameDialog(position) { refreshList() }
                true
            }
            R.id.action_delete -> {
                showDeleteConfirmation(position) { refreshList() }
                true
            }
            else -> super.onContextItemSelected(item)
        }
    }

    private fun refreshList() {
        val juegos = dbHelper.obtenerTodosLosVideojuegos()
        adapter = VideojuegoAdapter(this, juegos)
        listView.adapter = adapter
    }

    private fun showDetailDialog(index: Int, juego: Videojuego) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_detail, null)
        
        dialogView.setViewTreeLifecycleOwner(this)
        dialogView.setViewTreeViewModelStoreOwner(this)
        dialogView.setViewTreeSavedStateRegistryOwner(this)

        val tvNombre = dialogView.findViewById<TextView>(R.id.tvNombreDetalle)
        val tvGenero = dialogView.findViewById<TextView>(R.id.tvGeneroDetalle)
        val tvAnio = dialogView.findViewById<TextView>(R.id.tvAnioDetalle)
        val tvDesarrollador = dialogView.findViewById<TextView>(R.id.tvDesarrolladorDetalle)
        val tvNota = dialogView.findViewById<TextView>(R.id.tvNotaDetalle)
        val composePortada = dialogView.findViewById<ComposeView>(R.id.composePortadaDetalle)
        val composeIcono = dialogView.findViewById<ComposeView>(R.id.composeIconoDetalle)
        val btnEdit = dialogView.findViewById<Button>(R.id.btnEditDetalle)
        val btnDelete = dialogView.findViewById<Button>(R.id.btnDeleteDetalle)

        tvNombre.text = juego.nombre
        tvGenero.text = "Género: ${juego.genero}"
        tvAnio.text = "Año: ${juego.anio}"
        tvDesarrollador.text = "Desarrollador: ${juego.desarrollador}"
        tvNota.text = "Calificación: ${juego.calificacion}"

        composePortada.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
        composeIcono.setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

        composePortada.setContent {
            AsyncImage(
                model = juego.portada,
                contentDescription = "Portada",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }

        composeIcono.setContent {
            AsyncImage(
                model = juego.icono,
                contentDescription = "Icono",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Fit
            )
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("Cerrar", null)
            .create()

        btnEdit.setOnClickListener {
            showGameDialog(index) {
                refreshList()
                dialog.dismiss()
            }
        }

        btnDelete.setOnClickListener {
            showDeleteConfirmation(index) {
                refreshList()
                dialog.dismiss()
            }
        }

        dialog.show()

        dialog.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(this)
            decor.setViewTreeViewModelStoreOwner(this)
            decor.setViewTreeSavedStateRegistryOwner(this)
        }
    }

    private fun showGameDialog(index: Int?, onComplete: () -> Unit) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_game, null)
        
        dialogView.setViewTreeLifecycleOwner(this)
        dialogView.setViewTreeViewModelStoreOwner(this)
        dialogView.setViewTreeSavedStateRegistryOwner(this)

        val etNombre = dialogView.findViewById<EditText>(R.id.etNombre)
        val etGenero = dialogView.findViewById<EditText>(R.id.etGenero)
        val etAnio = dialogView.findViewById<EditText>(R.id.etAnio)
        val etDesarrollador = dialogView.findViewById<EditText>(R.id.etDesarrollador)
        val etNota = dialogView.findViewById<EditText>(R.id.etNota)
        val etIcono = dialogView.findViewById<EditText>(R.id.etIcono)
        val etPortada = dialogView.findViewById<EditText>(R.id.etPortada)

        val builder = AlertDialog.Builder(this).setView(dialogView)

        var idActual = 0
        if (index != null) {
            val juegos = dbHelper.obtenerTodosLosVideojuegos()
            if (index in juegos.indices) {
                val juego = juegos[index]
                idActual = juego.id
                etNombre.setText(juego.nombre)
                etGenero.setText(juego.genero)
                etAnio.setText(juego.anio.toString())
                etDesarrollador.setText(juego.desarrollador)
                etNota.setText(juego.calificacion.toString())
                etIcono.setText(juego.icono)
                etPortada.setText(juego.portada)
            }
            builder.setTitle(R.string.dialog_edit_title)
        } else {
            builder.setTitle(R.string.dialog_create_title)
        }

        builder.setPositiveButton(R.string.btn_save, null)
            .setNegativeButton(R.string.btn_cancel, null)
        
        val dialog = builder.create()
        dialog.show()

        dialog.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(this)
            decor.setViewTreeViewModelStoreOwner(this)
            decor.setViewTreeSavedStateRegistryOwner(this)
        }

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            try {
                val nombre = etNombre.text.toString().trim()
                val anioStr = etAnio.text.toString()
                val notaStr = etNota.text.toString()

                if (nombre.isEmpty()) throw Exception("El nombre es obligatorio")

                val anio = anioStr.toIntOrNull() ?: throw Exception("Año no válido")
                val nota = notaStr.toDoubleOrNull() ?: throw Exception("Nota no válida")

                val nuevoJuego = Videojuego(
                    nombre,
                    etGenero.text.toString().trim(),
                    anio,
                    etDesarrollador.text.toString().trim(),
                    nota,
                    etIcono.text.toString().trim(),
                    etPortada.text.toString().trim(),
                    id = idActual
                )
                
                val success = if (index != null) {
                    dbHelper.actualizarVideojuego(nuevoJuego) > 0
                } else {
                    dbHelper.insertarVideojuego(nuevoJuego) != -1L
                }

                if (success) {
                    onComplete()
                    dialog.dismiss()
                } else {
                    Toast.makeText(this, "Error al guardar el videojuego", Toast.LENGTH_LONG).show()
                }
            } catch (e: Exception) {
                Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showDeleteConfirmation(index: Int, onComplete: () -> Unit) {
        val juegos = dbHelper.obtenerTodosLosVideojuegos()
        if (index !in juegos.indices) return
        val juego = juegos[index]
        
        AlertDialog.Builder(this)
            .setTitle("Confirmar eliminación")
            .setMessage("¿Estás seguro de que quieres eliminar este videojuego?")
            .setPositiveButton("Eliminar") { _, _ ->
                if (dbHelper.eliminarVideojuego(juego.id) > 0) {
                    onComplete()
                } else {
                    Toast.makeText(this, "Error al eliminar", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
