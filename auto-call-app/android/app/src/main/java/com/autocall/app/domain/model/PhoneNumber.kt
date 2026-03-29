package com.autocall.app.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 电话号码实体
 */
@Entity(tableName = "phone_numbers")
data class PhoneNumber(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val number: String,           // 手机号码
    val status: NumberStatus = NumberStatus.PENDING,  // 状态
    val callResult: String? = null,  // 拨打结果
    val callTime: Long? = null,      // 拨打时间
    val createdAt: Long = System.currentTimeMillis()
)

/ * 电话号码状态 */
enum class NumberStatus {
    PENDING,      // 待拨打
    CALLING,      // 拨打中
    COMPLETED,    // 已完成
    FAILED        // 失败
}

/**
 * 通话结果枚举
 */
enum class CallResult(val displayName: String) {
    CONNECTED("已接通"),
    NOT_CONNECTED("未接通"),
    BUSY("通话中"),
    EMPTY_NUMBER("空号"),
    REJECTED("拒接"),
    CANNOT_CALL("无法拨打"),
    UNKNOWN("未知")
}