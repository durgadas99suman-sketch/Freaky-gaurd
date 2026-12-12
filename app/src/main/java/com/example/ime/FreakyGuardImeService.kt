package com.example.ime

import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.FreakyGuardApp
import com.example.MainActivity
import com.example.domain.LocalKeywordDetector
import com.example.ui.theme.FreakyGuardTheme

class FreakyGuardImeService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val store = ViewModelStore()

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    private val isSensitiveFieldState = mutableStateOf(false)
    private val isSearchActionState = mutableStateOf(false)

    // Strictly volatile in-memory rolling token buffer (never persisted, cleared on field change)
    private val rollingBuffer = StringBuilder()

    private val app: FreakyGuardApp
        get() = application as FreakyGuardApp

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)
    }

    override fun onCreateInputView(): View {
        val decorView = window?.window?.decorView
        decorView?.setViewTreeLifecycleOwner(this)
        decorView?.setViewTreeViewModelStoreOwner(this)
        decorView?.setViewTreeSavedStateRegistryOwner(this)

        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@FreakyGuardImeService)
            setViewTreeViewModelStoreOwner(this@FreakyGuardImeService)
            setViewTreeSavedStateRegistryOwner(this@FreakyGuardImeService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)

            setContent {
                val settings by app.repository.currentSettings.collectAsState()
                val sensitive by isSensitiveFieldState
                val isSearch by isSearchActionState

                FreakyGuardTheme {
                    FreakyGuardKeyboardView(
                        isProtectionArmed = settings.isProtectionEnabled,
                        isSensitiveField = sensitive,
                        hapticsEnabled = settings.isHapticsEnabled,
                        isSearchAction = isSearch,
                        onCommitChar = ::handleCommitChar,
                        onBackspace = ::handleBackspace,
                        onEnter = ::handleEnterAction,
                        onOpenApp = ::openMainApp,
                    )
                }
            }
        }
    }

    override fun onStartInput(attribute: EditorInfo?, restarting: Boolean) {
        super.onStartInput(attribute, restarting)
        resetInputState(attribute)
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        resetInputState(info)
    }

    override fun onWindowShown() {
        super.onWindowShown()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }

    override fun onWindowHidden() {
        super.onWindowHidden()
        rollingBuffer.clear()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
    }

    override fun onFinishInput() {
        super.onFinishInput()
        rollingBuffer.clear()
        isSensitiveFieldState.value = false
    }

    override fun onDestroy() {
        rollingBuffer.clear()
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        store.clear()
        super.onDestroy()
    }

    private fun resetInputState(info: EditorInfo?) {
        rollingBuffer.clear()
        val inputType = info?.inputType ?: 0
        isSensitiveFieldState.value = LocalKeywordDetector.isSensitiveInputField(inputType)

        val action = (info?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        isSearchActionState.value = action == EditorInfo.IME_ACTION_SEARCH ||
            action == EditorInfo.IME_ACTION_GO
    }

    private fun handleCommitChar(text: String) {
        val ic = currentInputConnection ?: return
        ic.commitText(text, 1)

        // Never inspect passwords or sensitive fields
        if (isSensitiveFieldState.value) {
            rollingBuffer.clear()
            return
        }

        val settings = app.repository.currentSettings.value
        if (!settings.isProtectionEnabled) {
            rollingBuffer.clear()
            return
        }

        rollingBuffer.append(text)
        if (rollingBuffer.length > 64) {
            rollingBuffer.delete(0, rollingBuffer.length - 64)
        }

        inspectBufferAndTriggerIfFlagged()
    }

    private fun handleBackspace() {
        val ic = currentInputConnection ?: return
        val selected = ic.getSelectedText(0)
        if (!selected.isNullOrEmpty()) {
            ic.commitText("", 1)
            rollingBuffer.clear()
        } else {
            ic.deleteSurroundingText(1, 0)
            if (rollingBuffer.isNotEmpty()) {
                rollingBuffer.deleteCharAt(rollingBuffer.length - 1)
            }
        }
    }

    private fun handleEnterAction() {
        if (!isSensitiveFieldState.value && app.repository.currentSettings.value.isProtectionEnabled) {
            inspectBufferAndTriggerIfFlagged()
        }
        rollingBuffer.clear()

        val ic = currentInputConnection ?: return
        val editorInfo = currentInputEditorInfo
        val action = (editorInfo?.imeOptions ?: 0) and EditorInfo.IME_MASK_ACTION
        val handled = when (action) {
            EditorInfo.IME_ACTION_SEARCH,
            EditorInfo.IME_ACTION_GO,
            EditorInfo.IME_ACTION_SEND,
            EditorInfo.IME_ACTION_DONE,
            EditorInfo.IME_ACTION_NEXT -> ic.performEditorAction(action)
            else -> false
        }
        if (!handled) {
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
        }
    }

    private fun inspectBufferAndTriggerIfFlagged() {
        val activeKeywords = app.repository.activeKeywordTerms.value
        val matched = LocalKeywordDetector.findMatch(
            buffer = rollingBuffer.toString(),
            activeKeywords = activeKeywords,
        )
        if (matched != null) {
            rollingBuffer.clear()
            app.detectionOrchestrator.triggerDetection(
                matchedKeyword = matched,
                isTest = false,
                allowBackgroundLaunch = true,
            )
        }
    }

    private fun openMainApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
        }
    }
}
