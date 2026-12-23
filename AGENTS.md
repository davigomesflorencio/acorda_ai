# AGENTS.md — Acordaí (Wear OS)

## Regras Obrigatórias de Arquitetura e Testes

- Use **Clean Architecture** e **Clean Code** com **MVVM** (`presentation` -> `domain` <- `data`).
- Para cada **UseCase**, faça testes unitários em `app/test/davi/android/alarmapp/domain/usecase/`.
- Para cada **Repository**, faça testes unitários em `app/test/davi/android/alarmapp/data/repository/`.
- Mantenha também cobertura de testes unitários para **ViewModels**, **Receivers**, **Workers**, **Schedulers** e serviços de domínio.
- Atualize os três arquivos de strings sempre que adicionar/alterar textos de UI:
  - `app/res/values/strings.xml` (inglês - padrão)
  - `app/res/values-pt-rBR/strings.xml` (português do Brasil)
  - `app/res/values-es/strings.xml` (espanhol)

---

## Visão Geral do App

- **Nome**: Acordaí (`applicationId`: `davi.android.alarmapp`)
- **Plataforma**: Android Wear OS standalone (`<uses-feature android:name="android.hardware.type.watch" />`, `com.google.android.wearable.standalone=true`)
- **SDKs** (`app/module.yaml`): `minSdk = 33`, `targetSdk = 36`, `compileSdk = 36`, JVM `11`
- **Privacidade / Rede**: app 100% local e offline (sem conta, sem anúncios, sem analytics e sem permissão de internet).
- **Idiomas**: suporte a escolha de idioma no app via `LocaleManager` (`app/res/xml/locales_config.xml`) entre idioma do relógio, `en`, `es` e `pt-BR`.

---

## Stack e Tecnologias (`libs.versions.toml` e `app/module.yaml`)

- **Build system**: **Kotlin Toolchain (Amper)** via wrapper `./kotlin` (`project.yaml` + `app/module.yaml`), **não** Gradle tradicional.
- **Linguagem**: Kotlin `2.2.0` + `kotlinx-serialization-json` (`1.8.1`) + KSP.
- **UI**:
  - Jetpack Compose (`compose.enabled = true`, `version: 1.10.0`, `compose-bom = 2024.09.00`)
  - Wear Compose Material 3 (`androidx.wear.compose:compose-material3:1.6.2`)
  - Wear Compose Foundation (`androidx.wear.compose:compose-foundation:1.6.2`)
  - Ícones: Phosphor Icons (`com.adamglin:phosphor-icon:1.0.0`)
  - Tipografia: Google Fonts (`Hind Siliguri` via `androidx.compose.ui:ui-text-google-fonts:1.10.4`)
  - Splash: `androidx.core:core-splashscreen:1.0.1`
- **Navegação**: Navigation 3 (`androidx.navigation3:navigation3-runtime`, `navigation3-ui`, `androidx.lifecycle:lifecycle-viewmodel-navigation3`) com rotas `@Serializable` (`NavKey`) em `presentation/navigation/Routes.kt` e `NavDisplay` em `AlarmAppNavigation.kt`.
- **Injeção de Dependência**: Koin (`3.4.3`) em `di/` (`AppAlarmModule`, `DatabaseModule`, `RepositoryModule`, `UseCaseModule`, `ViewModelModule`, `ServiceModule`, `WorkerModule`).
- **Persistência Local**: Room (`2.7.1`) com KSP e schemas versionados em `app/schemas/` (`AlarmDatabase`, `AlarmDao`).
- **Alarmes, Áudio e Background**:
  - `AlarmManager` (`AlarmScheduler`): alarmes exatos (`setExactAndAllowWhileIdle`), repetição semanal, soneca de 5 min e cancelamento.
  - `AlarmService`: Foreground Service (`foregroundServiceType="systemExempted"`) que toca o toque e vibra via `ManagerVibrationAndSound` usando `AudioAttributes.USAGE_ALARM` e `VibrationAttributes.USAGE_ALARM`.
  - `WorkManager` (`2.8.x`) + `AlarmWorker` + `BroadcastReceiver`s (`AlarmReceiver`, `RescheduleAlarmsReceiver`, `WorkerTriggerReceiver`).

---

## Estrutura do Projeto

```
project.yaml               # Declara módulo app
libs.versions.toml         # Catálogo de versões ($libs.*)
kotlin / kotlin.bat        # Wrapper do Kotlin Toolchain
app/
  module.yaml              # Config android/app (SDKs, versão, Compose, KSP, signing)
  schemas/                 # Schemas exportados do Room
  res/                     # Recursos (values, values-pt-rBR, values-es, values-round, xml)
  src/AndroidManifest.xml  # Permissões de alarme exato, FGS systemExempted, receivers
  src/davi/android/alarmapp/
    core/                  # Constants, AlarmIntent, DatabaseConstants
    data/                  # database/, dao/, repository/ (AlarmRepositoryImpl, LanguageRepositoryImpl, RingtoneRepositoryImpl)
    di/                    # Módulos Koin
    domain/                # model/ (Alarm, AlarmRingtone), repository/, usecase/, scheduler/, notification/, vibration/, worker/
    presentation/          # theme/, navigation/, viewmodel/, screens/
    receivers/             # AlarmReceiver, RescheduleAlarmsReceiver, WorkerTriggerReceiver
    service/               # AlarmService
    worker/                # AlarmWorker
  test/davi/android/alarmapp/
    R.kt                   # Stub de IDs de recursos para testes JVM
    SpyApplication.kt      # Mock de strings/resources para Robolectric
    data/ domain/ presentation/ receivers/ service/ worker/
store/
  make.py                  # Script Python (Pillow) para gerar artes da Play Store
  fonts/                   # CalSans-Regular.ttf e onest_*.ttf
  playstore/               # Imagens geradas (1080x1920 9:16 e feature-graphic 1024x500)
```

