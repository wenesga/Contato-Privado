/*
 * Campo de texto de uma linha feito com o EditText do Android, no mesmo visual do AppTextField.
 * O EditText faz o texto rolar junto com o cursor e com a alça de seleção nos dois lados,
 * o que o campo do Compose não faz quando o texto passa da largura.
 */

package ch.abwesend.privatecontacts.view.components.inputs

import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.lerp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun NativeTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    var focused by remember { mutableStateOf(false) }
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentKeyboardActions by rememberUpdatedState(keyboardActions)
    val focusManager = LocalFocusManager.current

    val colors = MaterialTheme.colorScheme
    val textColor = colors.onSurface.toArgb()
    val accentColor = colors.primary.toArgb()
    val labelColor = when {
        isError -> colors.error
        focused -> colors.primary
        else -> colors.onSurfaceVariant
    }
    val labelRaised by animateFloatAsState(if (focused || value.isNotEmpty()) 1f else 0f, label = "labelRaised")
    val labelStyle = lerp(MaterialTheme.typography.bodyLarge, MaterialTheme.typography.bodySmall, labelRaised)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .heightIn(min = 56.dp)
            .background(colors.surfaceContainerLowest, appTextFieldShape)
            .border(1.dp, appFilledFieldBorderColor(focused, isError), appTextFieldShape)
            .alpha(if (enabled) 1f else 0.38f),
    ) {
        leadingIcon?.let { Box(modifier = Modifier.padding(start = 12.dp)) { IconColor(colors.onSurfaceVariant, it) } }
        Box(modifier = Modifier.weight(1f).heightIn(min = 56.dp)) {
            label?.let {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 16.dp, end = 16.dp, top = lerp(18.dp, 8.dp, labelRaised))
                ) {
                    CompositionLocalProvider(LocalContentColor provides labelColor, LocalTextStyle provides labelStyle) {
                        it()
                    }
                }
            }
            AndroidView(
                modifier = Modifier.fillMaxWidth().align(Alignment.BottomStart),
                factory = { context ->
                    val density = context.resources.displayMetrics.density
                    EditText(context).apply {
                        background = null
                        setText(value)
                        setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
                        setPadding((16 * density).toInt(), (25 * density).toInt(), (16 * density).toInt(), (8 * density).toInt())
                        setSingleLine(true)
                        inputType = keyboardOptions.toInputType()
                        imeOptions = keyboardOptions.toImeOptions()
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            textCursorDrawable = GradientDrawable().apply {
                                setColor(accentColor)
                                setSize((2 * density).toInt(), 0)
                            }
                        }
                        setOnFocusChangeListener { view, hasFocus ->
                            focused = hasFocus
                            // o foco pedido pelo Compose (focusRequester) não abre o teclado sozinho
                            if (hasFocus) view.post {
                                context.getSystemService(InputMethodManager::class.java).showSoftInput(view, 0)
                            }
                        }
                        setOnEditorActionListener { view, actionId, _ ->
                            currentKeyboardActions.run(actionId, focusManager)
                            if (actionId == EditorInfo.IME_ACTION_DONE) {
                                // o teclado do Compose não fecha o teclado aberto por um EditText
                                context.getSystemService(InputMethodManager::class.java)
                                    .hideSoftInputFromWindow(view.windowToken, 0)
                                view.clearFocus()
                            }
                            true
                        }
                        addTextChangedListener(object : TextWatcher {
                            override fun afterTextChanged(editable: Editable?) {
                                currentOnValueChange(editable?.toString().orEmpty())
                            }
                            override fun beforeTextChanged(text: CharSequence?, start: Int, count: Int, after: Int) = Unit
                            override fun onTextChanged(text: CharSequence?, start: Int, before: Int, count: Int) = Unit
                        })
                    }
                },
                update = { editText ->
                    // só troca o texto quando ele mudou de fora, para o cursor não pular
                    if (editText.text.toString() != value) {
                        val selection = editText.selectionEnd.coerceAtMost(value.length)
                        editText.setText(value)
                        editText.setSelection(selection)
                    }
                    editText.isEnabled = enabled
                    editText.setTextColor(textColor)
                    editText.highlightColor = (accentColor and 0x00FFFFFF) or 0x55000000
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        // alças de seleção na cor de destaque do app, não na do sistema
                        editText.textSelectHandle?.mutate()?.let { it.setTint(accentColor); editText.setTextSelectHandle(it) }
                        editText.textSelectHandleLeft?.mutate()?.let { it.setTint(accentColor); editText.setTextSelectHandleLeft(it) }
                        editText.textSelectHandleRight?.mutate()?.let { it.setTint(accentColor); editText.setTextSelectHandleRight(it) }
                    }
                },
            )
        }
        trailingIcon?.let { Box(modifier = Modifier.padding(end = 4.dp)) { IconColor(colors.onSurfaceVariant, it) } }
    }
}

@Composable
private fun IconColor(color: androidx.compose.ui.graphics.Color, content: @Composable () -> Unit) =
    CompositionLocalProvider(LocalContentColor provides color, content = content)

private fun KeyboardOptions.toInputType(): Int {
    val type = when (keyboardType) {
        KeyboardType.Phone -> InputType.TYPE_CLASS_PHONE
        KeyboardType.Number -> InputType.TYPE_CLASS_NUMBER
        KeyboardType.Email -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        KeyboardType.Uri -> InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_URI
        else -> InputType.TYPE_CLASS_TEXT
    }
    val capitalization = when (capitalization) {
        KeyboardCapitalization.Words -> InputType.TYPE_TEXT_FLAG_CAP_WORDS
        KeyboardCapitalization.Sentences -> InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        KeyboardCapitalization.Characters -> InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
        else -> 0
    }
    val isText = type and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_TEXT
    return if (isText) type or capitalization else type
}

private fun KeyboardOptions.toImeOptions(): Int {
    val action = when (imeAction) {
        ImeAction.Next -> EditorInfo.IME_ACTION_NEXT
        ImeAction.Search -> EditorInfo.IME_ACTION_SEARCH
        ImeAction.Go -> EditorInfo.IME_ACTION_GO
        ImeAction.Send -> EditorInfo.IME_ACTION_SEND
        else -> EditorInfo.IME_ACTION_DONE
    }
    return action or EditorInfo.IME_FLAG_NO_EXTRACT_UI
}

/** repete o comportamento do campo do Compose: Next passa ao próximo campo, Done fecha o teclado */
private fun KeyboardActions.run(actionId: Int, focusManager: androidx.compose.ui.focus.FocusManager) {
    val scope = object : KeyboardActionScope {
        override fun defaultKeyboardAction(imeAction: ImeAction) {
            when (imeAction) {
                ImeAction.Next -> focusManager.moveFocus(FocusDirection.Next)
                else -> focusManager.clearFocus()
            }
        }
    }
    val (customAction, imeAction) = when (actionId) {
        EditorInfo.IME_ACTION_NEXT -> onNext to ImeAction.Next
        EditorInfo.IME_ACTION_SEARCH -> onSearch to ImeAction.Search
        EditorInfo.IME_ACTION_GO -> onGo to ImeAction.Go
        EditorInfo.IME_ACTION_SEND -> onSend to ImeAction.Send
        else -> onDone to ImeAction.Done
    }
    if (customAction != null) scope.customAction() else scope.defaultKeyboardAction(imeAction)
}
