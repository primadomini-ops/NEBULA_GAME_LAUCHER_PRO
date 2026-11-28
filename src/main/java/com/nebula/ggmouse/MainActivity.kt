
package com.nebula.ggmouse

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private val bg = Color.rgb(12, 15, 28)
    private val panel = Color.rgb(25, 38, 60)
    private val accent = Color.rgb(0, 200, 255)
    private val white = Color.WHITE

    private val prefs by lazy {
        getSharedPreferences("NebulaGames", MODE_PRIVATE)
    }

    private lateinit var root: LinearLayout
    private lateinit var gameList: LinearLayout

    private data class Game(
        val name: String,
        val packageName: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        createDashboard()
    }

    private fun createDashboard() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 30, 22, 20)
            setBackgroundColor(bg)
        }

        val title = TextView(this).apply {
            text = "NEBULA"
            textSize = 30f
            setTextColor(accent)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "GAME LAUNCHER PRO"
            textSize = 14f
            setTextColor(white)
            gravity = Gravity.CENTER
        }

        root.addView(title)
        root.addView(subtitle)

        val addButton = makeButton("+ ADD GAME")
        addButton.setOnClickListener {
            showInstalledGames()
        }

        root.addView(addButton)

        val heading = TextView(this).apply {
            text = "MY GAMES"
            textSize = 19f
            setTextColor(accent)
            setPadding(0, 25, 0, 12)
        }

        root.addView(heading)

        gameList = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        root.addView(
            gameList,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val refreshButton = makeButton("REFRESH GAMES")
        refreshButton.setOnClickListener {
            refreshGameList()
        }

        root.addView(refreshButton)

        setContentView(root)
        refreshGameList()
    }

    private fun makeButton(label: String): Button {
        return Button(this).apply {
            text = label
            textSize = 14f
            setTextColor(white)
            setBackgroundColor(panel)
            isAllCaps = false
        }
    }

    private fun getInstalledGames(): List<Game> {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }

        return packageManager
            .queryIntentActivities(intent, 0)
            .mapNotNull { info ->
                val packageName = info.activityInfo.packageName

                if (packageName == packageName()) {
                    null
                } else {
                    Game(
                        info.loadLabel(packageManager).toString(),
                        packageName
                    )
                }
            }
            .distinctBy { it.packageName }
            .sortedBy { it.name.lowercase() }
    }

    private fun packageName(): String {
        return applicationContext.packageName
    }

    private fun showInstalledGames() {
        val games = getInstalledGames()

        if (games.isEmpty()) {
            Toast.makeText(
                this,
                "Tidak ada aplikasi yang ditemukan",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val saved = prefs.getStringSet(
            "selected_games",
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        val names = games.map { it.name }.toTypedArray()
        val checked = BooleanArray(games.size) {
            saved.contains(games[it].packageName)
        }

        AlertDialog.Builder(this)
            .setTitle("Pilih Game")
            .setMultiChoiceItems(names, checked) { _, which, isChecked ->
                val packageName = games[which].packageName

                if (isChecked) {
                    saved.add(packageName)
                } else {
                    saved.remove(packageName)
                }
            }
            .setPositiveButton("SIMPAN") { _, _ ->
                prefs.edit()
                    .putStringSet("selected_games", saved)
                    .apply()

                refreshGameList()
            }
            .setNegativeButton("BATAL", null)
            .show()
    }

    private fun refreshGameList() {
        gameList.removeAllViews()

        val selected = prefs.getStringSet(
            "selected_games",
            emptySet()
        ) ?: emptySet()

        val installed = getInstalledGames()
        val games = installed.filter {
            selected.contains(it.packageName)
        }

        if (games.isEmpty()) {
            val empty = TextView(this).apply {
                text = "Belum ada game.\nTekan ADD GAME untuk memilih."
                textSize = 14f
                setTextColor(Color.LTGRAY)
                gravity = Gravity.CENTER
                setPadding(10, 30, 10, 30)
            }

            gameList.addView(empty)
            return
        }

        games.forEach { game ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(8, 8, 8, 8)
                setBackgroundColor(panel)
            }

            val name = TextView(this).apply {
                text = game.name
                textSize = 16f
                setTextColor(white)
                setPadding(8, 8, 8, 8)
            }

            val launch = Button(this).apply {
                text = "MAIN"
                setTextColor(white)
                setBackgroundColor(Color.rgb(0, 120, 180))
                setOnClickListener {
                    launchGame(game.packageName)
                }
            }

            val remove = Button(this).apply {
                text = "HAPUS"
                setTextColor(white)
                setOnClickListener {
                    removeGame(game.packageName)
                }
            }

            item.addView(
                name,
                LinearLayout.LayoutParams(0, -2, 1f)
            )
            item.addView(launch)
            item.addView(remove)

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )

            params.setMargins(0, 0, 0, 10)
            gameList.addView(item, params)
        }
    }

    private fun launchGame(packageName: String) {
        val intent = packageManager
            .getLaunchIntentForPackage(packageName)

        if (intent != null) {
            startActivity(intent)
        } else {
            Toast.makeText(
                this,
                "Game tidak dapat dijalankan",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun removeGame(packageName: String) {
        val selected = prefs.getStringSet(
            "selected_games",
            emptySet()
        )?.toMutableSet() ?: mutableSetOf()

        selected.remove(packageName)

        prefs.edit()
            .putStringSet("selected_games", selected)
            .apply()

        refreshGameList()
    }

    override fun onResume() {
        super.onResume()

        if (::gameList.isInitialized) {
            refreshGameList()
        }
    }
}
