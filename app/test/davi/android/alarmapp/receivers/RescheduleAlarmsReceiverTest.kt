package davi.android.alarmapp.receivers

import android.app.Application
import android.content.Intent
import davi.android.alarmapp.domain.usecase.RescheduleAlarmsUseCase
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.spyk
import io.mockk.verify
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class RescheduleAlarmsReceiverTest {

    private val context = RuntimeEnvironment.getApplication()
    private val rescheduleAlarmsUseCase = mockk<RescheduleAlarmsUseCase>(relaxed = true)
    private lateinit var receiver: RescheduleAlarmsReceiver

    @Before
    fun setUp() {
        startKoin { modules(module { single { rescheduleAlarmsUseCase } }) }
        receiver = spyk(RescheduleAlarmsReceiver())
        every { receiver.goAsync() } returns mockk(relaxed = true)
    }

    @After
    fun tearDown() = stopKoin()

    @Test
    fun `reagenda apos reiniciar e apos atualizar o app`() {
        receiver.onReceive(context, Intent(Intent.ACTION_BOOT_COMPLETED))
        receiver.onReceive(context, Intent(Intent.ACTION_MY_PACKAGE_REPLACED))

        coVerify(timeout = 2000, exactly = 2) { rescheduleAlarmsUseCase() }
    }

    @Test
    fun `ignora outras actions`() {
        receiver.onReceive(context, Intent("OUTRA_ACTION"))

        verify(exactly = 0) { receiver.goAsync() }
    }
}
