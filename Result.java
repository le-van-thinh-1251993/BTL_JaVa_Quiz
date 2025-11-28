package bin.model;

public class Result {
    private int id;
    private String username;
    private int score;
    private int total;
    private String examDate;

    public Result() {}
    public Result(String username, int score, int total, String examDate) {
        this.username = username; this.score = score; this.total = total; this.examDate = examDate;
    }
    // getters/setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
    public String getExamDate() { return examDate; }
    public void setExamDate(String examDate) { this.examDate = examDate; }
}
