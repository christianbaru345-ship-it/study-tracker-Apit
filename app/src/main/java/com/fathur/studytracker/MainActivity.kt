package com.fathur.studytracker

import android.Manifest
import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import java.util.*

data class StudyTask(val day:String,val time:String,val subject:String,val detail:String,val id:Int)
class MainActivity:ComponentActivity(){
    override fun onCreate(savedInstanceState:Bundle?){super.onCreate(savedInstanceState)
        createChannel()
        setContent { TrackerApp(this) }
    }
    private fun createChannel(){
        if(Build.VERSION.SDK_INT>=26){
            val ch=NotificationChannel("study_reminders","Pengingat belajar",NotificationManager.IMPORTANCE_HIGH)
            ch.description="Pengingat jadwal belajar Study Tracker"
            getSystemService(NotificationManager::class.java).createNotificationChannel(ch)
        }
    }
}
@Composable fun TrackerApp(activity:MainActivity){
    val prefs=activity.getSharedPreferences("tracker",Context.MODE_PRIVATE)
    val tasks= remember { mutableStateListOf<StudyTask>().apply {
        val raw=prefs.getString("tasks",null)
        if(raw==null){
            addAll(listOf(
                StudyTask("Senin","19:00","Mengulang materi","Ulangi materi sekolah hari ini",1),
                StudyTask("Senin","19:20","Matematika","Pelajari konsep dan contoh soal",2),
                StudyTask("Senin","19:40","Latihan soal","Kerjakan soal tanpa melihat catatan",3),
                StudyTask("Selasa","19:00","RPL","Latihan pemrograman",4),
                StudyTask("Rabu","19:00","Bahasa Inggris","Kosakata dan latihan",5),
                StudyTask("Kamis","19:00","Pancasila","Baca materi dan buat ringkasan",6),
                StudyTask("Jumat","19:00","Sejarah","Baca materi dan jawab pertanyaan",7),
                StudyTask("Sabtu","09:00","Evaluasi mingguan","Ulangi materi yang belum dikuasai",8)
            ))
        } else raw.split(";;").filter{it.isNotBlank()}.forEach { p ->
            val a=p.split("|"); if(a.size>=5) add(StudyTask(a[0],a[1],a[2],a[3],a[4].toIntOrNull()?:System.nanoTime().toInt()))
        }
    }}
    val done= remember { mutableStateListOf<Int>().apply {
        prefs.getString("done","")?.split(",")?.mapNotNull{it.toIntOrNull()}?.let{addAll(it)}
    }}
    var tab by remember { mutableStateOf(0) }
    var subject by remember { mutableStateOf("") }
    var day by remember { mutableStateOf("Senin") }
    var time by remember { mutableStateOf("19:00") }
    var detail by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("Notifikasi belum dijadwalkan") }
    fun save(){
        prefs.edit().putString("tasks",tasks.joinToString(";;"){"${it.day}|${it.time}|${it.subject}|${it.detail}|${it.id}"}).putString("done",done.joinToString(",")).apply()
    }
    val permission=rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()){ granted ->
        notice=if(granted) "Izin notifikasi aktif" else "Izin notifikasi ditolak. Aktifkan dari Pengaturan Android."
    }
    Column(Modifier.fillMaxSize().background(Color(0xFF101426))){
        Column(Modifier.padding(20.dp)){
            Text("STUDY TRACKER",color=Color.White,fontSize=13.sp,fontWeight=FontWeight.Bold)
            Text("FATHUR",color=Color(0xFFB9AEFF),fontSize=28.sp,fontWeight=FontWeight.ExtraBold)
            Text("Belajar konsisten, selangkah lebih dekat ke target 3 besar.",color=Color(0xFFB9BED0),fontSize=12.sp)
        }
        Row(Modifier.fillMaxWidth().padding(horizontal=12.dp),horizontalArrangement=Arrangement.spacedBy(8.dp)){
            listOf("Jadwal","Progres","Pengaturan").forEachIndexed{i,s->
                Button(onClick={tab=i},colors=ButtonDefaults.buttonColors(backgroundColor=if(tab==i) Color(0xFF6657D9) else Color(0xFF242B43)),shape=RoundedCornerShape(12.dp)){Text(s,color=Color.White)}
            }
        }
        when(tab){
            0->Column(Modifier.weight(1f).padding(16.dp)){
                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically){
                    Text("Jadwal belajar",color=Color.White,fontSize=20.sp,fontWeight=FontWeight.Bold)
                    Button(onClick={showAdd=true},colors=ButtonDefaults.buttonColors(backgroundColor=Color(0xFF6657D9))){Text("+ Tambah",color=Color.White)}
                }
                Text("Centang sesi yang sudah selesai.",color=Color.LightGray,fontSize=12.sp)
                Spacer(Modifier.height(10.dp))
                LazyColumn(verticalArrangement=Arrangement.spacedBy(9.dp)){
                    items(tasks.sortedWith(compareBy<StudyTask>{listOf("Senin","Selasa","Rabu","Kamis","Jumat","Sabtu","Minggu").indexOf(it.day)}.thenBy{it.time}),key={it.id}){ t->
                        Row(Modifier.fillMaxWidth().background(Color(0xFF202840),RoundedCornerShape(14.dp)).padding(12.dp),verticalAlignment=Alignment.CenterVertically){
                            Checkbox(checked=done.contains(t.id),onCheckedChange={v->if(v)done.add(t.id) else done.remove(t.id);save()},colors=CheckboxDefaults.colors(checkedColor=Color(0xFF8B7CFF)))
                            Column(Modifier.weight(1f)){
                                Text("${t.day} • ${t.time}",color=Color(0xFFB9AEFF),fontSize=12.sp)
                                Text(t.subject,color=Color.White,fontWeight=FontWeight.Bold)
                                Text(t.detail,color=Color(0xFFB9BED0),fontSize=11.sp)
                            }
                            TextButton(onClick={tasks.remove(t);done.remove(t.id);save()}){Text("Hapus",color=Color(0xFFFF9292))}
                        }
                    }
                }
                if(showAdd) AlertDialog(onDismissRequest={showAdd=false},title={Text("Tambah jadwal")},text={
                    Column(verticalArrangement=Arrangement.spacedBy(6.dp)){
                        OutlinedTextField(value=subject,onValueChange={subject=it},label={Text("Mata pelajaran / kegiatan")})
                        OutlinedTextField(value=day,onValueChange={day=it},label={Text("Hari (Senin–Minggu)")})
                        OutlinedTextField(value=time,onValueChange={time=it},label={Text("Jam (HH:mm)")})
                        OutlinedTextField(value=detail,onValueChange={detail=it},label={Text("Catatan")})
                    }
                },confirmButton={TextButton(onClick={
                    if(subject.isNotBlank() && time.matches(Regex("\\d{2}:\\d{2}"))){
                        val newTask=StudyTask(day,time,subject,detail,System.nanoTime().toInt());tasks.add(newTask);save();scheduleStudyAlarm(activity,newTask)
                        subject="";detail="";showAdd=false
                    }
                }){Text("Simpan")}},dismissButton={TextButton(onClick={showAdd=false}){Text("Batal")}})
            }
            1->Column(Modifier.weight(1f).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)){
                Text("Progres belajar",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold)
                val percent=if(tasks.isEmpty())0 else done.size*100/tasks.size
                Text("$percent%",color=Color(0xFFB9AEFF),fontSize=40.sp,fontWeight=FontWeight.ExtraBold)
                LinearProgressIndicator(progress=percent/100f,modifier=Modifier.fillMaxWidth(),color=Color(0xFF8B7CFF),backgroundColor=Color(0xFF303954))
                Text("${done.size} dari ${tasks.size} sesi ditandai selesai.",color=Color.White)
                Text("Target: konsisten sedikit demi sedikit. Coba evaluasi setiap Sabtu.",color=Color(0xFFB9BED0))
                Button(onClick={done.clear();save()},colors=ButtonDefaults.buttonColors(backgroundColor=Color(0xFF343B55))){Text("Reset checklist",color=Color.White)}
            }
            else->Column(Modifier.weight(1f).padding(20.dp),verticalArrangement=Arrangement.spacedBy(12.dp)){
                Text("Pengaturan notifikasi",color=Color.White,fontSize=21.sp,fontWeight=FontWeight.Bold)
                Text(notice,color=Color(0xFFB9BED0))
                Button(onClick={
                    if(Build.VERSION.SDK_INT>=33 && activity.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED)
                        permission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else notice="Izin notifikasi sudah tersedia"
                },colors=ButtonDefaults.buttonColors(backgroundColor=Color(0xFF6657D9))){Text("Aktifkan izin notifikasi",color=Color.White)}
                Text("Agar pengingat tetap berjalan saat aplikasi ditutup, jadwalkan pengingat di kalender/Alarm Android. Versi ini menyimpan jadwal dan checklist secara lokal.",color=Color(0xFFB9BED0),fontSize=12.sp)
                Text("Data tersimpan di perangkat ini.",color=Color(0xFFB9BED0),fontSize=12.sp)
            }
        }
    }
}
private fun scheduleSavedTasks(context:Context){
    val prefs=context.getSharedPreferences("tracker",Context.MODE_PRIVATE)
    val raw=prefs.getString("tasks",null) ?: return
    raw.split(";;").filter{it.isNotBlank()}.forEach { p ->
        val a=p.split("|")
        if(a.size>=5){
            val t=StudyTask(a[0],a[1],a[2],a[3],a[4].toIntOrNull()?:0)
            scheduleStudyAlarm(context,t)
        }
    }
}
private fun scheduleStudyAlarm(context:Context, task:StudyTask){
    val days=mapOf("Minggu" to Calendar.SUNDAY,"Senin" to Calendar.MONDAY,"Selasa" to Calendar.TUESDAY,
        "Rabu" to Calendar.WEDNESDAY,"Kamis" to Calendar.THURSDAY,"Jumat" to Calendar.FRIDAY,"Sabtu" to Calendar.SATURDAY)
    val parts=task.time.split(":")
    if(parts.size!=2) return
    val hour=parts[0].toIntOrNull() ?: return
    val minute=parts[1].toIntOrNull() ?: return
    if(hour !in 0..23 || minute !in 0..59) return
    val targetDay=days[task.day.trim().replaceFirstChar{it.uppercase()}] ?: return
    val cal=Calendar.getInstance().apply {
        set(Calendar.DAY_OF_WEEK,targetDay)
        set(Calendar.HOUR_OF_DAY,hour)
        set(Calendar.MINUTE,minute)
        set(Calendar.SECOND,0)
        set(Calendar.MILLISECOND,0)
        if(timeInMillis<=System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR,7)
    }
    val intent=Intent(context,StudyAlarmReceiver::class.java).putExtra("subject",task.subject).putExtra("taskId",task.id)
    val pi=PendingIntent.getBroadcast(context,task.id,intent,PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    val alarm=context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,cal.timeInMillis,pi)
}
class StudyAlarmReceiver:BroadcastReceiver(){
    override fun onReceive(context:Context,intent:Intent){
        if(Build.VERSION.SDK_INT>=33 && context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) return
        val builder=if(Build.VERSION.SDK_INT>=26) Notification.Builder(context,"study_reminders") else Notification.Builder(context)
        val notification=builder.setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Waktunya belajar!")
            .setContentText(intent.getStringExtra("subject")?: "Buka Study Tracker – Fathur")
            .setAutoCancel(true).build()
        (context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager).notify(intent.getIntExtra("taskId",101),notification)
        // Repeat weekly
        val id=intent.getIntExtra("taskId",0)
        val prefs=context.getSharedPreferences("tracker",Context.MODE_PRIVATE)
        val raw=prefs.getString("tasks",null) ?: return
        raw.split(";;").filter{it.isNotBlank()}.forEach { p ->
            val a=p.split("|")
            if(a.size>=5 && a[4].toIntOrNull()==id){
                scheduleStudyAlarm(context,StudyTask(a[0],a[1],a[2],a[3],id))
            }
        }
    }
}
class BootReceiver:BroadcastReceiver(){
    override fun onReceive(context:Context,intent:Intent){
        if(intent.action==Intent.ACTION_BOOT_COMPLETED) scheduleSavedTasks(context)
    }
}
