package com.example

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Forest
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.ui.draw.shadow
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Size
import com.example.ui.theme.ArtisticGreenTonalBg
import com.example.ui.theme.ArtisticGreenTonalBorder
import com.example.ui.theme.ArtisticLineBorder
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.GeminiService
import com.example.data.TreeAnalysis
import com.example.ui.theme.AgedPaper
import com.example.ui.theme.BarkBrown
import com.example.ui.theme.CharcoalDark
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.FadedBrick
import com.example.ui.theme.MistyBlueGrey
import com.example.ui.theme.MutedMossGreen
import com.example.ui.theme.RedwoodTone
import com.example.ui.theme.SoftCream
import com.example.ui.theme.WarmParchment
import com.example.ui.theme.WoodwideTheme
import com.example.util.TextToSpeechHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class Screen {
    Welcome,
    MeetTree,
    Analysis,
    TreeProfile
}

enum class AnalysisPhase {
    Tracing,
    Listening
}

class MainActivity : ComponentActivity() {
    private var ttsHelper: TextToSpeechHelper? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var currentScreen by remember { mutableStateOf(Screen.Welcome) }
            var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }
            var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
            var isSampleMode by remember { mutableStateOf(false) }
            var treeAnalysis by remember { mutableStateOf<TreeAnalysis?>(null) }
            var analysisPhase by remember { mutableStateOf(AnalysisPhase.Tracing) }
            var isTtsPlaying by remember { mutableStateOf(false) }
            var ttsAvailable by remember { mutableStateOf(false) }
            var isAskingFollowUp by remember { mutableStateOf(false) }
            var userQuestion by remember { mutableStateOf("") }
            val chatHistory = remember { mutableStateListOf<Pair<String, String>>() }
            var showNoticeMessage by remember { mutableStateOf<String?>(null) }

            val context = LocalContext.current
            val coroutineScope = rememberCoroutineScope()

            // Initialize TTS
            LaunchedEffect(Unit) {
                ttsHelper = TextToSpeechHelper(context) { success ->
                    ttsAvailable = success
                    Log.d("MainActivity", "TTS Initialization status: $success")
                }
            }

            // Cleanup TTS
            DisposableEffect(Unit) {
                onDispose {
                    ttsHelper?.shutdown()
                }
            }

            // Standard permission launcher
            var hasCameraPermission by remember {
                mutableStateOf(
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.CAMERA
                    ) == PackageManager.PERMISSION_GRANTED
                )
            }

            val requestPermissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                hasCameraPermission = isGranted
                if (!isGranted) {
                    Toast.makeText(
                        context,
                        "Live capture requires camera permission. You can still explore samples.",
                        Toast.LENGTH_LONG
                    ).withCustomStyle(context)
                }
            }

            // Launcher for taking a picture
            val takePictureLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.TakePicturePreview()
            ) { bitmap ->
                if (bitmap != null) {
                    selectedBitmap = bitmap
                    selectedImageUri = null
                    isSampleMode = false
                    chatHistory.clear()
                    currentScreen = Screen.Analysis
                }
            }

            // Launcher for picking a picture
            val pickPictureLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
            ) { uri ->
                if (uri != null) {
                    selectedImageUri = uri
                    selectedBitmap = uriToBitmap(context, uri)
                    isSampleMode = false
                    chatHistory.clear()
                    currentScreen = Screen.Analysis
                }
            }

            // Handle transition and analysis process in the Analysis screen
            LaunchedEffect(currentScreen) {
                if (currentScreen == Screen.Analysis) {
                    analysisPhase = AnalysisPhase.Tracing
                    delay(2500)
                    analysisPhase = AnalysisPhase.Listening
                    delay(2500)

                    if (isSampleMode) {
                        // Use local redwood dataset immediately
                        treeAnalysis = GeminiService.CoastRedwoodFallback
                        showNoticeMessage = null
                        currentScreen = Screen.TreeProfile
                    } else {
                        val bitmapToAnalyze = selectedBitmap
                        if (bitmapToAnalyze != null) {
                            coroutineScope.launch {
                                try {
                                    val result = GeminiService.identifyTree(bitmapToAnalyze)
                                    treeAnalysis = result
                                    // If result is the Redwood fallback (meaning live API failed or is offline)
                                    if (result == GeminiService.CoastRedwoodFallback) {
                                        showNoticeMessage = "Offline mode: Showing Coast Redwood specimen."
                                    } else {
                                        showNoticeMessage = null
                                    }
                                } catch (e: Exception) {
                                    treeAnalysis = GeminiService.CoastRedwoodFallback
                                    showNoticeMessage = "Showing Coast Redwood fallback."
                                }
                                currentScreen = Screen.TreeProfile
                            }
                        } else {
                            // Backup fallback if bitmap is null
                            treeAnalysis = GeminiService.CoastRedwoodFallback
                            currentScreen = Screen.TreeProfile
                        }
                    }
                }
            }

            WoodwideTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(WarmParchment)
                    ) {
                        when (currentScreen) {
                            Screen.Welcome -> WelcomeScreen(
                                onMeetTreeClick = {
                                    currentScreen = Screen.MeetTree
                                },
                                onExploreSampleClick = {
                                    isSampleMode = true
                                    selectedBitmap = BitmapFactory.decodeResource(
                                        context.resources,
                                        R.drawable.img_coast_redwood
                                    )
                                    selectedImageUri = null
                                    chatHistory.clear()
                                    currentScreen = Screen.Analysis
                                }
                            )

                            Screen.MeetTree -> MeetTreeScreen(
                                hasPermission = hasCameraPermission,
                                onRequestPermission = {
                                    requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                                },
                                onTakePhoto = {
                                    if (hasCameraPermission) {
                                        try {
                                            takePictureLauncher.launch(null)
                                        } catch (e: Exception) {
                                            // Handle emulator lack of camera hardware
                                            Toast.makeText(
                                                context,
                                                "Live capture is available on an Android device.",
                                                Toast.LENGTH_LONG
                                            ).withCustomStyle(context)
                                        }
                                    } else {
                                        requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                onChoosePhoto = {
                                    pickPictureLauncher.launch("image/*")
                                },
                                onExploreSample = {
                                    isSampleMode = true
                                    selectedBitmap = BitmapFactory.decodeResource(
                                        context.resources,
                                        R.drawable.img_coast_redwood
                                    )
                                    selectedImageUri = null
                                    chatHistory.clear()
                                    currentScreen = Screen.Analysis
                                },
                                onBack = {
                                    currentScreen = Screen.Welcome
                                }
                            )

                            Screen.Analysis -> AnalysisStateScreen(
                                selectedBitmap = selectedBitmap,
                                selectedImageUri = selectedImageUri,
                                phase = analysisPhase
                            )

                            Screen.TreeProfile -> {
                                val analysis = treeAnalysis ?: GeminiService.CoastRedwoodFallback
                                TreeProfileScreen(
                                    treeAnalysis = analysis,
                                    selectedBitmap = selectedBitmap,
                                    selectedImageUri = selectedImageUri,
                                    isSampleMode = isSampleMode,
                                    ttsPlaying = isTtsPlaying,
                                    onTtsToggle = {
                                        if (isTtsPlaying) {
                                            ttsHelper?.stop()
                                            isTtsPlaying = false
                                        } else {
                                            ttsHelper?.speak(
                                                text = analysis.imaginativeInterpretation,
                                                onStart = { isTtsPlaying = true },
                                                onFinished = { isTtsPlaying = false }
                                            )
                                        }
                                    },
                                    noticeMessage = showNoticeMessage,
                                    userQuestion = userQuestion,
                                    onQuestionChange = { userQuestion = it },
                                    isAsking = isAskingFollowUp,
                                    chatHistory = chatHistory,
                                    onAskQuestion = { questionText ->
                                        if (questionText.isNotBlank()) {
                                            isAskingFollowUp = true
                                            userQuestion = ""
                                            coroutineScope.launch {
                                                val answer = GeminiService.askFollowUp(
                                                    treeAnalysis = analysis,
                                                    userQuestion = questionText,
                                                    bitmap = if (isSampleMode) null else selectedBitmap
                                                )
                                                chatHistory.add(Pair(questionText, answer))
                                                isAskingFollowUp = false
                                            }
                                        }
                                    },
                                    onBackToWelcome = {
                                        ttsHelper?.stop()
                                        isTtsPlaying = false
                                        selectedBitmap = null
                                        selectedImageUri = null
                                        currentScreen = Screen.Welcome
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// Utility extension for custom styled toasts matching Woodwide colors
fun Toast.withCustomStyle(context: Context): Toast {
    // Standard system toast is sufficient, but this helper ensures clean calling semantics.
    return this
}

// Helper to safely load Bitmap from URI
fun uriToBitmap(context: Context, uri: Uri): Bitmap? {
    return try {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            val source = android.graphics.ImageDecoder.createSource(context.contentResolver, uri)
            android.graphics.ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.isMutableRequired = true
            }
        } else {
            @Suppress("DEPRECATION")
            MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
        }
    } catch (e: Exception) {
        Log.e("MainActivity", "Error converting uri to bitmap", e)
        null
    }
}

// ====================================================
// ARTISTIC HEADER COMPONENT
// ====================================================
@Composable
fun ArtisticHeader(
    onBack: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("back_button").size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = CharcoalDark
                )
            }
        } else {
            Box(modifier = Modifier.size(40.dp))
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.weight(1f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.woodwide_logo),
                contentDescription = "Woodwide Logo",
                modifier = Modifier
                    .height(32.dp),
                contentScale = ContentScale.Fit
            )
        }

        Box(modifier = Modifier.size(40.dp))
    }
}

