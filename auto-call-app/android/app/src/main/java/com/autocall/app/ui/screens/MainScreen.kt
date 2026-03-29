package com.autocall.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.autocall.app.domain.model.CallResult
import com.autocall.app.domain.model.NumberStatus
import com.autocall.app.domain.model.PhoneNumber
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel()
) {
    val context = LocalContext.current
    val phoneNumbers by viewModel.phoneNumbers.collectAsState()
    val taskState by viewModel.taskState.collectAsState()
    val currentNumber by viewModel.currentNumber.collectAsState()
    val totalCount by viewModel.totalCount.collectAsState()
    val completedCount by viewModel.completedCount.collectAsState()
    val callInterval by viewModel.callInterval.collectAsState()
    val simCard by viewModel.simCard.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var newNumber by remember { mutableStateOf("") }

    // 文件选择器
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            viewModel.importExcel(it)
            Toast.makeText(context, "正在导入...", Toast.LENGTH_SHORT).show()
        }
    }

    // 权限请求
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            Toast.makeText(context, "权限已授予", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "需要电话权限才能自动拨打", Toast.LENGTH_LONG).show()
        }
    }

    // 检查并请求权限
    fun checkPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_PHONE_STATE
        )
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.READ_MEDIA_IMAGES)
        } else {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }

        val notGranted = permissions.filter {
            ContextCompat.checkSelfPermission(context, it) != PackageManager.PERMISSION_GRANTED
        }

        if (notGranted.isNotEmpty()) {
            permissionLauncher.launch(notGranted.toTypedArray())
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("自动外呼助手") },
                actions = {
                    IconButton(onClick = { showSettingsDialog = true }) {
                        Icon(Icons.Default.Settings, contentDescription = "设置")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    icon = { Icon(Icons.Default.Phone, contentDescription = "号码") },
                    label = { Text("号码") },
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 }
                )
                NavigationBarItem(
                    icon = { Icon(Icons.Default.History, contentDescription = "记录") },
                    label = { Text("记录") },
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 }
                )
            }
        },
        floatingActionButton = {
            when (selectedTab) {
                0 -> {
                    // 号码页面：导入和添加按钮
                    Column(horizontalAlignment = Alignment.End) {
                        FloatingActionButton(
                            onClick = { showAddDialog = true },
                            containerColor = MaterialTheme.colorScheme.secondary
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "添加号码")
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        FloatingActionButton(
                            onClick = { filePicker.launch(arrayOf("*/*")) }
                        ) {
                            Icon(Icons.Default.FileOpen, contentDescription = "导入Excel")
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // 状态卡片
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("总号码数", style = MaterialTheme.typography.labelMedium)
                            Text("$totalCount", style = MaterialTheme.typography.headlineMedium)
                        }
                        Column {
                            Text("已完成", style = MaterialTheme.typography.labelMedium)
                            Text("$completedCount", style = MaterialTheme.typography.headlineMedium)
                        }
                        Column {
                            Text("间隔", style = MaterialTheme.typography.labelMedium)
                            Text("${callInterval}秒", style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // 当前状态
                    currentNumber?.let { number ->
                        Text(
                            "正在拨打: ${number.number}",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // 控制按钮
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        when (taskState) {
                            is CallTaskState.Idle -> {
                                Button(
                                    onClick = {
                                        checkPermissions()
                                        viewModel.startAutoCall()
                                    },
                                    enabled = totalCount > 0
                                ) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("开始")
                                }
                            }
                            is CallTaskState.Running -> {
                                Button(
                                    onClick = { viewModel.pauseAutoCall() }
                                ) {
                                    Icon(Icons.Default.Pause, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("暂停")
                                }
                                Button(
                                    onClick = { viewModel.stopAutoCall() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("停止")
                                }
                            }
                            is CallTaskState.Paused -> {
                                Button(onClick = { viewModel.resumeAutoCall() }) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("继续")
                                }
                                Button(
                                    onClick = { viewModel.stopAutoCall() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.error
                                    )
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("停止")
                                }
                            }
                        }
                    }
                }
            }

            // 内容区域
            when (selectedTab) {
                0 -> PhoneListScreen(phoneNumbers, viewModel)
                1 -> CallRecordsScreen(phoneNumbers)
            }
        }
    }

    // 添加号码对话框
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("添加号码") },
            text = {
                OutlinedTextField(
                    value = newNumber,
                    onValueChange = { newNumber = it },
                    label = { Text("手机号码") },
                    placeholder = { Text("请输入11位手机号") }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newNumber.length == 11) {
                            viewModel.addNumber(newNumber)
                            newNumber = ""
                            showAddDialog = false
                        }
                    }
                ) {
                    Text("添加")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("取消")
                }
            }
        )
    }

    // 设置对话框
    if (showSettingsDialog) {
        SettingsDialog(
            callInterval = callInterval,
            simCard = simCard,
            onIntervalChange = { viewModel.setCallInterval(it) },
            onSimCardChange = { viewModel.setSimCard(it) },
            onDismiss = { showSettingsDialog = false }
        )
    }
}

