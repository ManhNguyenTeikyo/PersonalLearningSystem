package InfoSci.personalLearning.version0.controller;

import java.time.Duration;
import java.time.LocalTime;
import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import InfoSci.personalLearning.version0.dao.RoomDao;
import InfoSci.personalLearning.version0.dao.RoomMemberDao;
import InfoSci.personalLearning.version0.dao.StudyGoalDao;
import InfoSci.personalLearning.version0.dao.StudySessionDao;
import InfoSci.personalLearning.version0.entity.StudyGoal;
import InfoSci.personalLearning.version0.entity.StudySession;
import InfoSci.personalLearning.version0.entity.Room;
import InfoSci.personalLearning.version0.entity.RoomMember;
import InfoSci.personalLearning.version0.entity.User;

@Controller
public class StudyRoomController {

    private RoomDao roomDao = new RoomDao();
    private RoomMemberDao roomMemberDao = new RoomMemberDao();
    private StudyGoalDao studyGoalDao = new StudyGoalDao();
    private StudySessionDao studySessionDao = new StudySessionDao();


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
        // 現在時刻
        LocalTime now = LocalTime.now();
        // 残り時間
        long remainingSeconds = 0;

        if (room.getEndTime() != null) {
            LocalTime endTime = room.getEndTime();
            if (now.isBefore(endTime)) {
                remainingSeconds =
                        Duration.between(now, endTime).getSeconds();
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

        // --------------------------------
        // RoomMemberを作成
        // --------------------------------
        boolean joined =roomMemberDao.joinRoom(user, room);
        if (!joined) {
            return "redirect:/syncRooms?error=join";
        }

        // --------------------------------
        // StudySessionを開始
        // --------------------------------
        StudySession studySession =studySessionDao.createSession(user.getUserId(),
                                                                 room.getRoomId(),
                                                                 goalId);

        // StudySession作成失敗時
        if (studySession == null) {
            // RoomMemberだけ残らないように退室処理
            roomMemberDao.leaveRoom(roomId,user.getUserId());
            return "redirect:/syncRooms?error=session";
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

        // ----------------------------------------
        // ① Validate status
        // ----------------------------------------
        if (!"STUDYING".equals(status) && !"BREAK".equals(status)) {
            return "redirect:/studyRoom?roomId=" + roomId;
        }

        // ----------------------------------------
        // ② Get current status
        // ----------------------------------------
        String currentStatus = roomMemberDao.getCurrentStatus(roomId, userId);
        if (currentStatus == null) {
            return "redirect:/syncRooms";
        }

        // Already the same status
        if (currentStatus.equals(status)) {
            return "redirect:/studyRoom?roomId=" + roomId;
        }

        // ========================================
        // ③ 学習中 → 休憩中
        // ========================================
        if ("STUDYING".equals(currentStatus) && "BREAK".equals(status)) {
            StudySession activeSession = studySessionDao.getActiveSession(userId, roomId);
            if (activeSession != null) {
                boolean ended = studySessionDao.endSession(activeSession.getSessionId());
                if (!ended) {
                    return "redirect:/studyRoom?roomId=" + roomId + "&error=session";
                }
            }

            boolean updated = roomMemberDao.updateStatus(roomId,userId,"BREAK");

            if (!updated) {
                return "redirect:/studyRoom?roomId=" + roomId + "&error=status";
            }
            return "redirect:/studyRoom?roomId=" + roomId;
        }

        // ========================================
        // ④ 休憩中 → 学習中
        // ========================================
        if ("BREAK".equals(currentStatus) && "STUDYING".equals(status)) {
            // Get the goal used before the break
            Integer goalId = studySessionDao.getLatestGoalId(userId,roomId);
            if (goalId == null) {
                return "redirect:/studyRoom?roomId=" + roomId + "&error=goal";
            }
            // Create a NEW study session
            StudySession newSession =studySessionDao.createSession(userId,
                                                                    roomId,
                                                                    goalId);
            if (newSession == null) {
                return "redirect:/studyRoom?roomId=" + roomId + "&error=session";
            }
            // Change room member status
            boolean updated = roomMemberDao.updateStatus(roomId,userId,"STUDYING");
            if (!updated) {
                // If status update failed,
                // close the session we just created.
                studySessionDao.endSession(newSession.getSessionId());
                return "redirect:/studyRoom?roomId=" + roomId + "&error=status";
            }
            return "redirect:/studyRoom?roomId=" + roomId;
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
        User user =(User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        String userId = user.getUserId();
        
        // --------------------------------
        // 1. 現在進行中のStudySessionを取得
        // --------------------------------
        StudySession activeSession =studySessionDao.getActiveSession(userId,roomId);
        
        // --------------------------------
        // 2. StudySessionを終了
        // --------------------------------
        if (activeSession != null) {
            studySessionDao.endSession(activeSession.getSessionId());
        }

        // --------------------------------
        // 3. RoomMemberを退室状態にする
        // --------------------------------
        roomMemberDao.leaveRoom(roomId,userId);
        return "redirect:/syncRooms";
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