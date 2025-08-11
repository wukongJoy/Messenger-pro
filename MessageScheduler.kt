package com.micky.messagescheduler
import android.content.Context
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.ThreadLocalRandom
import java.util.concurrent.TimeUnit

object MessageScheduler {
  fun schedule(context: Context, cs: ContactSchedule) {
    val now = LocalDateTime.now()
    val randMinute = ThreadLocalRandom.current().nextInt(0, 60)
    var firstRun = now.withHour(cs.windowStartHour).withMinute(randMinute).withSecond(0).withNano(0)
    if (firstRun.isBefore(now)) firstRun = firstRun.plusDays(cs.frequencyDays.toLong())
    val delayMillis = Duration.between(now, firstRun).toMillis()
    val input = Data.Builder()
      .putString("phone", cs.phone)
      .putString("lang", cs.language.name)
      .putString("type", cs.type.name)
      .putInt("freqDays", cs.frequencyDays)
      .putInt("windowStartHour", cs.windowStartHour)
      .build()
    val work = OneTimeWorkRequestBuilder<SendMessageWorker>()
      .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
      .setInputData(input).build()
    WorkManager.getInstance(context).enqueue(work)
  }
}
