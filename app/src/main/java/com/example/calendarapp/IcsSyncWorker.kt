package com.example.calendarapp
import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.work.CoroutineWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.calendarapp.IcsUtil
import com.example.calendarapp.data.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
class IcsSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params){
    private val client = OkHttpClient()
    override suspend fun doWork(): Result {
        val db = AppDatabase.get(applicationContext)
        val subDao = db.subscriptionDao()
        val eventDao = db.eventDao()
        val subs = subDao.getEnabledOnce()
        if (subs.isEmpty()) return Result.success()
        for (s in subs) {
            val text = download(s.url) ?: continue
            val sourceKey = "sub:${s.id}"
            val imported = IcsUtil.importIcs(text)
                .map { it.copy(source = sourceKey, remindTime = -1L) }
            eventDao.deleteBySource(sourceKey)
            eventDao.insertAll(imported)
            subDao.update(s.copy(lastSyncTime = System.currentTimeMillis()))
        }
        return Result.success()
    }
    private suspend fun download(url: String): String? = withContext(Dispatchers.IO) {
        try {
            val req = Request.Builder().url(url).get().build()
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@withContext null
                resp.body?.string()
            }
        } catch (e: Exception) {
            null
        }
    }
}