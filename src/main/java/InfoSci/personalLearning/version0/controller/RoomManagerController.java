package InfoSci.personalLearning.version0.controller;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import InfoSci.personalLearning.version0.dao.RoomDao;
import InfoSci.personalLearning.version0.dao.RoomMemberDao;
import InfoSci.personalLearning.version0.dao.StudySessionDao;
import InfoSci.personalLearning.version0.entity.StudySession;
import InfoSci.personalLearning.version0.entity.User;
import InfoSci.personalLearning.version0.entity.Room;

@Controller
public class RoomManagerController {

    private RoomDao dao = new RoomDao();

    /**
     * Room Manager Screen
     */
    @GetMapping("/roomManager")
    public String roomManager(Model model) {
        model.addAttribute("rooms", dao.getRoomList());
        return "roomManager";
    }

    
    /**
     * Add Room Screen
     */
    @GetMapping("/addRoom")
    public String addRoom(Model model) {
        model.addAttribute("room", new Room());
        model.addAttribute("timeList", createTimeList());
        model.addAttribute("studyTime", 60);
        model.addAttribute("mode", "add");
        return "roomForm";
    }

    
    /**
     * Edit Room Screen
     */
    @GetMapping("/editRoom")
    public String editRoom(@RequestParam("roomId") Long roomId, Model model) {
        Room room = dao.getRoom(roomId);
        model.addAttribute("room", room);
        model.addAttribute("timeList", createTimeList());
        model.addAttribute("studyTime", calculateStudyTime(room));
        model.addAttribute("mode", "edit");
        return "roomForm";
    }

    
    /**
     * Insert Room
     */
    @PostMapping("/insertRoom")
    public String insertRoom(@ModelAttribute Room room, @RequestParam("studyTime") int studyTime) {
        dao.insertRoom(room, studyTime);
        return "redirect:/roomManager";
    }

    /**
     * Update Room
     */
    @PostMapping("/updateRoom")
    public String updateRoom(@ModelAttribute Room room, @RequestParam("studyTime") int studyTime) {
        dao.updateRoom(room, studyTime);
        return "redirect:/roomManager";
    }
    
    
    /**
     * Delete Room
     */
    @PostMapping("/deleteRoom")
    public String deleteRoom(@RequestParam("roomId") Long roomId) {
        dao.deleteRoom(roomId);
        return "redirect:/roomManager";
    }

    
    /**
     * Create Time List 08:00 08:30 ... 22:00
     */
    private List<String> createTimeList() {
        List<String> list = new ArrayList<String>();
        LocalTime time = LocalTime.of(8, 0);
        LocalTime end = LocalTime.of(22, 0);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
        while (!time.isAfter(end)) {
            list.add(time.format(formatter));
            time = time.plusMinutes(30);
        }
        return list;
    }

    
    /**
     * Calculate Study Time
     */
    @SuppressWarnings("unused")
    private int calculateStudyTime(Room room) {
        if (room == null) {
            return 60;
        }
        if (room.getStartTime() == null || room.getEndTime() == null) {
            return 60;
        }
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            LocalTime start = room.getStartTime();
            LocalTime end = room.getEndTime();
            long minutes = Duration.between(start, end).toMinutes();
            return (int) minutes;
        } catch (Exception e) {
            return 60;
        }
    }
}