package InfoSci.personalLearning.version0.entity;

import javax.persistence.*;

@Entity
@Table(name = "goal")
public class StudyGoal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "goal_id")
    private int goalId;

    @Column(name = "goal_name", nullable = false, length = 255)
    private String goalName;

    @Column(name = "study_minutes", nullable = false)
    private int studyMinutes;

    // ユーザーとの多対一の関連付け
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public StudyGoal() {
    }

    public StudyGoal(String goalName, int studyMinutes, User user) {
        this.goalName = goalName;
        this.studyMinutes = studyMinutes;
        this.user = user;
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

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}

