package tn.esprit.autoloc.io;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class RapportFactory {

    @Value("${autoloc.rapport.type:TEXTE}")
    private TypeRapport typeParDefaut;

    public IRapport creer() {
        return creer(typeParDefaut);
    }

    public IRapport creer(TypeRapport type) {
        IRapport texte = new RapportTexte();
        return switch (type) {
            case TEXTE -> texte;
            case CONSOLE -> new RapportConsoleDecorator(texte);
        };
    }
}
