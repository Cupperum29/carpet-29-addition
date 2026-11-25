```JAVA
 public class MyExtension implements CarpetExtension {
    @Override  
    public void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher,  
                                 CommandBuildContext ctx) {  
        dispatcher.register(literal("additem")  
            .requires(s -> CommandHelper.canUseCommand(s, MySettings.commandAddItem)) // 可选：规则控制  
            .then(argument("item", ItemArgument.item(ctx))  
                .then(argument("number", IntegerArgumentType.integer(1))  
                    .executes(MyExtension::addItem))));  
    }
    private static int addItem(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {  
        ItemInput item = ItemArgument.getItem(c, "item");  
        int count = IntegerArgumentType.getInteger(c, "number");  
        ServerPlayer player = c.getSource().getPlayerOrException();  
        player.getInventory().placeItemBackInInventory(item.createItemStack(count, false));  
        return 1;  
    }  
}
```