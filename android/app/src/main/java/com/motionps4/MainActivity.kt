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
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import java.util.Locale

class MainActivity : Activity(), SensorEventListener {
    private lateinit var output: TextView
    private val sensorManagers = mutableListOf<Pair<Int, SensorManager>>()
    private val latest = linkedMapOf<Int, String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        output = TextView(this).apply {
            textSize = 15f
            setPadding(24, 32, 24, 32)
            setTextColor(0xFFEAF5FF.toInt())
            setBackgroundColor(0xFF091321.toInt())
            text = "MOTION PS 4\\nProcurando controles e sensores..."
        }
        val scroll = ScrollView(this).apply { addView(output) }
        setContentView(scroll)
        inspectDevices()
    }

    private fun inspectDevices() {
        sensorManagers.forEach { (id, sm) -> sm.getSensorList(Sensor.TYPE_ALL).forEach { sm.unregisterListener(this, it) } }
        sensorManagers.clear()
        val report = StringBuilder("MOTION PS 4 · DIAGNÓSTICO NATIVO\\nAndroid API: ${android.os.Build.VERSION.SDK_INT}\\n\\n")
        val ids = InputDevice.getDeviceIds()
        if (ids.isEmpty()) report.append("Nenhum dispositivo de entrada encontrado. Emparelhe o DualShock 4 nas configurações Bluetooth e atualize a tela.\\n")
        ids.forEach { id ->
            val device = InputDevice.getDevice(id) ?: return@forEach
            report.append("DISPOSITIVO: ${device.name}\\nID: $id\\nSources: ${device.sources}\\n")
            if (device.name.contains("Wireless Controller", true) || device.name.contains("DualShock", true) || device.name.contains("Sony", true)) {
                val sm = device.sensorManager
                if (sm == null) {
                    report.append("SensorManager do controle: NÃO DISPONÍVEL neste Android/dispositivo.\\n\\n")
                } else {
                    sensorManagers.add(id to sm)
                    val sensors = sm.getSensorList(Sensor.TYPE_ALL)
                    if (sensors.isEmpty()) report.append("SensorManager existe, mas não expôs sensores para este controle.\\n")
                    sensors.forEach { sensor ->
                        report.append("Sensor: ${sensor.name} | tipo=${sensor.stringType} | fabricante=${sensor.vendor}\\n")
                        if (sensor.type == Sensor.TYPE_GYROSCOPE || sensor.type == Sensor.TYPE_ACCELEROMETER) {
                            val ok = sm.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
                            report.append("Leitura registrada: $ok\\n")
                        }
                    }
                    report.append("\\n")
                }
            } else report.append("Outro dispositivo de entrada.\\n\\n")
        }
        if (sensorManagers.isEmpty()) report.append("\\nRESULTADO: nenhum gerenciador de sensores do controle foi disponibilizado. Isso confirma que este aparelho/firmware não está expondo os sensores pelo caminho Android InputDevice.\\n")
        output.text = report.toString() + latest.values.joinToString("\\n", prefix = "\\nLEITURAS EM TEMPO REAL\\n")
    }

    override fun onSensorChanged(event: SensorEvent) {
        val id = event.sensor.id
        val label = when (event.sensor.type) {
            Sensor.TYPE_GYROSCOPE -> "GIROSCÓPIO"
            Sensor.TYPE_ACCELEROMETER -> "ACELERÔMETRO"
            else -> event.sensor.name
        }
        latest[id] = "$label: " + event.values.joinToString(" | ") { String.format(Locale.US, "%.3f", it) }
        runOnUiThread { output.text = output.text.substringBefore("\\nLEITURAS EM TEMPO REAL") + "\\nLEITURAS EM TEMPO REAL\\n" + latest.values.joinToString("\\n") }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    override fun onGenericMotionEvent(event: MotionEvent): Boolean {
        if (event.source and InputDevice.SOURCE_JOYSTICK == InputDevice.SOURCE_JOYSTICK) {
            val device = event.device
            runOnUiThread {
                output.text = output.text.substringBefore("\\nANALÓGICOS") +
                    "\\nANALÓGICOS\\n${device?.name}\\nX=${event.getAxisValue(MotionEvent.AXIS_X)} Y=${event.getAxisValue(MotionEvent.AXIS_Y)}\\nRX=${event.getAxisValue(MotionEvent.AXIS_RX)} RY=${event.getAxisValue(MotionEvent.AXIS_RY)}"
            }
            return true
        }
        return super.onGenericMotionEvent(event)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean = super.onKeyDown(keyCode, event)
    override fun onResume() { super.onResume(); inspectDevices() }
    override fun onPause() { sensorManagers.forEach { (_, sm) -> sm.unregisterListener(this) }; super.onPause() }
}
