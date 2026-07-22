package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.GerdViewModel
import java.util.Calendar
import java.util.Date

@Composable
fun DashboardTab(
    viewModel: GerdViewModel,
    modifier: Modifier = Modifier
) {
    val soothingIndex by viewModel.soothingIndex.collectAsState()
    val customAdvice by viewModel.customAdvice.collectAsState()
    val habits by viewModel.habitsState.collectAsState()
    
    val symptoms by viewModel.symptoms.collectAsState()
    val foods by viewModel.foods.collectAsState()
    val medications by viewModel.medications.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC)) // GerdBackground
            .verticalScroll(scrollState)
            .padding(16.dp)
    ) {
        // 顶层医疗隐私提示
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
                .background(Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                .padding(vertical = 6.dp, horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Info,
                contentDescription = "安全保护",
                tint = Color(0xFF475569),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "本地优先：您的健康数据100%保存在本设备，绝不上传云端",
                fontSize = 11.sp,
                color = Color(0xFF475569),
                fontWeight = FontWeight.Medium
            )
        }

        // 疗愈横幅
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_gerd_banner),
                    contentDescription = "胃食管反流疗愈横幅",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                // 蒙层加文案
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.15f))
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Column {
                        Text(
                            text = "胃食管反流病 (GERD) 日常自管",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "少食多餐 · 避开高危 · 科学物理舒缓",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // 舒缓状态仪表盘
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "今日胃部舒缓指数",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF334155)
                )
                Spacer(modifier = Modifier.height(12.dp))

                // 环形评分
                val scoreColor = when {
                    soothingIndex >= 80 -> Color(0xFF10B981) // 舒适安全绿色
                    soothingIndex >= 60 -> Color(0xFFF59E0B) // 中度危机橙色
                    else -> Color(0xFFEF4444) // 触发高危红色
                }
                
                val scoreTitleStr = when {
                    soothingIndex >= 80 -> "状态极佳"
                    soothingIndex >= 60 -> "稍有不适"
                    else -> "警惕：强反流危机"
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(120.dp)
                        .background(scoreColor.copy(alpha = 0.08f), CircleShape)
                        .border(4.dp, scoreColor.copy(alpha = 0.2f), CircleShape)
                        .padding(4.dp)
                        .border(2.dp, scoreColor, CircleShape)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$soothingIndex",
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Black,
                            color = scoreColor,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = scoreTitleStr,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "该指数由您的日常症状、打卡习惯和饮食高危度共同决定，数值越高说明患处粘膜受胃酸侵蚀风险越低。",
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
        }

        // 动态医嘱与指南 (临床规则引擎输出)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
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
                        imageVector = Icons.Default.Info,
                        contentDescription = "自自管建议",
                        tint = Color(0xFF0F766E),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "专属临床自我管理建议",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F766E)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = customAdvice,
                    fontSize = 13.sp,
                    color = Color(0xFF1E293B),
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }

        // 医生提示及日常健康打卡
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
                    text = "胃食管反流·今日生活物理干预",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Text(
                    text = "（以下物理防御手段可直接提升幽门与食管下括约肌阻抗力）",
                    fontSize = 11.sp,
                    color = Color(0xFF94A3B8),
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                HabitRow(
                    title = "🛏️ 抬高床头 15 厘米",
                    desc = "利用身体坡度物理减缓胃液向上倒流",
                    checked = habits["bed_head"] ?: false,
                    onCheckedChange = { viewModel.toggleHabit("bed_head") },
                    testTag = "habit_bed_head"
                )
                Divider(color = Color(0xFFF1F5F9))
                HabitRow(
                    title = "🌙 睡前 3 小时绝不吃东西",
                    desc = "避免入睡后胃部发酵，高压力排酸",
                    checked = habits["no_food_3h"] ?: false,
                    onCheckedChange = { viewModel.toggleHabit("no_food_3h") },
                    testTag = "habit_no_food_3h"
                )
                Divider(color = Color(0xFFF1F5F9))
                HabitRow(
                    title = "🚶‍♂️ 饭后 3 小时绝不直接躺下",
                    desc = "重力是最好的防反流大坝，饭后宜慢走",
                    checked = habits["no_lie_after_meal"] ?: false,
                    onCheckedChange = { viewModel.toggleHabit("no_lie_after_meal") },
                    testTag = "habit_no_lie_after"
                )
                Divider(color = Color(0xFFF1F5F9))
                HabitRow(
                    title = "👕 穿着极其宽松的衣物",
                    desc = "降低腹腔内压力，缓解胃部束缚张力",
                    checked = habits["loose_clothing"] ?: false,
                    onCheckedChange = { viewModel.toggleHabit("loose_clothing") },
                    testTag = "habit_loose_cloth"
                )
            }
        }

        // 今日统计总览
        val todayStart = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val todaySymptomsCount = symptoms.count { it.timestamp >= todayStart }
        val todayFoodsCount = foods.count { it.timestamp >= todayStart }
        val todayMedsCount = medications.count { it.timestamp >= todayStart }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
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
                    text = "今日记录足迹",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B),
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatBubble(label = "症状日志", value = "$todaySymptomsCount 次", color = Color(0xFF0D9488))
                    StatBubble(label = "饮食安全", value = "$todayFoodsCount 次", color = Color(0xFF10B981))
                    StatBubble(label = "服药打卡", value = "$todayMedsCount 次", color = Color(0xFF6366F1))
                }
            }
        }
    }
}

@Composable
fun HabitRow(
    title: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange() }
            .padding(vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = desc,
                fontSize = 11.sp,
                color = Color(0xFF64748B)
            )
        }
        Checkbox(
            checked = checked,
            onCheckedChange = { onCheckedChange() },
            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
        )
    }
}

@Composable
fun StatBubble(
    label: String,
    value: String,
    color: Color
) {
    Box(
        modifier = Modifier
            .width(95.dp)
            .background(color.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .border(1.dp, color.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = label, fontSize = 11.sp, color = Color(0xFF64748B))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = color)
        }
    }
}
