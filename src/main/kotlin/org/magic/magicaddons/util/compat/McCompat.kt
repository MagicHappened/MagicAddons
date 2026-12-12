package org.magic.magicaddons.util.compat

import com.mojang.blaze3d.platform.InputConstants
import net.minecraft.ChatFormatting
import net.minecraft.client.Camera
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.components.ChatComponent
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.TextColor
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.Blocks
//? if >=26.3 {
/*import com.mojang.blaze3d.Blaze3D
import org.lwjgl.sdl.SDLDialog
import org.lwjgl.sdl.SDL_DialogFileCallback
import org.lwjgl.sdl.SDL_DialogFileFilter
import org.lwjgl.system.MemoryUtil
*///?} else {
import net.minecraft.util.Util
import org.lwjgl.util.tinyfd.TinyFileDialogs
//?}
import java.io.File
import java.nio.file.Path

object McCompat {

    fun currentScreen(): Screen? {
        return Minecraft.getInstance().gui.screen()
    }

    fun camera(): Camera {
        return Minecraft.getInstance().gameRenderer.mainCamera()
    }

    fun chat(): ChatComponent {
        return Minecraft.getInstance().gui.hud.chat
    }

    fun setScreen(screen: Screen?) {
        Minecraft.getInstance().gui.setScreen(screen)
    }

    fun extractDeferredSubtitles(minecraft: Minecraft) {
        minecraft.gui.hud.extractDeferredSubtitles()
    }

    fun showTitle(title: Component, fadeIn: Int, stay: Int, fadeOut: Int) {
        val hud = Minecraft.getInstance().gui.hud
        hud.setTimes(fadeIn, stay, fadeOut)
        hud.setTitle(title)
    }

    fun hudHidden(): Boolean {
        return Minecraft.getInstance().gui.hud.isHidden
    }

    fun chatColor(formatting: ChatFormatting): Int {
        return TextColor.fromLegacyFormat(formatting)?.value ?: 0xFFFFFF
    }

    fun greenStainedGlass(): Block {
        return Blocks.STAINED_GLASS.green()
    }

    fun isKeyDown(key: Int): Boolean {
        //? if >=26.3 {
        /*return InputConstants.isKeyDown(key)
        *///?} else {
        return InputConstants.isKeyDown(Minecraft.getInstance().window, key)
        //?}
    }

    fun openPath(path: Path) {
        //? if >=26.3 {
        /*Blaze3D.openPath(path)
        *///?} else {
        Util.getPlatform().openPath(path)
        //?}
    }

    fun chooseImageFile(title: String, onPicked: (File) -> Unit) {
        //? if >=26.3 {
        /*Minecraft.getInstance().execute {
            val filters = SDL_DialogFileFilter.calloc(1)
            val filterName = MemoryUtil.memUTF8("Images")
            val filterPattern = MemoryUtil.memUTF8("png;jpg;jpeg;gif")
            filters[0].name(filterName).pattern(filterPattern)

            var callback: SDL_DialogFileCallback? = null
            callback = SDL_DialogFileCallback.create { _, fileList, _ ->
                val firstPath = if (fileList == 0L) 0L else MemoryUtil.memGetAddress(fileList)
                val picked = if (firstPath == 0L) null else MemoryUtil.memUTF8(firstPath)

                filters.free()
                MemoryUtil.memFree(filterName)
                MemoryUtil.memFree(filterPattern)
                callback?.free()

                picked?.let { onPicked(File(it)) }
            }
            SDLDialog.SDL_ShowOpenFileDialog(callback, 0L, Minecraft.getInstance().window.handle(), filters, null as CharSequence?, false)
        }
        *///?} else {
        Thread({
            val picked = TinyFileDialogs.tinyfd_openFileDialog(title, "", null, "png, jpg, gif", false) ?: return@Thread
            onPicked(File(picked))
        }, "MagicAddons file picker").start()
        //?}
    }
}
