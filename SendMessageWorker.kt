package com.micky.messagescheduler
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.delay
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.concurrent.ThreadLocalRandom

class SendMessageWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {
  override suspend fun doWork(): Result {
    val phone = inputData.getString("phone") ?: return Result.failure()
    val lang = inputData.getString("lang") ?: "EN"
    val type = inputData.getString("type") ?: "MORNING"
    val freqDays = inputData.getInt("freqDays", 1)
    val windowStartHour = inputData.getInt("windowStartHour", 7)
    val message = randomMessage(Language.valueOf(lang), MsgType.valueOf(type))
    val jitterMs = ThreadLocalRandom.current().nextLong(0, 20 * 60 * 1000L)
    delay(jitterMs)
    openWhatsApp(applicationContext, phone, message)
    MessageScheduler.schedule(applicationContext, ContactSchedule(phone,
      Language.valueOf(lang), MsgType.valueOf(type), freqDays, windowStartHour, windowStartHour+1))
    return Result.success()
  }
  private fun openWhatsApp(context: Context, phone: String, text: String) {
    val encoded = URLEncoder.encode(text, StandardCharsets.UTF_8.toString())
    val uri = Uri.parse("https://wa.me/$phone?text=$encoded")
    val intent = Intent(Intent.ACTION_VIEW, uri).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    context.startActivity(intent)
  }
  private fun randomMessage(lang: Language, type: MsgType): String {
    val options = when (lang) {
      Language.EN -> when (type) { MsgType.MORNING->enMorning; MsgType.NIGHT->enNight; MsgType.MISSYOU->enMiss }
      Language.AR -> when (type) { MsgType.MORNING->arMorning; MsgType.NIGHT->arNight; MsgType.MISSYOU->arMiss }
      Language.FR -> when (type) { MsgType.MORNING->frMorning; MsgType.NIGHT->frNight; MsgType.MISSYOU->frMiss }
    }
    return options[ThreadLocalRandom.current().nextInt(options.size)]
  }
  private val enMorning = arrayOf("Good morning! Wishing you a calm, happy day ☀️","Morning! Hope today treats you kindly.","Rise and shine—thinking of you this morning.","New day, new smiles. Good morning!","Sending a warm good morning to you.","Good morning—may your coffee be strong and your meetings short!","Hello sunshine! Have a lovely morning.","A fresh start: good morning!","Good morning—rooting for you today.","Good morning! You’ve got this.")
  private val enNight = arrayOf("Good night—rest well 🌙","Sleep tight—see you in my thoughts.","Wishing you a peaceful night.","Time to recharge—good night!","Good night—sweet dreams.","Lights out, heart full. Good night.","Drift off easy—good night.","Nighty night—hope you sleep deep.","Good night—tomorrow’s a new chance.","Rest easy—good night.")
  private val enMiss = arrayOf("Hello—just wanted to say I miss you.","Thinking of you—miss you.","Miss you more than I can say.","You’ve been on my mind—miss you.","Miss you—hope we catch up soon.","Just a note to say I miss you.","Miss you—sending a hug.","Wish you were here—miss you.","Missing your smile today.","Miss you—hope your day’s going well.")
  private val arMorning = arrayOf("صباح الخير! يوم هادئ وجميل يا رب ☀️","صباح النور، أتمنى لك يوماً لطيفاً.","صباحك سعادة وراحة بال.","نهار جديد وبداية حلوة، صباحك خير.","صباح الورد والابتسامة.","صباحك قهوة لذيذة ومهام سهلة!","صباح النور يا أحلى صباح.","صباح التفاؤل والطاقة الإيجابية.","صباح جميل مثلك.","صباح الخير—موفق اليوم.")
  private val arNight = arrayOf("تصبح على خير 🌙","ليلة هادئة ونوم عميق.","أحلام سعيدة، تصبح على خير.","ريح بالك، تصبح على خير.","ليلة سعيدة وراحة بال.","نوم الهنا، تصبح على خير.","أتمنى لك نوماً هادئاً.","تصبح على خير—بكرة أجمل.","ليلة طيبة يا غالي.","مساء الخير—تصبح على خير.")
  private val arMiss = arrayOf("اشتقتلك، حبيت أطمن عليك.","على بالي طول اليوم—مشتاق لك.","اشتقتلك كثير.","أتمنى أشوفك قريب—مشتاق.","مشتاق لسماع صوتك.","مجرد رسالة صغيرة—اشتقت لك.","اشتقت لك—إن شاء الله نجتمع قريب.","تعبير بسيط—أنا مشتاق لك.","اليوم على بالك كتير—مشتاق.","اشتقتلك—أتمنى يومك جميل.")
  private val frMorning = arrayOf("Bonjour ! Que ta journée soit douce ☀️","Coucou, bon matin—prends soin de toi.","Un nouveau jour, plein d’élan. Bonjour !","Réveille-toi avec le sourire—bonne matinée.","Bonjour—je pense à toi.","Café fort et journée légère—bonjour !","Bonjour, que tout se passe bien aujourd’hui.","Un bon matin pour commencer en beauté.","Bonjour—tu vas y arriver.","Belle matinée à toi.")
  private val frNight = arrayOf("Bonne nuit—dors bien 🌙","Fais de beaux rêves—bonne nuit.","Que ta nuit soit paisible.","Repos mérité—bonne nuit !","Bonne nuit—à demain.","Ferme les yeux, le cœur léger—bonne nuit.","Sommeil profond—bonne nuit.","Bonne nuit—demain est un nouveau départ.","Dors tranquille—bonne nuit.","Bonne nuit—je pense à toi.")
  private val frMiss = arrayOf("Coucou—tu me manques.","Tu es dans mes pensées—tu me manques.","Tu me manques beaucoup.","Hâte de te voir—tu me manques.","Juste un mot—tu me manques.","Tu me manques—on s’appelle bientôt ?","Ton sourire me manque aujourd’hui.","Tu me manques—j’espère que tout va bien.","Besoin de toi ici—tu me manques.","Tu me manques, tout simplement.")
}
