// 打包机数量计算器
//
//   功能：
//        1.根据物品的效率算出所需的打包机的倍速和打包机数量
//        2.根据物品的效率和打包机的倍速算出所需的打包机数量
//
//   指令：
//        1.根据物品的效率算出所需的打包机的倍速和打包机数量
//          /box_loader_amount_calculator <物品效率>
//        2.根据物品的效率和打包机倍速算出所需的打包机数量
//          /box_loader_amount_calculator <物品效率> <打包机倍速>
//
//   数据：
//        1.打包机的效率 = 打包机倍速 * 漏斗效率（9000个/h）
//        2.物品效率的单位：个/h；
//
//   注意：
//        1.要对计算得到的打包机数量向上取证
//        2.倍速为偶数倍的打包机，需提醒玩家漏斗摸鱼的问题
//        3.伪12打包机本质还是6倍速打包机，但一个单元往往包括两台伪12（为了方便堆叠），因此要特殊处理
//        4.由于合成器打包机的存在，打包机的倍速可能远超8倍速，因此不能限制打包机的最大倍速
//        5.大部分打包机都不是满速的



//配置指令
__config() ->
{
  'commands' ->{
                //根据物品的效率算出所需的打包机的倍速和打包机数量
                '<item_efficiency>' -> 'calc_box_loader',
                //根据物品的效率和打包机的倍速算出所需的打包机数量
                '<item_efficiency> <box_loader_rate>' -> 'print_box_loader_amount'
               },
  'arguments' ->{
                 'item_efficiency' -> {
                                       'type' -> 'float',//允许输入小数
                                       'min' -> 0,//输入负数效率无意义
                                       'suggest' -> [72000]//堵死原本的建议项
                                      },
                 'box_loader_rate' -> {
                                       'type' -> 'int',//单个打包机的效率肯定是整数倍
                                       'min' -> 1,//单倍速打包机,不限制最大值是因为合成器打包机的倍速可以远超16倍速
                                       'suggest' -> [1,2,3,4,6,8,12,16]//常用的打包机的倍速
                                      }
                },
  'scope' -> 'player',//让每个玩家的应用状态相互隔离
  'strict' -> true//加载时暴露未初始化变量等错误
};


//不变量

//漏斗速度,也是倍速的基准，单位：个/h
global_hopper_speed = 9000;

//常用打包机映射
global_box_loader_rate = [12, 6, 4, 3, 2, 1];
//纯运算函数

//计算打包机的理论效率
calc_box_loader_eff(box_loader_rate) -> box_loader_rate * global_hopper_speed;


//指令函数

//根据物品的效率算出所需的打包机的倍速和打包机数量
calc_box_loader(item_efficiency) -> 
(
  //先判断特殊的效率数字 71K~72K刷冰机
    if
    (
      item_efficiency >= 71000 && item_efficiency <= 72000,
      (
      print(
            player(),format(
                            'w 您是否在做72K刷冰机？使用',
                            '#E62008 1个满速8倍速打包机',
                            'w 即可！'
                           )
           );
      return();
      )
    );
    while
    (
     _ < length(global_box_loader_rate),
     (
       if
       (
         item_efficiency >= calc_box_loader_eff(global_box_loader_rate:(_)),
         (
           print_box_loader_amount(item_efficiency, global_box_loader_rate:(_));
           break();
         ),
         print_box_loader_amount(item_efficiency, global_box_loader_rate:(4))
       );
     )
    );
);
//根据物品的效率和打包机的倍速算出所需的打包机数量
print_box_loader_amount(item_efficiency, box_loader_rate) ->
(
  box_loader_amount = ceil(item_efficiency / calc_box_loader_eff(box_loader_rate));
  print(
        player(),format
                       (
                        '#E62008 ' + item_efficiency + '/h',
                        'w 的物品所需的',
                        '#E62008 ' + box_loader_rate + '倍速打包机',
                        'w 数量为',
                        '#E62008 ' + box_loader_amount,
                        'w 个。'
                       )
       );
  print(
        player(),format
                       (
                        '#FFD54F 请注意！本计算器输出的打包机数量都是满速打包机的数量，而大部分打包机并非满速，因此需要根据实际情况调整打包机数量！'
                       )
       );
  if
  (
    box_loader_rate % 2 == 0,
    print(player(),format(
                          'w ' + box_loader_rate + '倍速打包机吸取物品的漏斗是主动漏斗，每8gt才吸取一次物品，最后几个打包机大概率摸鱼导致收集率下降，请自行增加打包机数量！'
                         )
         )
  );
  if
  (
    box_loader_rate == 12,
    print(player(),format(
                          '#E62008 请注意！伪12本质是2个6倍速打包机镜像堆叠，而部分投影为了方便堆叠，其中有两台伪12，输出的伪12的数量是1对镜像堆叠的6倍速打包机的数量，不能单纯地把打包机数量等同于投影堆叠次数！'
                         )
         )
  );
);