package com.example.bijoyhelper

import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.inputmethod.InputConnection
import android.widget.Toast

class BijoyKeyboardService : InputMethodService() {

    private var isG_Pressed = false
    private var isEnglishMode = false
    private var pendingVowel = "" // ি, ে, ৈ, ো, ৌ এর জন্য বাফার

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        val ic = currentInputConnection ?: return super.onKeyDown(keyCode, event)

        val metaState = event.metaState
        val isCtrl = (metaState and KeyEvent.META_CTRL_ON) != 0
        val isShift = event.isShiftPressed
        val isAlt = (metaState and KeyEvent.META_ALT_ON) != 0

        // ভাষা পরিবর্তন (Ctrl + M)
        if (isCtrl && keyCode == KeyEvent.KEYCODE_M) {
            if (event.repeatCount == 0) {
                isEnglishMode = !isEnglishMode
                pendingVowel = ""
                isG_Pressed = false
                val mode = if (isEnglishMode) "English Mode" else "Bijoy Mode"
                Toast.makeText(applicationContext, mode, Toast.LENGTH_SHORT).show()
            }
            return true
        }

        if (isEnglishMode) return super.onKeyDown(keyCode, event)

        // সংখ্যা হ্যান্ডলিং
        if (keyCode in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9) {
            handleNumbers(keyCode, ic, isShift, isAlt)
            return true
        }

