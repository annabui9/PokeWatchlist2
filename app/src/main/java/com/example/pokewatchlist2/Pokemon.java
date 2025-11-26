package com.example.pokewatchlist2;

import java.util.List;

public class Pokemon {

    private int id;
    private String name;
    private int weight;
    private int height;
    private int base_experience;
    private List<MoveWrapper> moves;
    private List<AbilityWrapper> abilities;
    private Sprites sprites;

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getWeight() {
        return weight;
    }

    public int getHeight() {
        return height;
    }

    public int getBase_experience() {
        return base_experience;
    }

    public List<MoveWrapper> getMoves() {
        return moves;
    }

    public List<AbilityWrapper> getAbilities() {
        return abilities;
    }

    public Sprites getSprites() {
        return sprites;
    }

    public static class MoveWrapper {
        private Move move;
        public Move getMove() {
            return move;
        }
    }

    public static class Move {
        private String name;
        public String getName() {
            return name;
        }
    }

    public static class AbilityWrapper {
        private Ability ability;
        public Ability getAbility() {
            return ability;
        }
    }

    public static class Ability {
        private String name;
        public String getName() {
            return name;
        }
    }

    public static class Sprites {
        private String front_default;
        public String getFront_default() {
            return front_default;
        }
    }
}