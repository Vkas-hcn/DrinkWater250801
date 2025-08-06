package com.sym.path.etic.drinkwater

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.sym.path.etic.drinkwater.databinding.ActivityMainBinding
import java.text.SimpleDateFormat
import java.util.*
import androidx.core.net.toUri

class MainActivity : AppCompatActivity() {
    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }
    private lateinit var waterManager: WaterRecordManager
    private lateinit var optionsAdapter: WaterOptionsAdapter
    private lateinit var recordsAdapter: WaterRecordsAdapter
    private lateinit var historyAdapter: HistoryAdapter

    private var isAddingGoal = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        waterManager = WaterRecordManager(this)
        setupViews()
        clickListener()
        updateUI()
    }

    private fun setupViews() {
        optionsAdapter = WaterOptionsAdapter(waterManager.getWaterOptions()) { amount ->
            addWaterRecord(amount)
        }
        binding.inHome.rvNum.layoutManager =
            LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.inHome.rvNum.adapter = optionsAdapter

        recordsAdapter =
            WaterRecordsAdapter(waterManager.getTodayRecords(), waterManager.getDailyGoal())
        binding.inHome.rvRecords.layoutManager = LinearLayoutManager(this)
        binding.inHome.rvRecords.adapter = recordsAdapter
        historyAdapter = HistoryAdapter(waterManager.getAllDailyStats()) { dailyStats ->
            val intent = Intent(this, WaterHistoryActivity::class.java).apply {
                putExtra("selected_date", dailyStats.date)
            }
            startActivity(intent)
        }
        binding.inHis.recyclerHis.layoutManager = LinearLayoutManager(this)
        binding.inHis.recyclerHis.adapter = historyAdapter
    }

    private fun clickListener() {
        with(binding) {
            llHome.setOnClickListener {
                switchToHome()
                updateUI()
            }
            llHis.setOnClickListener {
                switchToHistory()
                updateHistoryUI()
            }
            llSet.setOnClickListener {
                switchToSettings()
            }

            inHome.imgAdd.setOnClickListener {
                showAddDialog(false)
            }

            inHome.tvGoalNum.setOnClickListener {
                showAddDialog(true)
            }
            inHome.imgEdit.setOnClickListener {
                showAddDialog(true)
            }

            inHome.llRecords.setOnClickListener {
                startActivity(Intent(this@MainActivity, WaterHistoryActivity::class.java))
            }

            inHome.inAdd.mbConfirm.setOnClickListener {
                handleConfirmClick()
            }

            inHome.inAdd.mbCancel.setOnClickListener {
                hideAddDialog()
            }

            inHome.inAdd.dialog.setOnClickListener {
                hideAddDialog()
            }
            inSet.atvShare.setOnClickListener {
                val intent = Intent(Intent.ACTION_SEND)
                intent.type = "text/plain"
                intent.putExtra(
                    Intent.EXTRA_TEXT,
                    "https://play.google.com/store/apps/details?id=${this@MainActivity.packageName}"
                )
                startActivity(Intent.createChooser(intent, "Share on:"))

            }
            inSet.atvPlo.setOnClickListener {
                val intent = Intent(
                    Intent.ACTION_VIEW,
                    "https://sites.google.com/view/hydrate-buddyy/home".toUri()
                )
                startActivity(intent)
            }
        }
    }

    private fun switchToHome() {
        with(binding) {
            imgHome.setImageResource(R.drawable.ic_home_2)
            tvHome.setTextColor(getColor(R.color.selected))

            imgHistory.setImageResource(R.drawable.ic_his_1)
            tvHistory.setTextColor(getColor(R.color.dis_selected))

            imgSet.setImageResource(R.drawable.ic_set_1)
            tvSet.setTextColor(getColor(R.color.dis_selected))

            inHome.home.isVisible = true
            inHis.his.isVisible = false
            inSet.share.isVisible = false
        }
    }

    private fun switchToHistory() {
        with(binding) {
            imgHome.setImageResource(R.drawable.ic_home_1)
            tvHome.setTextColor(getColor(R.color.dis_selected))

            imgHistory.setImageResource(R.drawable.ic_his_2)
            tvHistory.setTextColor(getColor(R.color.selected))

            imgSet.setImageResource(R.drawable.ic_set_1)
            tvSet.setTextColor(getColor(R.color.dis_selected))

            inHome.home.isVisible = false
            inHis.his.isVisible = true
            inSet.share.isVisible = false
        }
    }

    private fun switchToSettings() {
        with(binding) {
            imgHome.setImageResource(R.drawable.ic_home_1)
            tvHome.setTextColor(getColor(R.color.dis_selected))

            imgHistory.setImageResource(R.drawable.ic_his_1)
            tvHistory.setTextColor(getColor(R.color.dis_selected))

            imgSet.setImageResource(R.drawable.ic_set_2)
            tvSet.setTextColor(getColor(R.color.selected))

            inHome.home.isVisible = false
            inHis.his.isVisible = false
            inSet.share.isVisible = true
        }
    }

    private fun showAddDialog(isGoal: Boolean) {
        isAddingGoal = isGoal
        binding.inHome.inAdd.dialog.visibility = View.VISIBLE

        if (isGoal) {
            binding.inHome.inAdd.tvTitle.text = "Today's Goal"
            binding.inHome.inAdd.edNum.setText(waterManager.getDailyGoal().toString())
        } else {
            binding.inHome.inAdd.tvTitle.text = "Add Water"
            binding.inHome.inAdd.edNum.setText("200")
        }
    }

    private fun hideAddDialog() {
        binding.inHome.inAdd.dialog.visibility = View.GONE
        isAddingGoal = false
    }

    private fun handleConfirmClick() {
        val inputText = binding.inHome.inAdd.edNum.text.toString()
        val amount = inputText.toIntOrNull()

        if (amount != null && amount > 0) {
            if (isAddingGoal) {
                waterManager.setDailyGoal(amount)
                updateUI()
            } else {
                waterManager.addWaterOption(amount)
                optionsAdapter.updateOptions(waterManager.getWaterOptions())
            }
            hideAddDialog()
        }
    }

    private fun addWaterRecord(amount: Int) {
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val record = WaterRecord(
            amount = amount,
            date = currentDate
        )

        waterManager.saveRecord(record)
        updateUI()

        checkGoalCompletion()
    }

    private fun updateUI() {
        val totalAmount = waterManager.getTodayTotalAmount()
        val goal = waterManager.getDailyGoal()
        val progress = waterManager.getTodayProgress()
        binding.inHome.tvDrinkNum.text = "${totalAmount}ml"

        binding.inHome.progressBar.progress = progress
        binding.inHome.tvProNum.text = "$progress%"
        binding.inHome.tvGoalNum.text = "${goal}ml"

        recordsAdapter.updateRecords(waterManager.getTodayRecords())
        recordsAdapter = WaterRecordsAdapter(waterManager.getTodayRecords(), goal)
        binding.inHome.rvRecords.adapter = recordsAdapter
        checkGoalCompletion()
    }

    private fun updateHistoryUI() {
        binding.inHis.tvAverageNum.text = "${waterManager.getAverageIntake()}ml"
        binding.inHis.tvDayNum.text = waterManager.getDrinkingDays().toString()

        historyAdapter.updateStats(waterManager.getAllDailyStats())
    }

    private fun checkGoalCompletion() {
        val progress = waterManager.getTodayProgress()
        if (progress >= 100) {
            binding.inHome.llFinish.visibility = View.VISIBLE
            binding.inHome.flDialog.visibility = View.INVISIBLE
            binding.inHome.imgTip.visibility = View.INVISIBLE
        } else {
            binding.inHome.llFinish.visibility = View.INVISIBLE
            binding.inHome.flDialog.visibility = View.VISIBLE
            binding.inHome.imgTip.visibility = View.VISIBLE

        }
    }
}