package com.focusguard.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.compose.ui.platform.LocalContext
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val raw = assets.open("tasks.json").bufferedReader().use { it.readText() }
        val tasks = JSONArray(raw)
        val list = (0 until tasks.length()).map { i ->
            val o = tasks.getJSONObject(i)
            Mission(o.getString("category"), o.getString("title"), o.getInt("minutes"),
                o.getString("level"), o.getString("objective"), o.getString("url"))
        }
        setContent { FocusGuardApp(list) }
    }
}

data class Mission(val category:String,val title:String,val minutes:Int,val level:String,val objective:String,val url:String)

private val bg = Color(0xFF090D18)
private val panel = Color(0xFF151D2E)
private val mint = Color(0xFF74F0C0)
private val violet = Color(0xFF9B8CFF)
private val muted = Color(0xFF9AA8BD)

@Composable fun FocusGuardApp(tasks: List<Mission>) {
    val context = LocalContext.current
    var tab by remember { mutableStateOf("Home") }
    var category by remember { mutableStateOf("All") }
    var selected by remember { mutableStateOf<Mission?>(null) }
    val prefs = remember { context.getSharedPreferences("focusguard_local", android.content.Context.MODE_PRIVATE) }
    var completed by remember { mutableStateOf(prefs.getStringSet("completed", emptySet())?.toSet() ?: emptySet()) }
    var saved by remember { mutableStateOf(prefs.getStringSet("saved", emptySet())?.toSet() ?: emptySet()) }
    fun updateCompleted(value: Set<String>) { completed = value; prefs.edit().putStringSet("completed", value.toSet()).apply() }
    fun updateSaved(value: Set<String>) { saved = value; prefs.edit().putStringSet("saved", value.toSet()).apply() }
    var search by remember { mutableStateOf("") }
    val categories = listOf("All","Python","Web","Git & Linux","SQL","Computer Science","Cybersecurity","Projects","Career & Freelancing","Productivity","UI/UX Design","AI Fundamentals","Communication")
    MaterialTheme(colorScheme = darkColorScheme(primary=mint, secondary=violet, background=bg, surface=panel)) {
        Surface(Modifier.fillMaxSize(), color=bg) {
            Column(Modifier.fillMaxSize().padding(horizontal=18.dp)) {
                Spacer(Modifier.height(18.dp))
                Row(verticalAlignment=Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("FOCUSGUARD", color=mint, fontSize=12.sp, fontWeight=FontWeight.Bold, letterSpacing=2.sp)
                        Text("Own your attention.", color=Color.White, fontSize=25.sp, fontWeight=FontWeight.ExtraBold)
                    }
                    Box(Modifier.size(44.dp).background(Brush.linearGradient(listOf(mint,violet)), RoundedCornerShape(15.dp)), contentAlignment=Alignment.Center) {
                        Icon(Icons.Default.Shield, null, tint=bg)
                    }
                }
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
                    StatCard("MISSIONS", "${tasks.size}", Modifier.weight(1f))
                    StatCard("COMPLETED", "${completed.size}", Modifier.weight(1f))
                    StatCard("SAVED", "${saved.size}", Modifier.weight(1f))
                }
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    listOf("Home","Library","Guard").forEach { label ->
                        val active = tab==label
                        Surface(onClick={tab=label}, color=if(active) mint.copy(alpha=.16f) else panel, shape=RoundedCornerShape(14.dp)) {
                            Text(label, Modifier.padding(horizontal=17.dp, vertical=11.dp), color=if(active) mint else muted, fontWeight=FontWeight.SemiBold)
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                when(tab) {
                    "Home" -> {
                        Text("YOUR NEXT MOVE", color=muted, fontSize=11.sp, fontWeight=FontWeight.Bold, letterSpacing=1.6.sp)
                        Spacer(Modifier.height(8.dp))
                        val next = tasks.firstOrNull { it.title !in completed } ?: tasks.first()
                        MissionCard(next, onOpen={selected=next}, onSave={updateSaved(if(next.title in saved) saved-next.title else saved+next.title)}, isSaved=next.title in saved)
                        Spacer(Modifier.height(14.dp))
                        Text("A tiny session beats another scroll.", color=Color.White, fontSize=15.sp, fontWeight=FontWeight.SemiBold)
                        Text("JEE & Boards stay the priority. Tech missions are optional and short until exams.", color=muted, fontSize=12.sp)
                        Spacer(Modifier.height(12.dp))
                        Button(onClick={tab="Library"}, colors=ButtonDefaults.buttonColors(containerColor=mint, contentColor=bg), modifier=Modifier.fillMaxWidth(), shape=RoundedCornerShape(14.dp)) { Text("Explore task library  →", fontWeight=FontWeight.Bold) }
                        Spacer(Modifier.height(8.dp))
                        OutlinedButton(onClick={ tasks.filter { it.title !in completed }.randomOrNull()?.let { selected=it } }, modifier=Modifier.fillMaxWidth(), shape=RoundedCornerShape(14.dp)) { Text("⚡ Pick a random mission", color=mint) }
                        Spacer(Modifier.height(8.dp))
                        Text("XP earned: ${completed.size * 10}  ·  Level ${completed.size / 5 + 1}", color=violet, fontSize=12.sp, fontWeight=FontWeight.Bold)
                    }
                    "Library" -> {
                        OutlinedTextField(search,{search=it},modifier=Modifier.fillMaxWidth(),placeholder={Text("Search 210 missions…",color=muted)},singleLine=true,shape=RoundedCornerShape(14.dp),colors=OutlinedTextFieldDefaults.colors(focusedTextColor=Color.White,unfocusedTextColor=Color.White,focusedBorderColor=mint,unfocusedBorderColor=panel))
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement=Arrangement.spacedBy(7.dp)) {
                            categories.forEach { c -> FilterChip(selected=category==c,onClick={category=c},label={Text(c)},colors=FilterChipDefaults.filterChipColors(selectedContainerColor=mint.copy(alpha=.18f),selectedLabelColor=mint)) }
                        }
                        val filtered=tasks.filter { (category=="All" || it.category==category) && (it.title.contains(search,true)||it.objective.contains(search,true)||it.category.contains(search,true)) }
                        Text("${filtered.size} missions", color=muted, fontSize=12.sp, modifier=Modifier.padding(vertical=6.dp))
                        LazyColumn(verticalArrangement=Arrangement.spacedBy(9.dp), contentPadding=PaddingValues(bottom=20.dp)) {
                            items(filtered) { m -> MissionCard(m,{selected=m},{updateSaved(if(m.title in saved) saved-m.title else saved+m.title)},m.title in saved) }
                        }
                    }
                    else -> {
                        Text("YOUR GUARDRAILS", color=muted, fontSize=11.sp, fontWeight=FontWeight.Bold, letterSpacing=1.5.sp)
                        Spacer(Modifier.height(10.dp))
                        InfoCard("Instagram","Blocked completely","No educational exception.")
                        InfoCard("YouTube Shorts","Always blocked","Detection depends on Android accessibility signals.")
                        InfoCard("YouTube long-form","Allowed · no daily timer","This starter build does not yet reliably filter recommendations or every Shorts entry point.")
                        InfoCard("Emergency PIN","Trusted person","PIN custody and tamper-resistant enforcement are not implemented in this starter build.")
                        Spacer(Modifier.height(12.dp))
                        Text("Enable protection", color=Color.White, fontWeight=FontWeight.Bold)
                        Text("Open Android Settings → Accessibility → Downloaded apps → FocusGuard protection. Turn it on only after reviewing the permissions.", color=muted, fontSize=12.sp)
                        Spacer(Modifier.height(10.dp))
                        Button(onClick={ /* user opens settings manually */ }, enabled=false, modifier=Modifier.fillMaxWidth()) { Text("Accessibility setup guide (in progress)") }
                    }
                }
            }
        }
        if(selected!=null) MissionDialog(selected!!, completed.contains(selected!!.title), { updateCompleted(completed+selected!!.title); selected=null }, { selected=null }, { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(selected!!.url))) })
    }
}

