package com.abhay.studypilot

import android.Manifest
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

private val bg = Color(0xFF090817)
private val panel = Color(0xFF19152D)
private val purple = Color(0xFFB78CFF)
private val blue = Color(0xFF6CCBFF)

class MainActivity : ComponentActivity() {
    private val notificationPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        setContent { StudyPilotApp(this) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyPilotApp(context: Context) {
    var reminders by remember { mutableStateOf(ReminderStore.load(context)) }
    var completed by remember { mutableStateOf(setOf<String>()) }
    var editing by remember { mutableStateOf<StudyReminder?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    val percent = if (reminders.isEmpty()) 0 else completed.size * 100 / reminders.size
    MaterialTheme(colorScheme = darkColorScheme(primary=purple, background=bg, surface=panel)) {
        Scaffold(containerColor=bg, floatingActionButton={
            FloatingActionButton(onClick={ editing=null; showDialog=true }, containerColor=purple, contentColor=bg) {
                Icon(Icons.Default.Add, contentDescription="Add reminder")
            }
        }) { pad ->
            LazyColumn(Modifier.fillMaxSize().padding(pad).padding(horizontal=18.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
                item {
                    Spacer(Modifier.height(22.dp))
                    Text("STUDYPILOT  ✦  ABHAY EDITION", color=purple, fontSize=12.sp, letterSpacing=2.sp)
                    Text("Your study era starts now.", color=Color.White, fontSize=27.sp)
                    Text("Plan smart. Study better. Achieve 95%+.", color=Color.LightGray, fontSize=13.sp)
                    Spacer(Modifier.height(12.dp))
                    Card(colors=CardDefaults.cardColors(containerColor=panel), shape=RoundedCornerShape(24.dp)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp)) {
                            Text("TODAY'S PROGRESS", color=blue, fontSize=11.sp, letterSpacing=1.5.sp)
                            Text("$percent%", color=Color.White, fontSize=38.sp)
                            LinearProgressIndicator(progress={percent/100f}, modifier=Modifier.fillMaxWidth(), color=purple, trackColor=Color(0xFF38304F))
                            Text("${completed.size} of ${reminders.size} reminders completed", color=Color.LightGray, fontSize=12.sp)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("YOUR DAILY SCHEDULE", color=Color.White, fontSize=17.sp)
                }
                items(reminders, key={it.id}) { r ->
                    Card(colors=CardDefaults.cardColors(containerColor=panel), shape=RoundedCornerShape(18.dp)) {
                        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment=Alignment.CenterVertically) {
                            Checkbox(checked=completed.contains(r.id.toString()), onCheckedChange={ checked ->
                                completed=if(checked) completed+r.id.toString() else completed-r.id.toString()
                            }, colors=CheckboxDefaults.colors(checkedColor=purple))
                            Column(Modifier.weight(1f)) {
                                Text(r.title, color=Color.White)
                                Text(r.time, color=blue, fontSize=12.sp)
                            }
                            IconButton(onClick={ editing=r; showDialog=true }) { Icon(Icons.Default.Edit, null, tint=purple) }
                            IconButton(onClick={
                                reminders=reminders.filterNot { it.id==r.id }; ReminderStore.save(context,reminders)
                                completed=completed-r.id.toString()
                            }) { Icon(Icons.Default.Delete, null, tint=Color(0xFFFF7A9B)) }
                        }
                    }
                }
                item {
                    Spacer(Modifier.height(8.dp))
                    Text("Created by Abhay Pandey", color=Color(0xFF8C83A8), fontSize=12.sp, modifier=Modifier.fillMaxWidth())
                    Text("Reminder delivery depends on Android alarm and notification permissions. Battery restrictions may delay alerts.", color=Color.Gray, fontSize=11.sp)
                    Spacer(Modifier.height(80.dp))
                }
            }
        }
        if (showDialog) ReminderDialog(editing, onDismiss={showDialog=false}, onSave={ title,time ->
            val id=editing?.id ?: ((reminders.maxOfOrNull{it.id} ?: 0)+1)
            val updated=if(editing==null) reminders+StudyReminder(id,time,title) else reminders.map { if(it.id==id) it.copy(title=title,time=time) else it }
            reminders=updated; ReminderStore.save(context,updated); showDialog=false
        })
    }
}

@Composable
fun ReminderDialog(existing: StudyReminder?, onDismiss:()->Unit, onSave:(String,String)->Unit) {
    var title by remember(existing) { mutableStateOf(existing?.title ?: "") }
    var time by remember(existing) { mutableStateOf(existing?.time ?: "07:30") }
    AlertDialog(onDismissRequest=onDismiss, containerColor=panel,
        title={Text(if(existing==null) "Add study reminder" else "Edit reminder", color=Color.White)},
        text={
            Column(verticalArrangement=Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(title,{title=it},label={Text("Subject / task")},singleLine=true)
                OutlinedTextField(time,{time=it},label={Text("Time (24-hour HH:MM)")},singleLine=true)
                Text("Example: 17:00", color=Color.LightGray, fontSize=11.sp)
            }
        },
        confirmButton={ TextButton(onClick={ if(title.isNotBlank() && time.matches(Regex("\\d{2}:\\d{2}"))) onSave(title,time) }) { Text("Save") } },
        dismissButton={ TextButton(onClick=onDismiss) { Text("Cancel") } }
    )
}
