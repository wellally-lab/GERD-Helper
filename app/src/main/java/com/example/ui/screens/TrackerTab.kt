package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FoodRecord
import com.example.data.MedicationRecord
import com.example.data.SymptomRecord
import com.example.ui.GerdViewModel
import java.text.SimpleDateFormat
import java.util.*
import kotlinx.coroutines.delay

@Composable
fun TrackerTab(
    viewModel: GerdViewModel,
    modifier: Modifier = Modifier
) {
    val symptoms by viewModel.symptoms.collectAsState()
    val foods by viewModel.foods.collectAsState()
    val medications by viewModel.medications.collectAsState()

    val scrollState = rememberScrollState()
    val sdf = SimpleDateFormat("MM-dd HH:mm", Locale.CHINA)

    // 控制当前展开的表单: 1 - 症状, 2 - 饮食, 3 - 药物
    var activeForm by remember { mutableStateOf(1) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        Text(
            text = "极速打卡与记录中心",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )
        Text(
            text = "每一次记录都为医生门诊提供高价值的自理证据",
            fontSize = 11.sp,
            color = Color(0xFF94A3B8),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // 切换记录类型大卡片栏
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val tabWidthModifier = Modifier.weight(1f)
            RecordCategorySelector(
                title = "反流症状",
                subtitle = "酸、胀、痛",
                iconVector = Icons.Default.Warning,
                isActive = activeForm == 1,
                activeColor = Color(0xFFEF4444),
                modifier = tabWidthModifier.testTag("tag_form_symptom"),
                onClick = { activeForm = 1 }
            )
            RecordCategorySelector(
                title = "安全饮食",
                subtitle = "避开高危酸点",
                iconVector = Icons.Default.CheckCircle,
                isActive = activeForm == 2,
                activeColor = Color(0xFF10B981),
                modifier = tabWidthModifier.testTag("tag_form_food"),
                onClick = { activeForm = 2 }
            )
            RecordCategorySelector(
                title = "服药打卡",
                subtitle = "PPI/粘膜保护",
                iconVector = Icons.Default.Info,
                isActive = activeForm == 3,
                activeColor = Color(0xFF6366F1),
                modifier = tabWidthModifier.testTag("tag_form_med"),
                onClick = { activeForm = 3 }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 1. 症状录入表单
        AnimatedVisibility(
            visible = activeForm == 1,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            SymptomForm(onSave = { type, level, notes ->
                viewModel.logSymptom(type, level, notes)
            })
        }

        // 2. 饮食打卡表单
        AnimatedVisibility(
            visible = activeForm == 2,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            FoodForm(onSave = { meal, name, safety, notes ->
                viewModel.logFood(meal, name, safety, notes)
            })
        }

        // 3. 药物打卡表单
        AnimatedVisibility(
            visible = activeForm == 3,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            MedicationForm(onSave = { name, dose, notes ->
                viewModel.logMedication(name, dose, notes)
            })
        }

        Spacer(modifier = Modifier.height(20.dp))

        // 最近数据日志馈送流 (Feeds)
        Text(
            text = "近期的打卡足迹",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // 合并所有列表并按时间降序排列
        val displayItems = remember(symptoms, foods, medications) {
            val sItems = symptoms.map { LogItem.Symptom(it) }
            val fItems = foods.map { LogItem.Food(it) }
            val mItems = medications.map { LogItem.Medication(it) }
            (sItems + fItems + mItems).sortedByDescending { it.timestamp }
        }

        if (displayItems.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "暂无数据",
                        tint = Color(0xFFCBD5E1),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = "今日还没有任何数据存盘哦", fontSize = 14.sp, color = Color(0xFF94A3B8))
                    Text(
                        text = "建议：可点击上方按钮打卡或生成模拟测试数据体验！",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            // 列出最近 15 条
            displayItems.take(15).forEach { item ->
                when (item) {
                    is LogItem.Symptom -> {
                        SymptomLogCard(
                            record = item.record,
                            dateStr = sdf.format(Date(item.record.timestamp)),
                            onDelete = { viewModel.deleteSymptom(item.record.id) }
                        )
                    }
                    is LogItem.Food -> {
                        FoodLogCard(
                            record = item.record,
                            dateStr = sdf.format(Date(item.record.timestamp)),
                            onDelete = { viewModel.deleteFood(item.record.id) }
                        )
                    }
                    is LogItem.Medication -> {
                        MedicationLogCard(
                            record = item.record,
                            dateStr = sdf.format(Date(item.record.timestamp)),
                            onDelete = { viewModel.deleteMedication(item.record.id) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

// 统一包装用于合并 Feeds 展现
sealed class LogItem {
    abstract val timestamp: Long

    data class Symptom(val record: SymptomRecord) : LogItem() {
        override val timestamp = record.timestamp
    }
    data class Food(val record: FoodRecord) : LogItem() {
        override val timestamp = record.timestamp
    }
    data class Medication(val record: MedicationRecord) : LogItem() {
        override val timestamp = record.timestamp
    }
}

@Composable
fun RecordCategorySelector(
    title: String,
    subtitle: String,
    iconVector: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        color = if (isActive) activeColor.copy(alpha = 0.08f) else Color.White,
        border = BorderStroke(
            1.dp,
            if (isActive) activeColor.copy(alpha = 0.5f) else Color(0xFFE2E8F0)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = title,
                tint = if (isActive) activeColor else Color(0xFF64748B),
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = if (isActive) activeColor else Color(0xFF1E293B)
            )
            Text(
                text = subtitle,
                fontSize = 9.sp,
                color = Color(0xFF94A3B8),
                textAlign = TextAlign.Center
            )
        }
    }
}

// 1. 症状数据录入子面板
@Composable
fun SymptomForm(
    onSave: (String, Int, String) -> Unit
) {
    var selectedType by remember { mutableStateOf("烧心") }
    var severity by remember { mutableStateOf(3) }
    var notes by remember { mutableStateOf("") }
    var showSavedToast by remember { mutableStateOf(false) }

    val symptomTypes = listOf("烧心", "胃酸反流", "胸骨后痛", "喉咙异物感", "反流性咳嗦", "咽下困难")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "第一步：选择特定表现",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F766E),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // 流式排列常用反流症状
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        symptomTypes.take(3).forEach { type ->
                            SymptomChip(
                                label = type,
                                isSelected = selectedType == type,
                                onClick = { selectedType = type }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        symptomTypes.drop(3).forEach { type ->
                            SymptomChip(
                                label = type,
                                isSelected = selectedType == type,
                                onClick = { selectedType = type }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "第二步：设定严重积分 (${severity}分)",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F766E)
            )
            val severityLabel = when(severity) {
                1 -> "1级: 轻微无碍（微弱发酸，仅隐约感知）"
                2 -> "2级: 中轻度（偶尔咽喉毛糙，可忍受）"
                3 -> "3级: 明显难受（有明显胸骨发热/烧灼，心神烦躁）"
                4 -> "4级: 严重剧烈（胃酸涌至口中，胸口灼痛明显）"
                5 -> "5级: 极度剧烈（烧心刺痛、无法平躺或入睡）"
                else -> ""
            }
            Text(text = severityLabel, fontSize = 11.sp, color = Color(0xFFEF4444), modifier = Modifier.padding(vertical = 4.dp))
            Slider(
                value = severity.toFloat(),
                onValueChange = { severity = it.toInt() },
                valueRange = 1f..5f,
                steps = 3,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFFEF4444),
                    activeTrackColor = Color(0xFFEF4444)
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("记录病症契机 (选填，如：晚餐辣、平躺时)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("symptom_notes_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF0D9488),
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    onSave(selectedType, severity, notes)
                    notes = ""
                    showSavedToast = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_symptom_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Save")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("安全存入病史日志", fontWeight = FontWeight.Bold)
                }
            }

            AnimatedVisibility(visible = showSavedToast) {
                Text(
                    text = "✓ 症状已安全记入设备本地",
                    color = Color(0xFF10B981),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    textAlign = TextAlign.Center
                )
                LaunchedEffect(showSavedToast) {
                    delay(2000)
                    showSavedToast = false
                }
            }
        }
    }
}

@Composable
fun SymptomChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(
                if (isSelected) Color(0xFFFEF2F2) else Color(0xFFF1F5F9),
                RoundedCornerShape(8.dp)
            )
            .border(
                1.dp,
                if (isSelected) Color(0xFFEF4444) else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color(0xFFEF4444) else Color(0xFF334155)
        )
    }
}

// 2. 饮食打卡子表单
@Composable
fun FoodForm(
    onSave: (String, String, Int, String) -> Unit
) {
    var mealType by remember { mutableStateOf("早餐") }
    var foodName by remember { mutableStateOf("") }
    var safetyLevel by remember { mutableStateOf(0) } // 0 Safe, 1 Neutral, 2 Trigger
    var notes by remember { mutableStateOf("") }
    var showSavedToast by remember { mutableStateOf(false) }

    val meals = listOf("早餐", "午餐", "晚餐", "加餐")

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                meals.forEach { meal ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (mealType == meal) Color(0xFFECFDF5) else Color(0xFFF1F5F9),
                                RoundedCornerShape(6.dp)
                            )
                            .border(
                                1.dp,
                                if (mealType == meal) Color(0xFF10B981) else Color.Transparent,
                                RoundedCornerShape(6.dp)
                            )
                            .clickable { mealType = meal }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = meal,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (mealType == meal) Color(0xFF10B981) else Color(0xFF334155)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = foodName,
                onValueChange = { foodName = it },
                label = { Text("吃了什么食物？(如：小米南瓜粥，清炒时蔬)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("food_name_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF10B981),
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "评估该食物对胃酸阻抗的安全星级",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1B4332)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FoodSafetyChoice(
                    label = "🟩 舒适安全",
                    isSelected = safetyLevel == 0,
                    activeColor = Color(0xFF10B981),
                    desc = "如苏打、粥、中性蔬果",
                    modifier = Modifier.weight(1f),
                    onClick = { safetyLevel = 0 }
                )
                FoodSafetyChoice(
                    label = "🟨 温和适中",
                    isSelected = safetyLevel == 1,
                    activeColor = Color(0xFFF59E0B),
                    desc = "如普通面食、白肉",
                    modifier = Modifier.weight(1f),
                    onClick = { safetyLevel = 1 }
                )
                FoodSafetyChoice(
                    label = "🟥 诱发高危",
                    isSelected = safetyLevel == 2,
                    activeColor = Color(0xFFEF4444),
                    desc = "重油、过饱、酸、咖啡因",
                    modifier = Modifier.weight(1f),
                    onClick = { safetyLevel = 2 }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("补充细节 (选填，如：过饱、醋放多了)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("food_notes_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF10B981),
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (foodName.isNotBlank()) {
                        onSave(mealType, foodName, safetyLevel, notes)
                        foodName = ""
                        notes = ""
                        showSavedToast = true
                    }
                },
                enabled = foodName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_food_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Save")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("安全存入饮食备忘", fontWeight = FontWeight.Bold)
                }
            }

            AnimatedVisibility(visible = showSavedToast) {
                Text(
                    text = "✓ 膳食评级已安全存入本地",
                    color = Color(0xFF10B981),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    textAlign = TextAlign.Center
                )
                LaunchedEffect(showSavedToast) {
                    delay(2000)
                    showSavedToast = false
                }
            }
        }
    }
}

