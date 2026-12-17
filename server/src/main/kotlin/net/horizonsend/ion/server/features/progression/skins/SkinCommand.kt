package net.horizonsend.ion.server.features.progression.skins

import co.aikar.commands.PaperCommandManager
import co.aikar.commands.annotation.CommandAlias
import co.aikar.commands.annotation.CommandCompletion
import co.aikar.commands.annotation.CommandPermission
import co.aikar.commands.annotation.Default
import co.aikar.commands.annotation.Subcommand
import net.horizonsend.ion.common.database.schema.misc.SLPlayer
import net.horizonsend.ion.common.extensions.success
import net.horizonsend.ion.server.command.SLCommand
import net.horizonsend.ion.server.gui.invui.misc.skins.SkinMenu
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.litote.kmongo.addToSet
import org.litote.kmongo.pull

@CommandAlias("skin|skins")
@Suppress("Unused")
object SkinCommand : SLCommand() {
	override fun onEnable(manager: PaperCommandManager) {
		registerStaticCompletion(manager, "skins", Skin.entries.joinToString("|") { it.name })
	}

	@Default
	fun onSkin(sender: Player) {
		SkinMenu(sender).openGui()
	}

	@Subcommand("grant")
	@CommandCompletion("@skins @players")
	@CommandPermission("ion.skin.grant")
	fun onGrant(sender: CommandSender, skin: Skin, target: String) = asyncCommand(sender) {
		val playerData = SLPlayer[target] ?: fail { "Player $target does not exist." }

		SLPlayer.updateById(playerData._id, addToSet(SLPlayer::skins, skin.name))

		sender.success("Gave skin ${skin.name} to $target.")
	}

	@Subcommand("revoke")
	@CommandCompletion("@skins @players")
	@CommandPermission("ion.skin.revoke")
	fun onRevoke(sender: CommandSender, skin: Skin, target: String) = asyncCommand(sender) {
		val playerData = SLPlayer[target] ?: fail { "Player $target does not exist." }

		SLPlayer.updateById(playerData._id, pull(SLPlayer::skins, skin.name))

		sender.success("Took skin ${skin.name} from $target.")
	}
}
