package com.motionps4

import android.app.Activity
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.InputDevice
import android.view.KeyEvent
import android.view.MotionEvent
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), SensorEventListener {
    private lateinit var output: TextView
    private val sensorManagers = mutableListOf<SensorManager>()
    private val latest = linkedMapOf<Int, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        output = TextView(this).apply {
            textSize = 15f
            setPadding(24, 32, 24, 32)
            setTextColor(0xFFEAF5FF.toInt())
            setBackgroundColor(0xFF091321.toInt())
            text = "MOTION PS 4\nIniciando diagnóstico..."
        }
        setContentView(ScrollView(this).apply { addView(output) })
        inspectDevices()
    }

    private fun inspectDevices() {
        if (!::output.isInitialized) return
        val report = StringBuilder("MOTION PS 4 · DIAGNÓSTICO NATIVO\nAndroid API: ${android.os.Build.VERSION.SDK_INT}\n\n")
        try {
            sensorManagers.forEach { sm ->
                try { sm.unregisterListener(this) } catch (_: Exception) {}
            }
            sensorManagers.clear()

            val ids = InputDevice.getDeviceIds()
            if (ids.isEmpty()) {
                report.append("Nenhum dispositivo de entrada encontrado. Emparelhe o DualShock 4 nas configurações Bluetooth e toque em ATUALIZAR.\n")
            }

            ids.forEach { id ->
                try {
                    val device = InputDevice.getDevice(id) ?: return@forEach
                    report.append("DISPOSITIVO: ${device.name}\nID: $id\nSources: ${device.sources}\n")
                    val isController = device.name.contains("Wireless Controller", true) ||
                        device.name.contains("DualShock", true) ||
                        device.name.contains("Sony", true)

                    if (isController) {
                        val sm = try { device.sensorManager } catch (e: Throwable) {
                            report.append("Não foi possível consultar os sensores: ${e.javaClass.simpleName}: ${e.message}\n\n")
                            null
                        }
                        if (sm == null) {
                            report.append("SensorManager do controle: NÃO DISPONÍVEL neste Android/dispositivo.\n\n")
                        } else {
                            sensorManagers.add(sm)
                            val sensors = try { sm.getSensorList(Sensor.TYPE_ALL) } catch (e: Throwable) {
                                report.append("Falha ao listar sensores: ${e.javaClass.simpleName}: ${e.message}\n\n")
                                emptyList()
                            }
                            if (sensors.isEmpty()) report.append("Nenhum sensor foi exposto para este controle.\n")
                            sensors.forEach { sensor ->
                                report.append("Sensor: ${sensor.name} | tipo=${sensor.stringType} | fabricante=${sensor.vendor}\n")
                                if (sensor.type == Sensor.TYPE_GYROSCOPE || sensor.type == Sensor.TYPE_ACCELEROMETER) {
                                    val registered = try {
                                        sm.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
                                    } catch (_: Throwable) { false }
                                    report.append("Leitura registrada: $registered\n")
                                }
                            }
                            report.append("\n")
                        }
                    } else {
                        report.append("Outro dispositivo de entrada.\n\n")
                    }
                } catch (e: Throwable) {
                    report.append("Erro ao consultar dispositivo ID $id: ${e.javaClass.simpleName}: ${e.message}\n\n")
                }
            }

            if (sensorManagers.isEmpty()) {
                report.append("\nRESULTADO: o Android não disponibilizou um gerenciador de sensores utilizável para o controle. Isso não impede o teste dos botões e analógicos.\n")
            }
        } catch (e: Throwable) {
            report.append("\nERRO CONTROLADO NO DIAGNÓSTICO: ${e.javaClass.simpleName}: ${e.message}\nO aplicativo permaneceu aberto para mostrar o erro.\n")
        }

        val refresh = android.widget.Button(this).apply {
            text = "ATUALIZAR DISPOSITIVOS"
            setOnClickListener { inspectDevices() }
        }
        val content = report.toString() + latest.values.joinToString("\n", prefix = "\nLEITURAS EM TEMPO REAL\n")
        output.text = content
        // Keep the refresh action available without relying on controller reconnection.
        (output.parent as? ScrollView)?.let { scroll ->
            val container = android.widget.LinearLayout(this).apply {
                orientation = android.widget.LinearLayout.VERTICAL
                addView(refresh)
                addView(output)
            }
            scroll.removeAllViews()
            scroll.addView(container)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        val label = when (event.sensor.type) {
            Sensor.TYPE_GYROSCOPE -> "GIROSCÓPIO"
            Sensor.TYPE_ACCELEROMETER -> "ACELERÔMETRO"
            else -> event.sensor.name
        }
        latest[event.sensor.id] = "$label: " + event.values.joinToString(" | ") {
            String.format(Locale.US, "%.3f", it)
        }
        runOnUiThread {
            val base = output.text.toString().substringBefore("\nLEITURAS EM TEMPO REAL")
            output.text = base + "\nLEITURAS EM TEMPO REAL\n" + latest.values.joinToString("\n")
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.source and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK) {
            val device = event.device
            runOnUiThread {
                val base = output.text.toString().substringBefore("\nANALÓGICOS")
                output.text = base + "\nANALÓGICOS\n${device?.name}\n" +
                    "X=${event.getAxisValue(MotionEvent.AXIS_X)} Y=${event.getAxisValue(MotionEvent.AXIS_Y)}\n" +
                    "RX=${event.getAxisValue(MotionEvent.AXIS_RX)} RY=${event.getAxisValue(MotionEvent.AXIS_RY)}"
            }
            return true
        }
        return super.onGenericMotionEvent(event)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean = super.onKeyDown(keyCode, event)

    override fun onResume() {
        super.onResume()
        if (::output.isInitialized) inspectDevices()
    }

    override fun onPause() {
        sensorManagers.forEach { sm ->
            try { sm.unregisterListener(this) } catch (_: Exception) {}
        }
        super.onPause()
    }
}
