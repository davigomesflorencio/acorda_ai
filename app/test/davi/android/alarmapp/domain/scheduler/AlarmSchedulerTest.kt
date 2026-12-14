package davi.android.alarmapp.domain.scheduler

import android.app.AlarmManager
import android.app.Application
import android.content.Context
import davi.android.alarmapp.core.Constants
import davi.android.alarmapp.domain.model.Alarm
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33], application = Application::class)
class AlarmSchedulerTest {

    private lateinit var alarmManager: AlarmManager
    private lateinit var scheduler: AlarmScheduler

    private val oneTimeAlarm = Alarm(
        dbId = 1L, vibration = false, repeatDays = "", min = 30, hour = 8,
        disabled = true, soundActive = true, snoozeActive = false
    )

    @Before
    fun setUp() {
        val context = RuntimeEnvironment.getApplication()
        alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        scheduler = AlarmScheduler(context)
    }

    private fun scheduledTimes(): List<Calendar> = shadowOf(alarmManager).scheduledAlarms
        .map { Calendar.getInstance().apply { timeInMillis = it.triggerAtTime } }

    private fun scheduledDays(): Set<Int> = scheduledTimes().map { it.get(Calendar.DAY_OF_WEEK) }.toSet()

    @Test
    fun `schedule agenda um disparo futuro para cada dia da semana`() {
        scheduler.schedule(oneTimeAlarm.copy(repeatDays = "MON,TUE,WED,THU,FRI,SAT,SUN"))

        val times = scheduledTimes()
        assertEquals(7, times.size)
        assertEquals((Calendar.SUNDAY..Calendar.SATURDAY).toSet(), scheduledDays())
        times.forEach {
            assertEquals(8, it.get(Calendar.HOUR_OF_DAY))
            assertEquals(30, it.get(Calendar.MINUTE))
            assertTrue(it.after(Calendar.getInstance()))
        }
    }

    @Test
    fun `schedule de alarme repetido nao sobrescreve outros alarmes`() {
        // Com dbId + dayOfWeek, todos estes usariam o request code 3
        scheduler.schedule(oneTimeAlarm.copy(dbId = 3L))
        scheduler.schedule(oneTimeAlarm.copy(dbId = 1L, repeatDays = "MON"))
        scheduler.schedule(oneTimeAlarm.copy(dbId = 2L, repeatDays = "SUN"))

        assertEquals(3, scheduledTimes().size)
    }

    @Test
    fun `schedule apos editar remove os dias desmarcados`() {
        scheduler.schedule(oneTimeAlarm.copy(repeatDays = "MON,THU"))
        scheduler.schedule(oneTimeAlarm.copy(repeatDays = "THU"))

        assertEquals(1, scheduledTimes().size)
        assertEquals(setOf(Calendar.THURSDAY), scheduledDays())
    }

    @Test
    fun `cancel remove so os disparos do proprio alarme`() {
        val repeating = oneTimeAlarm.copy(repeatDays = "MON,THU")
        scheduler.schedule(repeating)
        scheduler.schedule(oneTimeAlarm.copy(dbId = 3L))

        scheduler.cancel(repeating)

        assertEquals(1, scheduledTimes().size)
    }

    @Test
    fun `snooze agenda para 5 minutos depois sem afetar os outros disparos`() {
        scheduler.schedule(oneTimeAlarm.copy(repeatDays = "MON,THU"))
        val before = System.currentTimeMillis()

        scheduler.snooze(oneTimeAlarm, 1)

        val delays = scheduledTimes().map { it.timeInMillis - before }
        assertEquals(3, delays.size)
        assertTrue(delays.any { it in 300_000L..310_000L })
    }

    @Test
    fun `cancel remove a soneca pendente`() {
        scheduler.snooze(oneTimeAlarm, 1)

        scheduler.cancel(oneTimeAlarm)

        assertEquals(0, scheduledTimes().size)
    }

    @Test
    fun `schedule e snooze enviam o toque e o rotulo do alarme`() {
        val alarm = oneTimeAlarm.copy(name = "Trabalho", ringtone = "content://media/alarm/1")
        scheduler.schedule(alarm)
        scheduler.snooze(alarm, 1)

        val intents = shadowOf(alarmManager).scheduledAlarms.map { shadowOf(it.operation).savedIntent }
        assertEquals(2, intents.size)
        intents.forEach {
            assertEquals("content://media/alarm/1", it.getStringExtra(Constants.EXTRA_ALARM_RINGTONE_URI))
            assertEquals("Trabalho", it.getStringExtra(Constants.EXTRA_ALARM_LABEL))
        }
    }

    @Test
    fun `schedule sem repeticao agenda uma vez nas proximas 24 horas`() {
        // Uma hora atras cai amanha; uma hora a frente e o proximo horario
        listOf(-1, 1).forEachIndexed { index, offset ->
            val target = Calendar.getInstance().apply { add(Calendar.HOUR_OF_DAY, offset) }
            scheduler.schedule(
                oneTimeAlarm.copy(dbId = index + 1L, hour = target.get(Calendar.HOUR_OF_DAY), min = target.get(Calendar.MINUTE))
            )
        }

        val now = Calendar.getInstance()
        val tomorrow = Calendar.getInstance().apply { add(Calendar.DATE, 1) }
        val times = scheduledTimes()
        assertEquals(2, times.size)
        times.forEach { assertTrue(it.after(now) && it.before(tomorrow)) }
    }

    @Test
    fun `schedule ignora dia desconhecido e aceita os nomes em portugues`() {
        scheduler.schedule(oneTimeAlarm.copy(repeatDays = "SEG,XYZ,"))

        assertEquals(setOf(Calendar.MONDAY), scheduledDays())
    }
}
