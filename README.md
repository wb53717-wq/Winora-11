# Win 11 Mobile

Protótipo Android em Kotlin + Jetpack Compose inspirado na área de trabalho do Windows 11. A cor padrão é azul e há seletor de cores, modo claro/escuro, menu Iniciar, barra centralizada e janelas demonstrativas com minimizar/maximizar/fechar e arrastar pela barra de título.

## Importante
- Isto NÃO é o Windows 11 e não instala Windows.
- O Explorador mostrado é apenas uma demonstração visual; não navega nos arquivos reais ainda.
- As janelas são internas ao aplicativo, não janelas flutuantes do Android sobre outros apps.
- Projeto-fonte; APK ainda precisa ser compilado no Android Studio com Android SDK instalado.

## Como compilar
1. Abra esta pasta no Android Studio (versão recente).
2. Aguarde o Gradle sincronizar e instalar os componentes solicitados (compileSdk 35).
3. Escolha Build > Build Bundle(s) / APK(s) > Build APK(s).
4. O APK de debug ficará em `app/build/outputs/apk/debug/app-debug.apk`.

Requisitos: JDK 17, Android SDK 35 e conexão para baixar dependências Gradle na primeira sincronização.