@Composable fun StatCard(label:String,value:String,modifier:Modifier=Modifier) {
    Column(modifier.background(panel,RoundedCornerShape(16.dp)).padding(12.dp)) {
        Text(value,color=Color.White,fontSize=22.sp,fontWeight=FontWeight.ExtraBold)
        Text(label,color=muted,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
    }
}
@Composable fun MissionCard(m:Mission,onOpen:()->Unit,onSave:()->Unit,isSaved:Boolean) {
    Surface(onClick=onOpen,color=panel,shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment=Alignment.CenterVertically) {
                Text(m.category.uppercase(),color=mint,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp,modifier=Modifier.weight(1f))
                Text("${m.minutes} MIN  ·  ${m.level}",color=muted,fontSize=9.sp)
                IconButton(onClick=onSave,modifier=Modifier.size(30.dp)) { Icon(if(isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,null,tint=violet) }
            }
            Text(m.title,color=Color.White,fontSize=16.sp,fontWeight=FontWeight.Bold)
            Spacer(Modifier.height(5.dp))
            Text(m.objective,color=muted,fontSize=12.sp,lineHeight=17.sp)
            Spacer(Modifier.height(8.dp))
            Text("OPEN MISSION  ↗",color=mint,fontSize=10.sp,fontWeight=FontWeight.Bold)
        }
    }
}
@Composable fun InfoCard(title:String,status:String,detail:String) {
    Column(Modifier.fillMaxWidth().padding(bottom=9.dp).background(panel,RoundedCornerShape(15.dp)).padding(14.dp)) {
        Text(title,color=Color.White,fontWeight=FontWeight.Bold)
        Text(status,color=mint,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
        Text(detail,color=muted,fontSize=11.sp)
    }
}
@Composable fun MissionDialog(m:Mission,done:Boolean,onDone:()->Unit,onClose:()->Unit,onLink:()->Unit) {
    AlertDialog(onDismissRequest=onClose,containerColor=panel,title={Text(m.title,color=Color.White,fontWeight=FontWeight.Bold)},text={
        Column {
            Text("${m.category}  ·  ${m.minutes} min  ·  ${m.level}",color=mint,fontSize=11.sp)
            Spacer(Modifier.height(10.dp)); Text(m.objective,color=Color.White)
            Spacer(Modifier.height(12.dp)); Text("Do the task actively. Don't just watch a tutorial.",color=muted,fontSize=12.sp)
        }
    },confirmButton={ TextButton(onClick=onLink){Text("OPEN RESOURCE ↗",color=mint)} },dismissButton={
        Row { TextButton(onClick=onClose){Text("Close",color=muted)}; TextButton(onClick=onDone,enabled=!done){Text(if(done)"Done ✓" else "Mark done",color=violet)} }
    })
}
