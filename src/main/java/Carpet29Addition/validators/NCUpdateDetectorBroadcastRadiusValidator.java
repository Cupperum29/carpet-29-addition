package Carpet29Addition.validators;

import carpet.api.settings.CarpetRule;
import carpet.api.settings.Validator;
import carpet.utils.Translations;
import net.minecraft.commands.CommandSourceStack;

public abstract class NCUpdateDetectorBroadcastRadiusValidator extends Validator<Integer>
{
    @Override
    public Integer validate(CommandSourceStack source, CarpetRule<Integer> rule, Integer newValue, String string)
    {
        return newValue >= 1 && newValue <= 128 ? newValue : null;
    }
    @Override
    public String description()
    {
        return Translations.tr("carpet.rule.NCUpdateDetectorBroadcastRadius.validator");
    }
}