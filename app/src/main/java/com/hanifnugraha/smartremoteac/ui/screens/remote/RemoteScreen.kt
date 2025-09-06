package com.hanifnugraha.smartremoteac.ui.screens.remote


import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.hanifnugraha.smartremoteac.ui.theme.SmartRemoteACTheme
import com.hanifnugraha.smartremoteac.viewmodel.RemoteUiState
import com.hanifnugraha.smartremoteac.viewmodel.RemoteViewModel
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.ui.res.painterResource
import com.hanifnugraha.smartremoteac.R

// FIX: Memindahkan definisi ini ke luar fungsi lain
private val timerOptions = mapOf(
    "Off" to 0.0f, "30 Menit" to 0.5f, "1 Jam" to 1.0f,
    "2 Jam" to 2.0f, "4 Jam" to 4.0f, "8 Jam" to 8.0f
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteScreen(
    navController: NavController,
    viewModel: RemoteViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    RemoteScreenContent(
        uiState = uiState,
        navController = navController,
        onIncreaseTemp = viewModel::increaseTemperature,
        onDecreaseTemp = viewModel::decreaseTemperature,
        onTogglePower = viewModel::togglePower,
        onCycleMode = viewModel::cycleMode,
        onCycleSpeed = viewModel::cycleSpeed,
        onToggleSwing = viewModel::toggleSwing,
        onTimerClick = viewModel::showTimerSheet,
        onToggleSleep = viewModel::toggleSleep,
        onCycleDirection = viewModel::cycleDirection,
        isSheetVisible = uiState.isTimerSheetVisible,
        onDismissSheet = viewModel::hideTimerSheet,
        onTimeSelected = viewModel::setTimer
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RemoteScreenContent(
    uiState: RemoteUiState,
    // FIX: innerPadding dihapus dari parameter, karena hanya ada di dalam Scaffold.
    navController: NavController,
    onIncreaseTemp: () -> Unit,
    onDecreaseTemp: () -> Unit,
    onTogglePower: () -> Unit,
    onCycleMode: () -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleSwing: () -> Unit,
    onTimerClick: () -> Unit,
    onToggleSleep: () -> Unit,
    onCycleDirection: () -> Unit,
    isSheetVisible: Boolean,
    onDismissSheet: () -> Unit,
    onTimeSelected: (Float) -> Unit
) {
    val sheetState = rememberModalBottomSheetState()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(uiState.brandName) },
                navigationIcon = {
                    IconButton(onClick = {
                        navController.navigate("remote_test/${uiState.brandName}") {
                            // Hapus RemoteScreen dari backstack
                            popUpTo("remote/${uiState.brandName}") { inclusive = true }
                        }
                    }){
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali ke Remote test scren"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFFFFFF),
                    titleContentColor = Color.Black,
                    navigationIconContentColor = Color.Black
                )
            )
        },
        containerColor = Color(0XFFFFFFFF)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            DisplayContainer(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(2f),
                temperature = uiState.temperature,
                isPowerOn = uiState.powerOn,
                mode = uiState.mode,
                speed = uiState.speed,
                swingOn = uiState.swingOn,
                timerHours = uiState.timerHours,
                acDirection = uiState.acDirection
            )

            ButtonContainer(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(3f),
                onIncreaseTemp = onIncreaseTemp,
                onDecreaseTemp = onDecreaseTemp,
                onTogglePower = onTogglePower,
                onCycleMode = onCycleMode,
                onCycleSpeed = onCycleSpeed,
                onToggleSwing = onToggleSwing,
                onCycleTimer = onTimerClick,
                onToggleSleep = onToggleSleep,
                onCycleDirection = onCycleDirection,
                isPowerOn = uiState.powerOn,
                sleepOn = uiState.sleepOn
            )
        }
    }

    if (isSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = onDismissSheet,
            sheetState = sheetState
        ) {
            TimerSelectionSheet(
                onTimeSelected = onTimeSelected
            )
        }
    }
}

