<div align="center">

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="Logo Gera Senha" width="108" height="108" />

# Gera Senha

**Gerador de senhas nativo Android, minimalista, seguro e 100% offline.**

[![Versão](https://img.shields.io/badge/versão-1.0.0-141416?style=for-the-badge)](https://github.com/Samue1Fontes/gerador-senhas-android/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202025.12.01-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Material Design 3](https://img.shields.io/badge/Material%203-Design%20System-E85D04?style=for-the-badge&logo=materialdesign&logoColor=white)](https://m3.material.io/)

[![Android](https://img.shields.io/badge/Android-API%2024%2B%20|%20target%2036-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/)
[![Gradle](https://img.shields.io/badge/Gradle-8.13%20Kotlin%20DSL-02303A?style=flat-square&logo=gradle&logoColor=white)](https://gradle.org/)
[![JDK](https://img.shields.io/badge/JDK-17%20Temurin-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED?style=flat-square&logo=docker&logoColor=white)](https://www.docker.com/)
[![JUnit](https://img.shields.io/badge/JUnit-4.13.2-25A162?style=flat-square&logo=junit5&logoColor=white)](https://junit.org/junit4/)
[![Offline](https://img.shields.io/badge/100%25-Offline%20%26%20SecureRandom-8B5CF6?style=flat-square)](https://docs.oracle.com/en/java/javase/17/docs/api/java.base/java/security/SecureRandom.html)

</div>

---

## Sobre o projeto

O **Gera Senha** é um aplicativo Android nativo de tela única focado em **simplicidade, segurança e fluidez visual**. Todas as senhas são geradas exclusivamente em memória com `java.security.SecureRandom` — sem banco de dados, sem histórico, sem login e sem nenhuma permissão de internet.

Desenvolvido como aplicativo real e projeto de portfólio aplicando boas práticas de engenharia Android moderna (Kotlin, Jetpack Compose, Material Design 3, arquitetura em camadas, UDF, testes unitários e build reprodutível em Docker).

---

## Funcionalidades

- **Cinco modalidades de geração de senha:**
  - **Letras:** maiúsculas (`A–Z`) e minúsculas (`a–z`).
  - **Números:** dígitos de `0` a `9`.
  - **Letras e números:** alfanumérica (`A–Z`, `a–z` e `0–9`).
  - **Especiais:** símbolos imprimíveis (`!@#$%^&*()-_=+[]{}|;:,.<>?/`).
  - **Completa:** combinação de todas as categorias acima.
- **Controle de tamanho (`4` a `16` caracteres):** slider horizontal discreto com valor inicial `8` (indo até o padrão de mercado `16`), indicador numérico animado e atualização imediata.
- **Área de senha protagonista:** fonte monoespaçada **fixa e centralizada (`25.sp`)** em todos os tamanhos, sem saltos ou redimensionamento. **Toque em qualquer ponto do card para copiar.**
- **Cópia segura:** feedback visual (*Toque para copiar* → *Copiada* + onda circular + `Snackbar`) e marcação `ClipDescription.EXTRA_IS_SENSITIVE` no Android 13+ (API 33+) para ocultar a prévia na área de transferência do sistema.
- **Dois temas completos com transição via GPU:**
  - Acompanha o tema do dispositivo por padrão (`SYSTEM`).
  - Toque no ícone de lua/sol alterna **Claro (Azimov)** ↔ **Escuro (Obsidian)** com crossfade GPU sem recomposições por frame (`ThemeTransitionContainer`, `460ms`) e salva a escolha em `SharedPreferences`.
  - Segurar o ícone volta a seguir o tema do sistema.
- **Abertura coreografada e microinterações vivas:**
  - Splash animada (~2,8s) com gradiente oficial (`#E85D04` → `#1B161E` → `#8B5CF6`), asterisco branco girando `60°`, máscara tipográfica **Gera Senha**, decodificação *cipher* da tagline e abertura por íris circular (`650ms`).
  - *Cipher scramble* suave (`~400ms`) ao gerar nova senha ou trocar de modalidade.
  - Aura ambiente sutil no card, brilho diagonal (*shimmer*) no botão **Gerar senha**, *spring press-scale* e feedback háptico discreto.

---

## Identidade visual

| Tema / Elemento | Fundo | Superfície | Destaque | Ação principal |
| --- | --- | --- | --- | --- |
| **Claro (Azimov)** | `#FFFFFF` | `#F5F5F7` | `#E85D04` | `#111113` |
| **Escuro (Obsidian)** | `#141416` | `#1E1E22` | `#8B5CF6` | `#8B5CF6` |
| **Logo oficial** | `#E85D04` → `#1B161E` → `#8B5CF6` | — | `#FFFFFF` | Asterisco geométrico 6 pontas |

Ícone disponível em formato **adaptativo vetorial** (API 26+), **monocromático** (Android 13+) e **fallbacks PNG** (`mdpi` até `xxxhdpi`, quadrado e redondo).

---

## Segurança e privacidade

- **CSPRNG real:** usa `java.security.SecureRandom` em todas as gerações.
- **Cobertura de categorias:** modos compostos garantem ao menos um caractere de cada categoria obrigatória antes de preencher o restante uniformemente com o conjunto permitido.
- **Embaralhamento Fisher-Yates:** evita qualquer padrão posicional previsível usando `SecureRandom`.
- **Zero rastreamento e zero rede:** nenhuma permissão `INTERNET` no `AndroidManifest.xml` e `android:allowBackup="false"`. Apenas a preferência visual de tema (`ThemeMode`) é salva localmente.

---

## Arquitetura e estrutura de pastas

Arquitetura enxuta no padrão **MVVM + Unidirectional Data Flow (UDF)** com camada `domain` em Kotlin puro (sem dependências do Android SDK):

```text
gerador-senhas-android/
├── app/
│   ├── build.gradle.kts
│   ├── proguard-rules.pro
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   ├── java/com/senhafacil/app/
│       │   │   ├── MainActivity.kt
│       │   │   ├── data/preferences/
│       │   │   │   └── SharedPreferencesThemeRepository.kt
│       │   │   ├── domain/
│       │   │   │   ├── generator/PasswordGenerator.kt
│       │   │   │   ├── model/PasswordConfig.kt
│       │   │   │   ├── model/PasswordOption.kt
│       │   │   │   ├── model/ThemeMode.kt
│       │   │   │   └── repository/ThemePreferenceRepository.kt
│       │   │   └── ui/
│       │   │       ├── components/
│       │   │       │   ├── GenerateButton.kt
│       │   │       │   ├── PasswordDisplayCard.kt
│       │   │       │   ├── PasswordLengthSlider.kt
│       │   │       │   ├── PasswordOptionSelector.kt
│       │   │       │   └── SplashOverlay.kt
│       │   │       ├── screen/PasswordGeneratorScreen.kt
│       │   │       ├── state/PasswordUiState.kt
│       │   │       ├── theme/
│       │   │       │   ├── Color.kt
│       │   │       │   ├── Shape.kt
│       │   │       │   ├── Theme.kt
│       │   │       │   ├── ThemeTransitionContainer.kt
│       │   │       │   └── Type.kt
│       │   │       ├── util/
│       │   │       │   ├── ClipboardHelper.kt
│       │   │       │   └── MotionModifiers.kt
│       │   │       └── viewmodel/PasswordViewModel.kt
│       │   └── res/
│       │       ├── drawable/           # Ícones vetoriais e camadas adaptativas
│       │       ├── mipmap-anydpi-v26/  # Ícone adaptativo + monocromático
│       │       ├── mipmap-*/           # Fallbacks PNG (API 24–25)
│       │       ├── values/             # Strings e tema claro
│       │       └── values-night/       # Fundo de janela escuro
│       └── test/java/com/senhafacil/app/
│           ├── domain/generator/SecurePasswordGeneratorTest.kt
│           └── ui/viewmodel/PasswordViewModelTest.kt
├── gradle/
│   ├── libs.versions.toml
│   └── wrapper/
├── Dockerfile
├── docker-compose.yml
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle.kts
```

---

## Tecnologias e versões

| Tecnologia | Versão | Papel |
| --- | --- | --- |
| **Kotlin** | `2.2.21` | Linguagem principal |
| **Jetpack Compose BOM** | `2025.12.01` | UI declarativa nativa |
| **Material Design 3** | via Compose BOM | Sistema visual e componentes |
| **Android Gradle Plugin (AGP)** | `8.13.2` | Build Android |
| **Gradle Wrapper** | `8.13` | Automação com Kotlin DSL |
| **JDK** | `17` (Eclipse Temurin) | Runtime de compilação |
| **AndroidX Core KTX** | `1.17.0` | Utilitários Kotlin para Android |
| **AndroidX Lifecycle** | `2.9.4` | `ViewModel` e `StateFlow` em Compose |
| **AndroidX Activity Compose** | `1.11.0` | Integração `ComponentActivity` + edge-to-edge |
| **JUnit** | `4.13.2` | Testes unitários JVM |
| **SDK** | `minSdk 24` / `targetSdk 36` / `compileSdk 36` | Compatibilidade Android 7.0+ |

---

## Como executar com Docker (sem Android Studio)

Pré-requisitos: **Docker** e **Docker Compose**.

```bash
# Construir imagem, executar testes unitários e gerar o APK de debug
docker compose run --rm --build android

# Executar apenas os testes unitários
docker compose run --rm test

# Gerar apenas o APK de debug
docker compose run --rm build

# Executar o Android Lint
docker compose run --rm lint
```

O APK será gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## Como executar localmente (sem Docker)

Com **JDK 17** e **Android SDK** (`platforms;android-36`, `build-tools;36.0.0`, `platform-tools`) instalados e `ANDROID_HOME` configurado:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew lintDebug
```

---

## Testes automatizados

A suíte unitária (**18 testes**) valida:

- Geração de senhas numéricas, letras (maiúsculas e minúsculas), alfanuméricas, especiais e completas.
- Respeito exato ao tamanho solicitado de `4` a `16` caracteres.
- Ausência total de caracteres fora do conjunto permitido.
- Garantia das categorias obrigatórias em modos compostos e alta unicidade.
- Validação dos limites de `PasswordConfig`.
- Fluxo de estado do `PasswordViewModel`, incluindo inicialização, troca de opção, *clamp* de tamanho, nova geração, feedback de cópia e persistência de `ThemeMode`.

---

<div align="center">

© **Samue1Fontes** · [github.com/Samue1Fontes](https://github.com/Samue1Fontes)

</div>
