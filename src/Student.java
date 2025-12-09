import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

public class Student {
    private String id;
    private String name;
    private List<Double> scores;

    public Student(String id, String name) {
        this.id = id.trim();
        this.name = name.trim();
        this.scores = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public void addScore(double score) {
        if (score < 0) throw new IllegalArgumentException("Score cannot be negative");
        scores.add(score);
    }

    public List<Double> getScores() { return scores; }

    public double getAverage() {
        if (scores.isEmpty()) return 0.0;
        OptionalDouble avg = scores.stream().mapToDouble(Double::doubleValue).average();
        return avg.orElse(0.0);
    }

    public double getHighest() {
        if (scores.isEmpty()) return 0.0;
        return scores.stream().mapToDouble(Double::doubleValue).max().orElse(0.0);
    }

    public double getLowest() {
        if (scores.isEmpty()) return 0.0;
        return scores.stream().mapToDouble(Double::doubleValue).min().orElse(0.0);
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - Scores: %s | Avg: %.2f | High: %.2f | Low: %.2f",
                name, id, scores, getAverage(), getHighest(), getLowest());
    }

    // Simple CSV serialization: id,name,score1;score2;score3
    public String toCsvLine() {
        StringBuilder sb = new StringBuilder();
        sb.append(id).append(",").append(name).append(",");
        for (int i = 0; i < scores.size(); i++) {
            sb.append(scores.get(i));
            if (i < scores.size() - 1) sb.append(";");
        }
        return sb.toString();
    }

    public static Student fromCsvLine(String line) {
        String[] parts = line.split(",", 3);
        if (parts.length < 2) return null;
        String id = parts[0];
        String name = parts[1];
        Student s = new Student(id, name);
        if (parts.length == 3 && !parts[2].isEmpty()) {
            String[] sc = parts[2].split(";");
            for (String score : sc) {
                try {
                    s.addScore(Double.parseDouble(score));
                } catch (NumberFormatException ignored) {}
            }
        }
        return s;
    }
}
