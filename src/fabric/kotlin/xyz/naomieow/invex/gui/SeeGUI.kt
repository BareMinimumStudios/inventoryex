package xyz.naomieow.invex.gui

import eu.pb4.sgui.api.ClickType
import eu.pb4.sgui.api.elements.GuiElementBuilder
import eu.pb4.sgui.api.gui.SimpleGui
import me.lucko.fabric.api.permissions.v0.Permissions
import net.minecraft.network.chat.Component
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.Container
import net.minecraft.world.inventory.ClickType as InventoryClickType
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.Items
import xyz.naomieow.invex.InvEx
import xyz.naomieow.invex.watchOfflineSlots
import java.util.UUID
import xyz.naomieow.invex.InvExPermissions
import xyz.naomieow.invex.`invex$saveData`
import xyz.naomieow.invex.trinketsCompatLoaded

abstract class SeeGUI(
    player: ServerPlayer,
    val target: ServerPlayer,
    val container: Container,
    private val viewPermission: String,
    val returnGui: SimpleGui? = null
): SimpleGui(
    getMenuType(container.containerSize),
    player,
    false
) {
    protected val maxSize = 45

    private val players = target.server.playerList
    private val online = players.getPlayer(target.uuid)
    private fun allowed() = players.getPlayer(target.uuid) === online &&
        Permissions.check(player, viewPermission, 2) &&
        !Permissions.check(target, InvExPermissions.IMMUNE_VIEW, false)

    private fun valid() = allowed() && (online != null || sessions[target.uuid] === this)

    override fun onTick() {
        if (!valid()) close()
    }

    override fun open(): Boolean {
        if (!allowed()) return false
        val previous = sessions[target.uuid]
        if (online == null && previous != null && previous.target !== target) return false
        title = target.name

        if (containerSize() > maxSize) {
            InvEx.warn("Container size is too large. Expected <=$maxSize but got ${containerSize()}")
            return false
        }

        populate()

        var slot = containerSize() + ((45 - containerSize()) % 9)

        for (i in containerSize()..<slot) {
            setSlot(i, GuiElementBuilder()
                .setItem(Items.LIGHT_BLUE_STAINED_GLASS_PANE)
                .setName(Component.literal(""))
            )
        }

        setSlot(slot, GuiElementBuilder()
            .setItem(Items.BARRIER)
            .glow()
            .setName(Component.translatableWithFallback("invex.exit", "Exit"))
            .setCallback { _, _, _ ->
                this.close()
            }
        )
        slot++

        if (returnGui != null) {
            setSlot(slot, GuiElementBuilder()
                .setItem(Items.STRUCTURE_VOID)
                .glow()
                .setName(Component.translatableWithFallback("invex.return", "Return"))
                .setCallback { _, _, _ ->
                    returnGui.open()
                }
            )
            slot++
        }

        if (showInventoryButton()) {
            setSlot(slot, GuiElementBuilder()
                .setItem(Items.CHEST)
                .glow()
                .setName(Component.translatableWithFallback(
                    "invex.open.inventory",
                    "Open Inventory"
                ))
                .setCallback { _, _, _ ->
                    val gui = InvSeeGUI(player, target, this)
                    gui.open()
                }
            )
            slot++
        }

        if (showEnderChestButton()) {
            setSlot(
                slot, GuiElementBuilder()
                    .setItem(Items.ENDER_CHEST)
                    .glow()
                    .setName(Component.translatableWithFallback(
                        "invex.open.ender_chest",
                        "Open Ender Chest"
                    ))
                    .setCallback { _, _, _ ->
                        val gui = EndSeeGUI(player, target, this)
                        gui.open()
                    }
            )
            slot++
        }

        if (showTrinketsButton()) {
            setSlot(
                slot, GuiElementBuilder()
                    .setItem(Items.GOLDEN_HELMET)
                    .glow()
                    .setName(Component.translatableWithFallback(
                        "invex.open.trinkets",
                        "Open Trinkets"
                    ))
                    .setCallback { _, _, _ ->
                        val gui = TrinketSeeGUI(player, target, this)
                        gui.open()
                    }
            )
            slot++
        }

        if (showAccessoriesButton()) {
            setSlot(
                slot, GuiElementBuilder()
                    .setItem(Items.DIAMOND_HELMET)
                    .glow()
                    .setName(Component.translatableWithFallback(
                        "invex.open.accessories",
                        "Open Accessories"
                    ))
                    .setCallback { _, _, _ ->
                        val gui = AccSeeGUI(player, target, this)
                        gui.open()
                    }
            )
            slot++
        }

        for (i in slot..<this.size) {
            setSlot(i, GuiElementBuilder()
                .setItem(Items.LIGHT_BLUE_STAINED_GLASS_PANE)
                .setName(Component.literal(""))
            )
        }

        // Navigation reuses the same snapshot. A second command loads a distinct one.
        if (online == null) sessions[target.uuid] = this
        val opened = super.open()
        if (!opened && sessions.remove(target.uuid, this) && previous != null && previous.isOpen) {
            sessions[target.uuid] = previous
        }
        if (opened && online == null) player.containerMenu.watchOfflineSlots(containerSize()) {
            if (sessions[target.uuid] === this) target.`invex$saveData`()
        }
        return opened
    }

    override fun onAnyClick(
        index: Int,
        type: ClickType?,
        action: InventoryClickType?
    ): Boolean {
        if (!valid()) return false
        val editable = canModify()
        // These actions can reach redirected target slots from the viewer's inventory.
        if (!editable && (action == InventoryClickType.QUICK_MOVE
                    || action == InventoryClickType.QUICK_CRAFT
                    || action == InventoryClickType.PICKUP_ALL)) {
            return false
        }
        if (index < virtualSize) {
            return editable
        }
        // Always can modify own inventory
        return true
    }

    override fun onClose() {
        sessions.remove(target.uuid, this)
        super.onClose()
    }

    abstract fun populate()

    open fun containerSize(): Int {
        return container.containerSize
    }

    open fun showTrinketsButton(): Boolean {
        return InvEx.isModLoaded("trinkets")
                && !trinketsCompatLoaded()
                && Permissions.check(player, InvExPermissions.TRINKETSEE_COMMAND, 2)
    }

    open fun showAccessoriesButton(): Boolean {
        return InvEx.isModLoaded("accessories")
                && Permissions.check(player, InvExPermissions.ACCSEE_COMMAND, 2)
    }

    open fun showInventoryButton(): Boolean {
        return Permissions.check(player, InvExPermissions.INVSEE_COMMAND, 2)
    }

    open fun showEnderChestButton(): Boolean {
        return Permissions.check(player, InvExPermissions.ENDSEE_COMMAND, 2)
    }

    open fun canModify(): Boolean {
        return !Permissions.check(target, InvExPermissions.IMMUNE_MODIFY, false)
    }

    companion object {
        private val sessions = mutableMapOf<UUID, SeeGUI>()

        fun invalidate(id: UUID) {
            sessions.remove(id)
        }

        protected fun getMenuType(size: Int): MenuType<*> {
            var res = MenuType.GENERIC_9x1

            if (size >= 1) {
                res = MenuType.GENERIC_9x2
            }
            if (size >= 10) {
                res = MenuType.GENERIC_9x3
            }
            if (size >= 19) {
                res = MenuType.GENERIC_9x4
            }
            if (size >= 28) {
                res = MenuType.GENERIC_9x5
            }
            if (size >= 37) {
                res = MenuType.GENERIC_9x6
            }

            return res
        }
    }
}