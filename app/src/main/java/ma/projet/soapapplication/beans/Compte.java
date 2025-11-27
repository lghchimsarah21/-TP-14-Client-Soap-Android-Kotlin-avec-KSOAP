package ma.projet.soapapplication.beans;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data                   // Génère getters, setters, toString, equals, hashCode
@NoArgsConstructor      // Génère un constructeur sans arguments
@AllArgsConstructor     // Génère un constructeur avec tous les arguments
public class Compte {

    private Long id;           // Identifiant unique
    private Double solde;      // Solde du compte
    private Date dateCreation; // Date de création
    private TypeCompte type;   // Type de compte (COURANT ou EPARGNE)
}