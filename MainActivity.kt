package com.micky.messagescheduler
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)

    val etPhone: EditText = findViewById(R.id.etPhone)
    val spLanguage: Spinner = findViewById(R.id.spLanguage)
    val spMessageType: Spinner = findViewById(R.id.spMessageType)
    val spFrequency: Spinner = findViewById(R.id.spFrequency)
    val spWindow: Spinner = findViewById(R.id.spWindow)
    val btnSchedule: Button = findViewById(R.id.btnSchedule)

    spLanguage.adapter = ArrayAdapter.createFromResource(this, R.array.langs, android.R.layout.simple_spinner_dropdown_item)
    spMessageType.adapter = ArrayAdapter.createFromResource(this, R.array.types, android.R.layout.simple_spinner_dropdown_item)
    spFrequency.adapter = ArrayAdapter.createFromResource(this, R.array.freq, android.R.layout.simple_spinner_dropdown_item)
    spWindow.adapter = ArrayAdapter.createFromResource(this, R.array.windows, android.R.layout.simple_spinner_dropdown_item)

    btnSchedule.setOnClickListener {
      val phone = etPhone.text.toString().trim()
      if (phone.isEmpty()) { Toast.makeText(this, "Enter phone number in international format (no +)", Toast.LENGTH_SHORT).show(); return@setOnClickListener }
      val lang = when (spLanguage.selectedItemPosition) { 0->Language.EN; 1->Language.AR; else->Language.FR }
      val type = when (spMessageType.selectedItemPosition) { 0->MsgType.MORNING; 1->MsgType.NIGHT; else->MsgType.MISSYOU }
      val freqDays = when (spFrequency.selectedItemPosition) { 0->1; 1->2; 2->3; else->7 }
      val windowStr = spWindow.selectedItem.toString() // "07:00-08:00"
      val startHour = windowStr.substring(0,2).toInt()
      val cs = ContactSchedule(phone, lang, type, freqDays, startHour, startHour+1)
      MessageScheduler.schedule(this, cs)
      Toast.makeText(this, "Scheduled ✔︎", Toast.LENGTH_SHORT).show()
    }
  }
}
