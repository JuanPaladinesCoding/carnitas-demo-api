package com.carnitas.api.tools;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class GenerarHash {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Uso: GenerarHash <contraseña>");
            return;
        }
        System.out.println(new BCryptPasswordEncoder(12).encode(args[0]));
    }
}
