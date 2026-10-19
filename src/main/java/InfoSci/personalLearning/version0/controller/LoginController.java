package InfoSci.personalLearning.version0.controller;

import java.util.List;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import InfoSci.personalLearning.version0.dao.RoomDao;
import InfoSci.personalLearning.version0.dao.RoomMemberDao;
import InfoSci.personalLearning.version0.dao.StudySessionDao;
import InfoSci.personalLearning.version0.dao.UserDao;
import InfoSci.personalLearning.version0.entity.Room;
import InfoSci.personalLearning.version0.entity.StudySession;
import InfoSci.personalLearning.version0.entity.User;

@Controller
public class LoginController {

    @Autowired
    private UserDao userDao;

    private RoomDao dao = new RoomDao();

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }
    
    @GetMapping("/login")
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam("userId") String userId,
            @RequestParam("password") String password,
            HttpSession session,
            Model model) {

        // Check whether the user ID exists
        User user = userDao.getUser(userId);

        if (user == null) {
            // User does not exist: create a new account
            User newUser = new User(userId, password, "USER");
            boolean success = userDao.insertUser(newUser);

            if (!success) {
                model.addAttribute("errorMessage",
                        "ユーザー登録に失敗しました。もう一度お試しください。");
                return "login";
            }

            // Automatically log in the newly registered user
            session.setAttribute("user", newUser);
            return "redirect:/syncRooms";
        }

        // User exists: verify password
        if (!password.equals(user.getPassword())) {
            model.addAttribute("errorMessage","ユーザーIDまたはパスワードが正しくありません。");
            return "login";
        }

        // Login successful
        session.setAttribute("user", user);

        if ("ADMIN".equals(user.getRole())) {
            return "redirect:/roomManager";
        }
        return "redirect:/syncRooms";
    }
    
    /**
     * Logout
     */
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            String userId = user.getUserId();

            // Save any still-running study session before logging out.
            StudySessionDao studySessionDao = new StudySessionDao();
            List<StudySession> sessions = studySessionDao.getSessionsByUser(userId);
            if (sessions != null) {
                for (StudySession studySession : sessions) {
                    if (studySession != null && studySession.getEndTime() == null
                            && studySession.getSessionId() != null) {
                        studySessionDao.endSession(studySession.getSessionId());
                    }
                }
            }

            // Remove the user from any room they left open in another tab.
            RoomMemberDao roomMemberDao = new RoomMemberDao();
            List<Room> rooms = dao.getRoomList();
            if (rooms != null) {
                for (Room room : rooms) {
                    if (room != null && room.getRoomId() != null
                            && roomMemberDao.isAlreadyJoined(room.getRoomId(), userId)) {
                        roomMemberDao.leaveRoom(room.getRoomId(), userId);
                    }
                }
            }
        }

        session.invalidate();
        return "redirect:/login";
    }
}