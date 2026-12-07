# MOTION PS 4 — Android Sensor Diagnostic 0.2

Este módulo é um diagnóstico nativo Android, não um APK pronto. Ele procura dispositivos de entrada e tenta obter o SensorManager associado a cada controle via InputDevice.getSensorManager() (API 31+). Se o Android expuser giroscópio/acelerômetro do DualShock 4 por essa interface, o app mostra leituras em tempo real. Também exibe eixos analógicos.

## Como testar
1. Abra a pasta `android` no Android Studio.
2. Aguarde o Gradle sincronizar e instale o app em um Android 12 ou superior.
3. Emparelhe o DualShock 4 pelo Bluetooth do Android antes de abrir o app.
4. Observe se aparecem linhas de GIROSCÓPIO e ACELERÔMETRO enquanto move o controle.

## Interpretação
- Se aparecerem leituras de giroscópio/acelerômetro, o sistema operacional está expondo os sensores e podemos então ligar esses dados ao visualizador 3D.
- Se aparecer que o SensorManager não está disponível ou não expõe sensores, este caminho não funciona nesse aparelho/firmware. Não significa que os sensores físicos não existam; significa que o Android não os disponibilizou por esta API.

O módulo não promete 6DOF: IMU sozinha não fornece posição absoluta estável. A versão web continua servindo para visualizar Gamepad API e sensores do próprio telefone, que são fontes diferentes.
