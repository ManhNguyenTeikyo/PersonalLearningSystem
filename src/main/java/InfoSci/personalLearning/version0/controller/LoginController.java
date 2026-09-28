package InfoSci.personalLearning.version0.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LoginController {
    @GetMapping("/")
    public String showLoginPage() {
        return "login";
    }
    
    @PostMapping("/login")
    public String login(
            @RequestParam("userId") String userId,
            @RequestParam("password") String password,
            Model model) {
        /*
         * Temporary Login Database connection will be added later
         */

        if("admin".equals(userId) && "pass1".equals(password)) {
            return "redirect:/roomManager";
        }
        
        if ("admin".equals(userId) && "pass2".equals(password)) {
            return "redirect:/syncRooms";
        }
        model.addAttribute("errorMessage","ログインに失敗しました。");
        return "login";
        
        
    }

}