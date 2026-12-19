package br.com.finsavior

import android.app.Application
import br.com.finsavior.core.di.AppContainer

class FinSaviorApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
