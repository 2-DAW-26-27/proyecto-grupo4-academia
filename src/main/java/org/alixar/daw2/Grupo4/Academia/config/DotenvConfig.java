package org.alixar.daw2.Grupo4.Academia.config;

import io.github.cdimascio.dotenv.Dotenv;

public final class DotenvConfig {

    private DotenvConfig() {
    }

    public static void load() {
        try {
            Dotenv.configure().load().entries()
                    .forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
        } catch (Exception ignored) {
        }
    }
}
