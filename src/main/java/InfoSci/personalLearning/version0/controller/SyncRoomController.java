package InfoSci.personalLearning.version0.controller;

import java.util.ArrayList;
import java.util.List;

import InfoSci.personalLearning.version0.entity.Room;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SyncRoomController {

    @GetMapping("/syncRooms")
    public String showRooms(Model model) {
        
        model.addAttribute("activePage","sync");
        
        List<Room> morningRooms = new ArrayList<Room>();

        morningRooms.add(new Room("", "08:00", "09:00", 12, 20, "入室可能"));

        morningRooms.add(new Room("", "09:00", "10:00", 18, 20, "入室可能"));

        List<Room> afternoonRooms = new ArrayList<Room>();

        afternoonRooms.add(new Room("", "13:00", "14:00", 10, 20, "入出可能"));

        List<Room> nightRooms = new ArrayList<Room>();

        nightRooms.add(new Room("", "19:00", "20:00", 8, 20, "入室可能"));

        model.addAttribute("morningRooms", morningRooms);
        model.addAttribute("afternoonRooms", afternoonRooms);
        model.addAttribute("nightRooms", nightRooms);

        return "syncRooms";
    }

}
