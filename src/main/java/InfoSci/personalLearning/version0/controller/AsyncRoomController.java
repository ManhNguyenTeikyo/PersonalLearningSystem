package InfoSci.personalLearning.version0.controller;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import InfoSci.personalLearning.version0.dao.RoomDao;
import InfoSci.personalLearning.version0.dao.RoomMemberDao;
import InfoSci.personalLearning.version0.dao.StudyGoalDao;
import InfoSci.personalLearning.version0.dao.StudySessionDao;
import InfoSci.personalLearning.version0.entity.Room;
import InfoSci.personalLearning.version0.entity.RoomMember;
import InfoSci.personalLearning.version0.entity.StudyGoal;
import InfoSci.personalLearning.version0.entity.StudySession;
import InfoSci.personalLearning.version0.entity.User;

@Controller
public class AsyncRoomController {

    private RoomDao roomDao = new RoomDao();
    private RoomMemberDao roomMemberDao = new RoomMemberDao();
    private StudyGoalDao studyGoalDao = new StudyGoalDao();
    private StudySessionDao studySessionDao = new StudySessionDao();

    // =========================================
    // 非同期部屋
    // =========================================
    @GetMapping("/asyncRoom")
    public String asyncRoom(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        Room room = roomDao.getAsyncRoom();

        if (room == null) {
            return "redirect:/syncRooms";
        }

        List<StudyGoal> goals =studyGoalDao.findByUser(user);
        model.addAttribute("roomId", room.getRoomId());
        model.addAttribute("roomName", room.getRoomName());
        model.addAttribute("goals", goals);
        model.addAttribute("activePage", "async");
        return "asyncRoom";
    }


    // =========================================
    // 非同期部屋に参加
    // =========================================

    @PostMapping("/joinAsyncRoom")
    public String joinAsyncRoom(
            @RequestParam("roomId") Long roomId,
            @RequestParam("goalId") int goalId,
            HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        String userId = user.getUserId();
        Room room = roomDao.getRoom(roomId);

        if (room == null) {
            return "redirect:/asyncRoom?error=room";
        }

        // Must be ASYNC
        if (!"ASYNC".equals(room.getRoomType())) {
            return "redirect:/asyncRoom?error=room";
        }

        // Already joined
        if (roomMemberDao.isAlreadyJoined(roomId,userId)) {
            return "redirect:/asyncStudyRoom?roomId=" + roomId;
        }

        // Capacity
        long currentUsers =
                roomMemberDao.countCurrentMembers(roomId);

        if (currentUsers >= room.getCapacity()) {
            return "redirect:/asyncRoom?error=full";
        }

        // Goal exists
        StudyGoal goal =studyGoalDao.findById(goalId);

        if (goal == null) {
            return "redirect:/asyncRoom?error=goal";
        }

        // Goal belongs to this user
        if (!studyGoalDao.belongsToUser(goalId,userId)) {
            return "redirect:/asyncRoom?error=goal";
        }

        // Join
        boolean joined =roomMemberDao.joinRoom(user,room);

        if (!joined) {
            return "redirect:/asyncRoom?error=join";
        }

        // Create first study session
        StudySession studySession =studySessionDao.createSession(userId,roomId,goalId);

        if (studySession == null) {
            roomMemberDao.leaveRoom(roomId,userId);
            return "redirect:/asyncRoom?error=session";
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
        model.addAttribute("roomId", roomId);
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
        String currentStatus = roomMemberDao.getCurrentStatus(roomId,userId);

        /*
         * STUDYING → BREAK
         */

        if ("BREAK".equals(status) && "STUDYING".equals(currentStatus)) {
            StudySession activeSession = studySessionDao.getActiveSession(userId,roomId);
            if (activeSession != null) {
                studySessionDao.endSession(activeSession.getSessionId());
            }
            roomMemberDao.updateStatus(roomId,userId,"BREAK");
        }

        /*
         * BREAK → STUDYING
         */
        else if ("STUDYING".equals(status) && "BREAK".equals(currentStatus)) {
            Integer goalId = studySessionDao.getLatestGoalId(userId,roomId);
            if (goalId != null) {
                StudySession newSession = studySessionDao.createSession(userId,roomId,goalId);
                if (newSession != null) {
                    roomMemberDao.updateStatus(roomId,userId,"STUDYING");
                }
            }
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
        StudySession activeSession = studySessionDao.getActiveSession(userId,roomId);

        if (activeSession != null) {
            studySessionDao.endSession(activeSession.getSessionId());
        }

        /*
         * Leave room
         */
        roomMemberDao.leaveRoom(roomId,userId);
        return "redirect:/asyncRoom";
    }
    
    @GetMapping("/asyncRoomInfo")
    @ResponseBody
    public Map<String, Object> asyncRoomInfo(HttpSession session) {

        Map<String, Object> result = new HashMap<String, Object>();
        User user = (User) session.getAttribute("user");
        if (user == null) {
            result.put("roomId", null);
            return result;
        }
        Room room = roomDao.getAsyncRoom();
        if (room == null) {
            result.put("roomId", null);
            return result;
        }
        result.put("roomId", room.getRoomId());
        return result;
    }
}