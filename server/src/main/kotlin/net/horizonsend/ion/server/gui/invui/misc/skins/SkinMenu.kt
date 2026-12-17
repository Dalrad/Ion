package net.horizonsend.ion.server.gui.invui.misc.skins

import net.horizonsend.ion.common.database.schema.misc.PlayerSettings
import net.horizonsend.ion.server.features.cache.PlayerSettingsCache.getSettingOrThrow
import net.horizonsend.ion.server.features.cache.PlayerSettingsCache.setSetting
import net.horizonsend.ion.server.features.gui.GuiItem
import net.horizonsend.ion.server.features.gui.GuiItems
import net.horizonsend.ion.server.features.gui.GuiText
import net.horizonsend.ion.server.features.progression.skins.SKIN_PROFILE_COUNT
import net.horizonsend.ion.server.features.progression.skins.SkinSlot
import net.horizonsend.ion.server.features.progression.skins.Skins
import net.horizonsend.ion.server.features.progression.skins.Skins.isOwned
import net.horizonsend.ion.server.gui.invui.InvUIWindowWrapper
import net.horizonsend.ion.server.gui.invui.utils.buttons.makeGuiButton
import net.horizonsend.ion.server.miscellaneous.utils.updateDisplayName
import net.horizonsend.ion.server.miscellaneous.utils.updateLore
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor.DARK_GRAY
import net.kyori.adventure.text.format.NamedTextColor.GRAY
import net.kyori.adventure.text.format.NamedTextColor.WHITE
import org.bukkit.entity.Player
import xyz.xenondevs.invui.gui.Gui
import xyz.xenondevs.invui.item.Item
import xyz.xenondevs.invui.window.Window

class SkinMenu(viewer: Player) : InvUIWindowWrapper(viewer) {
	override fun buildWindow(): Window {
		// One character per SkinSlot, in declaration order
		val gui = Gui.normal()
			.setStructure(
				"z z a z e z i z z",
				"z z b z f z j z z",
				"z z c z g z k z z",
				"z z d z h z l z z",
				"z m n o p q r s z",
				"x z z z P z z z z"
			)
			.addIngredient('z', GuiItems.blankItem)
			.addIngredient('x', parentOrBackButton())
			.addIngredient('P', profileButton())

		SkinSlot.entries.forEachIndexed { index, slot -> gui.addIngredient('a' + index, slotButton(slot)) }

		return normalWindow(gui.build())
	}

	override fun buildTitle(): Component = GuiText("Item Skins")
		.setSlotOverlay(
			". . # . # . # . .",
			". . # . # . # . .",
			". . # . # . # . .",
			". . # . # . # . .",
			". # # # # # # # .",
			"# . . . # . . . ."
		)
		.build()

	private fun slotButton(slot: SkinSlot): Item {
		val selected = Skins.getSelected(viewer, slot)
		val icon = slot.createIcon()
		Skins.applySkin(icon, selected)

		icon.updateDisplayName(slot.title).updateLore(listOf(
			text("Skin: ", GRAY).append(if (selected == null) text("Default", WHITE) else text(selected.title, selected.color)),
			text("Owned: ${slot.skins.count { it.isOwned(viewer) }} / ${slot.skins.size}", GRAY),
			Component.empty(),
			text("Click to change skin", DARK_GRAY)
		))

		return icon.makeGuiButton { _, _ -> SkinSelectionMenu(viewer, slot).openGui(this) }
	}

	private fun profileButton(): Item {
		val profile = viewer.getSettingOrThrow(PlayerSettings::skinProfile)

		return GuiItem.LIST.makeItem(text("Skin Profile ${profile + 1} / $SKIN_PROFILE_COUNT", WHITE))
			.updateLore(listOf(text("Click to switch profile", DARK_GRAY)))
			.makeGuiButton { _, _ ->
				viewer.setSetting(PlayerSettings::skinProfile, (profile + 1) % SKIN_PROFILE_COUNT)
				Skins.refresh(viewer)
				openGui()
			}
	}
}
