package davi.android.alarmapp.receivers

import android.app.Application
import android.content.Intent
import android.os.PowerManager
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.usecase.RescheduleRepeatingAlarmUseCase
import davi.android.alarmapp.service.AlarmService
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
import org.robolectric.shadows.ShadowPowerManager

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class AlarmReceiverTest {

    private val context = RuntimeEnvironment.getApplication()
    private val rescheduleRepeatingAlarmUseCase = mockk<RescheduleRepeatingAlarmUseCase>(relaxed = true)
    private lateinit var receiver: AlarmReceiver

    @Before
    fun setUp() {
        startKoin {
            modules(module {
                single { rescheduleRepeatingAlarmUseCase }
            })
        }
        receiver = spyk(AlarmReceiver())
        every { receiver.goAsync() } returns mockk(relaxed = true)
    }

    @After
    fun tearDown() = stopKoin()

    @Test
    fun `start toca pelo servico e reagenda`() {
        receiver.onReceive(
            context,
            Intent(Constants.NOTIFICATION_INTENT_ACTION_START_ALARM).putExtra(Constants.ALARM_ID_EXTRA, 7L)
        )

        coVerify(timeout = 2000, exactly = 1) { rescheduleRepeatingAlarmUseCase(7L) }
        val started = shadowOf(context).nextStartedService
        assertEquals(AlarmService::class.java.name, started.component?.className)
        assertEquals(7L, started.getLongExtra(Constants.ALARM_ID_EXTRA, -1))
    }

    @Test
    fun `com a tela apagada acende antes de tocar`() {
        shadowOf(context.getSystemService(PowerManager::class.java)).turnScreenOn(false)

        receiver.onReceive(
            context,
            Intent(Constants.NOTIFICATION_INTENT_ACTION_START_ALARM).putExtra(Constants.ALARM_ID_EXTRA, 7L)
        )
        Thread.sleep(300)

        assertNotNull(ShadowPowerManager.getLatestWakeLock())
        assertNull(shadowOf(context).nextStartedService)
        coVerify(timeout = 3000, exactly = 1) { rescheduleRepeatingAlarmUseCase(7L) }
        assertEquals(AlarmService::class.java.name, shadowOf(context).nextStartedService.component?.className)
    }

    @Test
    fun `action desconhecida nao faz nada`() {
        receiver.onReceive(context, Intent("OUTRA_ACTION"))

        assertNull(shadowOf(context).nextStartedService)
        coVerify(exactly = 0) { rescheduleRepeatingAlarmUseCase(any()) }
    }
}
