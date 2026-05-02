package skynetbee.management.skyswitch

import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.constraintlayout.compose.ConstraintLayout
import kotlinx.coroutines.launch
import skynetbee.management.skyswitch.R.*
import kotlin.math.abs

class SkySwitch {

    @RequiresApi(Build.VERSION_CODES.Q)
    @Composable
    fun SwitchUI() {

        val density = LocalDensity.current.density // Get screen density
        val screenWidth = (LocalConfiguration.current.screenWidthDp * density)

        val halfScreenWidth = (screenWidth / 2f)
        val screenHeight = (LocalConfiguration.current.screenHeightDp * density) * (3f/4f)

        Log.d("Quick Print", "SwitchUI: $screenWidth ----------- $halfScreenWidth")
        val listState = rememberLazyListState()
        val coroutineScope = rememberCoroutineScope()

        val arrayOfIcons = arrayOf(drawable.skynetbee_logo, drawable.clint_icon, drawable.rdlogo)

        val flingBehavior = rememberSnapFlingBehavior(lazyListState = listState)

        ConstraintLayout (
            modifier = Modifier
                .fillMaxSize()
        ){
            Column (
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFF36acf2),
                                MaterialTheme.colorScheme.background
                            ),
                            center = Offset(x = halfScreenWidth, 0f),
                            radius = screenHeight
                        )
                    )
            ){

                val screenWidthDp =  LocalConfiguration.current.screenWidthDp

                Column (
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    LazyRow(
                        state = listState,
                        modifier = Modifier,// Wrap content to avoid stretching
                        flingBehavior = flingBehavior, // Enables snapping
                        horizontalArrangement = Arrangement.spacedBy(50.dp),
                        contentPadding = PaddingValues( ((screenWidthDp - 270) / 2).dp ) // Ensures centering effect
                    ) {
                        items(arrayOfIcons.size) { index ->
                            // Determine if the current item is in the center
                            val isCentered = remember {
                                derivedStateOf {
                                    val layoutInfo = listState.layoutInfo
                                    val viewportCenter = layoutInfo.viewportSize.width / 2
                                    val itemInfo = layoutInfo.visibleItemsInfo.find { it.index == index }

                                    itemInfo?.let {
                                        val itemCenter = it.offset + (it.size / 2)
                                        abs(itemCenter - viewportCenter) < it.size / 2
                                    } ?: false
                                }
                            }

                            // Smooth scaling effect
                            val scale by animateFloatAsState(
                                targetValue = if (isCentered.value) 1.2f else 1f,
                                animationSpec = tween(durationMillis = 300),
                                label = "Card Scaling"
                            )

                            ScalableCard(
                                modifier = Modifier
                                    .scale(scale), // Ensures items are aligned in center
                                imageRes = arrayOfIcons[index]
                            )
                        }
                    }
                }


                // Auto-scroll to the nearest card after swiping
                LaunchedEffect(listState.isScrollInProgress) {
                    if (!listState.isScrollInProgress) {
                        coroutineScope.launch {
                            val centerItem = listState.layoutInfo.visibleItemsInfo.minByOrNull {
                                abs(it.offset + it.size / 2 - listState.layoutInfo.viewportSize.width / 2)
                            }?.index ?: 0
                            listState.animateScrollToItem(centerItem)
                        }
                    }
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.Q)
@Composable
fun ScalableCard(modifier: Modifier, imageRes: Int) {

    var response = remember { mutableStateOf("Waiting\nFor\nYour Action...") }
    Card(
        modifier = modifier
            .height(470.dp)
            .width(270.dp),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column (
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Box(
                modifier = Modifier
                    .padding(top = 50.dp)
                    .size(100.dp)
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(100.dp)
                )
            }

            Box (
                modifier = Modifier
                    .padding(top = 25.dp)
                    .fillMaxWidth(0.9f)
                    .height(150.dp)
                    .background(Color.LightGray, shape = RoundedCornerShape(30.dp)),
                contentAlignment = Alignment.Center
            ){

                Text(
                    text = response.value,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 36.sp,
                    modifier = Modifier.fillMaxWidth()
                )

            }

            Row (
                modifier = Modifier
                    .padding(bottom = 50.dp)
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                event.changes.forEach { it.consume() } // Absorb gestures to block Row scrolling
                            }
                        }
                    },
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceEvenly
            ){

               Button(
                    onClick = {

                        response.value = "Trying\nto\nturn on..."
                    },
                    shape = CircleShape,
//                    containerColor = Color(0xFF00C923),
                   colors = ButtonDefaults.buttonColors(
                       containerColor = Color(0xFF00C923)
                   ),
                    modifier = Modifier
                        .size(70.dp)
                ) {
                    Icon(
                        painter = painterResource(drawable.power_button),
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier
                            .size(30.dp)
                    )
                }

                Button(
                    onClick = {

                        response.value = "Trying\nto\nshut down..."
                    },
                    shape = CircleShape,
                    modifier = Modifier
                        .size(70.dp)
                ) {
                    Icon(
                        painter = painterResource(drawable.reload),
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier
                            .size(30.dp)
                    )
                }
               Button(
                    onClick = {

                        response.value = "Trying\nto\nshut down..."
                    },
                    shape = CircleShape,
//                    containerColor = Color(0xFFB6080D),
                   colors = ButtonDefaults.buttonColors(
                       containerColor = Color(0xFFB6080D)
                   ),
                    modifier = Modifier
                        .size(70.dp)
                ) {
                    Icon(
                        painter = painterResource(drawable.power_button),
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier
                            .size(30.dp)
                    )
                }
            }
        }
    }
}