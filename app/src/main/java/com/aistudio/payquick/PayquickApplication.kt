package com.aistudio.payquick

import android.app.Application
import com.aistudio.payquick.data.PayquickDatabase
import com.aistudio.payquick.data.PayquickRepository
import com.aistudio.payquick.data.SessionStore

class AppContainer(application: Application) {
    private val database: PayquickDatabase by lazy { PayquickDatabase.getInstance(application) }
    private val sessionStore: SessionStore by lazy { SessionStore(application) }
    val repository: PayquickRepository by lazy { PayquickRepository(database, sessionStore) }
}

class PayquickApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