        when (keyCode) {
            // G বাটন (যুক্তবর্ণের লিঙ্কর বা দাড়ি)
            KeyEvent.KEYCODE_G -> {
                if (isShift) { 
                    ic.commitText("।", 1)
                    isG_Pressed = false 
                } else { 
                    isG_Pressed = true 
                }
                return true
            }

            // কার-চিহ্ন যা বর্ণের আগে বসে (ি, ে, ৈ, ো, ৌ)
            KeyEvent.KEYCODE_D -> { // ই, ি
                if (isG_Pressed) { ic.commitText("ই", 1); isG_Pressed = false }
                else { pendingVowel = "ি" }
                return true
            }
            KeyEvent.KEYCODE_C -> { // এ, ে, ঐ, ৈ
                if (isG_Pressed) { ic.commitText(if (isShift) "ঐ" else "এ", 1); isG_Pressed = false }
                else { pendingVowel = if (isShift) "ৈ" else "ে" }
                return true
            }
            KeyEvent.KEYCODE_X -> { // ও, ো, ঔ, ৌ
                if (isG_Pressed) { ic.commitText(if (isShift) "ঔ" else "ও", 1); isG_Pressed = false }
                else { pendingVowel = if (isShift) "ৌ" else "ো" }
                return true
            }

            // সরাসরি বসা কার-চিহ্ন (া, ু, ূ, ৃ)
            KeyEvent.KEYCODE_F -> {
                if (isShift) ic.commitText("অ", 1)
                else if (isG_Pressed) { ic.commitText("আ", 1); isG_Pressed = false }
                else ic.commitText("া", 1)
                return true
            }
            KeyEvent.KEYCODE_S -> {
                if (isG_Pressed) { ic.commitText(if (isShift) "ঊ" else "উ", 1); isG_Pressed = false }
                else ic.commitText(if (isShift) "ূ" else "ু", 1)
                return true
            }
            KeyEvent.KEYCODE_A -> {
                if (isShift) ic.commitText("ঋ", 1) else ic.commitText("ৃ", 1)
                isG_Pressed = false
                return true
            }

            // ব্যঞ্জনবর্ণসমূহ
            KeyEvent.KEYCODE_Q -> { handleConsonant(ic, if (isShift) "ং" else "ঙ"); if (isAlt) ic.commitText("ঁ", 1); return true }
            KeyEvent.KEYCODE_W -> { handleConsonant(ic, if (isShift) "য়" else "য"); return true }
            KeyEvent.KEYCODE_E -> { handleConsonant(ic, if (isShift) "ঢ" else "ড"); return true }
            KeyEvent.KEYCODE_R -> { handleConsonant(ic, if (isShift) "ফ" else "প"); return true }
            KeyEvent.KEYCODE_T -> { handleConsonant(ic, if (isShift) "ঠ" else "ট"); return true }
            KeyEvent.KEYCODE_Y -> { handleConsonant(ic, if (isShift) "ছ" else "চ"); return true }
            KeyEvent.KEYCODE_U -> { handleConsonant(ic, if (isShift) "ঝ" else "জ"); return true }
            KeyEvent.KEYCODE_I -> { handleConsonant(ic, if (isShift) "ঞ" else "হ"); return true }
            KeyEvent.KEYCODE_O -> { handleConsonant(ic, if (isShift) "ঘ" else "গ"); return true }
            KeyEvent.KEYCODE_P -> { handleConsonant(ic, if (isShift) "ঢ়" else "ড়"); return true }
            KeyEvent.KEYCODE_H -> { handleConsonant(ic, if (isShift) "ভ" else "ব"); return true }
            KeyEvent.KEYCODE_J -> { handleConsonant(ic, if (isShift) "খ" else "ক"); return true }
            KeyEvent.KEYCODE_K -> { handleConsonant(ic, if (isShift) "থ" else "ত"); return true }
            KeyEvent.KEYCODE_L -> { handleConsonant(ic, if (isShift) "ধ" else "দ"); return true }
            KeyEvent.KEYCODE_V -> { handleConsonant(ic, if (isShift) "ল" else "র"); return true }
            KeyEvent.KEYCODE_B -> { handleConsonant(ic, if (isShift) "ণ" else "ন"); return true }
            KeyEvent.KEYCODE_M -> { handleConsonant(ic, if (isShift) "শ" else "ম"); return true }
            KeyEvent.KEYCODE_N -> { handleConsonant(ic, if (isShift) "ষ" else "স"); return true }

            // র-ফলা এবং য-ফলা (Z বাটন)
            KeyEvent.KEYCODE_Z -> {
                ic.commitText("্", 1)
                ic.commitText(if (isShift) "য" else "র", 1)
                flushVowelBuffer(ic) // ফলা যুক্ত হওয়ার পর কার বসবে (যেমন: প্রি)
                isG_Pressed = false
                return true
            }

            // বিশেষ চিহ্ন ও বিবিধ
            KeyEvent.KEYCODE_SEMICOLON -> {
                when {
                    isAlt -> ic.commitText("ৎ", 1)
                    isShift -> ic.commitText("ঃ", 1)
                    else -> ic.commitText(";", 1)
                }
                isG_Pressed = false
                return true
            }

            KeyEvent.KEYCODE_SPACE, KeyEvent.KEYCODE_ENTER -> {
                pendingVowel = ""
                isG_Pressed = false
                return super.onKeyDown(keyCode, event)
            }

            KeyEvent.KEYCODE_DEL -> {
                if (pendingVowel.isNotEmpty()) { pendingVowel = ""; return true }
                isG_Pressed = false
                return super.onKeyDown(keyCode, event)
            }

            else -> return super.onKeyDown(keyCode, event)
        }
    }

    private fun handleConsonant(ic: InputConnection, text: String) {
        if (isG_Pressed) {
            ic.commitText("্", 1) // হসন্ত দিয়ে যুক্ত করা
            ic.commitText(text, 1)
            isG_Pressed = false
            // যুক্তবর্ণের কাজ শেষ হলে বাফারে থাকা কার বসিয়ে দেওয়া
            flushVowelBuffer(ic)
        } else {
            ic.commitText(text, 1) // সাধারণ বর্ণ
            flushVowelBuffer(ic) // বর্ণ বসার পর কার বসবে
        }
    }

    private fun flushVowelBuffer(ic: InputConnection) {
        if (pendingVowel.isNotEmpty()) {
            ic.commitText(pendingVowel, 1)
            pendingVowel = ""
        }
    }

    private fun handleNumbers(keyCode: Int, ic: InputConnection, shift: Boolean, alt: Boolean) {
        val bnNum = arrayOf("০", "১", "২", "৩", "৪", "৫", "৬", "৭", "৮", "৯")
        val enNum = arrayOf("0", "1", "2", "3", "4", "5", "6", "7", "8", "9")
        val symbols = arrayOf(")", "!", "@", "#", "$", "%", "^", "&", "*", "(")
        val index = keyCode - KeyEvent.KEYCODE_0
        
        when {
            alt -> ic.commitText(enNum[index], 1)
            shift -> ic.commitText(symbols[index], 1)
            else -> ic.commitText(bnNum[index], 1)
        }
    }
}
