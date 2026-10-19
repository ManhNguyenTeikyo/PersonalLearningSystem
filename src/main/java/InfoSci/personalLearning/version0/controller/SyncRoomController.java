package InfoSci.personalLearning.version0.controller;

import java.time.Duration;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import InfoSci.personalLearning.version0.dao.RoomDao;
import InfoSci.personalLearning.version0.dao.RoomMemberDao;
import InfoSci.personalLearning.version0.entity.Room;
import InfoSci.personalLearning.version0.dao.StudyGoalDao;
import InfoSci.personalLearning.version0.entity.StudyGoal;
import InfoSci.personalLearning.version0.entity.User;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SyncRoomController {

    private RoomDao roomDao = new RoomDao();
    private RoomMemberDao roomMemberDao = new RoomMemberDao();
    private StudyGoalDao studyGoalDao = new StudyGoalDao();

    @GetMapping("/syncRooms")
    public String showRooms(Model model, HttpSession session) {
        
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            return "redirect:/login";
        }

        // ユーザーの学習目標を取得
        List<StudyGoal> goals = studyGoalDao.findByUser(user);
        model.addAttribute("goals", goals);

        //同期部屋の一覧を取得
        List<Room> syncRooms = roomDao.getSyncRoomList();
        model.addAttribute("activePage", "sync");


        // 1 hour
        List<Room> morning1HourRooms = new ArrayList<Room>();
        List<Room> afternoon1HourRooms = new ArrayList<Room>();
        List<Room> night1HourRooms = new ArrayList<Room>();

        // 30 minutes
        List<Room> morning30MinRooms = new ArrayList<Room>();
        List<Room> afternoon30MinRooms = new ArrayList<Room>();
        List<Room> night30MinRooms = new ArrayList<Room>();

        Map<Long, Long> currentUsersMap = new HashMap<Long, Long>();
        Map<Long, Boolean> canJoinMap = new HashMap<Long, Boolean>();

        if (syncRooms != null) {
            for (Room room : syncRooms) {
                // 現在の参加人数
                long currentUsers =
                        roomMemberDao.countCurrentMembers(room.getRoomId());

                currentUsersMap.put(room.getRoomId(), currentUsers);

                // 入室可能時間
                boolean canJoin = roomDao.canJoinRoom(room);

                // 定員チェック
                if (currentUsers >= room.getCapacity()) {
                    canJoin = false;
                }
                canJoinMap.put(room.getRoomId(), canJoin);

                // 開始時間
                LocalTime startTime = room.getStartTime();
                LocalTime endTime = room.getEndTime();
                if (startTime == null || endTime == null) {
                    continue;
                }

                // 部屋の時間を計算
                long minutes = Duration.between(startTime, endTime).toMinutes();

                // 朝・昼・夜を判定
                boolean isMorning = startTime.isBefore(LocalTime.of(12, 0));
                boolean isAfternoon =
                        !startTime.isBefore(LocalTime.of(12, 0))
                        && startTime.isBefore(LocalTime.of(18, 0));
                boolean isNight =
                        !startTime.isBefore(LocalTime.of(18, 0));

                // =========================
                // 1時間部屋
                // =========================

                if (minutes == 60) {
                    if (isMorning) {
                        morning1HourRooms.add(room);
                    } else if (isAfternoon) {
                        afternoon1HourRooms.add(room);
                    } else if (isNight) {
                        night1HourRooms.add(room);
                    }

                // =========================
                // 30分部屋
                // =========================
                } else if (minutes == 30) {
                    if (isMorning) {
                        morning30MinRooms.add(room);
                    } else if (isAfternoon) {
                        afternoon30MinRooms.add(room);
                    } else if (isNight) {
                        night30MinRooms.add(room);
                    }
                }
            }
        }

        // 1時間
        model.addAttribute("morning1HourRooms", morning1HourRooms);
        model.addAttribute("afternoon1HourRooms", afternoon1HourRooms);
        model.addAttribute("night1HourRooms", night1HourRooms);

        // 30分
        model.addAttribute("morning30MinRooms", morning30MinRooms);
        model.addAttribute("afternoon30MinRooms", afternoon30MinRooms);
        model.addAttribute("night30MinRooms", night30MinRooms);

        // 共通
        model.addAttribute("currentUsersMap", currentUsersMap);
        model.addAttribute("canJoinMap", canJoinMap);

        return "syncRooms";
    }
}