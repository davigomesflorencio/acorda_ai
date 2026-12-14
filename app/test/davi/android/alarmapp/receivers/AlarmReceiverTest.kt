package davi.android.alarmapp.receivers

import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.usecase.RescheduleRepeatingAlarmUseCase
import davi.android.alarmapp.domain.vibration.ManagerVibrationAndSound
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class AlarmReceiverTest {

    private val context = RuntimeEnvironment.getApplication()
    private val sound = mockk<ManagerVibrationAndSound>(relaxed = true)
    private val rescheduleRepeatingAlarmUseCase = mockk<RescheduleRepeatingAlarmUseCase>(relaxed = true)
    private lateinit var receiver: AlarmReceiver

    @Before
    fun setUp() {
        startKoin {
            modules(module {
                single { sound }
                single { rescheduleRepeatingAlarmUseCase }
            })
        }
        receiver = spyk(AlarmReceiver())
        every { receiver.goAsync() } returns mockk(relaxed = true)
    }

    @After
    fun tearDown() = stopKoin()

    private fun startIntent(sound: Boolean = true, vibration: Boolean = true, label: String = "", snoozeCount: Int = 0) =
        Intent(Constants.NOTIFICATION_INTENT_ACTION_START_ALARM)
            .putExtra(Constants.ALARM_ID_EXTRA, 7L)
            .putExtra(Constants.EXTRA_ALARM_TIME_HOUR, 8)
            .putExtra(Constants.EXTRA_ALARM_TIME_MINUTE, 5)
            .putExtra(Constants.EXTRA_ALARM_SOUND_ENABLED, sound)
            .putExtra(Constants.EXTRA_ALARM_VIBRATION_ENABLED, vibration)
            .putExtra(Constants.EXTRA_ALARM_RINGTONE_URI, "content://media/alarm/1")
            .putExtra(Constants.EXTRA_ALARM_LABEL, label)
            .putExtra(Constants.EXTRA_SNOOZE_COUNT, snoozeCount)

    private fun notification(): Notification {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        return shadowOf(manager).getNotification(7)
    }

    private fun Notification.text() = extras.getCharSequence(Notification.EXTRA_TEXT).toString()

    @Test
    fun `start toca o som escolhido, vibra, notifica e reagenda`() {
        receiver.onReceive(context, startIntent())

        verify { sound.setRingtone("content://media/alarm/1") }
        verify(exactly = 1) { sound.playRingTone() }
        verify(exactly = 1) { sound.vibrateDevice() }
        assertEquals("Alarm : 08:05", notification().text())
        coVerify(timeout = 2000, exactly = 1) { rescheduleRepeatingAlarmUseCase(7L) }
    }

    @Test
    fun `start respeita som e vibracao desligados`() {
        receiver.onReceive(context, startIntent(sound = false, vibration = false))

        verify(exactly = 0) { sound.playRingTone() }
        verify(exactly = 0) { sound.vibrateDevice() }
    }

    @Test
    fun `notificacao mostra o rotulo do alarme`() {
        receiver.onReceive(context, startIntent(label = "Trabalho"))

        assertEquals("Trabalho : 08:05", notification().text())
    }

    @Test
    fun `notificacao perde o botao Snooze depois de 3 sonecas`() {
        receiver.onReceive(context, startIntent(snoozeCount = 2))
        assertEquals(listOf("Stop", "Snooze"), notification().actions.map { it.title })

        receiver.onReceive(context, startIntent(snoozeCount = 3))
        assertEquals(listOf("Stop"), notification().actions.map { it.title })
    }

    @Test
    fun `action desconhecida nao faz nada`() {
        receiver.onReceive(context, Intent("OUTRA_ACTION"))

        verify(exactly = 0) { sound.init() }
        coVerify(exactly = 0) { rescheduleRepeatingAlarmUseCase(any()) }
    }
}
