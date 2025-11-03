package com.example.b1_calculator // <-- Giữ nguyên tên package của bro

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.example.b1_calculator.databinding.ActivityMainBinding
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    // 1. Khai báo biến binding
    // Nó giúp ta truy cập các View (Button, TextView) từ file XML
    private lateinit var binding: ActivityMainBinding

    // 2. Khai báo các biến trạng thái
    private var currentInput = StringBuilder("0") // Chuỗi số đang hiển thị/nhập
    private var firstOperand: Double = 0.0      // Số hạng đầu tiên
    private var operator: String = ""           // Toán tử (+, -, *, /)
    private var isNewOperation = true        // Cờ check xem có đang nhập số mới không

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 3. Khởi tạo binding và set layout (Thay thế code template cũ)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 4. Gọi tất cả các hàm gán sự kiện click
        setupNumberClickListeners()
        setupClearClickListeners()
        setupOperatorClickListeners()
        setupEqualsClickListener()
        setupUtilityClickListeners()
    }

    // 5. Gán sự kiện cho các nút SỐ (0-9) và dấu chấm
    private fun setupNumberClickListeners() {
        binding.btn0.setOnClickListener { onNumberClicked("0") }
        binding.btn1.setOnClickListener { onNumberClicked("1") }
        binding.btn2.setOnClickListener { onNumberClicked("2") }
        binding.btn3.setOnClickListener { onNumberClicked("3") }
        binding.btn4.setOnClickListener { onNumberClicked("4") }
        binding.btn5.setOnClickListener { onNumberClicked("5") }
        binding.btn6.setOnClickListener { onNumberClicked("6") }
        binding.btn7.setOnClickListener { onNumberClicked("7") }
        binding.btn8.setOnClickListener { onNumberClicked("8") }
        binding.btn9.setOnClickListener { onNumberClicked("9") }

        binding.btnDot.setOnClickListener {
            if (!currentInput.contains(".")) {
                if (isNewOperation || currentInput.toString() == "0") {
                    currentInput.clear().append("0")
                    isNewOperation = false
                }
                currentInput.append(".")
                updateResultDisplay()
            }
        }
    }

    // 6. Hàm xử lý chung khi một nút SỐ được nhấn
    private fun onNumberClicked(number: String) {
        if (isNewOperation || currentInput.toString() == "0") {
            currentInput.clear()
            isNewOperation = false
        }
        currentInput.append(number)
        updateResultDisplay()
    }

    // 7. Gán sự kiện cho các nút XÓA (C, CE, BS)
    private fun setupClearClickListeners() {
        // BS (Backspace): Xóa số hạng đơn vị
        binding.btnBS.setOnClickListener {
            if (currentInput.length > 1) {
                currentInput.deleteCharAt(currentInput.length - 1)
            } else {
                currentInput.clear().append("0")
                isNewOperation = true
            }
            updateResultDisplay()
        }

        // CE (Clear Entry): Xóa giá trị hiện tại về 0
        binding.btnCE.setOnClickListener {
            currentInput.clear().append("0")
            isNewOperation = true
            updateResultDisplay()
        }

        // C (Clear All): Xóa toàn bộ phép toán, reset máy tính
        binding.btnC.setOnClickListener {
            currentInput.clear().append("0")
            firstOperand = 0.0
            operator = ""
            isNewOperation = true
            updateResultDisplay()
        }
    }

    // 8. Gán sự kiện cho các nút PHÉP TOÁN (+, -, x, /)
    private fun setupOperatorClickListeners() {
        binding.btnAdd.setOnClickListener { onOperatorClicked("+") }
        binding.btnSubtract.setOnClickListener { onOperatorClicked("-") }
        binding.btnMultiply.setOnClickListener { onOperatorClicked("x") }
        binding.btnDivide.setOnClickListener { onOperatorClicked("/") }
    }

    // 9. Hàm xử lý chung khi một nút PHÉP TOÁN được nhấn
    private fun onOperatorClicked(op: String) {
        // Nếu người dùng bấm liên tiếp (ví dụ 1 + 2 +) thì tính kết quả trước
        if (!isNewOperation && operator.isNotEmpty()) {
            calculate()
        }

        // Lưu số hạng đầu tiên và phép toán
        firstOperand = currentInput.toString().toDoubleOrNull() ?: 0.0
        operator = op
        isNewOperation = true // Đánh dấu để lần sau nhập số mới
    }

    // 10. Gán sự kiện cho nút DẤU BẰNG (=)
    private fun setupEqualsClickListener() {
        binding.btnEquals.setOnClickListener {
            calculate()
            operator = "" // Kết thúc phép toán
        }
    }

    // 11. Gán sự kiện cho nút TIỆN ÍCH (+/-)
    private fun setupUtilityClickListeners() {
        binding.btnPlusMinus.setOnClickListener {
            val currentValue = currentInput.toString().toDoubleOrNull() ?: 0.0
            if (currentValue != 0.0) {
                // Đảo dấu (nhân với -1)
                currentInput.clear().append(formatResult(currentValue * -1))
                updateResultDisplay()
            }
        }
    }

    // 12. HÀM TÍNH TOÁN (Bộ não)
    private fun calculate() {
        // Lấy số hạng thứ hai từ màn hình
        val secondOperand = currentInput.toString().toDoubleOrNull() ?: 0.0
        var result = 0.0

        // Thực hiện phép tính dựa trên toán tử đã lưu
        when (operator) {
            "+" -> result = firstOperand + secondOperand
            "-" -> result = firstOperand - secondOperand
            "x" -> result = firstOperand * secondOperand
            "/" -> {
                if (secondOperand == 0.0) {
                    // Xử lý lỗi chia cho 0
                    currentInput.clear().append("Error")
                    isNewOperation = true
                    operator = ""
                    updateResultDisplay()
                    return // Dừng hàm
                }
                result = firstOperand / secondOperand
            }
            else -> {
                // Không có phép toán, không làm gì cả
                return
            }
        }

        // Cập nhật trạng thái
        currentInput.clear().append(formatResult(result)) // Hiển thị kết quả
        firstOperand = result // Kết quả trở thành số hạng đầu tiên cho phép tính tiếp theo
        isNewOperation = true
        updateResultDisplay()
    }

    // 13. Hàm ĐỊNH DẠNG KẾT QUẢ (để 12.0 hiển thị là 12)
    private fun formatResult(number: Double): String {
        // Định dạng để hiển thị số nguyên nếu không có phần thập phân
        return if (number % 1 == 0.0) {
            // Là số nguyên
            number.toLong().toString()
        } else {
            // Là số thập phân, giới hạn 10 chữ số cho đẹp
            val df = DecimalFormat("#.##########")
            df.format(number)
        }
    }

    // 14. Hàm cập nhật màn hình TextView
    private fun updateResultDisplay() {
        binding.tvResult.text = currentInput.toString()
    }
}