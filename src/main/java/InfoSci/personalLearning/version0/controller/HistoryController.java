package InfoSci.personalLearning.version0.controller;

import java.util.List;

import javax.servlet.http.HttpSession;

import InfoSci.personalLearning.version0.dao.StudyGoalDao;
import InfoSci.personalLearning.version0.entity.StudyGoal;
import InfoSci.personalLearning.version0.entity.User;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class HistoryController {

    @Autowired
    private StudyGoalDao studyGoalDao;

    // 学習履歴画面の表示
    @GetMapping("/history")
    public String showHistory(Model model, HttpSession session) {

        // ログインユーザーを取得
        User user = (User) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/login";
        }

        model.addAttribute("activePage", "history");

        // 学習時間（現在は仮データ）
        model.addAttribute("weekStudyTime", "12時間40分");
        model.addAttribute("monthStudyTime", "46時間15分");
        model.addAttribute("lastMonthStudyTime", "39時間20分");

        // DBからログインユーザーの目標一覧を取得
        List<StudyGoal> goalList = studyGoalDao.findByUser(user);

        model.addAttribute("goalList", goalList);

        return "history";
    }

    // 学習目標の追加
    @PostMapping("/addGoal")
    public String addGoal(
            @RequestParam String goalName,
            @RequestParam int studyMinutes,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/login";
        }

        // 入力内容の確認
        if (goalName == null || goalName.trim().isEmpty()
                || studyMinutes < 0) {

            redirectAttributes.addFlashAttribute(
                "error", "目標名と学習時間を正しく入力してください。"
            );

            return "redirect:/history";
        }

        // 学習目標を作成
        StudyGoal goal = new StudyGoal(
            goalName.trim(),
            studyMinutes,
            user
        );

        // DBに保存
        studyGoalDao.save(goal);

        return "redirect:/history";
    }

    // 学習目標の削除
    @PostMapping("/deleteGoal")
    public String deleteGoal(
            @RequestParam int goalId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("loginUser");

        if (user == null) {
            return "redirect:/login";
        }

        // DBから削除（ユーザー本人の目標のみ）
        boolean result = studyGoalDao.deleteGoal(goalId,user.getUserId()
        );

        if (!result) {
            redirectAttributes.addFlashAttribute(
                "error", "目標の削除に失敗しました。"
            );
        }

        return "redirect:/history";
    }
}

