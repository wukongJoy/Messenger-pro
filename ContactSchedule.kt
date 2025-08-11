package com.micky.messagescheduler
data class ContactSchedule(
  val phone: String,
  val language: Language,
  val type: MsgType,
  val frequencyDays: Int,
  val windowStartHour: Int,
  val windowEndHour: Int
)
enum class Language { EN, AR, FR }
enum class MsgType { MORNING, NIGHT, MISSYOU }
