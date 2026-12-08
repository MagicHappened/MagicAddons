package org.magic.magicaddons.ui.widgets.config

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.client.gui.GuiGraphicsExtractor
import net.minecraft.client.input.CharacterEvent
import net.minecraft.client.input.KeyEvent
import net.minecraft.client.input.MouseButtonEvent
import org.magic.magicaddons.Common
import org.magic.magicaddons.data.config.IntSetting
import org.magic.magicaddons.ui.OverlayContext
import org.magic.magicaddons.ui.widgets.TextField
import kotlin.math.roundToInt

class IntSettingWidget(
    private val setting: IntSetting,
    overlays: OverlayContext
) : SettingWidget<Int>(setting, overlays) {

    override val controlWidth: Int = VALUE_BOX_WIDTH
    override val controlHeight: Int = FIELD_HEIGHT

    private var isDraggingBar = false

    private val valueBox = TextField(VALUE_BOX_WIDTH, FIELD_HEIGHT).also {
        it.setMaxLength(12)
        it.isFramed = true
        it.value = setting.valueText(setting.value)
        it.setResponder { typed ->
            setting.valueFromText(typed)?.let { number -> setting.value = number.coerceIn(setting.range) }
        }
    }

    override fun layoutControl() {
        valueBox.x = controlLeft()
        valueBox.y = controlTop()
        showValueInBox()
    }

    private fun showValueInBox() {
        if (!valueBox.isFocused) valueBox.value = setting.valueText(setting.value)
    }

    override fun belowTextHeight(): Int = BAR_HEIGHT + KNOB_OVERHANG * 2

    private fun barTop(): Int = belowTextTop() + KNOB_OVERHANG
    private fun barLeft(): Int = belowTextLeft()
    private fun barWidth(): Int = belowTextWidth()

    private fun valueFraction(): Float {
        val span = (setting.range.last - setting.range.first).toFloat()
        if (span <= 0f) return 0f
        return ((setting.value - setting.range.first) / span).coerceIn(0f, 1f)
    }

    private fun setValueFromBarPosition(mouseX: Double) {
        val span = setting.range.last - setting.range.first
        if (span <= 0) return

        val barFraction = ((mouseX - barLeft()) / barWidth().toDouble()).coerceIn(0.0, 1.0)
        val steps = (barFraction * span / setting.step).roundToInt()
        setting.value = (setting.range.first + steps * setting.step).coerceIn(setting.range)
        showValueInBox()
    }

    private fun isOverBar(mouseX: Double, mouseY: Double): Boolean =
        mouseX >= barLeft() && mouseX <= barLeft() + barWidth() &&
                mouseY >= belowTextTop() && mouseY <= belowTextTop() + belowTextHeight()

    override fun renderControl(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        valueBox.render(graphics)
    }

    override fun renderBelowText(graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, delta: Float) {
        val filledWidth = (barWidth() * valueFraction()).toInt()
        val top = barTop()

        graphics.fill(barLeft(), top, barLeft() + barWidth(), top + BAR_HEIGHT, Common.UI.BORDER_COLOR)
        graphics.fill(barLeft(), top, barLeft() + filledWidth, top + BAR_HEIGHT, Common.UI.ACCENT_COLOR)

        val knobX = (barLeft() + filledWidth - KNOB_WIDTH / 2).coerceIn(barLeft(), barLeft() + barWidth() - KNOB_WIDTH)
        graphics.fill(knobX, top - KNOB_OVERHANG, knobX + KNOB_WIDTH, top + BAR_HEIGHT + KNOB_OVERHANG, Common.UI.TEXT_COLOR)
    }

    override fun controlClicked(event: MouseButtonEvent, doubled: Boolean): Boolean {
        if (valueBox.mouseClicked(event, doubled)) return true

        commitTypedValue()

        if (event.button() == 0 && isOverBar(event.x, event.y)) {
            isDraggingBar = true
            setValueFromBarPosition(event.x)
            return true
        }
        return false
    }

    override fun mouseDragged(event: MouseButtonEvent, dragX: Double, dragY: Double): Boolean {
        if (!isDraggingBar) return super.mouseDragged(event, dragX, dragY)
        setValueFromBarPosition(event.x)
        return true
    }

    override fun mouseReleased(event: MouseButtonEvent): Boolean {
        if (!isDraggingBar) return super.mouseReleased(event)
        isDraggingBar = false
        return true
    }

    override fun mouseScrolled(mouseX: Double, mouseY: Double, scrollX: Double, scrollY: Double): Boolean {
        if (super.mouseScrolled(mouseX, mouseY, scrollX, scrollY)) return true
        if (!setting.mouseScrollEnabled) return false
        if (!isOverBar(mouseX, mouseY) || scrollY == 0.0) return false

        val direction = if (scrollY > 0) 1 else -1
        setting.value = (setting.value + direction * setting.step).coerceIn(setting.range)
        showValueInBox()
        return true
    }

    override fun dropFocus() {
        commitTypedValue()
        super.dropFocus()
    }

    override fun charTyped(event: CharacterEvent): Boolean =
        valueBox.charTyped(event) || super.charTyped(event)

    override fun keyPressed(event: KeyEvent): Boolean {
        if (valueBox.isFocused && (event.key() == InputConstants.KEY_RETURN || event.key() == InputConstants.KEY_NUMPADENTER)) {
            commitTypedValue()
            return true
        }
        return valueBox.keyPressed(event) || super.keyPressed(event)
    }

    private fun commitTypedValue() {
        if (!valueBox.isFocused) return
        valueBox.isFocused = false

        val typed = setting.valueFromText(valueBox.value)
        if (typed != null) setting.value = typed.coerceIn(setting.range)
        valueBox.value = setting.valueText(setting.value)
    }

    private companion object {
        const val VALUE_BOX_WIDTH: Int = 46
        const val BAR_HEIGHT: Int = 4
        const val KNOB_WIDTH: Int = 3
        const val KNOB_OVERHANG: Int = 2
    }
}
