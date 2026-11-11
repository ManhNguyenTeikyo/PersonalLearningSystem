package InfoSci.personalLearning.version0.controller;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import InfoSci.personalLearning.version0.dao.RoomDao;
import InfoSci.personalLearning.version0.dao.RoomMemberDao;
import InfoSci.personalLearning.version0.dao.StudyGoalDao;
import InfoSci.personalLearning.version0.entity.StudyGoal;
import InfoSci.personalLearning.version0.entity.Room;
import InfoSci.personalLearning.version0.entity.RoomMember;
import InfoSci.personalLearning.version0.entity.User;

@Controller
public class StudyRoomController {

    private RoomDao roomDao = new RoomDao();
    private RoomMemberDao roomMemberDao = new RoomMemberDao();
    private StudyGoalDao studyGoalDao = new StudyGoalDao();


    /**
     * 学習部屋画面
     */
    @GetMapping("/studyRoom")
    public String studyRoom(
            @RequestParam("roomId") Long roomId,
            HttpSession session,
            Model model) {

        // ログイン確認
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        // 期限切れユーザーと終了済み同期部屋を先に整理
        roomMemberDao.expireStaleMembers(60);

        // 部屋取得
        Room room = roomDao.getRoom(roomId);
        if (room == null) {
            return "redirect:/syncRooms";
        }
        // 同期部屋か確認
        if (!"SYNC".equals(room.getRoomType())) {
            return "redirect:/syncRooms";
        }
        // 現在この部屋に入っているか確認
        if (!roomMemberDao.isAlreadyJoined(
                roomId,
                user.getUserId())) {
            return "redirect:/syncRooms";
        }

        // 現在のメンバー取得
        List<RoomMember> members = roomMemberDao.getCurrentMembers(roomId);
        //　現在のメンバー状態
        String currentStatus = roomMemberDao.getCurrentStatus(roomId, user.getUserId());
        // Calculate the scheduled end as a date-time so cross-midnight rooms
        // (for example 22:00-00:30) show the correct remaining time.
        LocalDateTime now = LocalDateTime.now();
        long remainingSeconds = 0L;
        if (room.getEndTime() != null) {
            LocalDateTime scheduledEnd = now.toLocalDate().atTime(room.getEndTime());
            if (room.getStartTime() != null) {
                LocalTime startTime = room.getStartTime();
                LocalTime endTime = room.getEndTime();
                LocalTime joinStart = startTime.minusMinutes(5);
                boolean overnightRoom = !endTime.isAfter(startTime);
                boolean preStartWindowCrossesMidnight = joinStart.isAfter(startTime);
                if ((overnightRoom && !now.toLocalTime().isBefore(endTime))
                        || (!overnightRoom && preStartWindowCrossesMidnight
                            && !now.toLocalTime().isBefore(joinStart))) {
                    scheduledEnd = scheduledEnd.plusDays(1);
                }
            }
            if (!now.isAfter(scheduledEnd)) {
                remainingSeconds = Duration.between(now, scheduledEnd).getSeconds();
            }
        }

        // 残り時間を表示用に変換
        String remainTime =
                formatRemainTime(remainingSeconds);

        // JSPへ渡す
        model.addAttribute("activePage", "sync");
        model.addAttribute("roomName",room.getRoomName());
        model.addAttribute("roomType","同期部屋");
        model.addAttribute("roomId",roomId);
        model.addAttribute("roomCapacity", room.getCapacity());
        model.addAttribute("members",members);
        model.addAttribute("remainTime",remainTime);
        model.addAttribute("currentUserId",user.getUserId());
        model.addAttribute("currentStatus", currentStatus);
        model.addAttribute("roomEndTime", room.getEndTime());
        model.addAttribute("roomStartTime", room.getStartTime());
        return "studyRoom";
    }


    /**
     * 同期部屋に入室
     */
    @PostMapping("/joinRoom")
    public String joinRoom(
            @RequestParam("roomId") Long roomId,
            @RequestParam("goalId") int goalId,
            HttpSession session) {
        // ログイン確認
        User user = (User) session.getAttribute("user");

        if (user == null) {
            return "redirect:/login";
        }

        // 期限切れメンバーを整理してから参加可否を判定
        roomMemberDao.expireStaleMembers(60);

        // 部屋取得
        Room room = roomDao.getRoom(roomId);

        if (room == null) {
            return "redirect:/syncRooms";
        }

        // 同期部屋か確認
        if (!"SYNC".equals(room.getRoomType())) {
            return "redirect:/syncRooms";
        }

        // 入室可能時間確認
        if (!roomDao.canJoinRoom(room)) {
            return "redirect:/syncRooms?error=time";
        }

        // すでに入室しているか確認
        if (roomMemberDao.isAlreadyJoined(roomId,user.getUserId())) {
            return "redirect:/studyRoom?roomId=" + roomId;
        }
        if (roomMemberDao.isJoinedAnyRoom(user.getUserId())) {
            return "redirect:/syncRooms?error=already";
        }

        // 定員確認
        long currentUsers = roomMemberDao.countCurrentMembers(roomId);
        if (currentUsers >= room.getCapacity()) {
            return "redirect:/syncRooms?error=full";
        }

        // --------------------------------
        // 選択された学習目標を取得
        // --------------------------------
        StudyGoal selectedGoal = studyGoalDao.findById(goalId);
        if (selectedGoal == null) {
            return "redirect:/syncRooms?error=goal";
        }
        
        // 他人の目標を指定できないようにする
        if (!studyGoalDao.belongsToUser(goalId,user.getUserId())) {
            return "redirect:/syncRooms?error=goal";
        }

        // RoomMember登録とStudySession開始を1つのDBトランザクションで実行。
        // 定員・1ユーザー1部屋・目標の所有者もDAO内で再確認する。
        boolean joined = roomMemberDao.joinRoomAndStartSession(user, room, goalId);
        if (!joined) {
            return "redirect:/syncRooms?error=join";
        }
        // 学習部屋へ
        return "redirect:/studyRoom?roomId=" + roomId;
    }


