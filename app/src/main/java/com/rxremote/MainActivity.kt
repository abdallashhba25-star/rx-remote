package com.rxremote

import android.content.Context
import android.graphics.Color
import android.hardware.ConsumerIrManager
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val addr = 0
    private val buttons = linkedMapOf(
        "باور" to 28, "OK" to 6, "كتم" to 8,
        "فوق" to 26, "تحت" to 72, "معلومات" to 16,
        "صوت +" to 15, "صوت -" to 69,
        "1" to 84, "2" to 22, "3" to 21,
        "4" to 80, "5" to 18, "6" to 17,
        "7" to 76, "8" to 14, "9" to 13
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val ir = getSystemService(Context.CONSUMER_IR_SERVICE) as? ConsumerIrManager
        val hasIr = ir?.hasIrEmitter() == true

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#111111"))
            setPadding(24, 36, 24, 24)
        }

        val status = TextView(this).apply {
            text = if (hasIr) "جاهز للإرسال (NEC addr=$addr)" else "الجهاز لا يحتوي على مرسل IR"
            setTextColor(if (hasIr) Color.parseColor("#88FF88") else Color.parseColor("#FF7777"))
            textSize = 16f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 20)
        }
        root.addView(status)

        val grid = GridLayout(this).apply {
            columnCount = 3
        }

        buttons.forEach { (label, cmd) ->
            val btn = Button(this).apply {
                text = "$label\n($cmd)"
                setBackgroundColor(Color.parseColor("#2B2B2B"))
                setTextColor(Color.WHITE)
                textSize = 15f
                val params = GridLayout.LayoutParams().apply {
                    width = 0
                    height = 170
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(8, 8, 8, 8)
                }
                layoutParams = params
                setOnClickListener {
                    if (!hasIr || ir == null) {
                        Toast.makeText(this@MainActivity, "مفيش IR في الجهاز", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    sendNec(ir, addr, cmd)
                    status.text = "تم إرسال $label ($cmd)"
                }
            }
            grid.addView(btn)
        }

        val scroll = ScrollView(this)
        scroll.addView(grid)
        root.addView(scroll)
        setContentView(root)
    }

    private fun sendNec(ir: ConsumerIrManager, addr: Int, cmd: Int) {
        val a = addr and 0xFF
        val c = cmd and 0xFF
        val value = a or ((a xor 0xFF) shl 8) or (c shl 16) or ((c xor 0xFF) shl 24)
        val pulses = ArrayList<Int>(67)
        pulses.add(9000)
        pulses.add(4500)
        for (i in 0 until 32) {
            pulses.add(560)
            pulses.add(if (((value ushr i) and 1) == 1) 1690 else 560)
        }
        pulses.add(560)
        ir.transmit(38000, pulses.toIntArray())
    }
}
