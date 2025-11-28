package bin.model;

public class Question {
    private int id;
    private String question, optionA, optionB, optionC, optionD;
    private String correctAnswer; // "A"/"B"/"C"/"D"

    public Question() {}
    public Question(int id, String question, String a, String b, String c, String d, String correct) {
        this.id = id; this.question = question; optionA = a; optionB = b; optionC = c; optionD = d; correctAnswer = correct;
    }
    public Question(String question, String a, String b, String c, String d, String correct) {
        this(0, question, a, b, c, d, correct);
    }

    // getters & setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getOptionA() { return optionA; }
    public void setOptionA(String optionA) { this.optionA = optionA; }
    public String getOptionB() { return optionB; }
    public void setOptionB(String optionB) { this.optionB = optionB; }
    public String getOptionC() { return optionC; }
    public void setOptionC(String optionC) { this.optionC = optionC; }
    public String getOptionD() { return optionD; }
    public void setOptionD(String optionD) { this.optionD = optionD; }
    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }
}
