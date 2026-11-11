package InfoSci.personalLearning.version0.controller;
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
import InfoSci.personalLearning.version0.entity.Room;
import InfoSci.personalLearning.version0.entity.RoomMember;
import InfoSci.personalLearning.version0.entity.StudyGoal;
import InfoSci.personalLearning.version0.entity.User;

@Controller
public class AsyncRoomController {

    private RoomDao roomDao = new RoomDao();
    private RoomMemberDao roomMemberDao = new RoomMemberDao();
    private StudyGoalDao studyGoalDao = new StudyGoalDao();
    
    // =========================================
    // 非同期部屋に参加
    // =========================================

    @PostMapping("/joinAsyncRoom")
    public String joinAsyncRoom(
            @RequestParam("goalId") int goalId,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        String userId = user.getUserId();
        roomMemberDao.expireStaleMembers(60);
        Room room = roomDao.getAsyncRoom();

        if (room == null) {
            return "redirect:/syncRooms?error=room";
        }
        
        Long roomId = room.getRoomId();

        // Must be ASYNC
        if (!"ASYNC".equals(room.getRoomType())) {
            return "redirect:/syncRooms?error=room";
        }

        // Already joined
        if (roomMemberDao.isAlreadyJoined(roomId,userId)) {
            return "redirect:/asyncStudyRoom?roomId=" + roomId;
        }
        if (roomMemberDao.isJoinedAnyRoom(userId)) {
            return "redirect:/syncRooms?error=already";
        }

        // Capacity
        long currentUsers =
                roomMemberDao.countCurrentMembers(roomId);

        if (currentUsers >= room.getCapacity()) {
            return "redirect:/syncRooms?error=full";
        }

        // Goal exists
        StudyGoal goal =studyGoalDao.findById(goalId);

        if (goal == null) {
            return "redirect:/syncRooms?error=goal";
        }

        // Goal belongs to this user
        if (!studyGoalDao.belongsToUser(goalId,userId)) {
            return "redirect:/syncRooms?error=goal";
        }

        // RoomMember登録と最初のStudySession作成を同一トランザクションで実行。
        // 定員・1ユーザー1部屋・目標の所有者もDAO内で再確認する。
        boolean joined = roomMemberDao.joinRoomAndStartSession(user, room, goalId);
        if (!joined) {
            return "redirect:/syncRooms?error=join";
        }
        return "redirect:/asyncStudyRoom?roomId=" + roomId;
    }
    
    // =========================================
    // 非同期学習部屋を表示
    // =========================================
    @GetMapping("/asyncStudyRoom")
    public String asyncStudyRoom(
            @RequestParam("roomId") Long roomId,
            HttpSession session,
            Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        String userId = user.getUserId();
        roomMemberDao.expireStaleMembers(60);

        Room room = roomDao.getRoom(roomId);

        if (room == null) {
            return "redirect:/asyncRoom";
        }

        if (!"ASYNC".equals(room.getRoomType())) {
            return "redirect:/asyncRoom";
        }

        if (!roomMemberDao.isAlreadyJoined(roomId,userId)) {
            return "redirect:/asyncRoom";
        }

        List<RoomMember> members = roomMemberDao.getCurrentMembers(roomId);
        String currentStatus = roomMemberDao.getCurrentStatus(roomId,userId);
        if (currentStatus == null) {
            return "redirect:/asyncRoom";
        }
        model.addAttribute("roomId", roomId);
        model.addAttribute("roomCapacity", room.getCapacity());
        model.addAttribute("members", members);
        model.addAttribute("currentStatus", currentStatus);
        model.addAttribute("activePage", "async");
        return "asyncStudyRoom";
    }
      
    @PostMapping("/updateAsyncRoomStatus")
    public String updateAsyncRoomStatus(
            @RequestParam("roomId") Long roomId,
            @RequestParam("status") String status,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        String userId = user.getUserId();
        roomMemberDao.expireStaleMembers(60);
        Room room = roomDao.getRoom(roomId);
        if (room == null || !"ASYNC".equals(room.getRoomType())
                || !roomMemberDao.isAlreadyJoined(roomId, userId)) {
            return "redirect:/syncRooms";
        }
        if (!"STUDYING".equals(status) && !"BREAK".equals(status)) {
            return "redirect:/asyncStudyRoom?roomId=" + roomId;
        }
        // StudySessionの終了/再開とRoomMemberの状態更新を同一トランザクションで実行。
        boolean updated = roomMemberDao.changeStatusWithSession(roomId, userId, status);
        if (!updated) {
            return "redirect:/asyncStudyRoom?roomId=" + roomId + "&error=status";
        }
        return "redirect:/asyncStudyRoom?roomId=" + roomId;
    }
    
    @PostMapping("/leaveAsyncRoom")
    public String leaveAsyncRoom(
            @RequestParam("roomId") Long roomId,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }
        
        String userId = user.getUserId();

        /*
         * End active study session
         */
        Room room = roomDao.getRoom(roomId);
        if (room == null || !"ASYNC".equals(room.getRoomType())
                || !roomMemberDao.isAlreadyJoined(roomId, userId)) {
            return "redirect:/syncRooms";
        }

        // DAO handles both STUDYING (finish session) and BREAK (no active session).
        roomMemberDao.leaveRoom(roomId, userId);
        return "redirect:/syncRooms";
    }
}