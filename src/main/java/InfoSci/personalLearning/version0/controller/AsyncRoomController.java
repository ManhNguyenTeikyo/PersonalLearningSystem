package InfoSci.personalLearning.version0.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AsyncRoomController {

    /*
     * 非同期部屋画面表示
     */
    @GetMapping("/asyncRoom")
    public String showAsyncRoom(Model model) {

        // Room information
        model.addAttribute("roomName", "非同期部屋");

        model.addAttribute("roomType", "自由学習");

        return "asyncRoom";

    }

    /*
     * 非同期部屋退出
     */
    @PostMapping("/leaveAsyncRoom")
    public String leaveAsyncRoom() {

        // TODO:
        // Later:
        // - remove user from room
        // - update database
        // - save activity record

        return "redirect:/syncRooms";

    }

}