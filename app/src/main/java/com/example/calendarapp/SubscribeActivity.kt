package com.example.calendarapp
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.TopAppBar
import androidx.lifecycle.lifecycleScope
import com.example.calendarapp.data.AppDatabase
import com.example.calendarapp.data.SubscriptionEntity
import com.example.calendarapp.IcsSyncScheduler
import kotlinx.coroutines.launch
class SubscribeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_subscribe)
        val etName = findViewById<EditText>(R.id.etName)
        val etUrl = findViewById<EditText>(R.id.etUrl)
        val btnAdd = findViewById<Button>(R.id.btnAddSub)
        val btnSync = findViewById<Button>(R.id.btnSyncNow)
        val db = AppDatabase.get(this)
        val subDao = db.subscriptionDao()
        btnAdd.setOnClickListener {
            val name = etName.text.toString().trim()
            val url = etUrl.text.toString().trim()
            if (name.isEmpty() || url.isEmpty()) {
                Toast.makeText(this, "名称和链接不能为空", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            if (!url.startsWith("http")) {
                Toast.makeText(this, "请输入 http/https 的订阅链接", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            lifecycleScope.launch {
                subDao.insert(SubscriptionEntity(name = name, url = url, enabled = true))
                IcsSyncScheduler.start(this@SubscribeActivity)
                IcsSyncScheduler.runOnceNow(this@SubscribeActivity)
                Toast.makeText(this@SubscribeActivity, "已订阅，正在同步...", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
        btnSync.setOnClickListener {
            IcsSyncScheduler.runOnceNow(this)
            Toast.makeText(this, "已触发一次同步", Toast.LENGTH_SHORT).show()
        }
    }
}