package com.example.newappcompose.activities.dashboards

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import com.example.newappcompose.R

/**
 * Cabeçalho do Dashboard (foto, saudação, sino e título).
 *
 * Correção: a imagem "world" estava presa no mesmo lugar que a foto de perfil
 * (as duas com start.linkTo(parent.start)), ficando escondida atrás dela — foi removida.
 */
@Composable
fun TopBar(userName: String = "Leonardo") {
    ConstraintLayout(
        modifier = Modifier
            .padding(horizontal = 32.dp, vertical = 16.dp)
            .fillMaxWidth()
            .wrapContentHeight()
    ) {
        val (name, profile, notification, title) = createRefs() // Referências

        Image( // Foto do perfil
            painter = painterResource(id = R.drawable.profile),
            contentDescription = "Foto de perfil",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .constrainAs(ref = profile) {
                    top.linkTo(parent.top)
                    start.linkTo(parent.start)
                }
        )

        Text( // Saudação ao lado da foto
            text = "Olá, $userName!",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.constrainAs(ref = name) {
                top.linkTo(profile.top)
                bottom.linkTo(profile.bottom)
                start.linkTo(profile.end, margin = 8.dp)
            }
        )

        Image( // Ícone de notificação, alinhado à foto
            painter = painterResource(id = R.drawable.ic_bell),
            contentDescription = "Notificações",
            modifier = Modifier.constrainAs(ref = notification) {
                top.linkTo(profile.top)
                bottom.linkTo(profile.bottom)
                end.linkTo(parent.end)
            }
        )

        Text( // Título da tela
            text = stringResource(id = R.string.dahboard_title),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 25.sp,
            lineHeight = 30.sp,
            modifier = Modifier.constrainAs(ref = title) {
                top.linkTo(profile.bottom, margin = 16.dp)
                start.linkTo(parent.start)
            }
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF2B99C2)
@Composable
private fun TopBarPreview() {
    TopBar()
}