@Composable
fun DisplayContainer(
    modifier: Modifier = Modifier,
    temperature: Int,
    isPowerOn: Boolean,
    mode: String,
    speed: String,
    swingOn: Boolean,
    timerHours: Float,
    acDirection: String
) {
    val displayColor = if (isPowerOn) Color.Black else Color.Gray
    val swingStatus = if (swingOn) "On" else "Off"
    val timerText = when {
        timerHours <= 0.0f -> ""
        timerHours < 1.0f -> "${(timerHours * 60).toInt()}m"
        else -> "${timerHours}h"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceAround
    ) {
        if (timerText.isNotEmpty()) {
            Text(
                text = "Timer: $timerText",
                color = displayColor,
                fontSize = 16.sp
            )
        } else {
            Spacer(modifier = Modifier.height(21.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = "$temperature",
                color = displayColor,
                fontSize = 90.sp,
                fontWeight = FontWeight.Light
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "°C",
                    color = displayColor,
                    fontSize = 36.sp,
                )
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = mode,
                    color = displayColor,
                    fontSize = 20.sp,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Indikator Speed
            Text("Speed\n$speed", color = displayColor, textAlign = TextAlign.Start)

            // Tampilkan ikon Arah di tengah
            Box(
                modifier = Modifier.width(IntrinsicSize.Max), // Atur lebar Box agar pas dengan konten
                contentAlignment = Alignment.Center
            ) {
                when (acDirection) {
                    "Up" -> Image(
                        painter = painterResource(id = R.drawable.flow_high),
                        contentDescription = "Arah Atas",
                        modifier = Modifier.size(50.dp)
                    )
                    "Mid" -> Image(
                        painter = painterResource(id = R.drawable.flow_mid), // Ikon baru untuk "Mid"
                        contentDescription = "Arah Tengah",
                        modifier = Modifier.size(50.dp)
                    )
                    "Down" -> Image(
                        painter = painterResource(id = R.drawable.flow_low),
                        contentDescription = "Arah Bawah",
                        modifier = Modifier.size(50.dp)
                    )
                    else -> Spacer(modifier = Modifier.size(32.dp))
                }
            }

            Text("Swing\n$swingStatus", color = displayColor, textAlign = TextAlign.End)
        }
    }
}

@Composable
fun ButtonContainer(
    modifier: Modifier = Modifier,
    onIncreaseTemp: () -> Unit,
    onDecreaseTemp: () -> Unit,
    onTogglePower: () -> Unit,
    onCycleMode: () -> Unit,
    onCycleSpeed: () -> Unit,
    onToggleSwing: () -> Unit,
    onCycleTimer: () -> Unit,
    onToggleSleep: () -> Unit,
    onCycleDirection: () -> Unit,
    isPowerOn: Boolean,
    sleepOn: Boolean
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE0E0E0))
            .padding(1.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            RemoteButton(icon = Icons.Default.PowerSettingsNew, text = "Power", weight = 1f, iconColor = if (isPowerOn) Color.Green else Color.Gray, onClick = onTogglePower)
            RemoteButton(text = "Mode", weight = 1f, enabled = isPowerOn, onClick = onCycleMode)
        }
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            RemoteButton(text = "Speed", enabled = isPowerOn, onClick = onCycleSpeed)
            RemoteButton(text = "Airflow", enabled = isPowerOn, onClick = onCycleDirection)
            RemoteButton(text = "Swing", enabled = isPowerOn, onClick = onToggleSwing)
        }
        StepperComponent(
            label = "Temperature",
            onIncrease = onIncreaseTemp,
            onDecrease = onDecreaseTemp,
            modifier = Modifier.fillMaxWidth().weight(1f),
            enabled = isPowerOn
        )
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            RemoteButton(text = "Timer", enabled = isPowerOn, onClick = onCycleTimer) // FIX: Menghubungkan onClick
            RemoteButton(text = "Sleep", enabled = isPowerOn, onClick = onToggleSleep, isToggled = sleepOn)
            RemoteButton(text = "...", enabled = isPowerOn)
        }
    }
}

@Composable
fun RowScope.RemoteButton(
    text: String,
    weight: Float = 1f,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    iconColor: Color = LocalContentColor.current,
    onClick: () -> Unit = {},
    enabled: Boolean = true,
    isToggled: Boolean = false
) {
    val containerColor = if (isToggled) Color.LightGray else Color.White
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .weight(weight)
            .fillMaxHeight(),
        shape = RoundedCornerShape(0.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = Color.Black,
            disabledContainerColor = Color.White,
            disabledContentColor = Color.LightGray
        )
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = iconColor
            )
        } else {
            Text(text = text, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium, fontSize = 18.sp)
        }
    }
}

@Composable
fun StepperComponent(
    label: String,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier.fillMaxHeight(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Button(
            onClick = onDecrease,
            enabled = enabled,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            shape = RoundedCornerShape(topStart = 0.dp, bottomStart = 0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White, contentColor = Color.Black,
                disabledContainerColor = Color.White, disabledContentColor = Color.LightGray
            )
        ) { Text("-", fontSize = 48.sp, fontWeight = FontWeight.Medium) }
        Box(
            modifier = Modifier.weight(2f).fillMaxHeight().background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = label, textAlign = TextAlign.Center, fontWeight = FontWeight.Medium, fontSize = 18.sp,
                color = if (enabled) Color.Black else Color.LightGray
            )
        }
        Button(
            onClick = onIncrease,
            enabled = enabled,
            modifier = Modifier.weight(1f).fillMaxHeight(),
            shape = RoundedCornerShape(topEnd = 0.dp, bottomEnd = 0.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.White, contentColor = Color.Black,
                disabledContainerColor = Color.White, disabledContentColor = Color.LightGray
            )
        ) { Text("+", fontSize = 48.sp, fontWeight = FontWeight.Medium) }
    }
}

@Composable
fun TimerSelectionSheet(onTimeSelected: (Float) -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            "Set Timer",
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(timerOptions.toList()) { (label, hours) ->
                OutlinedButton(
                    onClick = { onTimeSelected(hours) },
                    modifier = Modifier.height(60.dp)
                ) {
                    Text(label, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RemoteScreenPreview() {
    SmartRemoteACTheme {
        RemoteScreenContent(
            uiState = RemoteUiState(temperature = 22, powerOn = true, brandName = "Daikin", acDirection = "Down"),
            navController = rememberNavController(),
            onIncreaseTemp = {},
            onDecreaseTemp = {},
            onTogglePower = {},
            onCycleMode = {},
            onCycleSpeed = {},
            onToggleSwing = {},
            onTimerClick = {},
            onToggleSleep = {},
            onCycleDirection = {},
            isSheetVisible = false,
            onDismissSheet = {},
            onTimeSelected = {}
        )
    }
}