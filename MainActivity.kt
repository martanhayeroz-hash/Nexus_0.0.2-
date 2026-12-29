package com.nexus.deviceinfo
import android.app.ActivityManager
import android.content.Context
import android.os.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

class MainActivity: ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { Nexus(this) } }
}
data class Info(val name:String,val value:String,val percent:Int?=null)
@Composable fun Nexus(ctx:Context) {
 var dark by remember { mutableStateOf(true) }
 var english by remember { mutableStateOf(false) }
 val am=ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
 val mi=ActivityManager.MemoryInfo(); am.getMemoryInfo(mi)
 val ramPct=if(mi.totalMem>0)(((mi.totalMem-mi.availMem)*100/mi.totalMem).toInt()) else 0
 val fs=StatFs(Environment.getDataDirectory().path)
 val total=fs.totalBytes/1073741824; val free=fs.availableBytes/1073741824
 val batt=(ctx.getSystemService(Context.BATTERY_SERVICE) as BatteryManager).getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY).coerceIn(0,100)
 val data=listOf(
  Info("CPU",if(Build.VERSION.SDK_INT>=31) Build.SOC_MODEL else Build.HARDWARE),
  Info("GPU",if(english) "Vendor-specific; may be unavailable" else "اطلاعات دقیق وابسته به سازنده"),
  Info("RAM","${mi.totalMem/1048576} MB total • ${mi.availMem/1048576} MB free",ramPct),
  Info(if(english)"Storage" else "حافظه داخلی","$free GB free / $total GB",if(total>0)(((total-free)*100/total).toInt()) else 0),
  Info(if(english)"Battery" else "باتری","$batt%",batt),
  Info(if(english)"Display" else "نمایشگر","${ctx.resources.displayMetrics.widthPixels} × ${ctx.resources.displayMetrics.heightPixels}"),
  Info(if(english)"Android" else "اندروید",Build.VERSION.RELEASE+" • "+Build.MODEL)
 )
 MaterialTheme(colorScheme=if(dark) darkColorScheme() else lightColorScheme()) {
  Scaffold { pad -> LazyColumn(Modifier.fillMaxSize().padding(pad).padding(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
   item { Row(horizontalArrangement=Arrangement.SpaceBetween,modifier=Modifier.fillMaxWidth()) { Text("NEXUS 0.0.2 ALPHA",style=MaterialTheme.typography.titleLarge); Row { TextButton(onClick={english=!english}){Text(if(english)"فا" else "EN")}; TextButton(onClick={dark=!dark}){Text(if(dark)"☀" else "☾")} } } }
   items(data) { d -> var open by remember { mutableStateOf(false) }; Card(Modifier.fillMaxWidth()) { Column(Modifier.padding(16.dp)) { Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text(d.name,style=MaterialTheme.typography.titleMedium); d.percent?.let { CircularProgressIndicator(progress={it/100f},modifier=Modifier.size(42.dp)) } }; Text(d.value); TextButton(onClick={open=!open}){Text(if(open)"Close" else "Details")}; if(open) Text(d.value) } } }
   item { Text(if(english)"GAME MODE" else "گیم مود",style=MaterialTheme.typography.titleLarge); Text(if(english)"Monitoring only. Android does not allow ordinary apps to overclock CPU/GPU or guarantee FPS gains." else "پایش اطلاعات و راهنمای بازی؛ برنامه عادی نمی‌تواند CPU/GPU را اورکلاک کند یا افزایش FPS را تضمین کند.") }
   item { Text(if(english)"PREMIUM & TOKENS" else "پریمیوم و توکن",style=MaterialTheme.typography.titleLarge); Text("200 = 1 month • 400 = 4 months • 800 = 8 months"); Text(if(english)"Invite 3 verified users to earn 400 tokens. Firebase backend is required for real accounts, chat and secure rewards." else "دعوت ۳ کاربر تأییدشده = ۴۰۰ توکن. برای حساب واقعی، چت و پاداش امن، اتصال Firebase لازم است.") }
   item { Text(if(english)"Text-only chat: planned; Firebase setup required." else "چت متنی: مرحله بعدی اتصال Firebase لازم دارد.") }
  } }
 }
}
