package com.sg4.launcher

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.net.URL

data class RemoteApp(
    val id: String,
    val name: String,
    val apkUrl: String
)

class MainActivity : AppCompatActivity() {

    private val appsJsonUrl = "https://raw.githubusercontent.com/ahmedocc6-gif/SG4/main/apps.json"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        fetchAppsFromServer(appsJsonUrl) { apps ->
            runOnUiThread {
                if (apps.isEmpty()) {
                    Toast.makeText(this, "تعذر جلب قائمة SG4 أو القائمة فارغة", Toast.LENGTH_SHORT).show()
                } else {
                    val first = apps.first()
                    Toast.makeText(this, "تم العثور على: ${first.name}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun fetchAppsFromServer(jsonUrl: String, onResult: (List<RemoteApp>) -> Unit) {
        Thread {
            try {
                val raw = URL(jsonUrl).readText()
                val root = JSONObject(raw)
                val arr = root.getJSONArray("items")
                val list = mutableListOf<RemoteApp>()

                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    list.add(
                        RemoteApp(
                            id = obj.optString("id"),
                            name = obj.optString("name"),
                            apkUrl = obj.optString("apk_url")
                        )
                    )
                }
                onResult(list)
            } catch (_: Exception) {
                onResult(emptyList())
            }
        }.start()
    }

    fun downloadApk(context: Context, apkUrl: String, fileName: String) {
        val request = DownloadManager.Request(Uri.parse(apkUrl))
            .setTitle(fileName)
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)

        val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        dm.enqueue(request)
    }
}