### Convenção de Uso / Domínio

- **Repositórios**: `AlarmRepository`, `LanguageRepository`, `RingtoneRepository`.
- **UseCases**: `SaveAlarmUseCase`, `UpdateAlarmUseCase`, `DeleteAlarmUseCase`, `ToggleAlarmUseCase`, `SnoozeAlarmUseCase`, `GetAlarmsUseCase`, `GetAlarmByIdUseCase`, `RescheduleAlarmsUseCase`, `RescheduleRepeatingAlarmUseCase`, `GetLanguageUseCase`, `SetLanguageUseCase`, `GetAlarmRingtonesUseCase`.
- **ViewModels**: `AddAlarmViewModel`, `AlarmsViewModel`, `AlarmRingingViewModel`, `LanguageViewModel`.
- **Atenção ao campo `Alarm.disabled`**: no modelo atual do projeto, `disabled = true` representa alarme **ativo** (mantenha compatibilidade e testes existentes).

---

## Diretrizes de UI para Wear OS (Play Store)

- **Barra de rolagem obrigatória**: toda tela rolável deve usar `ScreenScaffold(scrollState = ...)` com `TransformingLazyColumn` (preferido em Wear Compose M3, com `rememberTransformationSpec()`, `transformedHeight`, `SurfaceTransformation` e `minimumVerticalContentPadding`) ou `ScalingLazyColumn`, garantindo o `ScrollIndicator` curvo.
- **Telas do sistema**: não delegar seleção de conteúdo para activities legadas do sistema sem barra de rolagem Wear (ex.: `RingtoneManager.ACTION_RINGTONE_PICKER`); usar tela própria no app (`RingtonePickerScreen`).
- **Botões em telas circulares**: usar rótulos curtos e `maxLines = 1` com `overflow = TextOverflow.Ellipsis` em botões de ação/configurações para evitar quebra em múltiplas linhas e cortes nas bordas curvas.
- **Pré-visualização de áudio**: `AddAlarmViewModel.playPreview` usa `RingtoneManager` (atenção ao stream de áudio em relógios com `STREAM_RING` mutado; `AlarmService` já força `USAGE_ALARM`).

---

## Comandos de Build, Execução e Testes

Execute sempre a partir da raiz do repositório usando o wrapper `./kotlin`:

| Comando | Finalidade |
|---|---|
| `./kotlin build` | Compila o projeto e gera o APK debug em `build/tasks/_app_buildAndroidDebug/gradle-project-debug.apk` |
| `./kotlin test` | Executa a suíte de testes unitários JVM (`JUnit 4` + `MockK` + `Robolectric`) |
| `./kotlin run` | Compila e instala/executa no emulador ou relógio conectado via ADB |
| `./kotlin build -m app -v release` | Compila o APK release (assinado se `app/keystore.properties` existir) |
| `./kotlin package -m app` | Gera o bundle AAB release |
| `./kotlin clean` | Remove caches e saídas de `build/` (útil quando recursos `R` mudarem) |

---

## Convenções e Peculiaridades de Testes

- **Frameworks de teste** (`app/module.yaml`): `junit:4.13.2`, `mockk:1.14.9`, `robolectric:4.16.1`, `kotlinx-coroutines-test:1.10.2`.
- **Recursos `R` nos testes unitários**: o Kotlin Toolchain não coloca a classe `R` completa do app/AARs no classpath de testes JVM (`app/test/`).
  - Ao testar classes que acessam um novo `R.string.*` ou `R.drawable.*`, adicione a constante em [R.kt](app/test/davi/android/alarmapp/R.kt) e o texto correspondente no mapa de [SpyApplication.kt](app/test/davi/android/alarmapp/SpyApplication.kt) (`spyApplication()`).
- **Testes Compose UI**: `SplashScreenTest`, `TermsOfUseTest` e `PrivacyPolicyTest` estão marcados com `@Ignore` pela mesma limitação de `R` de AARs e ausência de suporte a testes instrumentados no Toolchain.
- **Coroutines**: injete `CoroutineDispatcher` (ex.: `ioDispatcher: CoroutineDispatcher = Dispatchers.IO`) quando houver `withContext` em ViewModels para permitir testes determinísticos com `UnconfinedTestDispatcher`.

---

## Release e Materiais da Play Store

- **CI/CD**: pushes de tag `v*` (ex.: `v1.6.3` para produção ou `v1.6.0-beta` para testes internos) acionam `.github/workflows/kotlin.yaml`, calculam `versionName`/`versionCode` via `.github/scripts/version-from-tag.sh`, atualizam `app/module.yaml` via `.github/scripts/set-version.sh`, rodam `./kotlin test`, geram APK/AAB assinados, publicam GitHub Release, enviam AAB para a Play Store via `fastlane/Fastfile` e APK para o Firebase App Distribution.
- **Builds locais**: usam diretamente `versionCode` e `versionName` de `app/module.yaml`.
- **Imagens promocionais da loja**: execute `python3 store/make.py` (requer `Pillow`) para regenerar as capturas `1080×1920` (9:16) e `feature-graphic.png` (`1024×500`) em `store/playstore/`.
