//金锭效率计算器
//
// 功能：
//       1.根据投掷器/合成器数量计算其能供给的猪灵的数量
//       2.根据猪灵的数量计算所需的投掷器/合成器数量
//
// 指令：
//      1.根据投掷器/合成器数量计算能供给的猪灵的数量
//        /gold_amount_calculator_for_piglin dropper <投掷器数量> -> 根据投掷器数量计算其能供给的猪灵的数量
//        /gold_amount_calculator_for_piglin crafter <合成器数量> -> 根据合成器数量计算其能供给的猪灵的数量
//      2.根据猪灵的数量计算所需的投掷器/合成器数量
//        /gold_amount_calculator_for_piglin piglin <猪灵数量> -> 根据猪灵的数量计算所需的投掷器/合成器数量
//
// 数据：
//      1.猪灵交易间隔 6 秒
//      2.投掷器和合成器的周期都是 4 gt
//      3. 1 个金块可以合成 9 个金锭
//      4. 1.21 的数据版本是 3953 ，不考虑实验性功能
//
// 注意：
//      根据猪灵数量计算合成器/投掷器数量时，需注意投掷器/合成器的效率是否有溢出，否则会导致浪费，需提醒玩家溢出



//配置指令
__config() ->
{
    'commands' ->{
                  //根据投掷器数量计算出能供给的猪灵的数量
                  'dropper <dropper_amount>' -> 'calc_piglin_dropper',
                  //根据合成器数量计算出能供给的猪灵的数量
                  'crafter <crafter_amount>' -> 'calc_piglin_crafter',
                  //根据猪灵的数量计算出金锭的数量和所需的投掷器/合成器数量
                  'piglin <piglin_amount>' -> 'calc_gold_amount',
                 },
    'arguments' ->{
                   'dropper_amount' -> {
                                        'type' -> 'int',//限制输入整数
                                        'min' -> 1,//限制为正整数，数量为负数无意义
                                        'suggest' -> [1]//堵死原本的建议项
                                       },
                   'crafter_amount' -> {
                                        'type' -> 'int',//限制输入整数
                                        'min' -> 1,//限制为正整数，数量为负数无意义
                                        'suggest' -> [1,4,7]//提供几个建议项，对应数量为270、1080、1890
                                       },
                   'piglin_amount' -> {
                                        'type' -> 'int',//限制输入整数
                                        'min' -> 1,//限制为正整数，数量为负数无意义
                                        'suggest' -> [270,1080,1890]//提供几个建议项，对应数量为1，4，7
                                      }
                  },
    'scope' -> 'player'//让每个玩家的应用状态相互隔离
};


//不变量

//猪灵交易周期,单位：gt
global_piglin_trade_cycle = 120;

//投掷器和合成器周期,单位：gt
global_dropper_cycle = 4;
global_crafter_cycle = 4;

// 1 个金块能合成 9 个金锭
global_craft_rate = 9;

//游戏版本映射至数据版本用于版本大小比较
global_data_version =
{
    '1.21' -> 3953 //不建议写成 1.21 -> 3953
};


//纯运算函数
piglin_per_dropper() -> global_piglin_trade_cycle / global_dropper_cycle;
piglin_per_crafter() -> global_piglin_trade_cycle / global_crafter_cycle * global_craft_rate;
is_crafter_exist() -> system_info('game_data_version') >= global_data_version : '1.21';

//指令函数

//根据投掷器数量计算能供给的猪灵的数量
calc_piglin_dropper(dropper_amount) ->
(
    piglin_amount = global_piglin_trade_cycle / global_dropper_cycle * dropper_amount;
    print(
          player(),format
                         (
                            'w '+ dropper_amount + '个投掷器理论能供给', '#E62008 ' + piglin_amount, 'w 只猪灵。'
                         )
        );
);

//根据合成器数量计算能供给的猪灵数量
calc_piglin_crafter(crafter_amount) ->
(
    //版本低于1.21即提示无合成器，不进行运算
    if
    (
        !is_crafter_exist(),
        (
        print
             (
              player(),format
                             (
                                '#E62008i 当前游戏低于1.21，没有合成器！'
                             )
             );
        return();
        )
    );
    piglin_amount = global_piglin_trade_cycle / global_crafter_cycle * crafter_amount * global_craft_rate;
    print(
          player(),format
                         (
                            'w '+ crafter_amount + '个合成器理论能供给', '#E62008 ' + piglin_amount, 'w 只猪灵。'
                         )
         );
);

//根据猪灵的数量计算出金锭的数量和所需的投掷器/合成器数量
calc_gold_amount(piglin_amount) ->
(
    calc_dropper = piglin_amount / (global_piglin_trade_cycle / global_dropper_cycle);
    calc_crafter = piglin_amount / (global_piglin_trade_cycle / global_crafter_cycle * global_craft_rate);

    //判断投掷器数量是否为整数
    if
    (
        calc_dropper % 1 != 0,
        (
            print(
                  player(),format
                                 (
                                    '#E62008 投掷器数量不是整数！',
                                    'w 我猜您想输入的猪灵数量是',
                                    '#E62008 ' + piglin_per_dropper() * floor(calc_dropper),
                                    'w 或',
                                    '#E62008 ' + piglin_per_dropper() * (floor(calc_dropper) + 1),
                                    'w ？'
                                 )
                 );
            return();
        )
    );

    if
    (
        !is_crafter_exist(),
        (
            print(player(), format
                                  (
                                    'w ' + piglin_amount + '只猪灵需要',
                                    '#E62008 ' + calc_dropper,
                                    'w 个投掷器补充金锭。',
                                    '#E62008i 当前游戏低于1.21，没有合成器！'
                                    )
                 );
            return();
        ),
        calc_crafter % 1 != 0,
        (
        // 合成器数量非整数的提示（原有内容）
            print(
                  player(),format
                                 (
                                    'w ' + piglin_amount + '只猪灵需要',
                                    '#E62008 ' + calc_dropper,
                                    'w 个投掷器补充金锭。',
                                    '#E62008 合成器数量不是整数！',
                                    'w 我猜您想输入的猪灵数量是',
                                    '#E62008 ' + piglin_per_crafter() * floor(calc_crafter),
                                    'w 或',
                                    '#E62008 ' + piglin_per_crafter() * (floor(calc_crafter) + 1),
                                    'w ？'
                                 )
                 );
            return();
        ),
    // default：版本够且数量为整数
    print(
          player(), format
                          (
                            'w ' + piglin_amount + '只猪灵需要',
                            '#E62008 ' + calc_dropper,
                            'w 个投掷器或',
                            '#E62008 ' + calc_crafter,
                            'w 个合成器补充金锭'
                          )
         )
);

);