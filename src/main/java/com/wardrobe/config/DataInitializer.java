package com.wardrobe.config;

import com.wardrobe.entity.Clothing;
import com.wardrobe.repository.ClothingRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ClothingRepository clothingRepository;

    public DataInitializer(ClothingRepository clothingRepository) {
        this.clothingRepository = clothingRepository;
    }

    @Override
    public void run(String... args) {
        if (clothingRepository.count() > 0) return;

        String[][] items = {
            {"碎花连衣裙", "优雅碎花印花，轻盈飘逸，夏日必备单品。柔软亲肤面料，V领设计修饰脸型。", "299.00", "裙子", "M", "碎花蓝"},
            {"白色纯棉T恤", "经典百搭纯棉T恤，舒适透气不变形。简约圆领设计，适合日常穿搭。", "129.00", "上衣", "M", "白色"},
            {"高腰阔腿裤", "垂坠感面料高腰阔腿裤，修饰腿型显高显瘦。松紧腰设计穿着舒适。", "259.00", "裤子", "L", "黑色"},
            {"牛仔外套", "经典短款牛仔外套，做旧水洗工艺。复古铜扣设计，百搭时尚。", "399.00", "外套", "XL", "牛仔蓝"},
            {"真丝衬衫", "100%桑蚕丝面料，触感丝滑舒适。法式飘带领设计，优雅知性。", "459.00", "上衣", "M", "香槟色"},
            {"A字半身裙", "高腰A字版型，遮肉显瘦。精选西装面料，挺括有型。", "219.00", "裙子", "M", "卡其色"},
            {"连帽卫衣", "宽松版型加绒卫衣，保暖舒适。街头风连帽设计，潮流百搭。", "189.00", "上衣", "L", "灰色"},
            {"小香风外套", "粗花呢编织面料，珍珠纽扣点缀。小香风经典设计，名媛气质。", "599.00", "外套", "M", "粉色"},
            {"运动束脚裤", "弹力面料束脚运动裤，透气速干。侧边条纹设计，运动休闲。", "169.00", "裤子", "XL", "深灰"},
            {"真皮手提包", "头层牛皮材质，简约托特包型。大容量设计，通勤百搭。", "459.00", "包包", "均码", "棕色"},
            {"高跟鞋", "尖头细跟设计，7cm舒适高度。羊皮内里，优雅不累脚。", "389.00", "鞋子", "38", "裸色"},
            {"羊毛围巾", "100%澳洲美利奴羊毛，柔软保暖。经典格纹设计，冬日必备。", "159.00", "配饰", "均码", "格子"},
        };

        for (String[] item : items) {
            Clothing c = new Clothing();
            c.setName(item[0]);
            c.setDescription(item[1]);
            c.setPrice(new BigDecimal(item[2]));
            c.setCategory(item[3]);
            c.setSize(item[4]);
            c.setColor(item[5]);
            c.setStock(100);
            c.setStatus(1);
            clothingRepository.save(c);
        }

        System.out.println(">>> 已初始化 " + items.length + " 件示例服装数据");
    }
}
