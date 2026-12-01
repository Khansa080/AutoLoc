package tn.esprit.autoloc.io;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Decorator : journalise l'en-tete puis delegue au rapport decore. */
@RequiredArgsConstructor
public class RapportConsoleDecorator implements IRapport {

    private static final Logger log = LoggerFactory.getLogger(RapportConsoleDecorator.class);

    private final IRapport rapport;

    @Override
    public String generer(String entete, double total) {
        log.info("{}", entete);
        return rapport.generer(entete, total);
    }
}
