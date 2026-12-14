package davi.android.alarmapp.domain.vibration

import android.app.Application
import android.media.Ringtone
import android.media.RingtoneManager
import davi.android.alarmapp.core.Constants
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class ManagerVibrationAndSoundTest {

    private val defaultRingtone = mockk<Ringtone>()
    private lateinit var manager: ManagerVibrationAndSound

    @Before
    fun setUp() {
        mockkStatic(RingtoneManager::class)
        manager = ManagerVibrationAndSound(RuntimeEnvironment.getApplication())
        manager.taskRingtone = defaultRingtone
    }

    @After
    fun tearDown() = unmockkStatic(RingtoneManager::class)

    @Test
    fun `setRingtone usa o toque escolhido`() {
        val chosen = mockk<Ringtone>()
        every { RingtoneManager.getRingtone(any(), any()) } returns chosen

        manager.setRingtone("content://media/alarm/1")

        assertSame(chosen, manager.taskRingtone)
    }

    @Test
    fun `setRingtone mantem o padrao quando o toque nao existe mais`() {
        every { RingtoneManager.getRingtone(any(), any()) } returns null

        manager.setRingtone("content://media/alarm/1")

        assertSame(defaultRingtone, manager.taskRingtone)
    }

    @Test
    fun `setRingtone mantem o padrao quando nenhum toque foi salvo`() {
        manager.setRingtone("")

        assertSame(defaultRingtone, manager.taskRingtone)
    }

    @Test
    fun `setRingtone nao toca nada quando o toque e silencioso`() {
        manager.setRingtone(Constants.SILENT_RINGTONE)

        assertNull(manager.taskRingtone)
    }
}
