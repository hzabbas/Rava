package com.rava.music.playback

import android.os.Looper
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.Executor
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private val mainExecutor: Executor by lazy {
    val handler = android.os.Handler(Looper.getMainLooper())
    Executor { command -> handler.post(command) }
}

/** Awaits a Guava future (as returned by Media3) without blocking a thread. */
suspend fun <T> ListenableFuture<T>.await(): T = suspendCancellableCoroutine { continuation ->
    addListener(
        {
            try {
                continuation.resume(get())
            } catch (e: Exception) {
                continuation.resumeWithException(e)
            }
        },
        mainExecutor,
    )
    continuation.invokeOnCancellation { cancel(false) }
}
