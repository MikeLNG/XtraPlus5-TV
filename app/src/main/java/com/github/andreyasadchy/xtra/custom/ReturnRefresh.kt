package com.github.andreyasadchy.xtra.custom

/**
 * XtraPlus5-TV custom: coming back to a list (Back from a channel, the player shrunk to the mini
 * player or closed, a multi-stream closed, the app opened again) only reloads it when it's older
 * than [MAX_AGE_MS]. XtraPlus reloaded anything older than 20-60 s. Opening a section from the side
 * menu still reloads anything older than 20 s.
 */
object ReturnRefresh {
    const val MAX_AGE_MS = 5 * 60_000L
}
