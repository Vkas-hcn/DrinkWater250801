package com.sym.path.etic.drinkwater

import android.os.Bundle
import android.util.Log
import android.view.View
import android.webkit.JavascriptInterface
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.sym.path.etic.drinkwater.databinding.ActivityWaterHistoryBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class WaterHistoryActivity : AppCompatActivity() {
    private val binding by lazy { ActivityWaterHistoryBinding.inflate(layoutInflater) }
    private lateinit var waterManager: WaterRecordManager
    private lateinit var recordsAdapter: WaterRecordsAdapter
    private var selectedDate: String? = null
    private lateinit var webView: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        this.supportActionBar?.hide()

        selectedDate = intent.getStringExtra("selected_date")

        waterManager = WaterRecordManager(this)

        showLoadingState()

        loadDataAsync()

        setupChart()
        setupClickListeners()
    }

    private fun showLoadingState() {
        binding.progressBar.visibility = View.VISIBLE
    }

    private fun hideLoadingState() {
        binding.progressBar.visibility = View.GONE
    }

    private fun loadDataAsync() {
        lifecycleScope.launch {
            try {
                val records = withContext(Dispatchers.IO) {
                    if (selectedDate != null) {
                        waterManager.getRecordsByDate(selectedDate!!)
                    } else {
                        waterManager.getTodayRecords()
                    }
                }

                withContext(Dispatchers.Main) {
                    setupRecyclerView(records)
                }

            } catch (e: Exception) {
                Log.e("WaterHistory", "Error loading data", e)
            }
        }
    }

    private fun setupRecyclerView(records: List<WaterRecord>) {
        recordsAdapter = WaterRecordsAdapter(records, waterManager.getDailyGoal())
        binding.recyclerRecord.layoutManager = LinearLayoutManager(this)
        binding.recyclerRecord.adapter = recordsAdapter
    }

    private fun setupChart() {
        webView = WebView(this).apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                loadWithOverviewMode = true
                useWideViewPort = true
                cacheMode = WebSettings.LOAD_NO_CACHE
                allowFileAccess = true
                allowContentAccess = true
                setRenderPriority(WebSettings.RenderPriority.HIGH)
                setSupportZoom(false)
                builtInZoomControls = false
                displayZoomControls = false
            }

            addJavascriptInterface(WebAppInterface(), "Android")

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    Log.d("WebView", "Page loaded successfully")
                    view?.postDelayed({
                        sendDailyGoalToChart()
                        sendDataToChart()
                    }, 300)
                }

                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    Log.e("WebView", "Error loading page: ${error?.description}")
                }
            }

            layoutParams = android.view.ViewGroup.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                android.view.ViewGroup.LayoutParams.MATCH_PARENT
            )
        }

        webView.loadUrl("file:///android_asset/water_chart.html")

        binding.conChart.removeAllViews()
        binding.conChart.addView(webView)
    }

    private fun sendDailyGoalToChart() {
        try {
            val dailyGoal = waterManager.getDailyGoal()
            val jsCode = "javascript:setDailyGoal($dailyGoal);"

            runOnUiThread {
                webView.evaluateJavascript(jsCode) { result ->
                    Log.d("WebView", "Daily goal sent: $dailyGoal, result: $result")
                }
            }
        } catch (e: Exception) {
            Log.e("ChartData", "Error sending daily goal to chart", e)
        }
    }

    private fun sendDataToChart() {
        try {
            val records = if (selectedDate != null) {
                waterManager.getRecordsByDate(selectedDate!!).sortedBy { it.timestamp }
            } else {
                waterManager.getTodayRecords().sortedBy { it.timestamp }
            }

            val dataArray = JSONArray()

            if (records.isNotEmpty()) {
                records.forEach { record ->
                    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(record.timestamp))

                    val dataPoint = JSONObject().apply {
                        put("x", time)
                        put("y", record.amount)
                    }
                    dataArray.put(dataPoint)
                }
            } else {
                val dataPoint = JSONObject().apply {
                    put("x", "00:00")
                    put("y", 0)
                }
                dataArray.put(dataPoint)
            }

            val dataPointsJson = dataArray.toString()
            Log.d("ChartData", "Sending data to chart: $dataPointsJson")

            val escapedJson = dataPointsJson.replace("'", "\\'")
            val jsCode = "javascript:setChartData('$escapedJson');"

            runOnUiThread {
                webView.evaluateJavascript(jsCode) { result ->
                    Log.d("WebView", "JavaScript result: $result")
                }
            }
            hideLoadingState()
        } catch (e: Exception) {
            Log.e("ChartData", "Error sending data to chart", e)
        }
    }

    inner class WebAppInterface {
        @JavascriptInterface
        fun log(message: String) {
            Log.d("WebViewJS", message)
        }

        @JavascriptInterface
        fun onChartReady() {
            Log.d("WebViewJS", "Chart is ready")
            runOnUiThread {
                sendDailyGoalToChart()
                sendDataToChart()
            }
        }
    }

    private fun setupClickListeners() {
        binding.imageView.setOnClickListener {
            finish()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::webView.isInitialized) {
            binding.conChart.removeView(webView)
            webView.destroy()
        }
    }
}