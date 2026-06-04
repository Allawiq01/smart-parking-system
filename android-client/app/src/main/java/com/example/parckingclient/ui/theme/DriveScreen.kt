package com.example.parckingclient.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.example.parckingclient.R
import com.example.parckingclient.modelView.TcpViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive



@OptIn(ExperimentalGlideComposeApi::class)
@Composable

fun DriveScreen(tcpViewModel: TcpViewModel, onBackClick: () -> Unit) {


    // vi sätter show drive screen som false så att main screen visas av default
    // Background: switch between GIF and PNG

    val moving = tcpViewModel.moving.value


    Box(


        modifier = Modifier
            .fillMaxSize()


    ) {
        if (moving) {
            GlideImage(
                model = "android.resource://com.example.parckingclient/raw/envo", // your GIF
                contentDescription = "Driving Animation",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.notmoving), // your PNG
                contentDescription = "Idle Background",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.FillBounds
            )
        }

        // 🔙 Tillbaka-knapp
        Button(
            onClick = onBackClick,
            colors = ButtonDefaults.buttonColors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Tillbaka",
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Tillbaka", fontSize = 16.sp)
        }

        // Left + Right
        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HoldableButton(
                imageRes = R.drawable.leftpedal,
                contentDescription = "left Pedal",
                onHold = {
                    tcpViewModel.setMoving(true)
                    tcpViewModel.updateDirection(vertical = tcpViewModel.vertical.value, horizontal = 1)
                },
                onRelease = {
                    tcpViewModel.setMoving(false)
                    tcpViewModel.updateDirection(vertical = tcpViewModel.vertical.value, horizontal = 0)
                }
            )

            // Right
            HoldableButton(
                imageRes = R.drawable.rightpedal,
                contentDescription = "right Pedal",
                onHold = {
                    tcpViewModel.setMoving(true)
                    tcpViewModel.updateDirection(vertical = tcpViewModel.vertical.value, horizontal = -1)
                },
                onRelease = {
                    tcpViewModel.setMoving(false)
                    tcpViewModel.updateDirection(vertical = tcpViewModel.vertical.value, horizontal = 0)
                }
            )
        }

        // Backward + Forward
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Backward
            HoldableButton(
                imageRes = R.drawable.backpedal,
                contentDescription = "reverse Pedal",
                onHold = {
                    tcpViewModel.setMoving(true)
                    tcpViewModel.updateDirection(vertical = -1, horizontal = tcpViewModel.horizontal.value)
                },
                onRelease = {
                    tcpViewModel.setMoving(false)
                    tcpViewModel.updateDirection(vertical = 0, horizontal = tcpViewModel.horizontal.value)
                }
            )

            HoldableButton(
                imageRes = R.drawable.gaspedal,
                contentDescription = "Gas Pedal",
                onHold = {
                    tcpViewModel.setMoving(true)
                    tcpViewModel.updateDirection(vertical = 1, horizontal = tcpViewModel.horizontal.value)
                },
                onRelease = {
                    tcpViewModel.setMoving(false)
                    tcpViewModel.updateDirection(vertical = 0, horizontal = tcpViewModel.horizontal.value)
                }
            )
        }
    }
}
/**
 * En composable-knapp som aktiverar en åtgärd kontinuerligt så länge användaren håller ner den.
 *
 * @param imageRes Resurs-ID för bilden som ska visas på knappen (t.ex. R.drawable.ic_icon).
 * @param contentDescription Tillgänglighetsbeskrivning av bilden.
 * @param size Storlek på knappen (både bredd och höjd). Standard: 100.dp.
 * @param onHold Funktion som anropas kontinuerligt medan knappen är nedtryckt.
 * @author mhammed
 */
@Composable
fun HoldableButton(
    imageRes: Int,
    contentDescription: String,
    size: Dp = 100.dp,
    onHold: () -> Unit,
    onRelease: () -> Unit = {}


) {
    var isPressed by remember { mutableStateOf(false) }

    LaunchedEffect(isPressed) {
        while (isPressed && isActive) {
            onHold()

            delay(150) // Justera om du vill ha snabbare/slöare upprepning
        }

        if(!isPressed){

            onRelease()
        }
    }



    Box(
        modifier = Modifier
            .size(size)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        tryAwaitRelease()
                        isPressed = false

                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = contentDescription,
            modifier = Modifier.fillMaxSize()
        )
    }
}