@Composable
fun FoodSafetyChoice(
    label: String,
    isSelected: Boolean,
    activeColor: Color,
    desc: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(
                if (isSelected) activeColor.copy(alpha = 0.08f) else Color(0xFFF1F5F9),
                RoundedCornerShape(10.dp)
            )
            .border(
                1.dp,
                if (isSelected) activeColor else Color.Transparent,
                RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) activeColor else Color(0xFF334155),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                fontSize = 8.sp,
                color = Color(0xFF64748B),
                lineHeight = 10.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// 3. 药物打卡表单
@Composable
fun MedicationForm(
    onSave: (String, String, String) -> Unit
) {
    var medName by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("1片") }
    var notes by remember { mutableStateOf("") }
    var showSavedToast by remember { mutableStateOf(false) }

    val presetMeds = listOf(
        "奥美平/雷贝拉唑 (PPI抑酸)",
        "达喜铝碳酸镁 (中和保护)",
        "莫沙必利 (饭前促胃动力)",
        "碳酸氢钠 (应急碱化)"
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "点击快速填充标准消化科常用制剂",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF6366F1),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            // 常用临床药物快捷块
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        presetMeds.take(2).forEach { med ->
                            PresetMedChip(
                                label = med,
                                isSelected = medName == med,
                                onClick = { medName = med }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        presetMeds.drop(2).forEach { med ->
                            PresetMedChip(
                                label = med,
                                isSelected = medName == med,
                                onClick = { medName = med }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = medName,
                onValueChange = { medName = it },
                label = { Text("药物名称 (如：奥美拉唑，艾司奥美拉唑)") },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("med_name_input"),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF6366F1),
                    unfocusedBorderColor = Color(0xFFE2E8F0)
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = dosage,
                    onValueChange = { dosage = it },
                    label = { Text("每次剂量 (如：1粒，2片)") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("med_dosage_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6366F1),
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    ),
                    singleLine = true
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("备注 (如：餐前30分)") },
                    modifier = Modifier
                        .weight(1.5f)
                        .testTag("med_notes_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF6366F1),
                        unfocusedBorderColor = Color(0xFFE2E8F0)
                    ),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (medName.isNotBlank()) {
                        onSave(medName, dosage, notes)
                        medName = ""
                        notes = ""
                        showSavedToast = true
                    }
                },
                enabled = medName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_med_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Save")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("登记服药打卡", fontWeight = FontWeight.Bold)
                }
            }

            AnimatedVisibility(visible = showSavedToast) {
                Text(
                    text = "✓ 用药行为已安全记录在设备中",
                    color = Color(0xFF6366F1),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    textAlign = TextAlign.Center
                )
                LaunchedEffect(showSavedToast) {
                    delay(2000)
                    showSavedToast = false
                }
            }
        }
    }
}

