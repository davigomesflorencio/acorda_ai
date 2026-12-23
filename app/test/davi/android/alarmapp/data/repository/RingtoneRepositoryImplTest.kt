package davi.android.alarmapp.data.repository

import android.app.Application
import android.database.MatrixCursor
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import davi.android.alarmapp.domain.model.AlarmRingtone
import davi.android.alarmapp.spyApplication
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import io.mockk.unmockkStatic
import io.mockk.verify
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class RingtoneRepositoryImplTest {

    private val context = spyApplication()
    private val defaultUri = Uri.parse("content://settings/system/alarm_alert")
    private val alarmUri1 = Uri.parse("content://media/internal/audio/media/1")
    private val alarmUri2 = Uri.parse("content://media/internal/audio/media/2")

    @Before
    fun setUp() {
        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        mockkStatic(RingtoneManager::class)
    }

    @After
    fun tearDown() {
        unmockkStatic(RingtoneManager::class)
    }

    @Test
    fun `getAlarmRingtones retorna padrao, silencioso e lista de toques do sistema`() {
        every { RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) } returns defaultUri
        val defaultRingtone = mockk<Ringtone> { every { getTitle(context) } returns "Default (Oxygen)" }
        every { RingtoneManager.getRingtone(context, defaultUri) } returns defaultRingtone

        val cursor = MatrixCursor(arrayOf("_id", "title", "uri")).apply {
            addRow(arrayOf<Any>(1L, "Oxygen", alarmUri1.toString()))
            addRow(arrayOf<Any>(2L, "Helium", alarmUri2.toString()))
        }
        val ringtoneManager = mockk<RingtoneManager>(relaxed = true) {
            every { this@mockk.cursor } returns cursor
            every { getRingtoneUri(0) } returns alarmUri1
            every { getRingtoneUri(1) } returns alarmUri2
        }

        val repository = RingtoneRepositoryImpl(context) { ringtoneManager }
        val result = repository.getAlarmRingtones()

        assertEquals(
            listOf(
                AlarmRingtone(title = "Default (Oxygen)", uri = defaultUri.toString(), isDefault = true),
                AlarmRingtone(title = "Silent", uri = null),
                AlarmRingtone(title = "Oxygen", uri = alarmUri1.toString()),
                AlarmRingtone(title = "Helium", uri = alarmUri2.toString())
            ),
            result
        )
        verify { ringtoneManager.setType(RingtoneManager.TYPE_ALARM) }
    }

    @Test
    fun `getAlarmRingtones mantem padrao e silencioso quando consulta ao sistema falha`() {
        every { RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) } returns defaultUri
        every { RingtoneManager.getRingtone(context, defaultUri) } returns null
        val ringtoneManager = mockk<RingtoneManager>(relaxed = true) {
            every { cursor } throws SecurityException("denied")
        }

        val repository = RingtoneRepositoryImpl(context) { ringtoneManager }
        val result = repository.getAlarmRingtones()

        assertEquals(
            listOf(
                AlarmRingtone(title = "Default alarm sound", uri = defaultUri.toString(), isDefault = true),
                AlarmRingtone(title = "Silent", uri = null)
            ),
            result
        )
    }

    @Test
    fun `getAlarmRingtones omite padrao quando dispositivo nao tem toque padrao`() {
        every { RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) } returns null
        val ringtoneManager = mockk<RingtoneManager>(relaxed = true) {
            every { cursor } returns null
        }

        val repository = RingtoneRepositoryImpl(context) { ringtoneManager }
        val result = repository.getAlarmRingtones()

        assertEquals(listOf(AlarmRingtone(title = "Silent", uri = null)), result)
    }
}
