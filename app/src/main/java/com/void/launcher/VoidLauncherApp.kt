package com.void.launcher

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.WorkManager
import com.void.launcher.core.icons.diy.DiyIconManager
import com.void.launcher.data.repository.AppRepository
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class VoidLauncherApp : Application() {

  @Inject lateinit var workerFactory: HiltWorkerFactory
  @Inject lateinit var appRepository: AppRepository
  @Inject lateinit var diyIconManager: DiyIconManager

  override fun onCreate() {
  super.onCreate()

  // Initialize WorkManager with Hilt Worker Factory
  WorkManager.initialize(
  this,
  androidx.work.WorkManagerConfiguration.Builder()
  .setWorkerFactory(workerFactory)
  .build()
  )

  // Initialize DIY Icon Manager
  diyIconManager.initialize()

  // Pre-warm app repository (lazy-loaded)
  appRepository.initialize()
  }
}
