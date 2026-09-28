package InfoSci.personalLearning.version0.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class StudyRoomController {

    @GetMapping("/studyRoom")
    public String studyRoom(Model model) {

        model.addAttribute("activePage", "sync");
        model.addAttribute("roomName", "8:00-9:00ルーム");
        model.addAttribute("roomType", "同期部屋");
        model.addAttribute("remainTime", "00:45:29");

        return "studyRoom";
    }

    @PostMapping("/joinRoom")
    public String joinRoom() {

        return "redirect:/studyRoom";

    }

    @PostMapping("/leaveRoom")
    public String leaveRoom() {

        return "redirect:/syncRooms";

    }

}
