package com.example.projeto.Feature.Compras;

public final class CategoriaComprasMapeador {

    private CategoriaComprasMapeador() {}

    /** Ordem de exibição na lista. */
    public static int ordem(String label) {
        if (label == null) return 99;
        switch (label) {
            case "Frutas e Vegetais":
                return 0;
            case "Laticínios":
                return 1;
            case "Grãos e Cereais":
                return 2;
            case "Proteínas":
                return 3;
            default:
                return 4;
        }
    }
}