package com.keynova.keyboard
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import com.facebook.react.bridge.Arguments
import com.facebook.react.bridge.Promise
import com.facebook.react.bridge.ReactApplicationContext
import com.facebook.react.bridge.ReactContextBaseJavaModule
import com.facebook.react.bridge.ReactMethod
class KeyNovaSettingsModule(private val ctx: ReactApplicationContext) : ReactContextBaseJavaModule(ctx) {
 override fun getName() = "KeyNovaSettings"
 @ReactMethod fun openInputMethodSettings() {
  ctx.startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
 }
 @ReactMethod fun showInputMethodPicker() {
  val manager = ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
  currentActivity?.runOnUiThread { manager.showInputMethodPicker() }
 }
 @ReactMethod fun getStatus(promise: Promise) {
  try {
   val enabled = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_INPUT_METHODS).orEmpty()
   val selected = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.DEFAULT_INPUT_METHOD).orEmpty()
   val map = Arguments.createMap()
   map.putBoolean("enabled", enabled.contains(ctx.packageName))
   map.putBoolean("selected", selected.contains(ctx.packageName))
   map.putBoolean("microphone", ctx.checkSelfPermission(android.Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED)
   promise.resolve(map)
  } catch (e: Exception) { promise.reject("STATUS_ERROR", e) }
 }
 @ReactMethod fun setPreference(key: String, value: String) {
  ctx.getSharedPreferences("keynova_preferences", Context.MODE_PRIVATE).edit().putString(key, value).apply()
 }
}