package com.medication.tracker.interfaces

interface CallbackListener {
    fun onSuccess()
    fun onCancel()
    fun onRetry()
}