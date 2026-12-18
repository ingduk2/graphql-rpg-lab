package com.rpg.lab.fixture;

import com.rpg.lab.player.Player;

public class PlayerFixture {

    public static Player create() {
        return Player.create("테스터", "{noop}test");
    }

    public static Player createAdmin() {
        return Player.createAdmin("ADMIN", "{noop}test");
    }
}