@Composable
fun PresetMedChip(label: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(
                if (isSelected) Color(0xFFEEF2FF) else Color(0xFFF1F5F9),
                RoundedCornerShape(8.dp)
            )
            .border(
                1.dp,
                if (isSelected) Color(0xFF6366F1) else Color.Transparent,
                RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label.split(" ")[0], // 只截取短名称展示
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color(0xFF6366F1) else Color(0xFF475569)
        )
    }
}

// 4. Feeds 卡片样式定义
@Composable
fun SymptomLogCard(
    record: SymptomRecord,
    dateStr: String,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFFEF2F2), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "症状",
                    tint = Color(0xFFEF4444)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = record.symptomType,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFFEF2F2), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "${record.severity} 级严重度",
                            fontSize = 9.sp,
                            color = Color(0xFFEF4444),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (record.notes.isNotBlank()) {
                    Text(text = "备注: ${record.notes}", fontSize = 11.sp, color = Color(0xFF64748B))
                }
                Text(text = dateStr, fontSize = 9.sp, color = Color(0xFF94A3B8))
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = Color(0xFFCBD5E1),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun FoodLogCard(
    record: FoodRecord,
    dateStr: String,
    onDelete: () -> Unit
) {
    val ratingColor = when (record.safetyLevel) {
        0 -> Color(0xFF10B981)
        1 -> Color(0xFFF59E0B)
        else -> Color(0xFFEF4444)
    }
    val safetyText = when (record.safetyLevel) {
        0 -> "舒适安全"
        1 -> "温和适中"
        else -> "诱发反流"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(ratingColor.copy(alpha = 0.08f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "饮食",
                    tint = ratingColor
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "[${record.mealType}] ${record.foodName}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(ratingColor.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = safetyText,
                            fontSize = 9.sp,
                            color = ratingColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (record.notes.isNotBlank()) {
                    Text(text = "备注: ${record.notes}", fontSize = 11.sp, color = Color(0xFF64748B))
                }
                Text(text = dateStr, fontSize = 9.sp, color = Color(0xFF94A3B8))
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = Color(0xFFCBD5E1),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun MedicationLogCard(
    record: MedicationRecord,
    dateStr: String,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFEEF2FF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "药物",
                    tint = Color(0xFF6366F1)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = record.medName,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFEEF2FF), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = record.dosage,
                            fontSize = 9.sp,
                            color = Color(0xFF6366F1),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                if (record.notes.isNotBlank()) {
                    Text(text = "用法: ${record.notes}", fontSize = 11.sp, color = Color(0xFF64748B))
                }
                Text(text = dateStr, fontSize = 9.sp, color = Color(0xFF94A3B8))
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = Color(0xFFCBD5E1),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
