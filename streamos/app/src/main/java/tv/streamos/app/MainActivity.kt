package tv.streamos.app

import android.annotation.SuppressLint
import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class MainActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var webView: WebView
    private lateinit var playerView: PlayerView
    private var player: ExoPlayer? = null
    private var playerVisible = false
    private var customView: View? = null
    private var customViewCallback: WebChromeClient.CustomViewCallback? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        immersive()
        root = FrameLayout(this)
        showHome()
        setContentView(root)
    }

    private fun glass(bg: Int = 0xB51B2940.toInt()): GradientDrawable =
        GradientDrawable(GradientDrawable.Orientation.TL_BR,
            intArrayOf(bg, 0x802C4260.toInt())).apply {
            cornerRadius = dp(22).toFloat()
            setStroke(dp(1), 0x66FFFFFF)
        }

    private fun dp(v: Int) = (v * resources.displayMetrics.density).toInt()

    private fun text(value: String, size: Float, color: Int = Color.WHITE): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            typeface = Typeface.create("sans-serif", Typeface.NORMAL)
            setShadowLayer(8f, 0f, 2f, 0x99000000.toInt())
        }

    private fun makeButton(label: String, action: () -> Unit): Button =
        Button(this).apply {
            text = label
            isAllCaps = false
            textSize = 17f
            setTextColor(Color.WHITE)
            background = glass(0xCC263D5C.toInt())
            isFocusable = true
            isFocusableInTouchMode = true
            setPadding(dp(22), dp(10), dp(22), dp(10))
            setOnClickListener { action() }
            setOnFocusChangeListener { v, focused ->
                v.alpha = if (focused) 1f else 0.86f
                v.scaleX = if (focused) 1.04f else 1f
                v.scaleY = if (focused) 1.04f else 1f
            }
        }

    private fun showHome() {
        playerVisible = false
        root.removeAllViews()
        root.background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
            intArrayOf(0xFF07101F.toInt(), 0xFF142B49.toInt(), 0xFF281C43.toInt()))
        val glow = View(this).apply {
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0x553B8DFF, 0x003B8DFF)).apply { cornerRadius = dp(180).toFloat() }
        }
        root.addView(glow, FrameLayout.LayoutParams(dp(420), dp(300), Gravity.TOP or Gravity.END))
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(42), dp(30), dp(42), dp(28))
            gravity = Gravity.CENTER_VERTICAL
        }
        val top = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = glass(0x99202D43.toInt())
            setPadding(dp(20), dp(8), dp(20), dp(8))
        }
        top.addView(text("H I S T R E A M", 20f), LinearLayout.LayoutParams(0, dp(48), 1f))
        top.addView(text("TV  •  HOME", 13f, 0xFFB9D5FF.toInt()))
        content.addView(top, LinearLayout.LayoutParams(-1, dp(64)))
        val spacer = View(this)
        content.addView(spacer, LinearLayout.LayoutParams(1, dp(24)))
        content.addView(text("YOUR ENTERTAINMENT", 13f, 0xFF9FCBFF.toInt()))
        val title = text("Movies. Series. Anime.", 34f)
        title.typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
        content.addView(title)
        val subtitle = text("A cinematic space for your next watch.", 17f, 0xFFD0D9E8.toInt())
        content.addView(subtitle)
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(26)))
        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = glass()
            setPadding(dp(24), dp(20), dp(24), dp(20))
        }
        panel.addView(text("Welcome to HiStream TV", 22f))
        panel.addView(text("Browse the HiStream catalogue and play supported streams.", 15f, 0xFFD1DDEC.toInt()))
        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val browse = makeButton("Browse HiStream") { openSite() }
        actions.addView(browse)
        val home = makeButton("Reload home") { showHome() }
        val lp = LinearLayout.LayoutParams(-2, dp(54)); lp.leftMargin = dp(12)
        actions.addView(home, lp)
        panel.addView(View(this), LinearLayout.LayoutParams(1, dp(16)))
        panel.addView(actions)
        content.addView(panel, LinearLayout.LayoutParams(-1, -2))
        content.addView(View(this), LinearLayout.LayoutParams(1, dp(20)))
        content.addView(text("Use your TV remote • Select to open • Back to return", 13f, 0xFF9EADC2.toInt()))
        root.addView(content, FrameLayout.LayoutParams(-1, -1))
        browse.requestFocus()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun openSite() {
        root.removeAllViews()
        webView = WebView(this).apply {
            isFocusable = true
            isFocusableInTouchMode = true
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.javaScriptCanOpenWindowsAutomatically = true
            settings.setSupportMultipleWindows(false)
            settings.loadsImagesAutomatically = true
            settings.cacheMode = WebSettings.LOAD_DEFAULT
            settings.userAgentString = WebSettings.getDefaultUserAgent(this@MainActivity)
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView, request: WebResourceRequest): Boolean {
                    val url = request.url.toString()
                    if (isMediaUrl(url)) { play(url); return true }
                    return false
                }
                @Deprecated("Deprecated in Android API")
                override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
                    if (isMediaUrl(url)) { play(url); return true }
                    return false
                }
            }
            webChromeClient = object : WebChromeClient() {
                override fun onShowCustomView(view: View, callback: CustomViewCallback) {
                    if (customView != null) { callback.onCustomViewHidden(); return }
                    customView = view
                    customViewCallback = callback
                    root.addView(view, FrameLayout.LayoutParams(-1, -1))
                    this@MainActivity.webView.visibility = View.GONE
                    immersive()
                }
                override fun onHideCustomView() {
                    customView?.let { root.removeView(it) }
                    customView = null
                    customViewCallback?.onCustomViewHidden()
                    customViewCallback = null
                    this@MainActivity.webView.visibility = View.VISIBLE
                }
            }
        }
        root.addView(webView, FrameLayout.LayoutParams(-1, -1))
        webView.loadUrl(START_URL)
        webView.requestFocus()
    }

    private fun isMediaUrl(url: String): Boolean {
        val u = url.lowercase()
        return listOf(".m3u8", ".mp4", ".mpd", ".m4v").any { u.contains(it) }
    }

    private fun play(url: String) {
        customView?.let { root.removeView(it) }
        customView = null
        customViewCallback?.onCustomViewHidden()
        customViewCallback = null
        webView.visibility = View.GONE
        player?.release()
        player = ExoPlayer.Builder(this).build()
        playerView = PlayerView(this).apply {
            useController = true
            player = this@MainActivity.player
            setShowBuffering(PlayerView.SHOW_BUFFERING_WHEN_PLAYING)
        }
        root.addView(playerView, FrameLayout.LayoutParams(-1, -1))
        playerVisible = true
        player?.setMediaItem(MediaItem.fromUri(url))
        player?.prepare()
        player?.playWhenReady = true
        player?.addListener(object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) player?.pause()
            }
        })
        immersive()
    }

    private fun returnToBrowser() {
        if (playerVisible) {
            player?.release()
            player = null
            root.removeView(playerView)
            playerVisible = false
            webView.visibility = View.VISIBLE
            webView.requestFocus()
        } else if (customView != null) {
            customView?.let { root.removeView(it) }
            customView = null
            customViewCallback?.onCustomViewHidden()
            customViewCallback = null
            webView.visibility = View.VISIBLE
        } else if (::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else showHome()
    }

    private fun immersive() {
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
    }

    override fun onBackPressed() {
        if (::webView.isInitialized && webView.visibility == View.VISIBLE) {
            returnToBrowser()
        } else if (playerVisible || customView != null) {
            returnToBrowser()
        } else showHome()
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (::webView.isInitialized && webView.visibility == View.VISIBLE && webView.dispatchKeyEvent(event)) return true
        return super.onKeyDown(keyCode, event)
    }

    override fun onDestroy() {
        player?.release()
        if (::webView.isInitialized) {
            webView.stopLoading()
            webView.destroy()
        }
        super.onDestroy()
    }

    companion object {
        private const val START_URL = "https://histream.lol/explore?prov=hotstar"
    }
}
