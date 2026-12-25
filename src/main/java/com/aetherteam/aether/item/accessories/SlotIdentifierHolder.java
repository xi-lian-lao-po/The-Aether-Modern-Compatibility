// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：item/accessories/SlotIdentifierHolder.java）
package com.aetherteam.aether.item.accessories;

/**
 * 提供物品默认对应的 Curios 槽位 ID 字符串。
 */
@FunctionalInterface
public interface SlotIdentifierHolder {
    String getIdentifier();
}
