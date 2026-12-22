@file:OptIn(ExperimentalLayoutApi::class)

package br.com.leotrevisol.composeplayground.examples.basic

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import br.com.leotrevisol.composeplayground.R
import br.com.leotrevisol.composeplayground.ui.components.CodeHint
import br.com.leotrevisol.composeplayground.ui.components.DemoSection
import br.com.leotrevisol.composeplayground.ui.components.ExampleColumn
import br.com.leotrevisol.composeplayground.ui.theme.PlaygroundTheme

/*
 * B06 — Imagens e formas
 *
 *  • Icon  → para ícones pequenos e monocromáticos; recebe `tint` (por padrão a cor do conteúdo).
 *  • Image → para imagens/ilustrações; mantém as cores originais.
 *  • painterResource(R.drawable.x) carrega PNG, WebP ou Vector Drawable de res/drawable.
 *  • contentDescription é OBRIGATÓRIO pensar: descreva a imagem para leitores de tela,
 *    ou passe null quando ela for só decorativa.
 *  • Imagens da internet: use a biblioteca Coil (AsyncImage) — veja docs/02-intermediario.md.
 */

private val contentScales: List<Pair<String, ContentScale>> = listOf(
    "Crop" to ContentScale.Crop,
    "Fit" to ContentScale.Fit,
    "FillBounds" to ContentScale.FillBounds,
    "Inside" to ContentScale.Inside,
    "FillWidth" to ContentScale.FillWidth,
    "None" to ContentScale.None
)

@Composable
fun ImagesExample() {
    ExampleColumn {
        DemoSection(
            title = "1. Icon x Image",
            description = "O Icon é tingido com a cor do tema; o Image mantém as cores originais."
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Star, contentDescription = "Estrela")
                Icon(Icons.Filled.Star, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Icon(painterResource(R.drawable.ic_compose_logo), contentDescription = null, Modifier.size(40.dp))
                Image(painterResource(R.drawable.ic_compose_logo), contentDescription = "Logo", Modifier.size(40.dp))
            }
            CodeHint(
                """
                Icon(Icons.Filled.Star, contentDescription = "Estrela")
                Image(
                    painter = painterResource(R.drawable.ic_compose_logo),
                    contentDescription = "Logo"
                )
                """
            )
        }

        DemoSection(
            title = "2. ContentScale",
            description = "Como a imagem (retangular) se ajusta dentro de uma caixa quadrada."
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                contentScales.forEach { (name, scale) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Image(
                            painter = painterResource(R.drawable.sample_landscape),
                            contentDescription = null,
                            contentScale = scale,
                            modifier = Modifier
                                .size(96.dp)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clip(RoundedCornerShape(4.dp))
                        )
                        Text(name, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        DemoSection(
            title = "3. Recortando com formas",
            description = "clip(shape) recorta; border(largura, cor, shape) contorna."
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ShapedImage(Modifier.clip(CircleShape))
                ShapedImage(Modifier.clip(RoundedCornerShape(16.dp)))
                ShapedImage(Modifier.clip(CutCornerShape(topStart = 24.dp, bottomEnd = 24.dp)))
                ShapedImage(
                    Modifier
                        .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
                        .padding(4.dp)
                        .clip(CircleShape)
                )
            }
        }

        DemoSection(
            title = "4. Filtros de cor",
            description = "ColorFilter aplica efeitos: tingir, preto e branco, transparência."
        ) {
            var grayscale by remember { mutableStateOf(false) }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.sample_landscape),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    colorFilter = if (grayscale) {
                        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0f) })
                    } else null,
                    modifier = Modifier
                        .size(120.dp, 80.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Image(
                    painter = painterResource(R.drawable.ic_compose_logo),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.tertiary),
                    modifier = Modifier.size(64.dp)
                )
                Image(
                    painter = painterResource(R.drawable.ic_compose_logo),
                    contentDescription = null,
                    alpha = 0.35f,
                    modifier = Modifier.size(64.dp)
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(checked = grayscale, onCheckedChange = { grayscale = it })
                Spacer(Modifier.width(8.dp))
                Text("Preto e branco")
            }
        }

        DemoSection(
            title = "5. Imagens da internet (Coil)",
            description = "O Compose não baixa imagens sozinho. Adicione a dependência io.coil-kt:coil-compose:"
        ) {
            CodeHint(
                """
                // build.gradle.kts
                implementation("io.coil-kt:coil-compose:2.7.0")

                // AndroidManifest.xml
                <uses-permission android:name="android.permission.INTERNET" />

                // Uso
                AsyncImage(
                    model = "https://exemplo.com/foto.jpg",
                    contentDescription = "Foto do perfil",
                    contentScale = ContentScale.Crop,
                    placeholder = painterResource(R.drawable.placeholder),
                    modifier = Modifier.size(64.dp).clip(CircleShape)
                )
                """
            )
        }
    }
}

@Composable
private fun ShapedImage(modifier: Modifier) {
    Image(
        painter = painterResource(R.drawable.sample_landscape),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(64.dp)
            .then(modifier)
    )
}

@Preview(showBackground = true, heightDp = 1200)
@Composable
private fun ImagesExamplePreview() {
    PlaygroundTheme { Surface { ImagesExample() } }
}
