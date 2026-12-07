# MOTION PS 4

Protótipo experimental para investigar o uso do DualShock 4 como controle de movimento em jogos VR no Android.

## Primeira versão: diagnóstico no navegador

1. Publique o repositório com GitHub Pages: **Settings → Pages → Deploy from a branch → main → /(root)**.
2. Abra o site no Chrome do Android.
3. Emparelhe o DualShock 4 em **Configurações do Android → Bluetooth**.
4. Volte ao site e pressione um botão do controle.
5. Confira o nome do dispositivo, botões e eixos recebidos.
6. Opcionalmente, ative o teste dos sensores do próprio celular para conferir a visualização 3D.

## Limitação técnica importante

A Gamepad API do navegador fornece principalmente botões e eixos. Ela não garante acesso aos dados brutos do giroscópio e acelerômetro internos do DualShock 4. O teste de orientação desta página usa os sensores do **telefone**, e identifica isso explicitamente; não deve ser confundido com o movimento do controle.

O DualShock 4 não possui rastreamento absoluto de posição. Mesmo quando dados inerciais são acessíveis por uma implementação nativa, integrar aceleração ao longo do tempo gera deriva e não equivale a um 6DOF estável. Para posição 6DOF confiável será necessário rastreamento externo/óptico ou outra referência espacial.

## Próximas etapas

- Testar o que o Android disponibiliza ao emparelhar o DualShock 4.
- Investigar uma implementação Android nativa para acesso aos relatórios HID, se o aparelho/API permitir.
- Só depois escolher a arquitetura para transmitir pose ao jogo VR.

Esta página é um diagnóstico inicial, não um rastreador 6DOF concluído. Projeto independente, sem afiliação à Sony.