@Composable
fun PhoneListScreen(
    phoneNumbers: List<PhoneNumber>,
    viewModel: MainViewModel
) {
    if (phoneNumbers.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("暂无号码，请导入Excel或手动添加", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(phoneNumbers, key = { it.id }) { number ->
                PhoneNumberItem(
                    number = number,
                    onDelete = { viewModel.deleteNumber(number) }
                )
            }
        }
    }
}

@Composable
fun PhoneNumberItem(
    number: PhoneNumber,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = number.number,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold
                )
                Row {
                    StatusChip(number.status)
                    number.callResult?.let { result ->
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = result,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "删除",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
fun StatusChip(status: NumberStatus) {
    val (color, text) = when (status) {
        NumberStatus.PENDING -> MaterialTheme.colorScheme.surfaceVariant to "待拨打"
        NumberStatus.CALLING -> MaterialTheme.colorScheme.primary to "拨打中"
        NumberStatus.COMPLETED -> MaterialTheme.colorScheme.tertiary to "已完成"
        NumberStatus.FAILED -> MaterialTheme.colorScheme.error to "失败"
    }

    Surface(
        color = color,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
fun CallRecordsScreen(phoneNumbers: List<PhoneNumber>) {
    val completedNumbers = phoneNumbers.filter { it.status == NumberStatus.COMPLETED }
    
    if (completedNumbers.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("暂无通话记录", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(completedNumbers, key = { it.id }) { number ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = number.number,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = number.callResult ?: "未知",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        number.callTime?.let { time ->
                            Text(
                                text = java.text.SimpleDateFormat("MM-dd HH:mm", java.util.Locale.getDefault())
                                    .format(java.util.Date(time)),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsDialog(
    callInterval: Int,
    simCard: Int,
    onIntervalChange: (Int) -> Unit,
    onSimCardChange: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var intervalValue by remember { mutableIntStateOf(callInterval) }
    var simCardValue by remember { mutableIntStateOf(simCard) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("设置") },
        text = {
            Column {
                // 拨打间隔
                Text("拨打间隔: ${intervalValue}秒", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = intervalValue.toFloat(),
                    onValueChange = { intervalValue = it.toInt() },
                    valueRange = 30f..600f,
                    steps = 18
                )

                Spacer(modifier = Modifier.height(16.dp))

                // SIM卡选择
                Text("默认SIM卡", style = MaterialTheme.typography.bodyMedium)
                Row {
                    FilterChip(
                        selected = simCardValue == 0,
                        onClick = { simCardValue = 0 },
                        label = { Text("卡1") }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    FilterChip(
                        selected = simCardValue == 1,
                        onClick = { simCardValue = 1 },
                        label = { Text("卡2") }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onIntervalChange(intervalValue)
                    onSimCardChange(simCardValue)
                    onDismiss()
                }
            ) {
                Text("保存")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}