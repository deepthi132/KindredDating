package com.kindred.dating

import android.app.Application
import com.kindred.dating.data.DatingRepository
import com.kindred.dating.data.SharedPrefsStateStore

class KindredApp : Application() {
    lateinit var repository: DatingRepository
        private set

    override fun onCreate() {
        super.onCreate()
        repository = DatingRepository(SharedPrefsStateStore(this))
    }
}
