package com.market.produit;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Exemple de test d'API (MockMvc) — sert de modèle aux candidats.
 * Les données de démonstration (data.sql) sont chargées automatiquement.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProduitApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listeLesProduitsDeDemo() throws Exception {
        // EXO-B5 (corrigé) : l'endpoint renvoie une page (Page<ProduitDto>).
        mockMvc.perform(get("/api/produits"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(5))
                .andExpect(jsonPath("$.content.length()").value(5));
    }

    @Test
    void trieLesProduitsParPrixDecroissant() throws Exception {
        mockMvc.perform(get("/api/produits?page=0&size=2&sort=prixUnitaire,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].reference").value("CAFE-001"));
    }

    @Test
    void retourneUnProduitParId() throws Exception {
        mockMvc.perform(get("/api/produits/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.libelle").value("Cafe Arabica 1kg"))
                .andExpect(jsonPath("$.stock").value(100));
    }
}
