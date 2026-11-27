package com.amaurypm.whipdmjc

import android.app.Activity
import android.content.pm.ActivityInfo
import android.media.MediaPlayer
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.amaurypm.whipdmjc.data.sensors.AccelerometerSensor
import com.amaurypm.whipdmjc.ui.theme.FontColor
import com.amaurypm.whipdmjc.ui.theme.WhipDMJCTheme
import kotlinx.coroutines.delay
import kotlin.getValue

class MainActivity : ComponentActivity() {

    private val mainViewModel: MainViewModel by viewModels{
        MainViewModelFactory(AccelerometerSensor(this))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WhipDMJCTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(
                        modifier = Modifier.padding(innerPadding),
                        viewModel = mainViewModel
                    )
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel
) {

    val context = LocalContext.current
    var whip by remember { mutableIntStateOf(0) }
    val mediaPlayer = remember { MediaPlayer.create(context, R.raw.whip) }
    var blink by remember { mutableStateOf(false) }

    (context as? Activity)?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT

    DisposableEffect(Unit) {

        viewModel.startListeningSensors()

        onDispose {
            viewModel.stopListeningSensors()
            mediaPlayer.release()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.accelValueState.collect { accelValue ->
            Log.d("APPLOGS", "Valor del acelerómetro: $accelValue")
            if(accelValue < -5 && whip == 0 ){
                whip++
            }else if(accelValue > 5 && whip == 1){
                whip++
            }
            if(whip == 2){
                whip = 0
                mediaPlayer.start()
                blink = true
                delay(100)
                blink = false
            }
        }
    }

    MainScreenContent(modifier, blink)
}

@Composable
fun MainScreenContent(
    modifier: Modifier = Modifier,
    blink: Boolean
){
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Black,
                        Color.White
                    )
                )
            )
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Text(
                text = "CM - Whip It!",
                color = FontColor,
                fontSize = 50.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 32.dp)
            )
            Image(
                painter = painterResource(R.drawable.whip),
                contentDescription = "Imagen de látigo",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp)
                    .wrapContentHeight()
                    .align(Alignment.Center)
            )
        }
    }

    //Para el efecto BlinkScreen de 100 milisegundos
    val flashAlpha by animateFloatAsState(
        targetValue = if (blink) 1f else 0f,
        animationSpec = tween(durationMillis = 100), //tween es una animación lineal
        label = "flash_animation"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = flashAlpha))
    )
}

@Preview(showBackground = true)
@Composable
fun MainScreenContentPreview() {
    WhipDMJCTheme {
        MainScreenContent(Modifier, false)
    }
}