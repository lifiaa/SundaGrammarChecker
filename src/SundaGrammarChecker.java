import java.util.*;

public class SundaGrammarChecker {

    // ===== LEXICON =====
    static Set<String> PRON = Set.of("abdi", "anjeun", "manehna");
    static Set<String> VERB = Set.of("dahar", "nginum", "ningali", "maca", "diajar", "indit", "datang");
    static Set<String> NOUN = Set.of("imah", "sakola", "buku", "sangu", "pilem", "pasar");
    static Set<String> PREP = Set.of("di", "ka", "ti");
    static Set<String> DET  = Set.of("ieu", "eta");

    enum TokenType { PRON, V, N, PREP, DET, UNKNOWN }

    static class Token {
        String word;
        TokenType type;

        Token(String word, TokenType type) {
            this.word = word;
            this.type = type;
        }
    }

    // ===== TOKENIZER =====
    static List<Token> tokenize(String input) {
        List<Token> tokens = new ArrayList<>();
        for (String word : input.toLowerCase().split("\\s+")) {
            if (PRON.contains(word)) tokens.add(new Token(word, TokenType.PRON));
            else if (VERB.contains(word)) tokens.add(new Token(word, TokenType.V));
            else if (NOUN.contains(word)) tokens.add(new Token(word, TokenType.N));
            else if (PREP.contains(word)) tokens.add(new Token(word, TokenType.PREP));
            else if (DET.contains(word)) tokens.add(new Token(word, TokenType.DET));
            else tokens.add(new Token(word, TokenType.UNKNOWN));
        }
        return tokens;
    }

    // ===== FSA VALIDATION + ANALYSIS =====
    static boolean validateFSA(List<Token> tokens) {
        int state = 0;

        System.out.println("\n=== ANALISIS FSA ===");

        for (Token t : tokens) {
            System.out.println("State q" + state + " membaca token: " + t.type);

            switch (state) {
                case 0 -> {
                    if (t.type == TokenType.PRON) {
                        state = 1;
                        System.out.println("→ Transisi ke q1 (Subjek diterima)");
                    } else {
                        System.out.println("✖ Kalimat harus diawali PRON");
                        return false;
                    }
                }
                case 1 -> {
                    if (t.type == TokenType.V) {
                        state = 2;
                        System.out.println("→ Transisi ke q2 (Predikat diterima)");
                    } else {
                        System.out.println("✖ Setelah PRON harus VERB");
                        return false;
                    }
                }
                case 2 -> {
                    if (t.type == TokenType.N) {
                        state = 3;
                        System.out.println("→ Transisi ke q3 (Objek diterima)");
                    } else if (t.type == TokenType.PREP) {
                        state = 4;
                        System.out.println("→ Transisi ke q4 (Keterangan diawali)");
                    } else {
                        System.out.println("✖ Setelah VERB harus N atau PREP");
                        return false;
                    }
                }
                case 3 -> {
                    if (t.type == TokenType.DET) {
                        state = 6;
                        System.out.println("→ Transisi ke q6 (DET diterima)");
                    } else {
                        System.out.println("✖ Setelah N hanya boleh DET");
                        return false;
                    }
                }
                case 4 -> {
                    if (t.type == TokenType.N) {
                        state = 5;
                        System.out.println("→ Transisi ke q5 (Objek keterangan)");
                    } else {
                        System.out.println("✖ PREP harus diikuti N");
                        return false;
                    }
                }
                case 5 -> {
                    if (t.type == TokenType.DET) {
                        state = 6;
                        System.out.println("→ Transisi ke q6 (DET diterima)");
                    } else {
                        System.out.println("✖ Setelah N hanya boleh DET");
                        return false;
                    }
                }
            }
        }

        boolean accepted = state == 2 || state == 3 || state == 5 || state == 6;

        System.out.println("\nState akhir: q" + state);
        System.out.println("Accepting State? " + (accepted ? "YA" : "TIDAK"));

        return accepted;
    }

    // ===== PARSE TREE =====
    static void printParseTree(List<Token> tokens) {
        System.out.println("\n=== PARSE TREE ===");
        System.out.println("S");
        System.out.println("├── PRON → " + tokens.get(0).word);
        System.out.println("└── VP");
        System.out.println("    ├── V → " + tokens.get(1).word);

        if (tokens.size() == 3) {
            System.out.println("    └── NP");
            System.out.println("        └── N → " + tokens.get(2).word);
        }
        else if (tokens.size() == 4) {
            if (tokens.get(2).type == TokenType.N) {
                System.out.println("    └── NP");
                System.out.println("        ├── N → " + tokens.get(2).word);
                System.out.println("        └── DET → " + tokens.get(3).word);
            } else {
                System.out.println("    └── KET");
                System.out.println("        ├── PREP → " + tokens.get(2).word);
                System.out.println("        └── NP");
                System.out.println("            └── N → " + tokens.get(3).word);
            }
        }
        else if (tokens.size() == 5) {
            System.out.println("    └── KET");
            System.out.println("        ├── PREP → " + tokens.get(2).word);
            System.out.println("        └── NP");
            System.out.println("            ├── N → " + tokens.get(3).word);
            System.out.println("            └── DET → " + tokens.get(4).word);
        }
    }

    // ===== MAIN =====
    public static void main(String[] args) {
        char pilih = 'y';
        Scanner sc = new Scanner(System.in);
        do {
            System.out.print("\n\nMasukkan kalimat Bahasa Sunda: ");
            String input = sc.nextLine();

            List<Token> tokens = tokenize(input);

            System.out.println("\n=== TOKENISASI ===");
            for (Token t : tokens) {
                System.out.println(t.word + " → " + t.type);
                if (t.type == TokenType.UNKNOWN) {
                    System.out.println("\nINVALID: Kata tidak dikenali dalam leksikon");
                    return;
                }
            }

            boolean valid = validateFSA(tokens);

            if (valid) {
                System.out.println("\nKALIMAT VALID");
                System.out.println("Alasan: Struktur sesuai CFG (S → PRON VP) dan FSA berhenti pada accepting state.");
                printParseTree(tokens);
            } else {
                System.out.println("\nKALIMAT TIDAK VALID");
                System.out.println("Alasan: Urutan token melanggar aturan CFG atau transisi FSA.");
            }
        }while(pilih == 'y');
    }
}
