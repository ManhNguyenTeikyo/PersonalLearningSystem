package InfoSci.personalLearning.version0.controller;

import javax.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import InfoSci.personalLearning.version0.dao.UserDao;
import InfoSci.personalLearning.version0.entity.User;

@Controller
public class LoginController {

    @Autowired
    private UserDao userDao;

    @GetMapping("/")
    public String showLoginPage() {

        return "login";

    }

    @PostMapping("/login")
    public String login(
            @RequestParam("userId") String userId,
            @RequestParam("password") String password,
            HttpSession session,
            Model model) {

        User user = userDao.getUser(userId);
        if (user == null) {
            model.addAttribute(
                    "errorMessage",
                    "ユーザーIDまたはパスワードが正しくありません。"
            );
            return "login";
        }

        if (!password.equals(user.getPassword())) {
            model.addAttribute(
                    "errorMessage",
                    "ユーザーIDまたはパスワードが正しくありません。"
            );
            return "login";
        }

        session.setAttribute("user", user);
        if ("ADMIN".equals(user.getRole())) {
            return "redirect:/roomManager";
        }
        return "redirect:/syncRooms";
    }

}