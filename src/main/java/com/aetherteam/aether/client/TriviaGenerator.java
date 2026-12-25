// 天境 I 26.1.2 迁移源码（基于 LGPL-3.0 原作适配，原相对路径：client/TriviaGenerator.java）
package com.aetherteam.aether.client;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.RandomSource;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class TriviaGenerator {
    private final RandomSource random = RandomSource.create();
    private final List<Component> trivia = new ArrayList<>();
    private int index;

    public TriviaGenerator() {
    }

    public void generateTriviaList() {
        for (String string : AetherClientBridge.getLanguageDataKeys()) {
            if (string.startsWith("aether.pro_tips.line.")) {
                this.getTrivia().add(Component.translatable(string));
            }
        }
    }

    public void randomizeTriviaIndex() {
        if (!this.getTrivia().isEmpty()) {
            this.index = this.random.nextInt(this.getTrivia().size());
        }
    }

    @Nullable
    public Component getTriviaLine() {
        if (this.getTriviaComponent() != null) {
            Component triviaComponent = this.getTriviaComponent();
            MutableComponent prefixComponent = Component.translatable("gui.aether.pro_tip").withStyle(triviaComponent.getStyle());
            return prefixComponent.append(Component.literal(" ").append(triviaComponent));
        }
        return null;
    }

    @Nullable
    private Component getTriviaComponent() {
        if (!this.getTrivia().isEmpty()) {
            return this.getTrivia().get(this.index);
        }
        return null;
    }

    public List<Component> getTrivia() {
        return this.trivia;
    }
}
