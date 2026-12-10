package com.keynova.keyboard
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.inputmethodservice.InputMethodService
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.view.Gravity
import android.view.View
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import java.util.Locale
class KeyNovaImeService : InputMethodService() {
 private var upper=false
 private var symbols=false
 private var hindi=false
 private var fontStyle="Normal"
 private var recognizer:SpeechRecognizer?=null
 private lateinit var board:LinearLayout
 private fun prefs()=getSharedPreferences("keynova_preferences",Context.MODE_PRIVATE)
 private fun readPrefs(){hindi=prefs().getString("language","English")=="हिन्दी";fontStyle=prefs().getString("font","Normal")?:"Normal"}
 override fun onCreateInputView():View {
  readPrefs()
  board=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(8),dp(8),dp(8),dp(10));background=rounded(0xFFEEF1F8.toInt(),20)}
  render();return board
 }
 override fun onStartInput(attribute:EditorInfo?,restarting:Boolean){super.onStartInput(attribute,restarting);readPrefs();symbols=false}
 override fun onDestroy(){recognizer?.destroy();recognizer=null;super.onDestroy()}
 private fun render(){
  board.removeAllViews()
  val toolbar=LinearLayout(this).apply{gravity=Gravity.CENTER;orientation=LinearLayout.HORIZONTAL}
  toolbar.addView(tool("😊","Emoji"){emoji()});toolbar.addView(tool("Aa","Font"){fontMenu(it)})
  toolbar.addView(tool("🎙","Voice"){voice()});toolbar.addView(tool("▤","Clipboard"){clipboard()})
  toolbar.addView(tool("⋮","More"){more(it)});board.addView(toolbar)
  val rows=when{symbols->listOf("1234567890","@#$%&-+()","*\\\"':;!?⌫");hindi->listOf("ौैाीूबदग","े्िुपयरत","⇧कसहनम⌫");else->listOf("qwertyuiop","asdfghjkl","⇧zxcvbnm⌫")}
  rows.forEach{row->val line=LinearLayout(this).apply{gravity=Gravity.CENTER;orientation=LinearLayout.HORIZONTAL}
   row.forEach{raw->val label=when{raw=='⌫'||raw=='⇧'->raw.toString();upper&&raw.isLetter()&&!hindi->raw.uppercaseChar().toString();else->raw.toString()}
    line.addView(key(label){when(raw){'⌫'->currentInputConnection?.deleteSurroundingText(1,0);'⇧'->{upper=!upper;render()};else->insert(label)}},weight(1f,47))
   };board.addView(line)
  }
  val bottom=LinearLayout(this).apply{gravity=Gravity.CENTER}
  bottom.addView(key(if(symbols)"ABC" else "?123"){symbols=!symbols;render()},weight(1f,48))
  bottom.addView(key(","){insert(",")},weight(.7f,48))
  bottom.addView(key(if(hindi)"हिन्दी" else "English"){insert(" ")},weight(3.7f,48))
  bottom.addView(key("."){insert(".")},weight(.7f,48))
  bottom.addView(key("↵"){val a=currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)?:EditorInfo.IME_ACTION_NONE;if(a!=EditorInfo.IME_ACTION_NONE)currentInputConnection?.performEditorAction(a) else insert("\\n")},weight(1f,48))
  board.addView(bottom)
 }
 private fun tool(icon:String,label:String,action:(View)->Unit)=TextView(this).apply{text="$icon\\n$label";textSize=11f;gravity=Gravity.CENTER;setTextColor(0xFF424B61.toInt());setPadding(dp(7),dp(4),dp(7),dp(8));setOnClickListener{action(it)}}
 private fun key(label:String,action:()->Unit)=Button(this).apply{
  text=label;textSize=if(label.length>2)11f else 18f;isAllCaps=false;setTextColor(0xFF283149.toInt())
  typeface=when(fontStyle){"Bold"->Typeface.DEFAULT_BOLD;"Italic"->Typeface.create(Typeface.DEFAULT,Typeface.ITALIC);"Medium"->Typeface.create("sans-serif-medium",Typeface.NORMAL);"Extra Bold"->Typeface.create("sans-serif-black",Typeface.NORMAL);else->Typeface.DEFAULT}
  background=rounded(0xFFFAFBFF.toInt(),10).apply{setStroke(dp(1),0xFFE2E6F0.toInt())};setPadding(0,0,0,0);setOnClickListener{action()}
 }
 private fun emoji(){
  val p=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(12),dp(12),dp(12),dp(12));background=rounded(0xFFFFFFFF.toInt(),16)}
  p.addView(TextView(this).apply{text="Emoji";textSize=18f;setTextColor(0xFF252D40.toInt())})
  listOf("😀 😃 😄 😁 😆 😅 😂 🙂 🙃 😉","😍 🥰 😘 😎 🤔 🥳 😭 ❤️","👍 👎 👏 🙏 🔥 ✨ 🎉 💯").forEach{r->p.addView(TextView(this).apply{text=r;textSize=23f;setPadding(0,dp(8),0,dp(8));setOnClickListener{insert(r.replace(" ",""))}})}
  showPanel(p)
 }
 private fun clipboard(){
  val clip=(getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).primaryClip
  val p=LinearLayout(this).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(14),dp(12),dp(14),dp(12));background=rounded(0xFFFFFFFF.toInt(),16)}
  p.addView(TextView(this).apply{text="Clipboard";textSize=18f;setTextColor(0xFF252D40.toInt())})
  if(clip==null||clip.itemCount==0)p.addView(TextView(this).apply{text="Your current clipboard item will appear here.";setPadding(0,dp(12),0,dp(12))})
  else for(i in 0 until minOf(clip.itemCount,5)){val value=clip.getItemAt(i).coerceToText(this)?.toString().orEmpty();p.addView(Button(this).apply{text=value.take(100);isAllCaps=false;setOnClickListener{insert(value)}})}
  showPanel(p)
 }
 private fun showPanel(view:View){val d=android.app.Dialog(this);d.setContentView(view);d.window?.setBackgroundDrawableResource(android.R.color.transparent);d.show();d.window?.setLayout((resources.displayMetrics.widthPixels*.94).toInt(),-2)}
 private fun fontMenu(anchor:View){PopupMenu(this,anchor).apply{listOf("Normal","Bold","Italic","Medium","Extra Bold").forEach{v->menu.add(v).setOnMenuItemClickListener{fontStyle=v;prefs().edit().putString("font",v).apply();render();true}};show()}}
 private fun more(anchor:View){PopupMenu(this,anchor).apply{
  menu.add(if(hindi)"Switch to English" else "Switch to Hindi").setOnMenuItemClickListener{hindi=!hindi;prefs().edit().putString("language",if(hindi)"हिन्दी" else "English").apply();upper=false;render();true}
  menu.add("Numbers & symbols").setOnMenuItemClickListener{symbols=!symbols;render();true}
  menu.add("Keyboard settings").setOnMenuItemClickListener{Toast.makeText(this@KeyNovaImeService,"Open KeyNova app to customize.",Toast.LENGTH_SHORT).show();true};show()
 }}
 private fun voice(){
  if(checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=android.content.pm.PackageManager.PERMISSION_GRANTED){Toast.makeText(this,"Allow microphone permission in KeyNova app.",Toast.LENGTH_LONG).show();return}
  if(!SpeechRecognizer.isRecognitionAvailable(this)){Toast.makeText(this,"Speech recognition is unavailable.",Toast.LENGTH_SHORT).show();return}
  try{
   if(recognizer==null)recognizer=SpeechRecognizer.createSpeechRecognizer(this)
   recognizer?.setRecognitionListener(object:RecognitionListener{
    override fun onReadyForSpeech(p:android.os.Bundle?){Toast.makeText(this@KeyNovaImeService,"Listening…",Toast.LENGTH_SHORT).show()}
    override fun onResults(b:android.os.Bundle?){val v=b?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull();if(!v.isNullOrBlank())insert(v)}
    override fun onError(e:Int){Toast.makeText(this@KeyNovaImeService,"Voice typing stopped. Try again.",Toast.LENGTH_SHORT).show()}
    override fun onBeginningOfSpeech(){};override fun onRmsChanged(v:Float){};override fun onBufferReceived(v:ByteArray?){};override fun onEndOfSpeech(){};override fun onPartialResults(v:android.os.Bundle?){};override fun onEvent(t:Int,b:android.os.Bundle?){}
   })
   val intent=Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply{putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);putExtra(RecognizerIntent.EXTRA_LANGUAGE,if(hindi)"hi-IN" else Locale.getDefault().toLanguageTag())}
   recognizer?.startListening(intent)
  }catch(e:Exception){Toast.makeText(this,"Could not start voice typing.",Toast.LENGTH_SHORT).show()}
 }
 private fun insert(v:String){currentInputConnection?.commitText(v,1)}
 private fun weight(w:Float,h:Int)=LinearLayout.LayoutParams(0,dp(h),w).apply{setMargins(dp(2),dp(3),dp(2),dp(3))}
 private fun rounded(c:Int,r:Int)=GradientDrawable().apply{setColor(c);cornerRadius=dp(r).toFloat()}
 private fun dp(v:Int)=(v*resources.displayMetrics.density).toInt()
}