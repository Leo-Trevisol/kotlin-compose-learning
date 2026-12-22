package br.com.leotrevisol.composeplayground.examples.advanced

import android.graphics.Typeface
import android.view.Gravity
import android.widget.CalendarView
import android.widget.SeekBar
import android.widget.TextView
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.components.InfoPill
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * A10 — Interoperabilidade com Views
 *
 * Migrar um app grande não precisa ser tudo de uma vez:
 *
 *  View DENTRO do Compose → AndroidView(factory = { ctx -> MinhaView(ctx) }, update = { view -> ... })
 *     • factory: cria a View UMA vez
 *     • update:  roda na criação e sempre que um estado lido dentro dele mudar
 *     Útil para: MapView, AdView, WebView, players de vídeo, componentes legados.
 *
 *  Compose DENTRO de XML/Fragment → ComposeView
 *     <androidx.compose.ui.platform.ComposeView android:id="@+id/compose_view" ... />
 *     binding.composeView.setContent { MeuComposable() }
 */

@Composable
fun InteropExample() {
    ExampleColumn {
        DemoSection(
            title = "1. TextView controlado pelo Compose",
            description = "O estado vive no Compose; o update { } empurra o valor para a View clássica."
        ) {
            var counter by remember { mutableIntStateOf(0) }
            val textColor = MaterialTheme.colorScheme.onSurface.toArgb()
            AndroidView(
                factory = { context ->
                    TextView(context).apply {
                        textSize = 22f
                        gravity = Gravity.CENTER
                        setTypeface(typeface, Typeface.BOLD)
                    }
                },
                update = { textView ->
                    textView.text = "TextView clássico: $counter"
                    textView.setTextColor(textColor)
                },
                modifier = Modifier.fillMaxWidth()
            )
            Button(onClick = { counter++ }) { Text("Somar (botão Compose)") }
            CodeHint(
                """
                AndroidView(
                    factory = { context -> TextView(context) },   // cria 1x
                    update = { view -> view.text = "Valor: ${'$'}counter" } // a cada mudança
                )
                """
            )
        }

        DemoSection(
            title = "2. SeekBar nativo alimentando o Compose",
            description = "O caminho inverso: o listener da View atualiza um estado do Compose."
        ) {
            var progress by remember { mutableIntStateOf(30) }
            AndroidView(
                factory = { context ->
                    SeekBar(context).apply {
                        max = 100
                        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                            override fun onProgressChanged(seekBar: SeekBar?, value: Int, fromUser: Boolean) {
                                progress = value
                            }
                            override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                            override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
                        })
                    }
                },
                update = { seekBar -> if (seekBar.progress != progress) seekBar.progress = progress },
                modifier = Modifier.fillMaxWidth()
            )
            LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth())
            InfoPill("Valor no Compose: $progress")
            Slider(value = progress.toFloat(), onValueChange = { progress = it.toInt() }, valueRange = 0f..100f)
            Text("O Slider (Compose) e o SeekBar (View) ficam sincronizados.", style = MaterialTheme.typography.bodySmall)
        }

        DemoSection(
            title = "3. CalendarView (componente legado completo)",
            description = "Um widget inteiro do Android antigo funcionando dentro do Compose."
        ) {
            var selectedDate by remember { mutableStateOf("nenhuma") }
            AndroidView(
                factory = { context ->
                    CalendarView(context).apply {
                        setOnDateChangeListener { _, year, month, day ->
                            selectedDate = "%02d/%02d/%04d".format(day, month + 1, year)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            InfoPill("Data escolhida: $selectedDate")
        }

        DemoSection(
            title = "4. Compose dentro de uma tela XML",
            description = "Para migrar aos poucos: coloque uma ComposeView no layout existente."
        ) {
            CodeHint(
                """
                <!-- activity_main.xml -->
                <androidx.compose.ui.platform.ComposeView
                    android:id="@+id/compose_view"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content" />

                // Activity/Fragment
                binding.composeView.apply {
                    setViewCompositionStrategy(
                        ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed
                    )
                    setContent { PlaygroundTheme { MeuComposable() } }
                }
                """
            )
        }
    }
}

@Preview(showBackground = true, heightDp = 1500)
@Composable
private fun InteropExamplePreview() {
    PlaygroundTheme { Surface { InteropExample() } }
}