    /**
     * 学習 / 休憩ステータス変更
     */
    @PostMapping("/updateRoomStatus")
    public String updateRoomStatus(
            @RequestParam("roomId") Long roomId,
            @RequestParam("status") String status,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        String userId = user.getUserId();
        roomMemberDao.expireStaleMembers(60);
        Room targetRoom = roomDao.getRoom(roomId);
        // expireStaleMembers() applies the actual scheduled end instant based on
        // this membership's join date, including schedules that cross midnight.
        if (targetRoom == null || !"SYNC".equals(targetRoom.getRoomType())
                || !roomMemberDao.isAlreadyJoined(roomId, userId)) {
            return "redirect:/syncRooms";
        }

        // ----------------------------------------
        // ① Validate status
        // ----------------------------------------
        if (!"STUDYING".equals(status) && !"BREAK".equals(status)) {
            return "redirect:/studyRoom?roomId=" + roomId;
        }

        // Sessionの終了/再開とRoomMemberの状態更新を同一トランザクションで実行。
        boolean updated = roomMemberDao.changeStatusWithSession(roomId, userId, status);
        if (!updated) {
            return "redirect:/studyRoom?roomId=" + roomId + "&error=status";
        }
        return "redirect:/studyRoom?roomId=" + roomId;
    }


    /**
     * 退室
     */
    @PostMapping("/leaveRoom")
    public String leaveRoom(
            @RequestParam("roomId") Long roomId,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Room room = roomDao.getRoom(roomId);
        if (room == null || !"SYNC".equals(room.getRoomType())
                || !roomMemberDao.isAlreadyJoined(roomId, user.getUserId())) {
            return "redirect:/syncRooms";
        }

        // DAO closes an active StudySession when one exists; BREAK has none and is safe.
        roomMemberDao.leaveRoom(roomId, user.getUserId());
        return "redirect:/syncRooms";
    }

    /** Return the live room roster for both SYNC and ASYNC rooms. */
    @GetMapping(value = "/roomMembers", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<String> roomMembers(
            @RequestParam("roomId") Long roomId,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("{\"active\":false,\"reason\":\"login\"}");
        }

        RoomMemberDao.RoomRosterSnapshot snapshot =
                roomMemberDao.getRoomRosterSnapshot(roomId, user.getUserId());
        if (snapshot == null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"active\":false,\"reason\":\"error\"}");
        }
        if (!snapshot.isRoomFound()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("{\"active\":false,\"reason\":\"room\"}");
        }
        if (snapshot.isEnded()) {
            return ResponseEntity.ok("{\"active\":false,\"ended\":true}");
        }
        if (!snapshot.isActive()) {
            return ResponseEntity.ok("{\"active\":false}");
        }

        StringBuilder json = new StringBuilder();
        json.append("{\"active\":true,\"currentStatus\":\"")
                .append(jsonEscape(snapshot.getCurrentStatus()))
                .append("\",\"capacity\":").append(snapshot.getCapacity())
                .append(",\"members\":[");
        List<RoomMemberDao.RoomRosterMember> members = snapshot.getMembers();
        for (int i = 0; i < members.size(); i++) {
            RoomMemberDao.RoomRosterMember member = members.get(i);
            if (i > 0) json.append(',');
            json.append("{\"userId\":\"")
                    .append(jsonEscape(member.getUserId()))
                    .append("\",\"status\":\"")
                    .append(jsonEscape(member.getStatus()))
                    .append("\"}");
        }
        json.append("]}");
        return ResponseEntity.ok(json.toString());
    }

    /** Refresh the caller's 60-second room lease. */
    @PostMapping(value = "/roomHeartbeat", produces = "application/json;charset=UTF-8")
    @ResponseBody
    public ResponseEntity<String> roomHeartbeat(
            @RequestParam("roomId") Long roomId,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("{\"active\":false,\"reason\":\"login\"}");
        }
        boolean active = roomMemberDao.heartbeat(roomId, user.getUserId());
        return ResponseEntity.ok(active ? "{\"active\":true}" : "{\"active\":false}");
    }

    private String jsonEscape(String value) {
        if (value == null) return "";
        StringBuilder escaped = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '\\': escaped.append("\\\\"); break;
                case '"': escaped.append("\\\""); break;
                case '\b': escaped.append("\\b"); break;
                case '\f': escaped.append("\\f"); break;
                case '\n': escaped.append("\\n"); break;
                case '\r': escaped.append("\\r"); break;
                case '\t': escaped.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        escaped.append(String.format("\\u%04x", (int) c));
                    } else {
                        escaped.append(c);
                    }
            }
        }
        return escaped.toString();
    }

    /**
     * 残り時間を HH:mm:ss に変換
     */
    private String formatRemainTime(long seconds) {
        if (seconds < 0) {
            seconds = 0;
        }
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;
        return String.format(
                "%02d:%02d:%02d",
                hours,
                minutes,
                secs);
    }
}