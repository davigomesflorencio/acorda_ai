package davi.android.alarmapp.service

import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.ContextWrapper
import android.content.Intent
import android.os.Looper
import davi.android.alarmapp.AlarmActivity
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.vibration.ManagerVibrationAndSound
import davi.android.alarmapp.spyApplication
import io.mockk.mockk
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.android.controller.ServiceController
import org.robolectric.annotation.Config
import org.robolectric.util.ReflectionHelpers
import java.time.Duration

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class AlarmServiceTest {

    private val sound = mockk<ManagerVibrationAndSound>(relaxed = true)

    @Before
    fun setUp() {
        startKoin { modules(module { single { sound } }) }
    }

    @After
    fun tearDown() = stopKoin()

    private fun start(intent: Intent): ServiceController<AlarmService> {
        val controller = Robolectric.buildService(AlarmService::class.java, intent)
        // App strings are not available in unit tests, so the service gets a context that answers them
        ReflectionHelpers.setField(ContextWrapper::class.java, controller.get(), "mBase", spyApplication())
        return controller.create().startCommand(0, 1)
    }

    private fun startIntent(sound: Boolean = true, vibration: Boolean = true, label: String = "", snoozeCount: Int = 0) =
        Intent()
            .putExtra(Constants.ALARM_ID_EXTRA, 7L)
            .putExtra(Constants.EXTRA_ALARM_TIME_HOUR, 8)
            .putExtra(Constants.EXTRA_ALARM_TIME_MINUTE, 5)
            .putExtra(Constants.EXTRA_ALARM_SOUND_ENABLED, sound)
            .putExtra(Constants.EXTRA_ALARM_VIBRATION_ENABLED, vibration)
            .putExtra(Constants.EXTRA_ALARM_RINGTONE_URI, "content://media/alarm/1")
            .putExtra(Constants.EXTRA_ALARM_LABEL, label)
            .putExtra(Constants.EXTRA_SNOOZE_COUNT, snoozeCount)

    private fun notification(): Notification {
        val manager = RuntimeEnvironment.getApplication().getSystemService(NotificationManager::class.java)
        return shadowOf(manager).getNotification(7)
    }

    private fun Notification.text() = extras.getCharSequence(Notification.EXTRA_TEXT).toString()

    @Test
    fun `toca o som escolhido, vibra e notifica`() {
        start(startIntent())

        verify { sound.setRingtone("content://media/alarm/1") }
        verify(exactly = 1) { sound.playRingTone() }
        verify(exactly = 1) { sound.vibrateDevice() }
        assertEquals("Alarm : 08:05", notification().text())
    }

    @Test
    fun `respeita som e vibracao desligados`() {
        start(startIntent(sound = false, vibration = false))

        verify(exactly = 0) { sound.playRingTone() }
        verify(exactly = 0) { sound.vibrateDevice() }
    }

    @Test
    fun `notificacao mostra o rotulo do alarme`() {
        start(startIntent(label = "Trabalho"))

        assertEquals("Trabalho : 08:05", notification().text())
    }

    @Test
    fun `notificacao perde o botao Snooze depois de 3 sonecas`() {
        start(startIntent(snoozeCount = 2))
        assertEquals(listOf("Stop", "Snooze"), notification().actions.map { it.title })

        start(startIntent(snoozeCount = 3))
        assertEquals(listOf("Stop"), notification().actions.map { it.title })
    }

    @Test
    fun `abre a tela do alarme e a notificacao tambem leva a ela`() {
        val service = start(startIntent(label = "Trabalho")).get()
        assertEquals(AlarmActivity::class.java.name, shadowOf(service).nextStartedActivity?.component?.className)

        val screen = shadowOf(notification().contentIntent).savedIntent
        assertEquals(AlarmActivity::class.java.name, screen.component?.className)
        assertEquals("Trabalho", screen.getStringExtra(Constants.EXTRA_ALARM_LABEL))
        assertEquals(7L, screen.getLongExtra(Constants.ALARM_ID_EXTRA, -1))
        // Without it the screen does not open by itself on Galaxy Watch
        assertEquals(notification().contentIntent, notification().fullScreenIntent)
    }

    @Test
    fun `isRinging acompanha o servico`() {
        val service = start(startIntent())
        assertTrue(AlarmService.isRinging.value)

        service.destroy()
        assertFalse(AlarmService.isRinging.value)
    }

    @Test
    fun `encerrar o servico silencia o alarme`() {
        start(startIntent()).destroy()

        // Once before ringing and once at the end
        verify(exactly = 2) { sound.stopRingTone() }
        verify(exactly = 2) { sound.cancelVibrate() }
    }

    @Test
    fun `para sozinho depois do tempo limite`() {
        val service = start(startIntent()).get()
        assertFalse(shadowOf(service).isStoppedBySelf)

        shadowOf(Looper.getMainLooper()).idleFor(Duration.ofMillis(Constants.RING_TIMEOUT_MILLIS))

        assertTrue(shadowOf(service).isStoppedBySelf)
    }
}
