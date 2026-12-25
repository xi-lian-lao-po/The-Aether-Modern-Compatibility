// 内置 Cumulus 菜单入口注解
package com.aetherteam.aether.compat.cumulus.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface CumulusEntrypoint {
}
