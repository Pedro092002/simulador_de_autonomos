import java.io.*;
import java.util.*;
import java.time.*;

/**
 * Simulador de Autômatos Finitos Determinísticos (AFD)
 * Uso:
 *   java AutomatonSim arquivo_do_automato.aut arquivo_de_testes.in arquivo_de_saida.out
 *
 * Formatos compatíveis com o exemplo da especificação.
 */
public class AutomatonSim {

    static class Transition {
        int from;
        String read;
        int to;
        Transition(int f, String r, int t) {
            from = f;
            read = r;
            to = t;
        }
    }

    static class Automaton {
        int initial;
        Set<Integer> finals = new HashSet<>();
        Map<Integer, Map<String, Integer>> transitions = new HashMap<>();

        boolean simulate(String word) {
            int state = initial;
            for (char c : word.toCharArray()) {
                String symbol = String.valueOf(c);
                if (!transitions.containsKey(state)) return false;
                if (!transitions.get(state).containsKey(symbol)) return false;
                state = transitions.get(state).get(symbol);
            }
            return finals.contains(state);
        }
    }

    public static Automaton loadAutomaton(String path) throws IOException {
        // Leitura simples do arquivo JSON (formato fixo)
        StringBuilder json = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(path))) {
            String line;
            while ((line = br.readLine()) != null)
                json.append(line.trim());
        }

        String text = json.toString();

        Automaton a = new Automaton();

        // Extrair o estado inicial
        int idxInit = text.indexOf(""initial"");
        if (idxInit != -1) {
            String sub = text.substring(idxInit);
            sub = sub.substring(sub.indexOf(":") + 1).trim();
            a.initial = Integer.parseInt(sub.split(",|}")[0].replaceAll("[^0-9]", ""));
        }

        // Extrair estados finais
        int idxFinal = text.indexOf(""final"");
        if (idxFinal != -1) {
            String sub = text.substring(idxFinal);
            int ini = sub.indexOf("[");
            int fim = sub.indexOf("]");
            if (ini != -1 && fim != -1) {
                String[] vals = sub.substring(ini + 1, fim).split(",");
                for (String v : vals) {
                    v = v.trim();
                    if (!v.isEmpty()) a.finals.add(Integer.parseInt(v));
                }
            }
        }

        // Extrair transições
        int idxTrans = text.indexOf(""transitions"");
        if (idxTrans != -1) {
            String sub = text.substring(idxTrans);
            int ini = sub.indexOf("[");
            int fim = sub.lastIndexOf("]");
            if (ini != -1 && fim != -1) {
                String transText = sub.substring(ini + 1, fim);
                String[] trans = transText.split("\},\{");
                for (String t : trans) {
                    String clean = t.replaceAll("[\[\]{}"]", "");
                    int from = getValueInt(clean, "from");
                    String read = getValueStr(clean, "read");
                    int to = getValueInt(clean, "to");

                    a.transitions.putIfAbsent(from, new HashMap<>());
                    a.transitions.get(from).put(read, to);
                }
            }
        }

        return a;
    }

    private static int getValueInt(String text, String key) {
        int i = text.indexOf(key);
        if (i == -1) return 0;
        String sub = text.substring(i);
        sub = sub.substring(sub.indexOf(":") + 1).trim();
        sub = sub.split(",")[0].replaceAll("[^0-9-]", "");
        return sub.isEmpty() ? 0 : Integer.parseInt(sub);
    }

    private static String getValueStr(String text, String key) {
        int i = text.indexOf(key);
        if (i == -1) return "";
        String sub = text.substring(i);
        sub = sub.substring(sub.indexOf(":") + 1).trim();
        sub = sub.split(",")[0].replaceAll("[^a-zA-Z0-9]", "");
        return sub;
    }

    public static void main(String[] args) {
        if (args.length != 3) {
            System.out.println("Uso: java AutomatonSim automato.aut testes.in saida.out");
            return;
        }

        String automatoPath = args[0];
        String testesPath = args[1];
        String saidaPath = args[2];

        try {
            Automaton automaton = loadAutomaton(automatoPath);
            BufferedReader br = new BufferedReader(new FileReader(testesPath));
            BufferedWriter bw = new BufferedWriter(new FileWriter(saidaPath));

            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                String[] parts = line.split(";");
                if (parts.length < 2) continue;
                String word = parts[0];
                int expected = Integer.parseInt(parts[1].trim());

                long start = System.nanoTime();
                boolean accepted = automaton.simulate(word);
                long end = System.nanoTime();
                double timeSec = (end - start) / 1e9;

                int obtained = accepted ? 1 : 0;
                bw.write(String.format("%s;%d;%d;%.6f%n", word, expected, obtained, timeSec));
            }

            br.close();
            bw.close();
            System.out.println("Simulação concluída. Saída salva em " + saidaPath);

        } catch (Exception e) {
            System.err.println("Erro: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
