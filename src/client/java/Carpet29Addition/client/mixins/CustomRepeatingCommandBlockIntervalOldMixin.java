/*package Carpet29Addition.client.mixins;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractCommandBlockEditScreen;
import net.minecraft.client.gui.screens.inventory.CommandBlockEditScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.CommandBlockEntity;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static Carpet29Addition.RegistrationRules.customRepeatingCommandBlockInterval;

@Mixin(CommandBlockEditScreen.class)
public abstract class CustomRepeatingCommandBlockIntervalMixin extends AbstractCommandBlockEditScreen
{
    @Final @Shadow private CommandBlockEntity autoCommandBlock;
    @Unique private EditBox repeatingIntervalEdit;
    //为命令方块的GUI界面的循环模式添加一个输入框，用于输入循环间隔
    @Inject(method = "init", at = @At("RETURN"))
    private void addCustomRepeatingIntervalButton(CallbackInfo ci)
    {
        //if(!customRepeatingCommandBlockInterval)return;
        this.repeatingIntervalEdit = new EditBox(this.font, this.width / 2 - 154, this.height / 4 + 106, 100, 20, Component.literal("Interval"));
        this.repeatingIntervalEdit.setMaxLength(32500);
        this.addRenderableWidget(this.repeatingIntervalEdit);
        this.showInRepeatingMode();
    }
    @Unique
    private void showInRepeatingMode()
    {
        boolean controller = this.autoCommandBlock.getMode() == CommandBlockEntity.Mode.AUTO;
        this.repeatingIntervalEdit.setVisible(controller);
        this.repeatingIntervalEdit.active = controller;
    }
}
*/
