package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.ViewGroup
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.model.AppConfig
import com.example.model.OfferTask
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldDeep
import com.example.ui.theme.PlusJakartaSansFontFamily
import com.example.ui.theme.StatusError
import com.example.ui.theme.StatusSuccess
import kotlinx.coroutines.delay

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun AdsterraBannerView(
    bannerCode: String,
    directLink: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val trimmedCode = bannerCode.trim()

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.55f)),
        shadowElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Campaign,
                        contentDescription = null,
                        tint = GoldDeep,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "স্পন্সরড বিজ্ঞাপন • Adsterra",
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldDeep,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                TextButton(
                    onClick = { openDirectOfferLink(context, directLink) },
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = "ভিজিট",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (trimmedCode.isNotEmpty()) {
                val htmlDoc = remember(trimmedCode) {
                    """
                    <!DOCTYPE html>
                    <html>
                    <head>
                      <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0">
                      <style>
                        html, body {
                          margin: 0;
                          padding: 0;
                          background: transparent;
                          display: flex;
                          justify-content: center;
                          align-items: center;
                          min-height: 54px;
                          overflow: hidden;
                        }
                      </style>
                    </head>
                    <body>
                      $trimmedCode
                    </body>
                    </html>
                    """.trimIndent()
                }
                val webView = remember(context) {
                    WebView(context).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            allowFileAccess = false
                            allowContentAccess = false
                            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                        }
                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val target = request?.url?.toString()
                                if (!target.isNullOrBlank() && (target.startsWith("https://") || target.startsWith("http://"))) {
                                    openDirectOfferLink(context, target)
                                    return true
                                }
                                return false
                            }
                        }
                    }
                }
                DisposableEffect(webView) {
                    onDispose {
                        webView.stopLoading()
                        webView.destroy()
                    }
                }
                LaunchedEffect(htmlDoc) {
                    webView.loadDataWithBaseURL(
                        "https://adsterra.local/",
                        htmlDoc,
                        "text/html",
                        "UTF-8",
                        null
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    AndroidView(
                        factory = { webView },
                        modifier = Modifier.fillMaxSize()
                    )
                }
            } else {
                Surface(
                    onClick = { openDirectOfferLink(context, directLink) },
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldDeep,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                Brush.horizontalGradient(listOf(EmeraldDeep, EmeraldPrimary))
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "বিশেষ ডাইরেক্ট অফার ব্যানার",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "ট্যাপ করে স্পন্সরড অফার দেখুন ও কয়েন পান",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldBright
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(GoldBright),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = "অফার ওপেন করুন",
                                tint = EmeraldDeep,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun MandatoryAdViewerDialog(
    task: OfferTask,
    appConfig: AppConfig,
    awardCoins: Long,
    isBusy: Boolean,
    onDismissIncomplete: () -> Unit,
    onClaimCompleted: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val totalSeconds = maxOf(appConfig.mandatoryAdSeconds.toInt(), task.waitSeconds).coerceIn(5, 180)
    var remainingSeconds by remember(task.key, totalSeconds) { mutableIntStateOf(totalSeconds) }
    var isForeground by remember { mutableStateOf(true) }
    var showEarlyExitWarning by remember { mutableStateOf(false) }
    var isPageLoading by remember { mutableStateOf(true) }
    var reloadNonce by remember { mutableIntStateOf(0) }

    val targetUrl = appConfig.adsterraDirectLink.trim().ifBlank {
        com.example.model.RewardConfig.DIRECT_OFFER_URL
    }

    // Track foreground lifecycle so timer pauses if user minimizes/switches app
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isForeground = when (event) {
                Lifecycle.Event.ON_RESUME -> true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> false
                else -> isForeground
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Strict foreground countdown loop
    LaunchedEffect(task.key, isForeground, remainingSeconds) {
        if (isForeground && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
        }
    }

    val isCompleted = remainingSeconds <= 0
    val progress = 1f - (remainingSeconds.toFloat() / totalSeconds.coerceAtLeast(1).toFloat())
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 400),
        label = "adCountdownProgress"
    )

    val attemptClose = {
        if (isCompleted) {
            onDismissIncomplete()
        } else {
            showEarlyExitWarning = true
        }
    }

    BackHandler(enabled = true) {
        attemptClose()
    }

    if (showEarlyExitWarning) {
        AlertDialog(
            onDismissRequest = { showEarlyExitWarning = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = StatusError
                )
            },
            title = { Text("কাউন্টডাউন এখনো শেষ হয়নি!") },
            text = {
                Text("আর মাত্র $remainingSeconds সেকেন্ড বিজ্ঞাপনটি দেখলে +$awardCoins কয়েন পাবেন। এখন বন্ধ করলে কোনো রিওয়ার্ড পাওয়া যাবে না।")
            },
            confirmButton = {
                Button(
                    onClick = { showEarlyExitWarning = false },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) {
                    Text("দেখা চালিয়ে যান")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showEarlyExitWarning = false
                        onDismissIncomplete()
                    }
                ) {
                    Text("রিওয়ার্ড ছাড়া বন্ধ করুন", color = StatusError)
                }
            }
        )
    }

    val webView = remember(context) {
        WebView(context).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = false
                allowContentAccess = false
                mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                useWideViewPort = true
                loadWithOverviewMode = true
            }
            webViewClient = object : WebViewClient() {
                override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    isPageLoading = true
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    isPageLoading = false
                }

                override fun shouldOverrideUrlLoading(
                    view: WebView?,
                    request: WebResourceRequest?
                ): Boolean = false
            }
        }
    }

    DisposableEffect(webView) {
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    LaunchedEffect(targetUrl, reloadNonce) {
        webView.loadUrl(targetUrl)
    }

    Dialog(
        onDismissRequest = attemptClose,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(EmeraldDeep)
                .windowInsetsPadding(WindowInsets.safeDrawing),
            color = EmeraldDeep
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Countdown Control Bar
                Surface(
                    color = EmeraldDeep,
                    shadowElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Circular Canvas Countdown Ring
                        Box(
                            modifier = Modifier.size(52.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = Color.White.copy(alpha = 0.18f),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                )
                                drawArc(
                                    color = if (isCompleted) Color(0xFF5EE0B5) else GoldBright,
                                    startAngle = -90f,
                                    sweepAngle = animatedProgress * 360f,
                                    useCenter = false,
                                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            AnimatedContent(
                                targetState = isCompleted,
                                label = "ringCenter"
                            ) { done ->
                                if (done) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "সম্পন্ন",
                                        tint = Color(0xFF5EE0B5),
                                        modifier = Modifier.size(26.dp)
                                    )
                                } else {
                                    Text(
                                        text = "$remainingSeconds",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = PlusJakartaSansFontFamily,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = GoldBright
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = when {
                                        isCompleted -> Icons.Rounded.CheckCircle
                                        !isForeground -> Icons.Rounded.PauseCircle
                                        else -> Icons.Rounded.Timer
                                    },
                                    contentDescription = null,
                                    tint = if (isCompleted) Color(0xFF5EE0B5) else GoldBright,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = when {
                                        isCompleted -> "সম্পন্ন! এখন রিওয়ার্ড সংগ্রহ করুন"
                                        !isForeground -> "টাইমার বিরতিতে আছে..."
                                        else -> "বাধ্যতামূলক কাউন্টডাউন: $remainingSeconds সেকেন্ড বাকি"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCompleted) Color(0xFF5EE0B5) else GoldBright,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(onClick = { reloadNonce += 1 }) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "পুনরায় লোড",
                                tint = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        IconButton(
                            onClick = attemptClose,
                            modifier = Modifier.testTag("ad_viewer_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "বন্ধ করুন",
                                tint = Color.White
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { animatedProgress },
                    color = if (isCompleted) StatusSuccess else GoldBright,
                    trackColor = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                )

                // Embedded Ad / Direct Link Content Area
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(10.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White)
                ) {
                    AndroidView(
                        factory = { webView },
                        modifier = Modifier.fillMaxSize()
                    )
                    if (isPageLoading) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.White.copy(alpha = 0.8f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = EmeraldPrimary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "বিজ্ঞাপন লোড হচ্ছে...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldDeep
                                )
                            }
                        }
                    }
                }

                // Bottom Adsterra Banner + Strict Claim CTA
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(EmeraldDeep)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (appConfig.adsterraEnabled) {
                        AdsterraBannerView(
                            bannerCode = appConfig.adsterraBannerCode,
                            directLink = targetUrl
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onClaimCompleted,
                            enabled = isCompleted && !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCompleted) StatusSuccess else GoldContainer,
                                contentColor = Color.White,
                                disabledContainerColor = Color.White.copy(alpha = 0.15f),
                                disabledContentColor = Color.White.copy(alpha = 0.72f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .testTag("mandatory_ad_claim_button")
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = if (isCompleted) Icons.Rounded.CardGiftcard else Icons.Rounded.Timer,
                                    contentDescription = null,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isCompleted) {
                                        "রিওয়ার্ড সংগ্রহ করুন (+$awardCoins কয়েন)"
                                    } else {
                                        "অপেক্ষা করুন: $remainingSeconds সেকেন্ড"
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            onClick = { openDirectOfferLink(context, targetUrl) },
                            shape = RoundedCornerShape(14.dp),
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                    contentDescription = "ব্রাউজারে খুলুন",
                                    tint = GoldBright
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