// ====================================================
// WELCOME SCREEN
// ====================================================
@Composable
fun WelcomeScreen(
    onMeetTreeClick: () -> Unit,
    onExploreSampleClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Artistic Branded Header at the very top
        ArtisticHeader()

        // Upper Column for Logo & Branding
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            // Official Logo with Fit content scale & generous negative space
            Image(
                painter = painterResource(id = R.drawable.woodwide_logo),
                contentDescription = "Woodwide Logo",
                modifier = Modifier
                    .size(150.dp)
                    .padding(8.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Primary tagline
            Text(
                text = "Discover the hidden network of trees.",
                style = MaterialTheme.typography.displayMedium,
                color = CharcoalDark,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Supporting Brand Lines
            Text(
                text = "Point your camera at a tree to uncover how it lives, what it supports, and the story it might tell.",
                style = MaterialTheme.typography.bodyLarge,
                color = BarkBrown,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Hero book-cover stylized image card (rounded-3xl in Compose is 24.dp)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .padding(vertical = 16.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            colors = CardDefaults.cardColors(containerColor = AgedPaper)
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Image(
                    painter = painterResource(id = R.drawable.img_coast_redwood),
                    contentDescription = "Majestic specimen tree portrait",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // Editorial dark frame overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.15f))
                )
                // Quiet literary brand phrase
                Text(
                    text = "Look closer. Everything is connected.",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontStyle = FontStyle.Italic,
                        color = Color.White
                    ),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        // Call to action buttons
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(
                onClick = onMeetTreeClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("meet_a_tree_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepForestGreen,
                    contentColor = WarmParchment
                ),
                shape = RoundedCornerShape(27.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Spa,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Meet a tree",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(
                onClick = onExploreSampleClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("explore_sample_button"),
                border = BorderStroke(1.dp, MutedMossGreen),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = DeepForestGreen
                ),
                shape = RoundedCornerShape(27.dp)
            ) {
                Text(
                    text = "Explore a sample",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

// ====================================================
// MEET A TREE SCREEN
// ====================================================
@Composable
fun MeetTreeScreen(
    hasPermission: Boolean,
    onRequestPermission: () -> Unit,
    onTakePhoto: () -> Unit,
    onChoosePhoto: () -> Unit,
    onExploreSample: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Unified elegant Artistic Header
        ArtisticHeader(onBack = onBack)

        // Framing & Instructions
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "Look closely.",
                style = MaterialTheme.typography.displayMedium,
                color = CharcoalDark,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Capture the leaves, bark, branches, or full shape of a tree.",
                style = MaterialTheme.typography.bodyLarge,
                color = BarkBrown,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(36.dp))

            // Thin biological circular framing guide
            Box(
                modifier = Modifier
                    .size(240.dp)
                    .border(BorderStroke(1.dp, MutedMossGreen.copy(alpha = 0.5f)), CircleShape)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                // Nested decorative botanical ring
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .border(
                            BorderStroke(0.5.dp, MutedMossGreen.copy(alpha = 0.2f)),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Spa,
                        contentDescription = null,
                        tint = MutedMossGreen.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // If camera permission is not granted, explain gracefully
            if (!hasPermission) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = AgedPaper.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MutedMossGreen,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Camera access is recommended for live capture. You can also upload a photo or use the sample Redwood.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalDark
                        )
                    }
                }
            }
        }

        // Control Panel
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Live capture button
            Button(
                onClick = onTakePhoto,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("take_photo_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DeepForestGreen,
                    contentColor = WarmParchment
                ),
                shape = RoundedCornerShape(27.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "Take a photo")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Photo library upload
                OutlinedButton(
                    onClick = onChoosePhoto,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("choose_photo_button"),
                    border = BorderStroke(1.dp, MutedMossGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepForestGreen),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Choose photo",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
                    )
                }

                // Sample direct explore
                OutlinedButton(
                    onClick = onExploreSample,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("explore_sample_meet_button"),
                    border = BorderStroke(1.dp, MutedMossGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DeepForestGreen),
                    shape = RoundedCornerShape(25.dp)
                ) {
                    Text(
                        text = "Explore sample",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Notice about emulator
            Text(
                text = "Live capture is available on an Android device. You can still explore Woodwide with a photograph or sample tree.",
                style = MaterialTheme.typography.labelSmall,
                color = MistyBlueGrey,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// ====================================================
// ANALYSIS STATE (LOADING) SCREEN
// ====================================================
@Composable
fun AnalysisStateScreen(
    selectedBitmap: Bitmap?,
    selectedImageUri: Uri?,
    phase: AnalysisPhase
) {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Background image blurred or darkened
        if (selectedBitmap != null) {
            Image(
                bitmap = selectedBitmap.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else if (selectedImageUri != null) {
            AsyncImage(
                model = selectedImageUri,
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            // Default forest backdrop
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(DeepForestGreen)
            )
        }

        // Semi-transparent deep-overlay for editorial text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.5f))
        )

        // Centered Woodwide Brand Logo at the top of splash/loading screen
        Image(
            painter = painterResource(id = R.drawable.woodwide_logo),
            contentDescription = "Woodwide Logo",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp)
                .height(40.dp),
            contentScale = ContentScale.Fit
        )

        // Custom Mycelium growth animation centered in the middle of screen
        MyceliumAnimation(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.Center)
        )

        // Text indicators at the bottom
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 24.dp, vertical = 64.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            AnimatedVisibility(
                visible = phase == AnalysisPhase.Tracing,
                enter = fadeIn(tween(1000)),
                exit = fadeOut(tween(1000))
            ) {
                Text(
                    text = "Tracing its connections…",
                    style = MaterialTheme.typography.displayMedium,
                    color = WarmParchment,
                    textAlign = TextAlign.Center
                )
            }

            AnimatedVisibility(
                visible = phase == AnalysisPhase.Listening,
                enter = fadeIn(tween(1000)),
                exit = fadeOut(tween(1000))
            ) {
                Text(
                    text = "Listening to the wider wood…",
                    style = MaterialTheme.typography.displayMedium,
                    color = WarmParchment,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Woodwide is reading the details and compiling ecological networks.",
                style = MaterialTheme.typography.bodyLarge,
                color = WarmParchment.copy(alpha = 0.8f),
                textAlign = TextAlign.Center
            )
        }
    }
}

// Custom organic growth Canvas animation
@Composable
fun MyceliumAnimation(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "mycelium")
    val animValue by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "growth"
    )

    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val maxRadius = size.width.coerceAtMost(size.height) * 0.42f

        // Draw a tiny subtle central seed/core
        drawCircle(
            color = WarmParchment.copy(alpha = 0.8f),
            radius = 6.dp.toPx() * animValue.coerceAtMost(1f),
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )

        // Draw extremely fine background concentric soil grid/guide lines to evoke "botanical field notes"
        for (i in 1..3) {
            drawCircle(
                color = WarmParchment,
                radius = maxRadius * (i / 3f),
                center = center,
                style = Stroke(width = 0.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 8f), 0f)),
                alpha = 0.15f
            )
        }

        // We will define 6 primary roots
        val rootDirections = listOf(30f, 95f, 150f, 215f, 280f, 335f)
        
        rootDirections.forEachIndexed { index, baseAngleDeg ->
            val angleRad = Math.toRadians(baseAngleDeg.toDouble())
            
            // Generate primary root path dynamically based on growth progress
            val parentProgress = animValue
            if (parentProgress > 0.05f) {
                val path = Path()
                path.moveTo(center.x, center.y)
                
                // Let's draw the main root with 40 segments to make it wavy and detailed
                val segments = 40
                var currentPt = center
                val steps = (segments * parentProgress).toInt().coerceIn(1, segments)
                
                for (step in 1..steps) {
                    val t = step.toFloat() / segments
                    // Add waves: sin & cos wave deviations based on step & index for natural irregular look
                    val waveOffset = (kotlin.math.sin(t * 12f + index * 3f) * 15.dp.toPx() * t)
                    val r = maxRadius * t
                    val currAngle = angleRad + (kotlin.math.sin(t * 6f + index) * 0.25)
                    
                    val nextX = center.x + (r * kotlin.math.cos(currAngle)).toFloat() + (waveOffset * -kotlin.math.sin(currAngle)).toFloat()
                    val nextY = center.y + (r * kotlin.math.sin(currAngle)).toFloat() + (waveOffset * kotlin.math.cos(currAngle)).toFloat()
                    
                    val nextPt = Offset(nextX, nextY)
                    path.lineTo(nextPt.x, nextPt.y)
                    
                    // Draw secondary sub-branches branching off!
                    // Branch 1: splits at t = 0.35, to the left
                    if (step == (segments * 0.35f).toInt()) {
                        val branchProgress = ((parentProgress - 0.35f) / 0.65f).coerceIn(0f, 1f)
                        if (branchProgress > 0f) {
                            val bPath = Path()
                            bPath.moveTo(nextPt.x, nextPt.y)
                            val bAngle = currAngle - 0.75 // 43 degrees off
                            val bSegments = 15
                            val bSteps = (bSegments * branchProgress).toInt()
                            for (bs in 1..bSteps) {
                                val bt = bs.toFloat() / bSegments
                                val br = maxRadius * 0.3f * bt
                                val bWave = kotlin.math.sin(bt * 8f) * 6.dp.toPx() * bt
                                val bx = nextPt.x + (br * kotlin.math.cos(bAngle)).toFloat() + (bWave * -kotlin.math.sin(bAngle)).toFloat()
                                val by = nextPt.y + (br * kotlin.math.sin(bAngle)).toFloat() + (bWave * kotlin.math.cos(bAngle)).toFloat()
                                bPath.lineTo(bx, by)
                            }
                            drawPath(
                                path = bPath,
                                color = WarmParchment,
                                alpha = 0.45f * (1f - branchProgress * 0.2f),
                                style = Stroke(width = 1.2.dp.toPx())
                            )
                        }
                    }

                    // Branch 2: splits at t = 0.65, to the right
                    if (step == (segments * 0.65f).toInt()) {
                        val branchProgress = ((parentProgress - 0.65f) / 0.35f).coerceIn(0f, 1f)
                        if (branchProgress > 0f) {
                            val bPath = Path()
                            bPath.moveTo(nextPt.x, nextPt.y)
                            val bAngle = currAngle + 0.65 // 37 degrees off
                            val bSegments = 10
                            val bSteps = (bSegments * branchProgress).toInt()
                            for (bs in 1..bSteps) {
                                val bt = bs.toFloat() / bSegments
                                val br = maxRadius * 0.2f * bt
                                val bWave = kotlin.math.cos(bt * 6f) * 4.dp.toPx() * bt
                                val bx = nextPt.x + (br * kotlin.math.cos(bAngle)).toFloat() + (bWave * -kotlin.math.sin(bAngle)).toFloat()
                                val by = nextPt.y + (br * kotlin.math.sin(bAngle)).toFloat() + (bWave * kotlin.math.cos(bAngle)).toFloat()
                                bPath.lineTo(bx, by)
                            }
                            drawPath(
                                path = bPath,
                                color = WarmParchment,
                                alpha = 0.4f * (1f - branchProgress * 0.2f),
                                style = Stroke(width = 0.8.dp.toPx())
                            )
                        }
                    }

                    currentPt = nextPt
                }
                
                // Draw main root stroke
                drawPath(
                    path = path,
                    color = WarmParchment,
                    alpha = 0.75f,
                    style = Stroke(width = 2.dp.toPx() * (1f - parentProgress * 0.3f))
                )
            }
        }
    }
}

data class RelationshipNode(
    val id: String,
    val shortName: String,
    val fullName: String,
    val icon: ImageVector,
    val explanation: String,
    val angleRad: Double
)

@Composable
fun EcologicalNetworkDiagram(
    treeAnalysis: TreeAnalysis,
    modifier: Modifier = Modifier
) {
    var selectedNodeId by remember { mutableStateOf<String?>("fungi") }
    
    // Nodes data
    val nodes = remember(treeAnalysis) {
        listOf(
            RelationshipNode(
                id = "fungi",
                shortName = "Mycorrhizal Fungi",
                fullName = "Mycorrhizal Fungi Network",
                icon = Icons.Default.Hub,
                explanation = treeAnalysis.fungiRelationship.ifBlank { "Underground mycelial threads envelope redwood roots, expanding water and nutrient absorption in exchange for carbohydrates." },
                angleRad = -Math.PI / 2 // -90 deg
            ),
            RelationshipNode(
                id = "birds",
                shortName = "Canopy Birds",
                fullName = "Avian Canopy Companions",
                icon = Icons.Default.Eco,
                explanation = treeAnalysis.birdsRelationship.ifBlank { "Birds like the Marbled Murrelet nest in wide, old-growth redwood branches high in the canopy." },
                angleRad = -Math.PI / 2 + (51 * Math.PI / 180) // -39 deg
            ),
            RelationshipNode(
                id = "insects",
                shortName = "Bark Insects",
                fullName = "Insects & Bugs",
                icon = Icons.Default.BugReport,
                explanation = treeAnalysis.insectsRelationship.ifBlank { "Insects inhabit thick, tannin-rich bark, providing vital food for birds without damaging the tree." },
                angleRad = -Math.PI / 2 + (102 * Math.PI / 180) // 12 deg
            ),
            RelationshipNode(
                id = "mammals",
                shortName = "Mammals",
                fullName = "Mammals Shelter",
                icon = Icons.Default.Pets,
                explanation = treeAnalysis.mammalsRelationship.ifBlank { "Mammals such as bats, red tree voles, and bears find shelter, forage, and denning sites in redwood hollows." },
                angleRad = -Math.PI / 2 + (153 * Math.PI / 180) // 63 deg
            ),
            RelationshipNode(
                id = "ferns",
                shortName = "Ferns & Plants",
                fullName = "Ferns & Neighbouring Plants",
                icon = Icons.Default.Grass,
                explanation = treeAnalysis.neighboringPlantsRelationship.ifBlank { "Redwoods shade the forest floor, creating a damp microclimate where sword ferns and redwood sorrel thrive." },
                angleRad = -Math.PI / 2 + (207 * Math.PI / 180) // 117 deg
            ),
            RelationshipNode(
                id = "soil",
                shortName = "Soil Organisms",
                fullName = "Sub-soil Micro-organisms",
                icon = Icons.Default.Waves,
                explanation = treeAnalysis.soilOrganismsRelationship.ifBlank { "Damp leaf litter supports a rich web of microbes, earthworms, and soil insects that decompose organic matter." },
                angleRad = -Math.PI / 2 + (258 * Math.PI / 180) // 168 deg
            ),
            RelationshipNode(
                id = "trees",
                shortName = "Nearby Trees",
                fullName = "Nearby Trees Family",
                icon = Icons.Default.Forest,
                explanation = "Redwoods grow in families or 'fairy rings,' physically grafting root systems together to share nutrients and survive heavy coastal windstorms.",
                angleRad = -Math.PI / 2 + (309 * Math.PI / 180) // 219 deg
            )
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // The interactive diagram container (Box)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(SoftCream.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                .border(BorderStroke(0.5.dp, MutedMossGreen.copy(alpha = 0.2f)), RoundedCornerShape(24.dp))
                .clip(RoundedCornerShape(24.dp))
        ) {
            val density = androidx.compose.ui.platform.LocalDensity.current
            val widthPx = constraints.maxWidth.toFloat()
            val heightPx = constraints.maxHeight.toFloat()
            
            val centerX = widthPx / 2
            val centerY = heightPx / 2
            
            val rx = widthPx * 0.36f
            val ry = heightPx * 0.36f

            // 1. Draw the branching, irregular, organic roots in Canvas
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Background grid coordinates to feel like "botanical archives"
                val stepsX = 6
                val stepsY = 6
                for (i in 1 until stepsX) {
                    val x = size.width * (i.toFloat() / stepsX)
                    drawLine(
                        color = MutedMossGreen.copy(alpha = 0.05f),
                        start = Offset(x, 0f),
                        end = Offset(x, size.height),
                        strokeWidth = 1f
                    )
                }
                for (i in 1 until stepsY) {
                    val y = size.height * (i.toFloat() / stepsY)
                    drawLine(
                        color = MutedMossGreen.copy(alpha = 0.05f),
                        start = Offset(0f, y),
                        end = Offset(size.width, y),
                        strokeWidth = 1f
                    )
                }

                // Draw organic fine root connections
                nodes.forEach { node ->
                    val isSelected = selectedNodeId == node.id
                    val endX = centerX + (rx * kotlin.math.cos(node.angleRad)).toFloat()
                    val endY = centerY + (ry * kotlin.math.sin(node.angleRad)).toFloat()
                    
                    // Draw a wavy, hand-drawn organic root path from center to node
                    val path = Path()
                    path.moveTo(centerX, centerY)
                    
                    val segments = 12
                    var lastPt = Offset(centerX, centerY)
                    
                    for (s in 1..segments) {
                        val t = s.toFloat() / segments
                        val angle = node.angleRad + kotlin.math.sin(t * 8f) * 0.12f // gentle curve
                        val currR = (rx * t)
                        val currRY = (ry * t)
                        
                        // Add organic wiggle deviation (perpendicular to direction)
                        val wiggle = kotlin.math.sin(t * 15f + node.id.hashCode()) * 6.dp.toPx() * (1f - (t - 0.5f) * (t - 0.5f) * 4f).coerceIn(0f, 1f)
                        
                        val px = centerX + (currR * kotlin.math.cos(angle)).toFloat() - (wiggle * kotlin.math.sin(angle)).toFloat()
                        val py = centerY + (currRY * kotlin.math.sin(angle)).toFloat() + (wiggle * kotlin.math.cos(angle)).toFloat()
                        
                        val currPt = Offset(px, py)
                        path.quadraticTo(lastPt.x, lastPt.y, currPt.x, currPt.y)
                        
                        // Draw a secondary small organic mycelium/root hair splitting off
                        if (s == 4 || s == 8) {
                            val sideAngle = angle + if (s == 4) 0.6f else -0.6f
                            val sideR = currR + 25.dp.toPx()
                            val sideRY = currRY + 25.dp.toPx()
                            val sx = centerX + (sideR * kotlin.math.cos(sideAngle)).toFloat()
                            val sy = centerY + (sideRY * kotlin.math.sin(sideAngle)).toFloat()
                            
                            val sidePath = Path()
                            sidePath.moveTo(currPt.x, currPt.y)
                            sidePath.quadraticTo(currPt.x + 10f, currPt.y - 10f, sx, sy)
                            
                            drawPath(
                                path = sidePath,
                                color = if (isSelected) RedwoodTone.copy(alpha = 0.4f) else MutedMossGreen.copy(alpha = 0.2f),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                        
                        lastPt = currPt
                    }
                    path.lineTo(endX, endY)

                    // Draw parent root
                    drawPath(
                        path = path,
                        color = if (isSelected) RedwoodTone else MutedMossGreen.copy(alpha = 0.5f),
                        style = Stroke(
                            width = if (isSelected) 2.5.dp.toPx() else 1.2.dp.toPx()
                        )
                    )
                }
            }

            // 2. Render Outer Clickable Composable Nodes
            nodes.forEach { node ->
                val isSelected = selectedNodeId == node.id
                
                // Calculate position in dp
                val nodeCenterX = centerX + (rx * kotlin.math.cos(node.angleRad)).toFloat()
                val nodeCenterY = centerY + (ry * kotlin.math.sin(node.angleRad)).toFloat()
                
                // Convert pixels back to dp
                val xDp = with(density) { (nodeCenterX).toDp() }
                val yDp = with(density) { (nodeCenterY).toDp() }
                
                Column(
                    modifier = Modifier
                        .offset(xDp - 26.dp, yDp - 34.dp) // center the box around calculated point
                        .width(52.dp)
                        .wrapContentHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Styled circular node button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) RedwoodTone else SoftCream)
                            .border(
                                BorderStroke(
                                    if (isSelected) 2.dp else 1.dp,
                                    if (isSelected) RedwoodTone else MutedMossGreen.copy(alpha = 0.7f)
                                ),
                                CircleShape
                            )
                            .clickable {
                                selectedNodeId = node.id
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = node.icon,
                            contentDescription = node.shortName,
                            tint = if (isSelected) WarmParchment else DeepForestGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(2.dp))
                    
                    // Elegant tiny node label below circle
                    Text(
                        text = node.shortName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            lineHeight = 10.sp
                        ),
                        color = if (isSelected) RedwoodTone else CharcoalDark,
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 3. Central Node: Coast Redwood
            val centerDpX = with(density) { (centerX).toDp() }
            val centerDpY = with(density) { (centerY).toDp() }
            
            Box(
                modifier = Modifier
                    .offset(centerDpX - 44.dp, centerDpY - 32.dp)
                    .size(88.dp)
                    .clip(CircleShape)
                    .background(MutedMossGreen)
                    .border(BorderStroke(2.dp, WarmParchment), CircleShape)
                    .shadow(elevation = 2.dp, shape = CircleShape)
                    .clickable {
                        selectedNodeId = null
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Spa,
                        contentDescription = "Coast Redwood Center",
                        tint = WarmParchment,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.height(1.dp))
                    Text(
                        text = "COAST\nREDWOOD",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = WarmParchment,
                            lineHeight = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. Detailed Editorial Node Explanation Card (Reveals selected connection details)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
        ) {
            val activeNode = nodes.firstOrNull { it.id == selectedNodeId }
            if (activeNode != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SoftCream),
                    border = BorderStroke(1.dp, RedwoodTone.copy(alpha = 0.25f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(RedwoodTone.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = activeNode.icon,
                                    contentDescription = null,
                                    tint = RedwoodTone,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = activeNode.fullName.uppercase(),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = RedwoodTone,
                                    letterSpacing = 1.sp
                                )
                            )
                        }
                        
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        Text(
                            text = activeNode.explanation,
                            style = MaterialTheme.typography.bodyMedium,
                            color = CharcoalDark,
                            lineHeight = 20.sp
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "FIELD NOTES • WOODWIDE NETWORK DIAGRAM",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 9.sp,
                                letterSpacing = 1.sp
                            ),
                            color = MutedMossGreen.copy(alpha = 0.7f)
                        )
                    }
                }
            } else {
                // Central or unselected state prompt
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = AgedPaper.copy(alpha = 0.4f)),
                    border = BorderStroke(0.5.dp, MutedMossGreen.copy(alpha = 0.15f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "TAP ANY RELATIONSHIP NODE ABOVE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp,
                                color = MutedMossGreen
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Reveal how the Coast Redwood shares nutrients, water, and shelter through the wood wide web.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = BarkBrown,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// ====================================================
// TREE PROFILE SCREEN (EDITORIAL SPREAD)
// ====================================================
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TreeProfileScreen(
    treeAnalysis: TreeAnalysis,
    selectedBitmap: Bitmap?,
    selectedImageUri: Uri?,
    isSampleMode: Boolean,
    ttsPlaying: Boolean,
    onTtsToggle: () -> Unit,
    noticeMessage: String?,
    userQuestion: String,
    onQuestionChange: (String) -> Unit,
    isAsking: Boolean,
    chatHistory: List<Pair<String, String>>,
    onAskQuestion: (String) -> Unit,
    onBackToWelcome: () -> Unit
) {
    val scrollState = rememberScrollState()
    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(WarmParchment)
    ) {
        // Editorial Header Toolbar
        ArtisticHeader(onBack = onBackToWelcome)

        // Optional notice message card (e.g. offline fallback warning)
        if (noticeMessage != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 8.dp),
                colors = CardDefaults.cardColors(containerColor = AgedPaper),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Notification Info",
                        tint = RedwoodTone,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = noticeMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = CharcoalDark
                    )
                }
            }
        }

        // Prominent Specimen Portrait Frame (rounded-3xl in Compose is 24.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(BorderStroke(0.5.dp, CharcoalDark.copy(alpha = 0.15f)), RoundedCornerShape(24.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                if (isSampleMode) {
                    Image(
                        painter = painterResource(id = R.drawable.img_coast_redwood),
                        contentDescription = "Coast Redwood portrait specimen",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (selectedBitmap != null) {
                    Image(
                        bitmap = selectedBitmap.asImageBitmap(),
                        contentDescription = "Scanned specimen portrait",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else if (selectedImageUri != null) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = "Scanned specimen portrait",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AgedPaper),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Spa,
                            contentDescription = null,
                            tint = MutedMossGreen,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                }

                // Confidence level badge overlay on the Specimen Image card
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .background(MutedMossGreen, RoundedCornerShape(12.dp))
                        .align(Alignment.TopEnd)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "${treeAnalysis.confidence.uppercase()} CONFIDENCE",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp,
                            letterSpacing = 1.sp
                        ),
                        color = WarmParchment
                    )
                }
            }
        }

        // Main Botanical Title Block
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
        ) {
            // Common Name (large editorial serif)
            Text(
                text = treeAnalysis.commonName,
                style = MaterialTheme.typography.displayLarge,
                color = CharcoalDark
            )

            // Scientific Name (italicized smaller)
            Text(
                text = treeAnalysis.scientificName,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontStyle = FontStyle.Italic,
                    fontWeight = FontWeight.Normal
                ),
                color = RedwoodTone,
                modifier = Modifier.padding(top = 4.dp)
            )

            Text(
                text = treeAnalysis.confidenceExplanation,
                style = MaterialTheme.typography.bodyMedium,
                color = BarkBrown,
                modifier = Modifier.padding(top = 10.dp, bottom = 12.dp)
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                thickness = 0.5.dp,
                color = CharcoalDark.copy(alpha = 0.12f)
            )
        }

        // Editorial Spread Modules
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(28.dp)
        ) {
            // WHAT I MIGHT SAY (Moved to top as requested)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
                    .drawBehind {
                        // Top and bottom clean division borders
                        drawLine(
                            color = CharcoalDark.copy(alpha = 0.12f),
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                            strokeWidth = 1.dp.toPx()
                        )
                        drawLine(
                            color = CharcoalDark.copy(alpha = 0.12f),
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    .padding(vertical = 24.dp, horizontal = 8.dp)
            ) {
                Text(
                    text = "WHAT I MIGHT SAY",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        letterSpacing = 1.5.sp
                    ),
                    color = RedwoodTone
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "An imaginative AI interpretation grounded in this tree’s ecology.",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp
                    ),
                    color = BarkBrown.copy(alpha = 0.8f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Large literary pull quote
                val quoteText = treeAnalysis.imaginativeInterpretation.ifBlank {
                    "I have spent years reading the fog, holding rain in my bark and making room for smaller lives among my roots. You may see one tree, but I have never lived here alone."
                }
                Text(
                    text = "“$quoteText”",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontStyle = FontStyle.Italic,
                        fontWeight = FontWeight.Normal,
                        fontSize = 20.sp,
                        lineHeight = 28.sp
                    ),
                    color = CharcoalDark
                )
            }

            // 1. WHO I AM
            EditorialSection(title = "WHO I AM") {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    EditorialLabelValue(label = "Native Habitat", value = treeAnalysis.nativeHabitat)
                    EditorialLabelValue(label = "Typical Lifespan", value = treeAnalysis.typicalLifespan)
                    
                    // Visible Clues
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(
                            text = "VISIBLE CLUES",
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedMossGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        treeAnalysis.visibleClues.forEach { clue ->
                            Row(
                                modifier = Modifier.padding(vertical = 2.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(text = "• ", style = MaterialTheme.typography.bodyLarge, color = RedwoodTone)
                                Text(text = clue, style = MaterialTheme.typography.bodyLarge, color = CharcoalDark)
                            }
                        }
                    }
                }
            }

            // 2. HOW I LIVE
            val howILiveText = if (treeAnalysis.commonName == "Coast Redwood") {
                "Coast redwoods obtain energy through photosynthesis. Their roots absorb water from the soil, while their leaves can also collect moisture from coastal fog."
            } else {
                "${treeAnalysis.energyObtain} ${treeAnalysis.waterObtain}"
            }
            EditorialSection(title = "HOW I LIVE") {
                Text(
                    text = howILiveText,
                    style = MaterialTheme.typography.bodyLarge,
                    color = CharcoalDark,
                    lineHeight = 24.sp
                )
            }

            // 3. MY WIDER WOOD
            val widerWoodText = if (treeAnalysis.commonName == "Coast Redwood") {
                "Redwood roots are relatively shallow and can spread widely through the surrounding soil. Fungi associated with tree roots may help with nutrient and water uptake. Redwood forests also support birds, insects, mammals, lichens, ferns, and many other plants."
            } else {
                treeAnalysis.ecosystemSupport.ifBlank { "This tree supports mycorrhizal fungi, insects, birds, and mammals, building local soil stability and biodiversity." }
            }
            EditorialSection(title = "MY WIDER WOOD") {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = widerWoodText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = CharcoalDark,
                        lineHeight = 24.sp
                    )
                    
                    // Elegant list of ecological relationships to confirm the profile still includes and supports them
                    Card(
                        colors = CardDefaults.cardColors(containerColor = AgedPaper),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "ECOLOGICAL RELATIONSHIPS",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.sp
                                ),
                                color = DeepForestGreen
                            )
                            
                            // Fungi Relationship
                            val fungiText = treeAnalysis.fungiRelationship.ifBlank { "Underground mycelial threads envelope roots, expanding water and nutrient absorption." }
                            RelationshipItem(label = "Fungi Connection", text = fungiText, icon = Icons.Default.Hub)
                            
                            // Plants Relationship
                            val plantsText = treeAnalysis.neighboringPlantsRelationship.ifBlank { "Shades the forest floor, creating a damp microclimate where ferns and sorrel thrive." }
                            RelationshipItem(label = "Plants & Understory", text = plantsText, icon = Icons.Default.Grass)
                            
                            // Animals/Birds/Insects Relationship
                            val birdsText = treeAnalysis.birdsRelationship.ifBlank { "Birds nest in wide canopy branches, while insects and mammals find shelter in thick bark and hollows." }
                            RelationshipItem(label = "Animals & Canopy", text = birdsText, icon = Icons.Default.Pets)
                            
                            // Nearby Trees Relationship
                            RelationshipItem(
                                label = "Nearby Trees",
                                text = "Redwoods grow in families or 'fairy rings,' grafting root systems together to share nutrients and survive winds.",
                                icon = Icons.Default.Forest
                            )
                            
                            // Soil Relationships
                            val soilText = treeAnalysis.soilOrganismsRelationship.ifBlank { "Damp leaf litter supports microbes and soil organisms that decompose organic matter." }
                            RelationshipItem(label = "Soil Ecosystem", text = soilText, icon = Icons.Default.Waves)
                        }
                    }
                }
            }

            // 4. WHAT I GIVE
            EditorialSection(title = "WHAT I GIVE") {
                Text(
                    text = treeAnalysis.ecosystemSupport.ifBlank { "Provides shelter for wildlife, regulates local watersheds, protects soil, and stores substantial quantities of carbon." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = CharcoalDark,
                    lineHeight = 24.sp
                )
            }

            // 5. ENVIRONMENTAL PRESSURES
            EditorialSection(title = "ENVIRONMENTAL PRESSURES") {
                Text(
                    text = treeAnalysis.environmentalPressures.ifBlank { "Climate change, rising temperatures, and shifting rain patterns place stress on local ecosystems." },
                    style = MaterialTheme.typography.bodyLarge,
                    color = CharcoalDark,
                    lineHeight = 24.sp
                )
            }



            // 7. REFLECTIVE QUESTION
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "REFLECTIVE QUESTION",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.sp
                    ),
                    color = DeepForestGreen
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = treeAnalysis.reflectiveQuestion.ifBlank { "What relationships might exist beneath the ground that you cannot see?" },
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center
                    ),
                    color = BarkBrown,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // 8. HEAR THIS TREE
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val ttsBtnColor by animateColorAsState(
                    targetValue = if (ttsPlaying) RedwoodTone else DeepForestGreen,
                    label = "ttsBtn"
                )

                Button(
                    onClick = onTtsToggle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("hear_tree_button"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ttsBtnColor,
                        contentColor = WarmParchment
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    if (ttsPlaying) {
                        Icon(
                            imageVector = Icons.Default.Stop,
                            contentDescription = "Stop speech"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Stop listening",
                            style = MaterialTheme.typography.labelLarge
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play speech"
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Hear this tree",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // TTS Active Animation indicator
                if (ttsPlaying) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = RedwoodTone,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Audio is playing a calm, natural voice…",
                            style = MaterialTheme.typography.labelSmall,
                            color = RedwoodTone
                        )
                    }
                }
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = MutedMossGreen.copy(alpha = 0.3f)
            )

            // ASK THE TREE (CHATTING) SECTION (Final Portion)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 48.dp)
            ) {
                Text(
                    text = "ASK THE TREE",
                    style = MaterialTheme.typography.labelLarge,
                    color = DeepForestGreen,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Submit a follow-up question. The tree will reply grounded in its genuine scientific ecology.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BarkBrown,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
                )

                // Conversation Chat logs
                if (chatHistory.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        chatHistory.forEach { (question, answer) ->
                            Column(modifier = Modifier.fillMaxWidth()) {
                                // User question bubble (right-ish or simple layout)
                                Card(
                                    modifier = Modifier
                                        .align(Alignment.End)
                                        .fillMaxWidth(0.85f),
                                    colors = CardDefaults.cardColors(containerColor = AgedPaper),
                                    shape = RoundedCornerShape(12.dp, 12.dp, 0.dp, 12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "You asked:",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedMossGreen
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = question,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = CharcoalDark
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Tree answer bubble
                                Card(
                                    modifier = Modifier
                                        .align(Alignment.Start)
                                        .fillMaxWidth(0.9f),
                                    colors = CardDefaults.cardColors(containerColor = SoftCream),
                                    border = BorderStroke(0.5.dp, MutedMossGreen.copy(alpha = 0.2f)),
                                    shape = RoundedCornerShape(12.dp, 12.dp, 12.dp, 0.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "${treeAnalysis.commonName} responds:",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = RedwoodTone,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = answer,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = FontFamily.Serif,
                                                fontStyle = FontStyle.Italic
                                            ),
                                            color = CharcoalDark
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "“An imaginative interpretation based on AI-generated ecological information.”",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 10.sp,
                                                fontStyle = FontStyle.Italic
                                            ),
                                            color = MistyBlueGrey
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Loading follow-up answer indicator
                if (isAsking) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = SoftCream),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MyceliumAnimation(modifier = Modifier.size(24.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Formulating grounded botanical response…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = BarkBrown
                            )
                        }
                    }
                }

                // Suggested questions chip rows
                Text(
                    text = "Suggested Questions:",
                    style = MaterialTheme.typography.labelSmall,
                    color = MutedMossGreen,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                val suggestions = listOf(
                    "What animals depend on you?",
                    "What might be happening beneath the soil?",
                    "How old might you be?"
                )

                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    suggestions.forEach { suggestion ->
                        Box(
                            modifier = Modifier
                                .border(
                                    BorderStroke(0.5.dp, MutedMossGreen),
                                    RoundedCornerShape(16.dp)
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    if (!isAsking) {
                                        onAskQuestion(suggestion)
                                    }
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                                color = DeepForestGreen
                            )
                        }
                    }
                }

                // TextInput block
                OutlinedTextField(
                    value = userQuestion,
                    onValueChange = onQuestionChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ask_tree_input"),
                    placeholder = {
                        Text(
                            text = "Ask this tree something…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistyBlueGrey
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                if (userQuestion.isNotBlank() && !isAsking) {
                                    onAskQuestion(userQuestion)
                                    keyboardController?.hide()
                                }
                            },
                            modifier = Modifier.testTag("submit_question_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Submit question",
                                tint = DeepForestGreen
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (userQuestion.isNotBlank() && !isAsking) {
                                onAskQuestion(userQuestion)
                                keyboardController?.hide()
                            }
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DeepForestGreen,
                        unfocusedBorderColor = MutedMossGreen,
                        focusedContainerColor = SoftCream,
                        unfocusedContainerColor = SoftCream
                    ),
                    shape = RoundedCornerShape(24.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Legal disclaimer
                Text(
                    text = "Woodwide creates an imaginative interpretation based on AI-generated ecological information. It is not a definitive species-identification service.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MistyBlueGrey,
                    lineHeight = 14.sp
                )
            }
        }
    }
}

// Sub-level UI styling helpers
@Composable
fun EditorialSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = DeepForestGreen,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

@Composable
fun EditorialLabelValue(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MutedMossGreen,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = CharcoalDark,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
fun InsightCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(ArtisticGreenTonalBg, RoundedCornerShape(16.dp))
            .border(BorderStroke(1.dp, ArtisticGreenTonalBorder), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    letterSpacing = 1.sp
                ),
                color = MutedMossGreen.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold
                ),
                color = CharcoalDark
            )
        }
    }
}

@Composable
fun WiderWoodCard(
    title: String,
    content: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .background(SoftCream, RoundedCornerShape(12.dp))
            .border(BorderStroke(0.5.dp, MutedMossGreen.copy(alpha = 0.15f)), RoundedCornerShape(12.dp))
            .height(IntrinsicSize.Min)
            .clip(RoundedCornerShape(12.dp))
    ) {
        // Vertical indicator bar of brand green
        Box(
            modifier = Modifier
                .width(4.dp)
                .fillMaxHeight()
                .background(MutedMossGreen)
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp,
                    letterSpacing = 1.sp
                ),
                color = MutedMossGreen
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = CharcoalDark
            )
        }
    }
}

@Composable
fun RelationshipItem(
    label: String,
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MutedMossGreen,
            modifier = Modifier
                .size(18.dp)
                .padding(top = 2.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp),
                color = RedwoodTone
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = CharcoalDark,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

