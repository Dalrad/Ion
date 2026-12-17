package net.horizonsend.ion.server.features.progression.skins

import net.horizonsend.ion.server.core.registration.IonRegistryKey
import net.horizonsend.ion.server.core.registration.keys.CustomItemKeys
import net.horizonsend.ion.server.core.registration.registries.CustomItemRegistry.Companion.customItem
import net.horizonsend.ion.server.features.custom.items.CustomItem
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.Component.text
import net.kyori.adventure.text.format.NamedTextColor.AQUA
import net.kyori.adventure.text.format.NamedTextColor.GOLD
import net.kyori.adventure.text.format.NamedTextColor.GRAY
import net.kyori.adventure.text.format.NamedTextColor.RED
import net.kyori.adventure.text.format.NamedTextColor.YELLOW
import net.kyori.adventure.text.format.TextColor
import org.bukkit.Material
import org.bukkit.inventory.ItemStack

private const val CYBERPUNK_LORE = "Dark violet plating with neon light strips. Built for crews who want to be seen."
private const val FARMER_LORE = "Frontier homestead gear: sun-faded shell, denim and leather work boots."
private const val COSMO_LORE = "White exploration suit with indigo panels and gold trim."
private const val MIANBAO_LORE = "Sandstone plates over a dark undersuit, in the colours of the Mianbao ships."
private const val SCULK_LORE = "Deepslate plating grown over with sculk. Something glows behind the ribs."

