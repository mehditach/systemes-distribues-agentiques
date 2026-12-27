package ma.enset.billing.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.billing.web.BillRestController;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

/** Outils MCP du service de facturation. Le total est calculé ici, pas par le modèle. */
@Component
@RequiredArgsConstructor
public class OutilsFactures {
    private final BillRestController factures;

    public record Ligne(String produit, int quantite, double prixUnitaire) {
    }

    public record Resume(Long numero, String client, List<Ligne> lignes, double totalMAD) {
    }

    @Tool(description = "Donne les factures d'un client, avec le détail des produits et le total en MAD")
    public List<Resume> facturesDuClient(@ToolParam(description = "Nom du client, par exemple Amine") String nomClient) {
        return factures.lister().stream()
                .filter(f -> f.getCustomer().name().equalsIgnoreCase(nomClient.trim()))
                .map(f -> new Resume(f.getId(), f.getCustomer().name(),
                        f.getProductItems().stream()
                                .map(l -> new Ligne(l.getProduct().name(), l.getQuantity(), l.getUnitPrice()))
                                .toList(),
                        f.getProductItems().stream().mapToDouble(l -> l.getQuantity() * l.getUnitPrice()).sum()))
                .toList();
    }
}
