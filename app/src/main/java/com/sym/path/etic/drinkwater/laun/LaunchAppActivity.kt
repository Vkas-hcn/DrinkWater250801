package com.sym.path.etic.drinkwater.laun



import android.content.Intent
import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.sym.path.etic.drinkwater.MainActivity
import com.sym.path.etic.drinkwater.R
import com.sym.path.etic.drinkwater.databinding.ActivityLaunhBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.jvm.java


class LaunchAppActivity : AppCompatActivity() {
    private val binding by lazy { ActivityLaunhBinding.inflate(layoutInflater) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.launch)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        this.supportActionBar?.hide()
        onBackPressedDispatcher.addCallback {
        }
        startCountdown()
    }

    private fun startCountdown() {
        lifecycleScope.launch {
            delay(2001L)
            startActivity(Intent(this@LaunchAppActivity, MainActivity::class.java))
            finish()
        }

    }


}