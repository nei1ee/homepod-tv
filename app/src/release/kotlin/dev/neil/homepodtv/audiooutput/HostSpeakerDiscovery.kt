package dev.neil.homepodtv.audiooutput

import kotlinx.coroutines.awaitCancellation

@Suppress("UNUSED_PARAMETER")
internal suspend fun watchHostSpeakers(onRecords: (List<SpeakerRecord>) -> Unit): Nothing = awaitCancellation()
