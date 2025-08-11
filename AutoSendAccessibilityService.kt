package com.micky.messagescheduler
import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class AutoSendAccessibilityService : AccessibilityService() {
  private val waPackages = setOf("com.whatsapp", "com.whatsapp.w4b")
  override fun onServiceConnected() {
    serviceInfo = serviceInfo.apply {
      eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED or AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED
      feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
      packageNames = waPackages.toTypedArray()
    }
  }
  override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    if (event?.packageName == null || event.packageName !in waPackages) return
    val root = rootInActiveWindow ?: return
    val hasText = find(root,
      ids=listOf("com.whatsapp:id/entry","com.whatsapp.w4b:id/entry","com.whatsapp:id/mention_input","com.whatsapp.w4b:id/mention_input"),
      texts=listOf()
    ).any { it.text?.isNotEmpty()==true || it.contentDescription?.isNotEmpty()==true }
    if (!hasText) return
    val sendNodes = find(root,
      ids=listOf("com.whatsapp:id/send","com.whatsapp.w4b:id/send","com.whatsapp:id/send_button","com.whatsapp.w4b:id/send_button"),
      texts=listOf("Send","إرسال","Envoyer")
    )
    for (n in sendNodes) {
      if (n.isClickable && n.isEnabled) { n.performAction(AccessibilityNodeInfo.ACTION_CLICK); return }
      var p = n.parent
      repeat(3) {
        if (p?.isClickable==true && p.isEnabled) { p.performAction(AccessibilityNodeInfo.ACTION_CLICK); return }
        p = p?.parent
      }
    }
  }
  override fun onInterrupt() {}
  private fun find(root: AccessibilityNodeInfo, ids: List<String>, texts: List<String>): List<AccessibilityNodeInfo> {
    val out = mutableListOf<AccessibilityNodeInfo>()
    ids.forEach { id -> runCatching { root.findAccessibilityNodeInfosByViewId(id) }.getOrNull()?.let { out.addAll(it) } }
    texts.forEach { t -> runCatching { root.findAccessibilityNodeInfosByText(t) }.getOrNull()?.let { out.addAll(it) } }
    return out
  }
}
