
package com.nebula.ggmouse

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button

class MainActivity : Activity() {

    private val bgColor = Color.rgb(12, 15, 28)
    private val accentColor = Color.rgb(0, 200, 255)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 32, 24, 32)
            setBackgroundColor(bgColor)
        }

        val title = TextView(this).apply {
            text = "GG MOUSE PRO"
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }

        val subtitle = TextView(this).apply {
            text = "ULTIMATE GAMING LAUNCHER"
            textSize = 13f
            setTextColor(accentColor)
            gravity = Gravity.CENTER
        }

        root.addView(title)
        root.addView(subtitle)

        addMenu(root, "ADD GAME")
        addMenu(root, "MY GAMES")
        addMenu(root, "KEYBOARD & MOUSE")
        addMenu(root, "FLOATING PANEL")
        addMenu(root, "SETTINGS")

        setContentView(root)
    }

    private fun addMenu(root: LinearLayout, name: String) {
        val button = Button(this).apply {
            text = name
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(25, 38, 60))
        }

        root.addView(
            button,
            LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                58
            ).apply {
                setMargins(0, 12, 0, 0)
            }
        )
    }
}