enum class Skin(
	val slot: SkinSlot,
	val title: String,
	val color: TextColor,
	val lore: String,
	val model: String,
	val equipmentAsset: String? = null,
	val requiredLevel: Int = 0,
	val requiredPrestige: Int = 0,
	val creditCost: Int = 0
) {
	POWER_ARMOR_HELMET_PRESTIGE(
		SkinSlot.POWER_ARMOR_HELMET, "Prestige Helmet", GOLD,
		"Gold plated and marked with a four-point star.",
		"power_armor/power_armor_helmet_prestige", "power_armor_prestige"
	),
	BLASTER_PISTOL_GOLD(
		SkinSlot.BLASTER_PISTOL, "Gold Pistol", GOLD,
		"Standard pistol frame with the slide refinished in polished gold.",
		"weapon/blaster/blaster_pistol_gold"
	),

	POWER_ARMOR_HELMET_CYBERPUNK(SkinSlot.POWER_ARMOR_HELMET, "Cyberpunk Helmet", TextColor.color(0x8E2CF0), CYBERPUNK_LORE, "power_armor/power_armor_helmet_cyberpunk", "power_armor_cyberpunk"),
	POWER_ARMOR_CHESTPLATE_CYBERPUNK(SkinSlot.POWER_ARMOR_CHESTPLATE, "Cyberpunk Chestplate", TextColor.color(0x8E2CF0), CYBERPUNK_LORE, "power_armor/power_armor_chestplate_cyberpunk", "power_armor_cyberpunk"),
	POWER_ARMOR_LEGGINGS_CYBERPUNK(SkinSlot.POWER_ARMOR_LEGGINGS, "Cyberpunk Leggings", TextColor.color(0x8E2CF0), CYBERPUNK_LORE, "power_armor/power_armor_leggings_cyberpunk", "power_armor_cyberpunk"),
	POWER_ARMOR_BOOTS_CYBERPUNK(SkinSlot.POWER_ARMOR_BOOTS, "Cyberpunk Boots", TextColor.color(0x8E2CF0), CYBERPUNK_LORE, "power_armor/power_armor_boots_cyberpunk", "power_armor_cyberpunk"),

	POWER_ARMOR_HELMET_FARMER(SkinSlot.POWER_ARMOR_HELMET, "Farmer Helmet", TextColor.color(0x9CAF88), FARMER_LORE, "power_armor/power_armor_helmet_farmer", "power_armor_farmer"),
	POWER_ARMOR_CHESTPLATE_FARMER(SkinSlot.POWER_ARMOR_CHESTPLATE, "Farmer Chestplate", TextColor.color(0x9CAF88), FARMER_LORE, "power_armor/power_armor_chestplate_farmer", "power_armor_farmer"),
	POWER_ARMOR_LEGGINGS_FARMER(SkinSlot.POWER_ARMOR_LEGGINGS, "Farmer Leggings", TextColor.color(0x9CAF88), FARMER_LORE, "power_armor/power_armor_leggings_farmer", "power_armor_farmer"),
	POWER_ARMOR_BOOTS_FARMER(SkinSlot.POWER_ARMOR_BOOTS, "Farmer Boots", TextColor.color(0x9CAF88), FARMER_LORE, "power_armor/power_armor_boots_farmer", "power_armor_farmer"),

	POWER_ARMOR_HELMET_COSMO(SkinSlot.POWER_ARMOR_HELMET, "Cosmic Explorer Helmet", TextColor.color(0x5A5FD6), COSMO_LORE, "power_armor/power_armor_helmet_cosmo", "power_armor_cosmo"),
	POWER_ARMOR_CHESTPLATE_COSMO(SkinSlot.POWER_ARMOR_CHESTPLATE, "Cosmic Explorer Chestplate", TextColor.color(0x5A5FD6), COSMO_LORE, "power_armor/power_armor_chestplate_cosmo", "power_armor_cosmo"),
	POWER_ARMOR_LEGGINGS_COSMO(SkinSlot.POWER_ARMOR_LEGGINGS, "Cosmic Explorer Leggings", TextColor.color(0x5A5FD6), COSMO_LORE, "power_armor/power_armor_leggings_cosmo", "power_armor_cosmo"),
	POWER_ARMOR_BOOTS_COSMO(SkinSlot.POWER_ARMOR_BOOTS, "Cosmic Explorer Boots", TextColor.color(0x5A5FD6), COSMO_LORE, "power_armor/power_armor_boots_cosmo", "power_armor_cosmo"),

	POWER_ARMOR_HELMET_MIANBAO(SkinSlot.POWER_ARMOR_HELMET, "Mianbao Helmet", TextColor.color(0xD8C08A), MIANBAO_LORE, "power_armor/power_armor_helmet_mianbao", "power_armor_mianbao"),
	POWER_ARMOR_CHESTPLATE_MIANBAO(SkinSlot.POWER_ARMOR_CHESTPLATE, "Mianbao Chestplate", TextColor.color(0xD8C08A), MIANBAO_LORE, "power_armor/power_armor_chestplate_mianbao", "power_armor_mianbao"),
	POWER_ARMOR_LEGGINGS_MIANBAO(SkinSlot.POWER_ARMOR_LEGGINGS, "Mianbao Leggings", TextColor.color(0xD8C08A), MIANBAO_LORE, "power_armor/power_armor_leggings_mianbao", "power_armor_mianbao"),
	POWER_ARMOR_BOOTS_MIANBAO(SkinSlot.POWER_ARMOR_BOOTS, "Mianbao Boots", TextColor.color(0xD8C08A), MIANBAO_LORE, "power_armor/power_armor_boots_mianbao", "power_armor_mianbao"),

	POWER_ARMOR_HELMET_SCULK(SkinSlot.POWER_ARMOR_HELMET, "Sculk Warden Helmet", TextColor.color(0x29DFEB), SCULK_LORE, "power_armor/power_armor_helmet_sculk", "power_armor_sculk"),
	POWER_ARMOR_CHESTPLATE_SCULK(SkinSlot.POWER_ARMOR_CHESTPLATE, "Sculk Warden Chestplate", TextColor.color(0x29DFEB), SCULK_LORE, "power_armor/power_armor_chestplate_sculk", "power_armor_sculk"),
	POWER_ARMOR_LEGGINGS_SCULK(SkinSlot.POWER_ARMOR_LEGGINGS, "Sculk Warden Leggings", TextColor.color(0x29DFEB), SCULK_LORE, "power_armor/power_armor_leggings_sculk", "power_armor_sculk"),
	POWER_ARMOR_BOOTS_SCULK(SkinSlot.POWER_ARMOR_BOOTS, "Sculk Warden Boots", TextColor.color(0x29DFEB), SCULK_LORE, "power_armor/power_armor_boots_sculk", "power_armor_sculk"),
}

