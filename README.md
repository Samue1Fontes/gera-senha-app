<div align="center">

<br />

<img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher.png" alt="Logo Gera Senha" width="116" height="116" />

# Gera Senha

**Gerador de senhas nativo Android — minimalista, seguro e 100% offline.**

<br />

[![Versão](https://img.shields.io/badge/versão-1.0.0-141416?style=for-the-badge)](https://github.com/Samue1Fontes/gerador-senhas-android/releases)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.2.21-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Jetpack Compose](https://img.shields.io/badge/Compose-BOM%202025.12.01-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Material 3](https://img.shields.io/badge/Material%203-Design-FE6A00?style=for-the-badge&logo=materialdesign&logoColor=white)](https://m3.material.io/)

[![Android](https://img.shields.io/badge/Android-API%2024%2B%20→%2036-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/)
[![Gradle](https://img.shields.io/badge/Gradle-8.13%20Kotlin%20DSL-02303A?style=flat-square&logo=gradle&logoColor=white)](https://gradle.org/)
[![JDK](https://img.shields.io/badge/JDK-17%20Temurin-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://adoptium.net/)
[![Docker](https://img.shields.io/badge/Docker-Build%20Ready-2496ED?style=flat-square&logo=docker&logoColor=white)](https://www.docker.com/)
[![JUnit](https://img.shields.io/badge/Testes-18%20passing-25A162?style=flat-square&logo=junit5&logoColor=white)](https://junit.org/junit4/)
[![Offline](https://img.shields.io/badge/Rede-0%20permissões-8A5BF5?style=flat-square)](#segurança-e-privacidade)

<br />

[Funcionalidades](#funcionalidades) · [Identidade visual](#identidade-visual) · [Arquitetura](#arquitetura) · [Execução](#como-executar) · [Testes](#testes-automatizados)

<br />

</div>

---

## Sobre

O **Gera Senha** é um aplicativo Android nativo de **tela única**, criado para entregar uma experiência rápida, elegante e confiável no uso diário — sem distrações, sem anúncios, sem login e sem tráfego de rede.

Todas as senhas são geradas exclusivamente em memória usando **`java.security.SecureRandom`** com embaralhamento **Fisher-Yates**. Apenas a preferência de tema visual é salva localmente.

---

## Funcionalidades

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>5 modos de geração</h3>
      Escolha entre <b>Letras</b> (A–Z / a–z), <b>Números</b> (0–9), <b>Letras e números</b>, <b>Especiais</b> ou <b>Todos os caracteres</b>.
    </td>
    <td width="50%" valign="top">
      <h3>Tamanho de 4 a 16</h3>
      Slider horizontal discreto (inicial em <b>8</b>, até o padrão de mercado <b>16</b>) com contador animado e feedback háptico.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>Cópia segura em 1 toque</h3>
      Toque em qualquer ponto do card para copiar. No Android 13+, a prévia do sistema é ocultada com <code>EXTRA_IS_SENSITIVE</code>.
    </td>
    <td width="50%" valign="top">
      <h3>Dois temas + GPU crossfade</h3>
      Segue o tema do sistema por padrão. Alterne entre <b>Claro (Azimov)</b> e <b>Escuro (Obsidian)</b> com transição fluida em <code>460ms</code> sem recomposições por frame.
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>Tipografia fixa e centralizada</h3>
      Fonte monoespaçada sempre em <b>25.sp</b> do tamanho mínimo ao máximo — leitura clara, sem saltos nem redimensionamento.
    </td>
    <td width="50%" valign="top">
      <h3>Motion e splash coreografada</h3>
      Abertura com asterisco girando 60°, decodificação <i>cipher</i>, íris circular, <i>cipher scramble</i> ao gerar e brilho diagonal no botão principal.
    </td>
  </tr>
</table>

---

## Identidade visual

Logo oficial dividida **50/50** unindo as duas personalidades do aplicativo: metade em gradiente vertical (`#FE6A00` → `#C5637C` → `#8A5BF5`) com asterisco branco; metade em **Obsidian `#141416`** com asterisco em gradiente. Disponível em vetor adaptativo (API 26+), camada monocromática (Android 13+) e fallbacks PNG (`mdpi`–`xxxhdpi`).

| Tema | Fundo | Superfície | Destaque & CTA | Opção ativa |
| :--- | :---: | :---: | :---: | :---: |
| **Claro (Azimov)** | ![#FFFFFF](https://img.shields.io/badge/-%23FFFFFF-FFFFFF?style=flat-square&labelColor=FFFFFF) | ![#F5F5F7](https://img.shields.io/badge/-%23F5F5F7-F5F5F7?style=flat-square&labelColor=F5F5F7) | ![#E85D04](https://img.shields.io/badge/-%23E85D04-E85D04?style=flat-square&labelColor=E85D04) | ![#111113](https://img.shields.io/badge/-%23111113-111113?style=flat-square&labelColor=111113) |
| **Escuro (Obsidian)** | ![#141416](https://img.shields.io/badge/-%23141416-141416?style=flat-square&labelColor=141416) | ![#1E1E22](https://img.shields.io/badge/-%231E1E22-1E1E22?style=flat-square&labelColor=1E1E22) | ![#8B5CF6](https://img.shields.io/badge/-%238B5CF6-8B5CF6?style=flat-square&labelColor=8B5CF6) | ![#F4F4F5](https://img.shields.io/badge/-%23F4F4F5-F4F4F5?style=flat-square&labelColor=F4F4F5) |

---

## Segurança e privacidade

- **CSPRNG de verdade:** `java.security.SecureRandom` em todas as gerações.
- **Cobertura garantida:** modos compostos asseguram ao menos um caractere de cada categoria obrigatória antes de preencher o restante uniformemente.
- **Embaralhamento Fisher-Yates:** evita padrões posicionais previsíveis.
- **Offline por design:** zero permissão `INTERNET` no `AndroidManifest.xml`, sem banco de dados e `android:allowBackup="false"`.

---

## Arquitetura

Padrão **MVVM + Unidirectional Data Flow (UDF)** com camada `domain` em **Kotlin puro** (sem dependências do Android SDK):

```mermaid
flowchart LR
    UI["Compose UI<br/>(Stateless / Dumb)"] -- "eventos" --> VM["PasswordViewModel<br/>(StateFlow)"]
    VM -- "PasswordUiState" --> UI
    VM --> GEN["SecurePasswordGenerator<br/>(domain puro · SecureRandom)"]
    VM --> REPO["ThemePreferenceRepository<br/>(SharedPreferences)"]
```

<details>
<summary><strong>Ver estrutura completa de pastas</strong></summary>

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
│       │       ├── drawable/           # Vetores e camadas adaptativas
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

</details>

---

## Como executar

### Com Docker *(recomendado — sem Android Studio)*

Pré-requisitos: **Docker** e **Docker Compose**.

```bash
# Construir ambiente, rodar testes e gerar APK de debug
docker compose run --rm --build android

# Apenas testes unitários
docker compose run --rm test

# Apenas APK de debug
docker compose run --rm build

# Android Lint
docker compose run --rm lint
```

### Localmente *(sem Docker)*

Com **JDK 17** e **Android SDK** (`platforms;android-36`, `build-tools;36.0.0`, `platform-tools`) configurados em `ANDROID_HOME`:

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew lintDebug
```

**Saída do APK de debug:**

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## Testes automatizados

A suíte unitária (**18 testes JVM**) cobre:

- Todas as cinco modalidades (`Letras`, `Números`, `Letras e números`, `Especiais` e `Todos os caracteres`).
- Respeito exato ao tamanho solicitado de `4` a `16` caracteres.
- Ausência de caracteres fora do conjunto permitido e garantia das categorias obrigatórias.
- Validação dos limites de `PasswordConfig`.
- Fluxo de estado do `PasswordViewModel`, *clamp* de tamanho, nova geração, feedback de cópia e persistência de `ThemeMode`.

---

## Stack

| Tecnologia | Versão | Uso |
| :--- | :--- | :--- |
| **Kotlin** | `2.2.21` | Linguagem principal |
| **Jetpack Compose BOM** | `2025.12.01` | UI declarativa nativa |
| **Material Design 3** | via BOM | Design system |
| **AGP / Gradle Wrapper** | `8.13.2` / `8.13` | Build com Kotlin DSL |
| **JDK** | `17` (Temurin) | Runtime de compilação |
| **AndroidX Core / Lifecycle / Activity** | `1.17.0` / `2.9.4` / `1.11.0` | `ViewModel`, `StateFlow` e edge-to-edge |
| **JUnit** | `4.13.2` | Testes unitários |
| **Android SDK** | `min 24` · `target 36` · `compile 36` | Android 7.0+ |

---

<div align="center">

Desenvolvido por **[Samue1Fontes](https://github.com/Samue1Fontes)**

</div>
