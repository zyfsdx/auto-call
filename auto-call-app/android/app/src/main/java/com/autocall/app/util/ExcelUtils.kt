package com.autocall.app.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.autocall.app.domain.model.PhoneNumber
import org.apache.poi.ss.usermodel.*
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import java.io.InputStream

/**
 * Excel 工具类 - 解析电话号码
 */
object ExcelUtils {

    /**
     * 从 Excel 文件读取电话号码
     * @param context 上下文
     * @param uri 文件URI
     * @return 电话号码列表
     */
    fun readPhoneNumbers(context: Context, uri: Uri): List<PhoneNumber> {
        val numbers = mutableListOf<PhoneNumber>()
        
        try {
            val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
            inputStream?.use { stream ->
                val workbook = WorkbookFactory.create(stream)
                val sheet = workbook.getSheetAt(0)  // 读取第一个sheet
                
                // 遍历所有行，从第一行开始读取
                for (row in sheet) {
                    // 获取第一个单元格的值作为电话号码
                    val cell = row.getCell(0)
                    if (cell != null) {
                        val phoneNumber = extractPhoneNumber(cell)
                        if (phoneNumber != null && isValidPhoneNumber(phoneNumber)) {
                            numbers.add(PhoneNumber(number = phoneNumber))
                        }
                    }
                }
                
                workbook.close()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        
        return numbers
    }

    /**
     * 从单元格提取电话号码
     */
    private fun extractPhoneNumber(cell: Cell): String? {
        return when (cell.cellType) {
            CellType.STRING -> cell.stringCellValue?.trim()
            CellType.NUMERIC -> {
                if (CellType.NUMERIC == cell.cellType) {
                    // 去除小数点，保留整数部分
                    cell.numericCellValue.toLong().toString()
                } else null
            }
            CellType.FORMULA -> {
                try {
                    cell.numericCellValue.toLong().toString()
                } catch (e: Exception) {
                    cell.stringCellValue?.trim()
                }
            }
            else -> null
        }?.let { value ->
            // 清理电话号码，只保留数字
            value.replace(Regex("[^0-9+]"), "")
        }
    }

    /**
     * 验证电话号码格式（中国手机号）
     */
    private fun isValidPhoneNumber(number: String): Boolean {
        // 简单验证：11位数字，以1开头
        val cleanNumber = number.replace(Regex("[^0-9]"), "")
        return cleanNumber.length == 11 && cleanNumber.startsWith("1")
    }

    /**
     * 获取文件名
     */
    fun getFileName(context: Context, uri: Uri): String? {
        var result: String? = null
        if (uri.scheme == "content") {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (index >= 0) {
                        result = cursor.getString(index)
                    }
                }
            }
        }
        if (result == null) {
            result = uri.path?.let { path ->
                val cut = path.lastIndexOf('/')
                if (cut != -1) path.substring(cut + 1) else path
            }
        }
        return result
    }
}