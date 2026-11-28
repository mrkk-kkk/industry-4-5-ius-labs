package ua.kneu.creditconclusion.generation;

import ua.kneu.creditconclusion.analysis.ConclusionFacts;

/** Стратегія формування тексту висновку за розрахованими фактами. */
public interface ConclusionTextGenerator {

    GeneratedText generate(ConclusionFacts facts);
}
