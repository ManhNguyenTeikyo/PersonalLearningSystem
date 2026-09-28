package InfoSci.personalLearning.version0.entity;

public class StudyGoal {

    private int goalId;
    private String goalName;
    private int studyMinutes;

    public StudyGoal() {
    }

    public StudyGoal(int goalId, String goalName, int studyMinutes) {
        this.goalId = goalId;
        this.goalName = goalName;
        this.studyMinutes = studyMinutes;
    }

    public int getGoalId() {
        return goalId;
    }

    public void setGoalId(int goalId) {
        this.goalId = goalId;
    }

    public String getGoalName() {
        return goalName;
    }

    public void setGoalName(String goalName) {
        this.goalName = goalName;
    }

    public int getStudyMinutes() {
        return studyMinutes;
    }

    public void setStudyMinutes(int studyMinutes) {
        this.studyMinutes = studyMinutes;
    }

}
