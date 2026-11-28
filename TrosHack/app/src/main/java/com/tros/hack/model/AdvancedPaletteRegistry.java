/*
 * ## 开源作者
 * - QQ：1513583976
 * - 邮箱：atlasca3@gmail.com
 *
 * ## 声明
 * > **本项目禁止倒卖。倒卖死全家。**
 */

package com.tros.hack.model;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Stable, hand-tuned 1..50 mapping. No palette is generated at runtime. */
public final class AdvancedPaletteRegistry {
    private static final List<AdvancedPalette> PALETTES = Collections.unmodifiableList(Arrays.asList(
            p(1, "柔和玫瑰", 0xFFE49AAF, 0xFFC986B7, 0xFF9A8BC7, 0xFFB58CA9),
            p(2, "粉紫暮光", 0xFFD29ABF, 0xFFA886C1, 0xFF727EB5, 0xFFA67FAA),
            p(3, "蓝粉云霞", 0xFFD7A0B5, 0xFFAA91C4, 0xFF7D9BC9, 0xFFA993BC),
            p(4, "紫罗兰", 0xFFB39ACB, 0xFF8C78B5, 0xFF6F7EAF, 0xFF917FAF),
            p(5, "樱花夜色", 0xFFE3A5B5, 0xFFB982AF, 0xFF7779A4, 0xFFA27E9B),
            p(6, "淡粉极光", 0xFFE1AFCA, 0xFFB69ECF, 0xFF82A7CC, 0xFFA5A0C2),
            p(7, "酒红紫蓝", 0xFFB57486, 0xFF8C688F, 0xFF626F9C, 0xFF886B87),
            p(8, "珊瑚粉紫", 0xFFDB927F, 0xFFCE879F, 0xFF9C82B4, 0xFFBA849B),
            p(9, "冷粉蓝紫", 0xFFD19CB9, 0xFFA48FC1, 0xFF778DBB, 0xFFA18EAF),
            p(10, "低饱和霓虹", 0xFFC58EAE, 0xFF9A7FB5, 0xFF6D8EAE, 0xFF8F879F),
            p(11, "深海蓝", 0xFF477A9A, 0xFF386B91, 0xFF395A82, 0xFF3D708A),
            p(12, "湖蓝", 0xFF5E9FAE, 0xFF4B8FA7, 0xFF527FA5, 0xFF558F9E),
            p(13, "青蓝", 0xFF52A2A7, 0xFF438FA7, 0xFF4B7DAA, 0xFF498F9C),
            p(14, "冰川蓝", 0xFF91B9C7, 0xFF76A5BD, 0xFF748EBA, 0xFF81A4B8),
            p(15, "蓝紫极光", 0xFF698EBA, 0xFF777FBA, 0xFF957CB5, 0xFF7585AE),
            p(16, "夜海", 0xFF365E7D, 0xFF315474, 0xFF3D486E, 0xFF36586F),
            p(17, "宝石蓝", 0xFF467EAA, 0xFF4D6EA5, 0xFF635F9B, 0xFF4B719D),
            p(18, "天空青蓝", 0xFF75B2C3, 0xFF63A2BC, 0xFF6C91BA, 0xFF6EA6B5),
            p(19, "海盐蓝灰", 0xFF8FAEB7, 0xFF789AA9, 0xFF75899E, 0xFF829DA8),
            p(20, "深蓝青绿", 0xFF3D7C87, 0xFF356C80, 0xFF3D5B7B, 0xFF39716F),
            p(21, "橘红日落", 0xFFD58B64, 0xFFC8736F, 0xFFA56882, 0xFFBF766E),
            p(22, "珊瑚晚霞", 0xFFDA927E, 0xFFC77F8D, 0xFFA87398, 0xFFC48283),
            p(23, "金橙紫", 0xFFD2A05F, 0xFFC18372, 0xFF92728F, 0xFFB98A6C),
            p(24, "蜜桃红", 0xFFE0A085, 0xFFD18A8D, 0xFFB67991, 0xFFCE8C87),
            p(25, "红紫暮色", 0xFFBC7480, 0xFFA2668C, 0xFF7E668E, 0xFFA36A7E),
            p(26, "暖金棕", 0xFFC49A68, 0xFFAD835F, 0xFF8D6E67, 0xFFAA8665),
            p(27, "火烧云", 0xFFD98765, 0xFFC87072, 0xFFA76282, 0xFFC3746E),
            p(28, "淡橙粉", 0xFFDDA88D, 0xFFD09799, 0xFFB688A2, 0xFFCD9B91),
            p(29, "琥珀红", 0xFFC99155, 0xFFB8755E, 0xFF955F6E, 0xFFB37A5E),
            p(30, "暗红紫金", 0xFF9E626A, 0xFF7E5A78, 0xFF665879, 0xFF8F6D60),
            p(31, "森林绿", 0xFF557F62, 0xFF47745F, 0xFF466A68, 0xFF4E765E),
            p(32, "翡翠绿", 0xFF4D9274, 0xFF43836F, 0xFF47736F, 0xFF478873),
            p(33, "墨绿青色", 0xFF3F7464, 0xFF376969, 0xFF3F5C69, 0xFF3B6C61),
            p(34, "薄荷青绿", 0xFF83B79B, 0xFF70A998, 0xFF6D9B9F, 0xFF77AA94),
            p(35, "深林蓝绿", 0xFF3D6B56, 0xFF35645F, 0xFF3E5868, 0xFF38645A),
            p(36, "苔藓绿", 0xFF788C60, 0xFF657C5E, 0xFF566E62, 0xFF6A815D),
            p(37, "青柠低饱和", 0xFF91AD72, 0xFF7A9C70, 0xFF668B76, 0xFF819F70),
            p(38, "祖母绿", 0xFF43866D, 0xFF377766, 0xFF386969, 0xFF3C7B68),
            p(39, "雨林青绿", 0xFF4C8269, 0xFF3F7469, 0xFF42666D, 0xFF45786A),
            p(40, "夜森林", 0xFF365C49, 0xFF305653, 0xFF394A5A, 0xFF32564C),
            p(41, "黑白银灰", 0xFFAAB0B8, 0xFF858D98, 0xFF666D78, 0xFF8F969E),
            p(42, "深灰蓝", 0xFF657181, 0xFF566678, 0xFF525A70, 0xFF5B6978),
            p(43, "月光银", 0xFFB3BBC5, 0xFF929EAE, 0xFF7D879A, 0xFF9FA8B6),
            p(44, "星空紫蓝", 0xFF706E9A, 0xFF5F628F, 0xFF4A668C, 0xFF63658D),
            p(45, "暗夜蓝紫", 0xFF535B7D, 0xFF554F78, 0xFF465A79, 0xFF514F70),
            p(46, "石墨灰", 0xFF696D73, 0xFF5B626A, 0xFF505966, 0xFF60646A),
            p(47, "冷银青", 0xFF859AA0, 0xFF718A94, 0xFF697C8F, 0xFF788E96),
            p(48, "黑金低饱和", 0xFF857A65, 0xFF756B61, 0xFF655E68, 0xFF796F62),
            p(49, "深空蓝", 0xFF485B78, 0xFF414F70, 0xFF494665, 0xFF45546F),
            p(50, "星云灰紫", 0xFF777084, 0xFF69657D, 0xFF5D687C, 0xFF6E687D)
    ));

    private AdvancedPaletteRegistry() {}

    public static int size() { return PALETTES.size(); }

    public static List<AdvancedPalette> all() { return PALETTES; }

    public static AdvancedPalette get(int oneBasedIndex) {
        int safeIndex = Math.max(1, Math.min(PALETTES.size(), oneBasedIndex));
        return PALETTES.get(safeIndex - 1);
    }

    private static AdvancedPalette p(int id, String name, int... colors) {
        return new AdvancedPalette(id, name, colors);
    }
}
