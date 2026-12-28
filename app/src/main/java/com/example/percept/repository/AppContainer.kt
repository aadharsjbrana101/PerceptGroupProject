package com.example.percept.repository

import android.content.Context

object AppContainer {
    @Volatile
    private var storageStore: LocalStorageStore = LocalStorageStore()

    @Volatile
    private var initialized = false

    val userRepository: UserRepository by lazy { LocalUserRepository(storageStore) }
    val authRepository: AuthRepository by lazy { LocalAuthRepository(userRepository, storageStore) }

    fun init(context: Context) {
        if (!initialized) {
            synchronized(this) {
                if (!initialized) {
                    storageStore = LocalStorageStore(context.applicationContext)
                    initialized = true
                }
            }
        }
    }
}
