# ✈️ Voos Compose — App de reserva de passagens

> App de busca e reserva de voos com **Jetpack Compose** e **Firebase Realtime Database**:
> splash → busca → resultados → escolha de assentos → bilhete.
> Projeto de estudo de UI mais elaborada (gradientes, `ConstraintLayout`, mapa de assentos, DatePicker).

[⬅ Voltar ao README principal](../README.md)

---

## 🧭 Fluxo de telas

```mermaid
flowchart LR
    A[SplashActivity] -->|COMEÇAR| B[DashboardActivity<br/>formulário de busca]
    B -->|Procurar| C[SearchResultActivity<br/>lista de voos]
    C -->|toque no voo| D[SeatSelectionActivity<br/>mapa de assentos]
    D -->|Confirmar| E[TicketActivity<br/>bilhete]
    E -->|Voltar ao início| B
```

## 🗂️ Estrutura

| Pasta | Conteúdo |
|---|---|
| `activities/splash/` | Tela inicial com imagem de fundo e edge-to-edge |
| `activities/dashboards/` | Busca: `MainScreen`, `DropDownList`, `PassengerSelector`, `TopBar`, `MyBottomBar`, `GradientButton` |
| `activities/search/` | Lista de voos (`FlightCardStyled`) + helpers `formatPrice` e `airlineLogo` |
| `activities/seat/` | Mapa de assentos 6×10 com corredor, legenda e total |
| `activities/ticket/` | Bilhete com código de reserva |
| `viewmodel/` | `MainViewModel` (localidades em `StateFlow` + busca `suspend`) |
| `repository/` | `MainRepository` (Firebase com `callbackFlow` e `suspendCancellableCoroutine`) |
| `domain/` | `FlightModel`, `LocationModel` |
| `ui/theme/` | Tema único do app (`NewAppComposeTheme`) e paleta `Brand*` |
| `firebase/` | `realtime-database-seed.json` — dados de exemplo para importar |

## 🔧 O que foi corrigido/melhorado

| Antes | Depois |
|---|---|
| 🐞 `onCancelled { TODO() }` no repositório: **derrubava o app** se o Firebase negasse acesso ou a rede falhasse | Erros viram estado/mensagem (Toast) |
| 🐞 Duas Activities com `LAUNCHER` (uma `MainActivity` vazia): **dois ícones** no celular | Só a Splash é launcher; `MainActivity` vazia removida |
| `MainViewModel` não era um `ViewModel` e era recriado a cada recomposição; `observeForever` nunca removido (vazamento) | `ViewModel` real + `Flow`/coroutines, cancelados automaticamente |
| Origem/destino já vinham preenchidos, mas o campo mostrava "Selecione..." | `DropDownList` controlado (o valor vem de fora) |
| Assentos ocupados fixos (`C6, D6, E6`) | Lidos de `flight.reservedSeats` |
| Era possível confirmar sem assento e escolher mais assentos que passageiros | Validação + limite = nº de passageiros + total a pagar |
| Mapa de assentos cortado em telas pequenas | Tela rolável |
| Bilhete com título "Escolha os assentos", preço "R$" (em outras telas "$") e código fixo | "Seu bilhete", `formatPrice` único, código gerado |
| Volta antes da ida era aceita; datas passadas selecionáveis | Validação + `SelectableDates` |
| Conteúdo atrás da status bar em telas edge-to-edge | `systemBarsPadding()` |
| 5 cópias do tema geradas pelo Android Studio (não usadas) | Um tema só, com a paleta do app |
| Dependências duplicadas e não usadas (auth, firestore, accompanist, coil...) | `build.gradle.kts` limpo, tudo no version catalog |
| ~60 linhas duplicadas para adultos/crianças e dois DatePickers iguais | `CounterBox` e `DatePickerModal` reutilizáveis |

## ▶️ Como rodar

1. Crie um projeto no [Firebase Console](https://console.firebase.google.com/) e adicione um app Android
   com o pacote **`com.example.newappcompose`**.
2. Baixe o **`google-services.json`** e coloque em `NewAppCompose/app/` (fica fora do Git).
3. Em **Realtime Database**, crie o banco e importe
   [`firebase/realtime-database-seed.json`](firebase/realtime-database-seed.json)
   (menu ⋮ › *Importar JSON*). Ele cria os nós `Locations` e `Flights`.
4. Para estudar, use regras abertas de leitura:
   ```json
   { "rules": { ".read": true, ".write": false } }
   ```
5. Abra a pasta **`NewAppCompose`** no Android Studio e rode.

> 💡 O JSON tem 6 cidades e 12 voos. Para ver vários resultados, busque **New York → Los Angeles** (3 voos)
> ou **London → New York** (2 voos). Rotas sem voo mostram a mensagem "Não há voos disponíveis".

## 📚 Conceitos praticados

`Box` com imagem de fundo · `enableEdgeToEdge` + `SystemBarStyle` · `ConstraintLayout` ·
`ExposedDropdownMenuBox` · `DatePickerDialog` + `SelectableDates` · `Brush.linearGradient` ·
`NavigationBar` · `LazyColumn` com `key` · grade de assentos com `Row`/`forEach` ·
`ViewModel` + `StateFlow` + `stateIn` · `callbackFlow` · `suspendCancellableCoroutine` ·
`rememberSaveable` · Intents entre Activities com Gson

[⬅ Voltar ao README principal](../README.md)
