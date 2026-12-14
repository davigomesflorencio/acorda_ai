package davi.android.alarmapp.domain.vibration

import android.app.Application
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import davi.android.alarmapp.core.Constants
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import io.mockk.verifyOrder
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
        // Runs the static initializer first, otherwise MockK records it as a call
        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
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

    @Test
    fun `playRingTone toca como alarme`() {
        val ringtone = mockk<Ringtone>(relaxed = true)
        manager.taskRingtone = ringtone

        manager.playRingTone()

        verifyOrder {
            ringtone.audioAttributes = match { it.usage == AudioAttributes.USAGE_ALARM }
            ringtone.play()
        }
    }

    @Test
    fun `stopRingTone so para o toque que esta tocando`() {
        val ringtone = mockk<Ringtone>(relaxed = true)
        manager.taskRingtone = ringtone

        every { ringtone.isPlaying } returns false
        manager.stopRingTone()
        verify(exactly = 0) { ringtone.stop() }

        every { ringtone.isPlaying } returns true
        manager.stopRingTone()
        verify(exactly = 1) { ringtone.stop() }
    }

    @Test
    fun `vibrateDevice so vibra quando o relogio tem vibrador`() {
        val vibrator = mockk<Vibrator>(relaxed = true)
        manager.vibrator = vibrator

        every { vibrator.hasVibrator() } returns false
        manager.vibrateDevice()
        verify(exactly = 0) { vibrator.vibrate(any<VibrationEffect>(), any<VibrationAttributes>()) }

        every { vibrator.hasVibrator() } returns true
        manager.vibrateDevice()
        verify(exactly = 1) {
            vibrator.vibrate(any<VibrationEffect>(), match<VibrationAttributes> { it.usage == VibrationAttributes.USAGE_ALARM })
        }
    }
}
