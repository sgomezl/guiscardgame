package com.mygdx.guiscardgame.objects;

import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;

public class Card {

    public enum Type { BASIC, ATTACK, CHARACTER, ITEM }
    public enum Color { BLUE, GREEN, RED, WHITE, BLACK }

    private final Type type;
    private final Color color;

    public final Vector2 position = new Vector2();
    public final Vector2 targetPosition = new Vector2();

    public Card(Type type, Color color) {
        this.type = type;
        this.color = color;
    }

    public Color getColor() { return color; }
    public Type getType()   { return type; }

    public static class Combination {
        public final Type type;
        public final Color color;

        public Combination(Type type, Color color) {
            this.type = type;
            this.color = color;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Combination)) return false;
            Combination that = (Combination) o;
            return type == that.type && color == that.color;
        }

        @Override
        public int hashCode() {
            return 31 * type.hashCode() + color.hashCode();
        }
    }

    public static Array<Combination> getAllCombinations() {
        Array<Combination> list = new Array<>();
        for (Type t : Type.values())
            for (Color c : Color.values())
                list.add(new Combination(t, c));
        return list;
    }
}
