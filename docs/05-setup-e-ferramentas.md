# 🛠️ Setup, Gradle e ferramentas

> Como criar/configurar um projeto Compose, entender o Gradle, os comandos mais usados e as
> ferramentas do Android Studio que fazem diferença no dia a dia.

**Navegação:** [⬅ 04 Cheat sheet](04-cheatsheet.md) · **05 Setup e ferramentas** · [README ⬆](../README.md)

---

## Índice

1. [Criando um projeto novo](#1-criando-um-projeto-novo)
2. [Adicionando Compose a um projeto existente](#2-adicionando-compose-a-um-projeto-existente)
3. [Entendendo os arquivos do Gradle](#3-entendendo-os-arquivos-do-gradle)
4. [Dependências mais usadas](#4-dependências-mais-usadas)
5. [Comandos do Gradle](#5-comandos-do-gradle)
6. [Ferramentas do Android Studio](#6-ferramentas-do-android-studio)
7. [Atalhos e live templates](#7-atalhos-e-live-templates)

---

## 1. Criando um projeto novo

1. Android Studio → **File › New › New Project**
2. Escolha **Empty Activity** (o template com Compose — o "Empty Views Activity" é o de XML)
3. Defina nome, pacote (ex.: `br.com.seunome.app`), **Minimum SDK 24** e linguagem de build **Kotlin DSL**
4. **Finish**. O projeto já vem com Compose, Material 3, tema e um `@Preview`.

## 2. Adicionando Compose a um projeto existente

Com **Kotlin 2.0+**, o compilador do Compose virou um plugin do Kotlin:

```toml
# gradle/libs.versions.toml
[versions]
kotlin = "2.0.21"
composeBom = "2024.12.01"

[libraries]
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version = "1.10.1" }

[plugins]
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
```

```kotlin
// app/build.gradle.kts
plugins {
    alias(libs.plugins.kotlin.compose)          // substitui o antigo composeOptions { kotlinCompilerExtensionVersion }
}

android {
    buildFeatures { compose = true }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))   // BoM: alinha as versões de todas as libs Compose
    implementation(libs.androidx.ui)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.activity.compose)
    debugImplementation(libs.androidx.ui.tooling)         // necessário para o @Preview
}
```

> 📦 **BoM (Bill of Materials):** você declara a versão **uma vez** no BoM e as bibliotecas Compose
> ficam sem versão. Isso garante que todas sejam compatíveis entre si.
>
> 🕰️ Em projetos com Kotlin 1.9 ou anterior você vai ver `composeOptions { kotlinCompilerExtensionVersion = "1.5.x" }`.
> Isso é o jeito antigo: hoje usa-se o plugin `org.jetbrains.kotlin.plugin.compose`.

## 3. Entendendo os arquivos do Gradle

| Arquivo | Papel |
|---|---|
| `settings.gradle.kts` | Nome do projeto, módulos incluídos (`include(":app")`) e repositórios |
| `build.gradle.kts` (raiz) | Declara os plugins com `apply false` |
| `app/build.gradle.kts` | Configuração do módulo: `android { }`, plugins e `dependencies { }` |
| `gradle/libs.versions.toml` | **Version catalog**: versões e coordenadas em um só lugar (`libs.xxx`) |
| `gradle.properties` | Flags do Gradle/Android (memória, AndroidX) |
| `gradle/wrapper/gradle-wrapper.properties` | Versão do Gradle usada pelo `./gradlew` |
| `local.properties` | Caminho do SDK na sua máquina (**não versionar**) |
| `app/google-services.json` | Configuração do Firebase (**não versionar** em repositório público) |

## 4. Dependências mais usadas

| Para quê | Artefato |
|---|---|
| ViewModel no Compose | `androidx.lifecycle:lifecycle-viewmodel-compose` |
| `collectAsStateWithLifecycle` | `androidx.lifecycle:lifecycle-runtime-compose` |
| Navegação | `androidx.navigation:navigation-compose` (+ plugin `kotlin-serialization`) |
| Ícones extras | `androidx.compose.material:material-icons-extended` |
| Imagens da internet | `io.coil-kt:coil-compose` |
| Layouts adaptativos | `androidx.compose.material3.adaptive:adaptive` / `material3-adaptive-navigation-suite` |
| Injeção de dependência | `com.google.dagger:hilt-android` + `androidx.hilt:hilt-navigation-compose` |
| Banco local | `androidx.room:room-runtime` + `room-ktx` (+ KSP) |
| Rede | `com.squareup.retrofit2:retrofit` ou `io.ktor:ktor-client-*` |
| Paginação | `androidx.paging:paging-compose` |
| ConstraintLayout | `androidx.constraintlayout:constraintlayout-compose` |
| Testes de UI | `androidx.compose.ui:ui-test-junit4` + `debugImplementation ui-test-manifest` |

## 5. Comandos do Gradle

> No Windows use `gradlew.bat` (ou `.\gradlew` no PowerShell). No Linux/macOS, `./gradlew`.
> Rode de dentro da pasta do projeto (ex.: `ComposePlayground/`).

| Comando | O que faz |
|---|---|
| `./gradlew assembleDebug` | Gera o APK de debug em `app/build/outputs/apk/debug/` |
| `./gradlew installDebug` | Compila e instala no aparelho/emulador conectado |
| `./gradlew assembleRelease` | Gera o APK de release (precisa de assinatura para instalar) |
| `./gradlew bundleRelease` | Gera o `.aab` para a Play Store |
| `./gradlew test` | Roda os testes de unidade (JVM) |
| `./gradlew connectedAndroidTest` | Roda os testes instrumentados/UI no aparelho |
| `./gradlew lint` | Análise estática (relatório em `app/build/reports/`) |
| `./gradlew clean` | Apaga a pasta `build/` |
| `./gradlew :app:dependencies` | Árvore de dependências (útil para conflitos de versão) |
| `./gradlew --stop` | Para os daemons do Gradle (resolve travamentos estranhos) |
| `adb devices` | Lista aparelhos conectados |
| `adb logcat -s MinhaTag` | Logs filtrados por tag |

## 6. Ferramentas do Android Studio

| Ferramenta | Onde | Para quê |
|---|---|---|
| **Preview** | Painel *Split/Design* de um arquivo com `@Preview` | Ver o composable sem rodar o app |
| **Interactive Preview** | Botão ▶ no preview | Clicar e interagir dentro do preview |
| **Animation Preview** | Ícone de animação no preview | Inspecionar e "rebobinar" animações (use `label`) |
| **Live Edit** | *Settings › Editor › Live Edit* | Ver mudanças de código no aparelho sem reinstalar |
| **Layout Inspector** | *View › Tool Windows › Layout Inspector* | Árvore de UI real, **contagem de recomposições** e skips |
| **Compose compiler reports** | `composeCompiler { reportsDestination = ... }` | Estabilidade das classes e funções *skippable* |
| **Profiler** | *View › Tool Windows › Profiler* | CPU, memória, *jank* |
| **Accessibility Scanner** | App da Play Store | Encontrar problemas de acessibilidade |

## 7. Atalhos e live templates

| Atalho / template | Resultado |
|---|---|
| Digite `comp` + Enter | Esqueleto de função `@Composable` |
| Digite `prev` + Enter | Esqueleto de `@Preview` |
| Digite `paddp` / `weight` + Enter | `Modifier.padding(...dp)` / `Modifier.weight(1f)` |
| `Alt + Enter` (Win) / `⌥ + ↩` (Mac) sobre um composable | **Surround with** Row/Column/Box, extrair, importar |
| `Ctrl + Alt + M` / `⌥ + ⌘ + M` | Extrair função (ótimo para quebrar telas grandes) |
| `Ctrl + Q` / `F1` | Documentação rápida do componente |
| `Ctrl + Shift + F10` | Rodar o preview/configuração atual |

---

**Navegação:** [⬅ 04 Cheat sheet](04-cheatsheet.md) · **05 Setup e ferramentas** · [README ⬆](../README.md)