/** Order matches the main menu layout: power armor, space suit, tools and clock, then blasters. */
enum class SkinSlot(
	val title: Component,
	val customItems: List<IonRegistryKey<CustomItem, out CustomItem>> = listOf(),
	val material: Material? = null
) {
	POWER_ARMOR_HELMET(text("Power Helmet", GOLD), listOf(CustomItemKeys.POWER_ARMOR_HELMET)),
	POWER_ARMOR_CHESTPLATE(text("Power Chestplate", GOLD), listOf(CustomItemKeys.POWER_ARMOR_CHESTPLATE)),
	POWER_ARMOR_LEGGINGS(text("Power Leggings", GOLD), listOf(CustomItemKeys.POWER_ARMOR_LEGGINGS)),
	POWER_ARMOR_BOOTS(text("Power Boots", GOLD), listOf(CustomItemKeys.POWER_ARMOR_BOOTS)),

	SPACE_SUIT_HELMET(text("Space Suit Helmet", AQUA), material = Material.CHAINMAIL_HELMET),
	SPACE_SUIT_CHESTPLATE(text("Space Suit Chestplate", AQUA), material = Material.CHAINMAIL_CHESTPLATE),
	SPACE_SUIT_LEGGINGS(text("Space Suit Leggings", AQUA), material = Material.CHAINMAIL_LEGGINGS),
	SPACE_SUIT_BOOTS(text("Space Suit Boots", AQUA), material = Material.CHAINMAIL_BOOTS),

	POWER_DRILL(text("Power Drill", YELLOW), listOf(CustomItemKeys.POWER_DRILL_BASIC, CustomItemKeys.POWER_DRILL_ENHANCED, CustomItemKeys.POWER_DRILL_ADVANCED)),
	POWER_CHAINSAW(text("Power Chainsaw", YELLOW), listOf(CustomItemKeys.POWER_CHAINSAW_BASIC, CustomItemKeys.POWER_CHAINSAW_ENHANCED, CustomItemKeys.POWER_CHAINSAW_ADVANCED)),
	POWER_HOE(text("Power Hoe", YELLOW), listOf(CustomItemKeys.POWER_HOE_BASIC, CustomItemKeys.POWER_HOE_ENHANCED, CustomItemKeys.POWER_HOE_ADVANCED)),
	CLOCK(text("Clock", GRAY), material = Material.CLOCK),

	BLASTER_PISTOL(text("Blaster Pistol", RED), listOf(CustomItemKeys.BLASTER_PISTOL)),
	BLASTER_REVOLVER(text("Blaster Revolver", RED), listOf(CustomItemKeys.BLASTER_REVOLVER)),
	BLASTER_RIFLE(text("Blaster Rifle", RED), listOf(CustomItemKeys.BLASTER_RIFLE)),
	SUBMACHINE_BLASTER(text("Submachine Blaster", RED), listOf(CustomItemKeys.SUBMACHINE_BLASTER)),
	BLASTER_SHOTGUN(text("Blaster Shotgun", RED), listOf(CustomItemKeys.BLASTER_SHOTGUN)),
	BLASTER_SNIPER(text("Blaster Sniper", RED), listOf(CustomItemKeys.BLASTER_SNIPER)),
	BLASTER_CANNON(text("Blaster Cannon", RED), listOf(CustomItemKeys.BLASTER_CANNON));

	val skins get() = Skin.entries.filter { it.slot == this }

	/** The basic, unskinned item, used as the menu icon */
	fun createIcon(): ItemStack = customItems.firstOrNull()?.getValue()?.constructItemStack() ?: ItemStack(material!!)

	companion object {
		operator fun get(item: ItemStack): SkinSlot? {
			val customKey = item.customItem?.key
			return entries.firstOrNull { if (customKey != null) customKey in it.customItems else it.material == item.type }
		}
	}
}
