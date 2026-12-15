# Decalque

Ctrl+C da tela do Android. Toca em **COPIAR TELA** na notificação fixa e o app guarda os pixels da tela atual. Toca na notificação (ou em **VER**) e a imagem abre congelada em tela cheia, com zoom. A próxima cópia substitui a anterior.

- Não usa MediaProjection: sem ícone de transmissão e sem o aviso "começar a gravar?".
- Não aciona o print do sistema: sem animação, sem som, sem a miniatura de print.
- Não salva na galeria. A imagem fica em `files/ultima.png`, que é privado do app.
- Android 11+ (API 30).

## Como funciona

É um serviço de acessibilidade que usa `takeScreenshot()`. Quando o toque vem da notificação, o app recolhe a cortina, espera uns 650 ms e depois copia, pra cortina não sair na imagem. Pelo botão de acessibilidade a cópia é praticamente imediata.

## Compilar

Faz push pro GitHub e o Actions gera o APK (artifact `Decalque-debug`). Também abre direto no Android Studio.

## Configurar no celular

1. Abre o app e permite a notificação.
2. Liga **Decalque** em Configurações › Acessibilidade.
   - Se aparecer "configuração restrita": Apps › Decalque › ⋮ › Permitir configurações restritas.
3. Opcional: liga o atalho de acessibilidade do Decalque pra copiar sem abrir a cortina.

## Limitações

- Apps com `FLAG_SECURE` (bancos, senhas, alguns streamings) saem pretos ou recusam a cópia.
- O sistema limita a uma cópia a cada ~⅓ de segundo.
