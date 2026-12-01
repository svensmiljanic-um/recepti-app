package recepti;

// odgovor ob uspešni prijavi: žeton in podatki o uporabniku (gesla ne vračamo nikoli)
public record PrijavaOdgovor(String zeton, String uporabniskoIme, String vloga) {
}