package com.ghost.guardian.utils;

import android.app.usage.UsageStats;
import android.app.usage.UsageStatsManager;
import android.content.Context;
import android.os.Build;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Map;

public class UsageStatsHelper {

    public static List<UsageLogEntry> getUsageStats(Context context) {
        List<UsageLogEntry> entries = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            UsageStatsManager usm = (UsageStatsManager) context.getSystemService(Context.USAGE_STATS_SERVICE);
            Calendar calendar = Calendar.getInstance();
            calendar.add(Calendar.DAY_OF_MONTH, -1);
            long start = calendar.getTimeInMillis();
            long end = System.currentTimeMillis();

            Map<String, UsageStats> stats = usm.queryAndAggregateUsageStats(start, end);

            for (Map.Entry<String, UsageStats> entry : stats.entrySet()) {
                UsageStats usageStats = entry.getValue();
                if (usageStats.getTotalTimeInForeground() > 0) {
                    entries.add(new UsageLogEntry(
                            entry.getKey(),
                            usageStats.getTotalTimeInForeground() / 1000, // seconds
                            usageStats.getLastTimeUsed()
                    ));
                }
            }
        }
        return entries;
    }

    public static class UsageLogEntry {
        public String packageName;
        public long durationSeconds;
        public long lastTimeUsed;

        public UsageLogEntry(String packageName, long durationSeconds, long lastTimeUsed) {
            this.packageName = packageName;
            this.durationSeconds = durationSeconds;
            this.lastTimeUsed = lastTimeUsed;
        }
    }
}
