package com.autocall.app.ui.screens

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.autocall.app.data.local.AppDatabase
import com.autocall.app.data.repository.PhoneRepository
import com.autocall.app.data.repository.SettingsRepository
import com.autocall.app.domain.model.NumberStatus
import com.autocall.app.domain.model.PhoneNumber
import com.autocall.app.util.ExcelUtils
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

sealed class CallTaskState {
    object Idle : CallTaskState()
    object Running : CallTaskState()
    object Paused : CallTaskState()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val phoneRepository = PhoneRepository(database.phoneNumberDao())
    private val settingsRepository = SettingsRepository(application)

    // 号码列表
    val phoneNumbers: StateFlow<List<PhoneNumber>> = phoneRepository.getAllNumbers()
        .stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    // 外呼任务状态
    private val _taskState = MutableStateFlow<CallTaskState>(CallTaskState.Idle)
    val taskState: StateFlow<CallTaskState> = _taskState.asStateFlow()

    // 当前正在拨打的号码
    private val _currentNumber = MutableStateFlow<PhoneNumber?>(null)
    val currentNumber: StateFlow<PhoneNumber?> = _currentNumber.asStateFlow()

    // 统计
    private val _totalCount = MutableStateFlow(0)
    val totalCount: StateFlow<Int> = _totalCount.asStateFlow()

    private val _completedCount = MutableStateFlow(0)
    val completedCount: StateFlow<Int> = _completedCount.asStateFlow()

    // 设置
    val callInterval = settingsRepository.callInterval.stateIn(viewModelScope, SharingStarted.Lazily, 60)
    val simCard = settingsRepository.simCard.stateIn(viewModelScope, SharingStarted.Lazily, 0)

    private var callJob: Job? = null

    init {
        viewModelScope.launch {
            phoneNumbers.collect { numbers ->
                _totalCount.value = numbers.size
                _completedCount.value = numbers.count { it.status == NumberStatus.COMPLETED }
            }
        }
    }

    /**
     * 导入Excel文件
     */
    fun importExcel(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>()
            val numbers = ExcelUtils.readPhoneNumbers(context, uri)
            if (numbers.isNotEmpty()) {
                phoneRepository.addNumbers(numbers)
            }
        }
    }

    /**
     * 手动添加号码
     */
    fun addNumber(number: String) {
        viewModelScope.launch {
            val cleanNumber = number.replace(Regex("[^0-9]"), "")
            if (cleanNumber.length == 11) {
                phoneRepository.addNumber(PhoneNumber(number = cleanNumber))
            }
        }
    }

    /**
     * 删除号码
     */
    fun deleteNumber(number: PhoneNumber) {
        viewModelScope.launch {
            phoneRepository.deleteNumber(number)
        }
    }

    /**
     * 清空所有号码
     */
    fun clearAllNumbers() {
        viewModelScope.launch {
            phoneRepository.deleteAllNumbers()
        }
    }

    /**
     * 重置所有号码状态
     */
    fun resetAllNumbers() {
        viewModelScope.launch {
            phoneRepository.resetAllNumbers()
        }
    }

    /**
     * 开始自动外呼
     */
    fun startAutoCall() {
        if (_taskState.value == CallTaskState.Running) return
        
        _taskState.value = CallTaskState.Running
        callJob = viewModelScope.launch {
            while (_taskState.value == CallTaskState.Running) {
                val nextNumber = phoneRepository.getNextPendingNumber()
                
                if (nextNumber == null) {
                    // 没有更多号码，停止任务
                    _taskState.value = CallTaskState.Idle
                    _currentNumber.value = null
                    break
                }

                // 更新状态为拨打中
                _currentNumber.value = nextNumber.copy(status = NumberStatus.CALLING)
                phoneRepository.updateNumber(nextNumber.copy(status = NumberStatus.CALLING))

                // 执行拨打
                val context = getApplication<Application>()
                val simCardChoice = settingsRepository.getSimCardSync()
                val callResult = makePhoneCall(context, nextNumber.number, simCardChoice)

                // 更新拨打结果
                val updatedNumber = nextNumber.copy(
                    status = NumberStatus.COMPLETED,
                    callResult = callResult,
                    callTime = System.currentTimeMillis()
                )
                phoneRepository.updateNumber(updatedNumber)
                _currentNumber.value = updatedNumber

                // 等待间隔时间
                val interval = settingsRepository.getCallIntervalSync() * 1000L
                delay(interval)
            }
        }
    }

    /**
     * 暂停外呼
     */
    fun pauseAutoCall() {
        _taskState.value = CallTaskState.Paused
        callJob?.cancel()
    }

    /**
     * 停止外呼
     */
    fun stopAutoCall() {
        _taskState.value = CallTaskState.Idle
        callJob?.cancel()
        _currentNumber.value = null
    }

    /**
     * 继续外呼
     */
    fun resumeAutoCall() {
        if (_taskState.value == CallTaskState.Paused) {
            startAutoCall()
        }
    }

    /**
     * 拨打电话（通过Intent打开拨号界面并自动拨打）
     */
    private fun makePhoneCall(context: Context, phoneNumber: String, simCard: Int): String {
        return try {
            // 创建拨打电话的Intent
            val intent = Intent(Intent.ACTION_CALL).apply {
                data = Uri.parse("tel:$phoneNumber")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }

            // 对于双卡手机，尝试指定SIM卡
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val telecomManager = context.getSystemService(Context.TELECOM_SERVICE) as TelecomManager
                if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.READ_PHONE_STATE) 
                    == PackageManager.PERMISSION_GRANTED) {
                    
                    val phoneAccounts = telecomManager.callCapablePhoneAccounts
                    if (phoneAccounts.size > simCard && simCard < phoneAccounts.size) {
                        val phoneAccountHandle = phoneAccounts[simCard]
                        intent.putExtra(TelecomManager.EXTRA_PHONE_ACCOUNT_HANDLE, phoneAccountHandle)
                    }
                }
            }

            // 检查权限
            if (ActivityCompat.checkSelfPermission(context, android.Manifest.permission.CALL_PHONE) 
                == PackageManager.PERMISSION_GRANTED) {
                context.startActivity(intent)
                "已拨打"
            } else {
                // 如果没有权限，打开拨号界面（需要用户确认拨打）
                val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$phoneNumber")
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(dialIntent)
                "已打开拨号界面"
            }
        } catch (e: Exception) {
            e.message ?: "拨打失败"
        }
    }

    /**
     * 更新设置
     */
    fun setCallInterval(seconds: Int) {
        viewModelScope.launch {
            settingsRepository.setCallInterval(seconds)
        }
    }

    fun setSimCard(card: Int) {
        viewModelScope.launch {
            settingsRepository.setSimCard(card)
        }
    }

    override fun onCleared() {
        super.onCleared()
        callJob?.cancel()
    }
}