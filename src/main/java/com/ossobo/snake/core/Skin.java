package com.ossobo.snake.core;

/**
 * Skins visuais da cobra (uma por estilo, de acordo com as imagens de referência).
 * As quatro opções visuais da cobra descritas no design.
 */
public enum Skin {
    CLASSIC("Classic", "Verde, olhos e língua"),
    SUNGLASSES("Sunglasses", "Azul com óculos e língua"),
    SUNFLOWER("Sunflower", "Rosa com girassol e língua"),
    PRIDE("Pride", "Arco-íris com olhos e língua");

    public final String title;
    public final String desc;
    Skin(String title, String desc) { this.title = title; this.desc = desc; }
}
