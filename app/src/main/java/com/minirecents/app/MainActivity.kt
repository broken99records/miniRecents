
package com.minirecents.app

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap

class MainActivity : ComponentActivity() {

    data class AppEntry(
        val label: String,
        val packageName: String,
        val icon: android.graphics.Bitmap
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val apps = getRecentApps()

        setContent {
            MaterialTheme {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    items(apps) { app ->
                        AppCard(app)
                    }
                }
            }
        }
    }

    @Composable
    fun AppCard(app: AppEntry) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
                .clickable {
                    launchApp(app.packageName)
                }
        ) {
            Row(modifier = Modifier.padding(16.dp)) {

                Image(
                    bitmap = app.icon.asImageBitmap(),
                    contentDescription = app.label,
                    modifier = Modifier.size(48.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(text = app.label)
                    Text(text = app.packageName)
                }
            }
        }
    }

    private fun launchApp(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        startActivity(intent)
    }

    private fun getRecentApps(): List<AppEntry> {

        val usageStatsManager =
            getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        val currentTime = System.currentTimeMillis()

        val stats = usageStatsManager.queryUsageStats(
            UsageStatsManager.INTERVAL_DAILY,
            currentTime - 1000L * 60 * 60 * 24,
            currentTime
        )

        val sorted = stats.sortedByDescending { it.lastTimeUsed }

        val apps = mutableListOf<AppEntry>()

        for (stat in sorted.take(20)) {

            try {

                val appInfo: ApplicationInfo =
                    packageManager.getApplicationInfo(stat.packageName, 0)

                val label =
                    packageManager.getApplicationLabel(appInfo).toString()

                val icon =
                    packageManager.getApplicationIcon(appInfo)
                        .toBitmap()

                apps.add(
                    AppEntry(
                        label,
                        stat.packageName,
                        icon
                    )
                )

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return apps
    }
}