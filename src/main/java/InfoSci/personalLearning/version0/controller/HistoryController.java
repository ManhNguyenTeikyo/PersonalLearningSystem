package InfoSci.personalLearning.version0.controller;

import java.util.ArrayList;
import java.util.List;

import InfoSci.personalLearning.version0.entity.StudyGoal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class HistoryController {

    @GetMapping("/history")
    public String showHistory(Model model) {

        model.addAttribute("activePage", "history");

        model.addAttribute("weekStudyTime", "12時間40分");
        model.addAttribute("monthStudyTime", "46時間15分");
        model.addAttribute("lastMonthStudyTime", "39時間20分");

        List<StudyGoal> goalList = new ArrayList<StudyGoal>();

        goalList.add(new StudyGoal(1, "Java Programming", 90));

        goalList.add(new StudyGoal(2, "Network Study", 60));

        goalList.add(new StudyGoal(3, "English Vocabulary", 30));

        model.addAttribute("goalList", goalList);

        return "history";
    }

    @PostMapping("/addGoal")
    public String addGoal(@RequestParam String goalName, @RequestParam int studyMinutes, Model model) {

        // Database processing will be added later.

        return "redirect:/history";
    }

    @PostMapping("/deleteGoal")
    public String deleteGoal(@RequestParam int goalId) {

        // Database processing will be added later.

        return "redirect:/history";
    }

}
