package InfoSci.personalLearning.version0.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import InfoSci.personalLearning.version0.dao.RoomMemberDao;
import InfoSci.personalLearning.version0.dao.UserDao;
import InfoSci.personalLearning.version0.entity.User;

@Controller
public class LoginController {

    @Autowired
    private UserDao userDao;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();
    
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
            String passwordHash = passwordEncoder.encode(password);
            User newUser = new User(userId,passwordHash,"USER");
            boolean success = userDao.insertUser(newUser);

            if (!success) {
                model.addAttribute("errorMessage","ユーザー登録に失敗しました。もう一度お試しください。");
                return "login";
            }

            // Automatically log in the newly registered user
            session.setAttribute("user", newUser);
            return "redirect:/syncRooms";
        }

        // User exists: verify password
        if (!passwordEncoder.matches(password,user.getPassword())) {
            model.addAttribute("errorMessage","ログインに失敗しました");
            return "login";
        }

        // ログイン成功
        session.setAttribute("user", user);

        // 管理者
        if ("ADMIN".equals(user.getRole())) {
            return "redirect:/roomManager";
        }

        // 学習者
        if ("USER".equals(user.getRole())) {
            return "redirect:/syncRooms";
        }

        // 不正なロールの場合
        session.invalidate();
        model.addAttribute("errorMessage","ログインに失敗しました");
        return "login";
    }
    
    /**
     * Logout
     */
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user != null) {
            // Close any active study sessions and mark every active room membership left.
            RoomMemberDao roomMemberDao = new RoomMemberDao();
            roomMemberDao.leaveAllRoomsForUser(user.getUserId());
        }

        session.invalidate();
        return "redirect:/login";
    }
}