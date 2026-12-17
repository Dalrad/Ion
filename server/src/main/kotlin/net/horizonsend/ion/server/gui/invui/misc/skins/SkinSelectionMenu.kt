package net.horizonsend.ion.server.gui.invui.misc.skins

import net.horizonsend.ion.common.extensions.userError
import net.horizonsend.ion.common.utils.miscellaneous.toCreditsString
import net.horizonsend.ion.common.utils.text.DEFAULT_GUI_WIDTH
import net.horizonsend.ion.common.utils.text.plainText
import net.horizonsend.ion.common.utils.text.wrap
import net.horizonsend.ion.server.features.gui.GuiItems
import net.horizonsend.ion.server.features.gui.GuiText
import net.horizonsend.ion.server.features.progression.skins.Skin
import net.horizonsend.ion.server.features.progression.skins.SkinSlot
import net.horizonsend.ion.server.features.progression.skins.Skins
import net.horizonsend.ion.server.features.progression.skins.Skins.isOwned
import net.horizonsend.ion.server.features.progression.skins.Skins.isRequirementMet
import net.horizonsend.ion.server.gui.invui.ListInvUIWindow
import net.horizonsend.ion.server.gui.invui.misc.util.ConfirmationMenu
import net.horizonsend.ion.server.gui.invui.utils.buttons.makeGuiButton
import net.horizonsend.ion.server.miscellaneous.utils.updateDisplayName
import net.horizonsend.ion.server.miscellaneous.utils.updateLore
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor.GOLD
import net.kyori.adventure.text.format.NamedTextColor.GRAY
import net.kyori.adventure.text.format.NamedTextColor.GREEN
import net.kyori.adventure.text.format.NamedTextColor.RED
import net.kyori.adventure.text.format.NamedTextColor.WHITE
import org.bukkit.entity.Player
import xyz.xenondevs.invui.gui.PagedGui
import xyz.xenondevs.invui.item.Item
import xyz.xenondevs.invui.window.Window

/** Lists the skins for one slot. A null entry is the default look. */
class SkinSelectionMenu(viewer: Player, private val slot: SkinSlot) : ListInvUIWindow<Skin?>(viewer, async = false) {
	override val listingsPerPage: Int = 18

	override fun generateEntries(): List<Skin?> = listOf(null) + slot.skins

	override fun createItem(entry: Skin?): Item {
		val icon = slot.createIcon()
		Skins.applySkin(icon, entry)

		val owned = entry?.isOwned(viewer) ?: true
		val status = when {
			Skins.getSelected(viewer, slot) == entry -> text("Selected", GREEN)
			owned -> text("Click to select", GREEN)
			!entry!!.isRequirementMet(viewer) -> text(requirementText(entry), RED)
			entry.creditCost == 0 -> text("Click to unlock", GOLD)
			else -> text("Click to buy for ${entry.creditCost.toCreditsString()}", GOLD)
		}

		val lore = if (entry == null) text("The standard issue look.", GRAY) else text(entry.lore, GRAY)
		icon.updateDisplayName(if (entry == null) text("Default", WHITE) else text(entry.title, entry.color))
			.updateLore(lore.wrap(DEFAULT_GUI_WIDTH) + Component.empty() + status)

		return icon.makeGuiButton { _, _ ->
			when {
				owned -> {
					Skins.select(viewer, slot, entry)
					openParent()
				}
				!entry!!.isRequirementMet(viewer) -> viewer.userError("${entry.title}: ${requirementText(entry)}.")
				entry.creditCost == 0 -> {
					Skins.purchase(viewer, entry)
					viewer.closeInventory()
				}
				else -> ConfirmationMenu.promptConfirmation(this, GuiText("Buy ${entry.title} for ${entry.creditCost.toCreditsString()}?")) {
					Skins.purchase(viewer, entry)
					viewer.closeInventory()
				}
			}
		}
	}

	private fun requirementText(skin: Skin) = listOfNotNull(
		if (skin.requiredLevel > 0) "level ${skin.requiredLevel}" else null,
		if (skin.requiredPrestige > 0) "prestige ${skin.requiredPrestige}" else null
	).joinToString(" and ", prefix = "Requires ")

	override fun buildWindow(): Window {
		val gui = PagedGui.items()
			.setStructure(
				"x . . . . . . . .",
				"# # # # # # # # #",
				"# # # # # # # # #",
				"< . . . . . . . >",
			)
			.addIngredient('x', parentOrBackButton())
			.addIngredient('<', GuiItems.PageLeftItem())
			.addIngredient('>', GuiItems.PageRightItem())
			.handlePaginatedMenu('#')
			.build()

		return normalWindow(gui)
	}

	override val pageNumberLine: Int = 6

	override fun buildTitle(): Component = withPageNumber(GuiText("${slot.title.plainText()} Skins")
		.setSlotOverlay(
			"# # # # # # # # #",
			". . . . . . . . .",
			". . . . . . . . .",
			"# # # # # # # # #"
		))
}
