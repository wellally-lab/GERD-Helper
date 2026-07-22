package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GerdViewModel
import com.example.ui.components.GerdTrendChart
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ExportTab(
    viewModel: GerdViewModel,
    modifier: Modifier = Modifier
) {
    val symptoms by viewModel.symptoms.collectAsState()
    val foods by viewModel.foods.collectAsState()
    val medications by viewModel.medications.collectAsState()
    val habits by viewModel.habitsState.collectAsState()

    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    var showExportToast by remember { mutableStateOf(false) }

    // 1. 提取诱发高危食物 (safetyLevel == 2)
    val triggerFoods = remember(foods) {
        foods.filter { it.safetyLevel == 2 }
            .map { it.foodName.trim() }
            .filter { it.isNotBlank() }
            .groupBy { it }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }
            .map { it.first }
    }

    // 2. 统计高发症状
    val topSymptoms = remember(symptoms) {
        symptoms.groupBy { it.symptomType }
            .mapValues { it.value.size }
            .toList()
            .sortedByDescending { it.second }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "本地统计与医患数据共享",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )
        Text(
            text = "分析胃酸发作规律，生成符合中国临床医生习惯的数据周报",
            fontSize = 11.sp,
            color = Color(0xFF94A3B8),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 折线趋势图
        GerdTrendChart(
            symptoms = symptoms,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .testTag("trend_chart")
        )

        // 智能分析面板
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "📊 本地数据智能分析",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // 诱发高危食品分析
                Text(
                    text = "🚨 已识别的胃酸高危诱导物 (高发降序):",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFEF4444)
                )
                if (triggerFoods.isEmpty()) {
                    Text(
                        text = "目前没有录入高危饮食，表现很棒！请继续避免咖啡因、强高酸和重油腻。",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 12.dp)
                    )
                } else {
                    Text(
                        text = triggerFoods.joinToString("、") { "“$it”" },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF991B1B),
                        modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 12.dp)
                    )
                }

                // 高发症状分析
                Text(
                    text = "📈 常见反流表现排行:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF475569)
                )
                if (topSymptoms.isEmpty()) {
                    Text(
                        text = "暂无健康症状打卡。建议多在记录页打卡，绘制深度医疗图像。",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 12.dp)
                    )
                } else {
                    val sTxt = topSymptoms.take(3).joinToString("、") { "${it.first}(${it.second}次)" }
                    Text(
                        text = sTxt,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF334155),
                        modifier = Modifier.padding(start = 12.dp, top = 4.dp, bottom = 12.dp)
                    )
                }

                // 物理打卡合规水平
                val progress = habits.values.count { it } * 25
                Text(
                    text = "🏠 日常物理防护抗力评分: $progress%",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F766E)
                )
                Text(
                    text = "利用物理地心引力、夜间禁食控制与宽松衣物阻碍括约肌泄压松弛。",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    modifier = Modifier.padding(start = 12.dp, top = 2.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
                LinearProgressIndicator(
                    progress = progress.toFloat() / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    color = Color(0xFF0D9488),
                    trackColor = Color(0xFFF1F5F9)
                )
            }
        }

        // 医患分享闭环 (就诊导出大面板)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)), // GerdLightGreenBg
            border = BorderStroke(1.dp, Color(0xFFCCFBF1))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "医生分享",
                        tint = Color(0xFF0F766E),
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "物理导出：线下就诊向主治医生展示",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F766E)
                    )
                }

                Text(
                    text = "医生看病最重视“发作频合规率、药物时序、核心诱因”。点击一键生成患者自理脱敏报告文本，可复制到微信或发送给医师。",
                    fontSize = 11.sp,
                    color = Color(0xFF1E293B),
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(vertical = 10.dp)
                )

                Button(
                    onClick = {
                        val report = generateDoctorReport(symptoms, foods, medications, habits)
                        clipboardManager.setText(AnnotatedString(report))
                        showExportToast = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(45.dp)
                        .testTag("copy_report_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.List, contentDescription = "Copy")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("一键复制中文就诊周报", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        val report = generateDoctorReport(symptoms, foods, medications, habits)
                        val sendIntent: Intent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, report)
                            type = "text/plain"
                        }
                        val shareIntent = Intent.createChooser(sendIntent, "分享您的医疗周报给医生")
                        context.startActivity(shareIntent)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(45.dp)
                        .testTag("share_report_button"),
                    border = BorderStroke(1.dp, Color(0xFF0D9488)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF0D9488))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Share, contentDescription = "Share")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("调起原生分享 / 打印 PDF", fontWeight = FontWeight.Bold)
                    }
                }

                AnimatedVisibility(visible = showExportToast) {
                    Text(
                        text = "✓ 报告内容已成功复制到剪贴板！可以直接粘贴发送给医生。",
                        color = Color(0xFF0F766E),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 10.dp),
                        textAlign = TextAlign.Center
                    )
                    LaunchedEffect(showExportToast) {
                        delay(3500)
                        showExportToast = false
                    }
                }
            }
        }

        // 测试与实验室工具 (Proactive Experience)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "🔬 数据开发实验室",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF475569),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = "方便您快速充填健康日志流，评估胃部趋势图表现，或者清空个人历史隐私。",
                    fontSize = 10.sp,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { viewModel.insertMockData() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_load_mock"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("一键录入7天测试数据", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Button(
                        onClick = { viewModel.clearAllData() },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("btn_clear_data"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text("隐私销毁：清空本地", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// 帮助生成医生诊断汇报格式的中文汇总
fun generateDoctorReport(
    symptoms: List<com.example.data.SymptomRecord>,
    foods: List<com.example.data.FoodRecord>,
    medications: List<com.example.data.MedicationRecord>,
    habits: Map<String, Boolean>
): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA)
    val nowStr = sdf.format(Date())

    val triggerList = foods.filter { it.safetyLevel == 2 }.map { it.foodName }.distinct()
    val topSymptomList = symptoms.groupBy { it.symptomType }.mapValues { it.value.size }.toList().sortedByDescending { it.second }.take(3)
    
    val habit1 = if (habits["bed_head"] == true) "✅ 已抬高" else "❌ 未抬高"
    val habit2 = if (habits["no_food_3h"] == true) "✅ 已执行" else "❌ 未执行"
    val habit3 = if (habits["no_lie_after_meal"] == true) "✅ 已执行" else "❌ 未执行"
    val habit4 = if (habits["loose_clothing"] == true) "✅ 已穿着" else "❌ 未穿着"

    return """
📜 【舒反卫士】胃食管反流病 (GERD) 日常自管及就诊报告
生成时间：$nowStr (100% 离线脱敏导出)

一、日常整体行为打卡概览：
1. 抬高床头 15 厘米：$habit1
2. 睡前 3 小时免食：$habit2
3. 饭后 3 小时免平躺：$habit3
4. 穿着超级宽松衣物：$habit4

二、发作症状记录 (共计 ${symptoms.size} 次发作)：
${if (topSymptomList.isEmpty()) " -> 近期暂无严重反流感打卡记录" else "发作频次最高的前3类症状：\n" + topSymptomList.joinToString("\n") { " - ${it.first}: 近期发作 ${it.second} 次" }}

三、饮食诱因排查：
- 已侦破的胃酸剧烈反流“地雷食物”：
${if (triggerList.isEmpty()) " -> 暂未标记明确的饮食警报" else triggerList.joinToString("、") { "“$it”" }}

四、服药依从日志记录 (累计用药 ${medications.size} 次)：
${if (medications.isEmpty()) " -> 近期无服药打卡记录" else medications.take(5).joinToString("\n") { " - " + sdf.format(Date(it.timestamp)) + ": " + it.medName + " (" + it.dosage + ") " + (it.notes) }}

-----------------------------
👨‍⚕️ 给消化内科医生的留言：
尊敬的医生您好，以上数据为我近期 100% 居家自测日记，记录了真实的发作间隔、用药依从以及明确的高危食物，希望能协助您进行抑酸药（如 PPI、P-CAB）治疗效果评估以及后续合理的药量调整。
""".trimIndent()
}
