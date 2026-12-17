package net.horizonsend.ion.server.features.progression.skins

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent
import io.papermc.paper.datacomponent.DataComponentTypes
import net.horizonsend.ion.common.database.schema.misc.PlayerSettings
import net.horizonsend.ion.common.database.schema.misc.SLPlayer
import net.horizonsend.ion.common.extensions.success
import net.horizonsend.ion.common.extensions.userError
import net.horizonsend.ion.common.utils.miscellaneous.toCreditsString
import net.horizonsend.ion.server.core.registration.registries.CustomItemRegistry.Companion.customItem
import net.horizonsend.ion.server.features.cache.PlayerCache
import net.horizonsend.ion.server.features.cache.PlayerSettingsCache.getSettingOrThrow
import net.horizonsend.ion.server.features.cache.PlayerSettingsCache.setSetting
import net.horizonsend.ion.server.features.progression.PlayerXPLevelCache
import net.horizonsend.ion.server.listener.SLEventListener
import net.horizonsend.ion.server.miscellaneous.registrations.persistence.NamespacedKeys
import net.horizonsend.ion.server.miscellaneous.utils.Tasks
import net.horizonsend.ion.server.miscellaneous.utils.hasEnoughMoney
import net.horizonsend.ion.server.miscellaneous.utils.slPlayerId
import net.horizonsend.ion.server.miscellaneous.utils.withdrawMoney
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.EventPriority
import org.bukkit.event.entity.EntityPickupItemEvent
import org.bukkit.event.entity.PlayerDeathEvent
import org.bukkit.event.inventory.InventoryCloseEvent
import org.bukkit.event.player.PlayerDropItemEvent
import org.bukkit.event.player.PlayerItemHeldEvent
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.event.player.PlayerSwapHandItemsEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.litote.kmongo.addToSet

const val SKIN_PROFILE_COUNT = 3

object Skins : SLEventListener() {
	/** Level skins stay unlocked after prestiging, since prestiging resets level to 1 */
	fun Skin.isRequirementMet(player: Player): Boolean {
		val cached = PlayerXPLevelCache[player]
		return cached.prestige >= requiredPrestige && (cached.level >= requiredLevel || cached.prestige > 0)
	}

	/** Level and prestige skins unlock on their own. Skins with a price, or with no requirement at all, have to be bought or claimed. */
	fun Skin.isOwned(player: Player): Boolean = PlayerCache[player].skins.contains(name) ||
		(creditCost == 0 && (requiredLevel > 0 || requiredPrestige > 0) && isRequirementMet(player))

	fun getSelected(player: Player, slot: SkinSlot): Skin? {
		val profile = player.getSettingOrThrow(PlayerSettings::skinProfiles)[player.getSettingOrThrow(PlayerSettings::skinProfile)]
		return Skin.entries.firstOrNull { it.name == profile[slot.name] }
	}

	/** Sets the skin for the slot in the active profile, null being the default look */
	fun select(player: Player, slot: SkinSlot, skin: Skin?) {
		val profiles = player.getSettingOrThrow(PlayerSettings::skinProfiles).toMutableList()
		val index = player.getSettingOrThrow(PlayerSettings::skinProfile)

		profiles[index] = if (skin == null) profiles[index] - slot.name else profiles[index] + (slot.name to skin.name)
		player.setSetting(PlayerSettings::skinProfiles, profiles)

		refresh(player)
	}

	fun purchase(player: Player, skin: Skin) = Tasks.async {
		if (!skin.isRequirementMet(player) || skin.isOwned(player)) return@async

		if (skin.creditCost > 0 && (!player.hasEnoughMoney(skin.creditCost) || !player.withdrawMoney(skin.creditCost).transactionSuccess())) {
			player.userError("You need ${skin.creditCost.toCreditsString()} to buy ${skin.title}.")
			return@async
		}

		SLPlayer.updateById(player.slPlayerId, addToSet(SLPlayer::skins, skin.name))
		PlayerCache[player].skins = PlayerCache[player].skins + skin.name

		player.success("Unlocked ${skin.title}.")
		Tasks.sync { select(player, skin.slot, skin) }
	}

	/** Sets every skinnable item the player carries to their active profile, or the default look if they don't own the skin */
	fun refresh(player: Player) {
		if (!player.isOnline) return
		val inventory = player.inventory

		for (index in 0 until inventory.size) {
			val item = inventory.getItem(index) ?: continue
			val slot = SkinSlot[item] ?: continue
			val skin = getSelected(player, slot)?.takeIf { it.isOwned(player) }

			if (applySkin(item, skin)) inventory.setItem(index, item)
		}
	}

	/** Applies the skin to the item, or restores the default look when null. Returns false if nothing changed. */
	fun applySkin(item: ItemStack, skin: Skin?): Boolean {
		if (item.persistentDataContainer.get(NamespacedKeys.SKIN, PersistentDataType.STRING) == skin?.name) return false

		if (skin == null) {
			val default = item.customItem?.constructItemStack() ?: ItemStack(item.type)
			default.getData(DataComponentTypes.ITEM_MODEL)?.let { item.setData(DataComponentTypes.ITEM_MODEL, it) }
			default.getData(DataComponentTypes.EQUIPPABLE)?.let { item.setData(DataComponentTypes.EQUIPPABLE, it) }
			item.editPersistentDataContainer { it.remove(NamespacedKeys.SKIN) }
			return true
		}

		item.setData(DataComponentTypes.ITEM_MODEL, NamespacedKeys.packKey(skin.model))
		if (skin.equipmentAsset != null) item.getData(DataComponentTypes.EQUIPPABLE)?.let {
			item.setData(DataComponentTypes.EQUIPPABLE, it.toBuilder().assetId(NamespacedKeys.packKey(skin.equipmentAsset)).build())
		}
		item.editPersistentDataContainer { it.set(NamespacedKeys.SKIN, PersistentDataType.STRING, skin.name) }
		return true
	}

	// Re-check against the holder whenever an item could have reached a new player or slot

	@EventHandler(priority = EventPriority.MONITOR)
	fun onJoin(event: PlayerJoinEvent) = refresh(event.player)

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	fun onArmorChange(event: PlayerArmorChangeEvent) = Tasks.sync { refresh(event.player) }

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	fun onItemHeld(event: PlayerItemHeldEvent) = Tasks.sync { refresh(event.player) }

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	fun onSwapHands(event: PlayerSwapHandItemsEvent) = Tasks.sync { refresh(event.player) }

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	fun onPickup(event: EntityPickupItemEvent) {
		val player = event.entity as? Player ?: return
		Tasks.sync { refresh(player) }
	}

	// Restore the default look when an item leaves the player

	@EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
	fun onDrop(event: PlayerDropItemEvent) {
		val item = event.itemDrop.itemStack
		if (applySkin(item, null)) event.itemDrop.itemStack = item
	}

	@EventHandler(priority = EventPriority.MONITOR)
	fun onDeath(event: PlayerDeathEvent) {
		event.drops.forEach { applySkin(it, null) }
	}

	@EventHandler(priority = EventPriority.MONITOR)
	fun onInventoryClose(event: InventoryCloseEvent) {
		val player = event.player as? Player ?: return
		val top = event.view.topInventory

		// Menus have no holder, and their icons are not real items
		if (top.holder != null) for (index in 0 until top.size) {
			val item = top.getItem(index) ?: continue
			if (applySkin(item, null)) top.setItem(index, item)
		}

		// Covers items taken out of the container. Player caches are already cleared on disconnect.
		if (event.reason != InventoryCloseEvent.Reason.DISCONNECT) refresh(player)
	}
}
