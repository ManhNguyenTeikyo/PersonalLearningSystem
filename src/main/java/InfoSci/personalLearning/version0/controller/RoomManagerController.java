package InfoSci.personalLearning.version0.controller;

import java.time.Duration;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import InfoSci.personalLearning.version0.dao.RoomDao;
import InfoSci.personalLearning.version0.dao.RoomMemberDao;
import InfoSci.personalLearning.version0.entity.Room;
import InfoSci.personalLearning.version0.entity.User;

@Controller
public class RoomManagerController {

    private final RoomDao dao = new RoomDao();
    private final RoomMemberDao roomMemberDao = new RoomMemberDao();
    private static final List<Integer> VALID_STUDY_TIMES =
            Arrays.asList(30, 60, 90, 120, 150, 180);

    @GetMapping("/roomManager")
    public String roomManager(
            Model model,
            HttpSession session,
            @RequestParam(value = "message", required = false) String message) {
        String redirect = checkAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        List<Room> rooms = dao.getSyncRoomList();
        if (rooms == null) {
            rooms = Collections.emptyList();
        }

        Map<Long, Long> currentUsersMap = new HashMap<Long, Long>();
        for (Room room : rooms) {
            if (room != null && room.getRoomId() != null) {
                currentUsersMap.put(
                        room.getRoomId(),
                        roomMemberDao.countCurrentMembers(room.getRoomId()));
            }
        }

        model.addAttribute("rooms", rooms);
        model.addAttribute("currentUsersMap", currentUsersMap);
        model.addAttribute("activePage", "manager");
        setManagerMessage(model, message);
        return "roomManager";
    }

    @GetMapping("/addRoom")
    public String addRoom(Model model, HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) {
            return redirect;
        }
        Room room = new Room();
        room.setRoomType("SYNC");
        prepareForm(model, room, 60, "add");
        return "roomForm";
    }

    @GetMapping("/editRoom")
    public String editRoom(
            @RequestParam("roomId") Long roomId,
            Model model,
            HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        Room room = dao.getRoom(roomId);
        if (room == null || !"SYNC".equals(room.getRoomType())) {
            return "redirect:/roomManager?message=roomNotFound";
        }
        prepareForm(model, room, calculateStudyTime(room), "edit");
        return "roomForm";
    }

    @PostMapping("/insertRoom")
    public String insertRoom(
            @ModelAttribute Room room,
            @RequestParam("studyTime") int studyTime,
            Model model,
            HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        String validationError = validateRoom(room, studyTime);
        if (validationError != null) {
            room.setRoomType("SYNC");
            prepareForm(model, room, studyTime, "add");
            model.addAttribute("errorMessage", validationError);
            return "roomForm";
        }

        room.setRoomName(room.getRoomName().trim());
        room.setRoomType("SYNC");
        if (!dao.insertRoom(room, studyTime)) {
            prepareForm(model, room, studyTime, "add");
            model.addAttribute("errorMessage", "部屋を登録できませんでした。入力内容とデータベースを確認してください。");
            return "roomForm";
        }
        return "redirect:/roomManager?message=created";
    }

    @PostMapping("/updateRoom")
    public String updateRoom(
            @ModelAttribute Room room,
            @RequestParam("studyTime") int studyTime,
            Model model,
            HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        Room existing = room.getRoomId() == null ? null : dao.getRoom(room.getRoomId());
        if (existing == null || !"SYNC".equals(existing.getRoomType())) {
            return "redirect:/roomManager?message=roomNotFound";
        }

        String validationError = validateRoom(room, studyTime);
        if (validationError != null) {
            room.setRoomType("SYNC");
            prepareForm(model, room, studyTime, "edit");
            model.addAttribute("errorMessage", validationError);
            return "roomForm";
        }

        room.setRoomName(room.getRoomName().trim());
        room.setRoomType("SYNC");
        if (!dao.updateRoom(room, studyTime)) {
            prepareForm(model, room, studyTime, "edit");
            model.addAttribute("errorMessage", "部屋を変更できませんでした。入力内容とデータベースを確認してください。");
            return "roomForm";
        }
        return "redirect:/roomManager?message=updated";
    }

    @PostMapping("/deleteRoom")
    public String deleteRoom(
            @RequestParam("roomId") Long roomId,
            HttpSession session) {
        String redirect = checkAdmin(session);
        if (redirect != null) {
            return redirect;
        }

        Room room = dao.getRoom(roomId);
        if (room == null || !"SYNC".equals(room.getRoomType())) {
            return "redirect:/roomManager?message=roomNotFound";
        }
        if (!dao.deleteRoom(roomId)) {
            return "redirect:/roomManager?message=deleteFailed";
        }
        return "redirect:/roomManager?message=deleted";
    }

    private String checkAdmin(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        if (!"ADMIN".equals(user.getRole())) {
            return "redirect:/syncRooms";
        }
        return null;
    }

    private void prepareForm(Model model, Room room, int studyTime, String mode) {
        model.addAttribute("room", room);
        model.addAttribute("startTimeValue", room != null && room.getStartTime() != null ? room.getStartTime().toString() : "08:00");
        model.addAttribute("timeList", createTimeList());
        model.addAttribute("studyTime", VALID_STUDY_TIMES.contains(studyTime) ? studyTime : 60);
        model.addAttribute("mode", mode);
        model.addAttribute("activePage", "manager");
    }

    private String validateRoom(Room room, int studyTime) {
        if (room == null || room.getRoomName() == null || room.getRoomName().trim().isEmpty()) {
            return "部屋名を入力してください。";
        }
        if (room.getStartTime() == null) {
            return "開始時間を選択してください。";
        }
        if (room.getCapacity() < 1 || room.getCapacity() > 20) {
            return "最大人数は1～20人の範囲で設定してください。";
        }
        if (!VALID_STUDY_TIMES.contains(studyTime)) {
            return "学習時間は30分、60分、90分、120分、150分、180分から選択してください。";
        }
        return null;
    }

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

    private int calculateStudyTime(Room room) {
        if (room == null || room.getStartTime() == null || room.getEndTime() == null) {
            return 60;
        }
        long minutes = Duration.between(room.getStartTime(), room.getEndTime()).toMinutes();
        if (minutes < 0) {
            minutes += 24 * 60;
        }
        int duration = (int) minutes;
        return VALID_STUDY_TIMES.contains(duration) ? duration : 60;
    }

    private void setManagerMessage(Model model, String message) {
        if (message == null) {
            return;
        }

        // String switch is not supported when the project compiler level is below Java 7.
        // Use equals-based conditionals to keep this controller compatible with older settings.
        if ("created".equals(message)) {
            model.addAttribute("noticeMessage", "部屋を追加しました。");
        } else if ("updated".equals(message)) {
            model.addAttribute("noticeMessage", "部屋情報を変更しました。");
        } else if ("deleted".equals(message)) {
            model.addAttribute("noticeMessage", "部屋を削除しました。");
        } else if ("deleteFailed".equals(message)) {
            model.addAttribute("errorMessage", "部屋を削除できませんでした。学習履歴などで参照されていないか確認してください。");
        } else if ("roomNotFound".equals(message)) {
            model.addAttribute("errorMessage", "対象の同期部屋が見つかりませんでした。");
        }
    }
}
