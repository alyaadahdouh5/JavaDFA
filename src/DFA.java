/*جميع الاستدعاءات الي بنحتاجها */
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class DFA {
    
    private String initialState = "";
    private final Set<String> finalStates = new LinkedHashSet<>();
    // المفتاح: "state,symbol"  والقيمة: الحالة التالية
    private final Map<String, String> transitions = new LinkedHashMap<>();
    
    public void setInitialState(String state) {
        initialState = state.trim();
    }
    public String getInitialState() {
        return initialState;
    }
    public void setFinalStates(String states) {
        finalStates.clear();
        for (String s : states.split(",")) {
            if (!s.trim().isEmpty()) {
                finalStates.add(s.trim());
            }
        }
    }

    public String getFinalStates() {
        return String.join(",", finalStates);
    }
     public void addTransition(String state, String symbol, String next) {
        if (symbol.length() != 1) {
            throw new IllegalArgumentException("Input symbol must be one character: " + symbol);
        }
        String key = state + "," + symbol;
        String old = transitions.put(key, next);
        // DFA: لا يجوز أن يكون لنفس الحالة والرمز انتقالان مختلفان
        if (old != null && !old.equals(next)) {
            throw new IllegalArgumentException("Not a DFA: two transitions for (" + key + ")");
        }
    }

    // كل عنصر: {state, symbol, next}
    public List<String[]> getTransitions() {
        List<String[]> rows = new ArrayList<>();
        for (Map.Entry<String, String> e : transitions.entrySet()) {
            String key = e.getKey();
            String state = key.substring(0, key.length() - 2);
            String symbol = key.substring(key.length() - 1);
            rows.add(new String[]{state, symbol, e.getValue()});
        }
        return rows;
    }

    // تشغيل الآلة على النص وإرجاع المسار والنتيجة
    public String run(String input) {
        String current = initialState;
        StringBuilder path = new StringBuilder(current);

        for (char c : input.toCharArray()) {
            String next = transitions.get(current + "," + c);
            if (next == null) {
                return path + "\nNo transition from " + current + " on '" + c
                        + "' ==> " + input + " is rejected";
            }
            current = next;
            path.append("--").append(c).append("-->").append(current);
        }

        if (finalStates.contains(current)) {
            return path + "\n" + current + " is final ==> " + input + " is accepted";
        }
        return path + "\n" + current + " is not final ==> " + input + " is rejected";
    }

    // السطر الأول: الحالة الابتدائية، الثاني: النهائية، ثم الانتقالات
    public void save(Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(initialState);
        lines.add(getFinalStates());
        for (String[] t : getTransitions()) {
            lines.add(String.join(",", t));
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    public static DFA load(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.size() < 2) {
            throw new IOException("Invalid DFA file");
        }
        DFA dfa = new DFA();
        dfa.setInitialState(lines.get(0));
        dfa.setFinalStates(lines.get(1));
        for (int i = 2; i < lines.size(); i++) {
            String[] p = lines.get(i).split(",");
            if (p.length != 3) {
                throw new IOException("Invalid line: " + lines.get(i));
            }
            dfa.addTransition(p[0], p[1], p[2]);
        }
        return dfa;
    }
}

