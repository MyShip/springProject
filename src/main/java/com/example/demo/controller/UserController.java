package com.example.demo.controller;

import java.util.List;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.demo.entity.Memo;
import com.example.demo.entity.User;
import com.example.demo.service.MemoService;
import com.example.demo.service.UserService;

@Controller
public class UserController {

    @Autowired(required = false)
    private UserService userService;

    @Autowired
    private MemoService memoService;
    
    @GetMapping("/userRegister")
    public String showUserRegisterForm(Model model) {
        model.addAttribute("user", new User());
        return "userRegister";
    }

    @PostMapping("/userRegister")
    public String registerUser(@ModelAttribute("user") User user,@RequestParam String repassword, Model model, HttpSession session) {

        // パスワード確認
        if (!user.getPassword().equals(repassword)) {
            model.addAttribute("error", "パスワードが一致しません");
            model.addAttribute("user", user);
            return "userRegister";
        }

        // UserServiceがある場合の重複確認
        if (userService != null && userService.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "このユーザー名は既に使用されています");
            model.addAttribute("user", user);
            return "userRegister";
        }

        // 登録処理
        User registeredUser;
        if (userService != null) {
            registeredUser = userService.registerUser(user);
        } else {
            registeredUser = user;
            System.out.println("登録されたユーザー: " + user.getUsername());
        }

        // セッションにユーザー情報を保存
        session.setAttribute("user", registeredUser);

        // ユーザーページにリダイレクト
        return "redirect:/userPage";
    }

    
    
    @GetMapping("/userPage")
    public String userPage(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // ユーザー情報をModelに追加
        model.addAttribute("user", currentUser);
        
        // ユーザーのメモリストを取得してModelに追加
        List<Memo> memoList = memoService.getMemosByUserId(currentUser.getId());
        model.addAttribute("memoList", memoList);
        
        // デバッグ用ログ
        System.out.println("User: " + currentUser.getUsername());
        System.out.println("Memo count: " + (memoList != null ? memoList.size() : "null"));
        
        return "userPage";
    }
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        // セッションを無効化
        session.invalidate();
        return "redirect:/";
    }
    @GetMapping("/logIn")
    public String showLoginForm(Model model) {
        System.out.println("GET /login が呼ばれました");
        model.addAttribute("user", new User());
        return "userPage";
    }
    @PostMapping("/logIn")
    public String login(@RequestParam String username, 
                       @RequestParam String password,
                       HttpSession session, 
                       Model model,
                       RedirectAttributes redirectAttributes) {
        
        try {
            // ユーザー認証
            User user = userService.authenticateUser(username, password);
            
            if (user != null) {
                // ログイン成功：セッションにユーザー情報を保存
                session.setAttribute("user", user);
                redirectAttributes.addFlashAttribute("message", "ログインに成功しました");
                return "redirect:/userPage";
            } else {
                // ログイン失敗
                model.addAttribute("error", "ユーザー名またはパスワードが間違っています");
                model.addAttribute("username", username); // 入力値を保持
                return "logIn";
            }
            
        } catch (Exception e) {
            model.addAttribute("error", "ログイン中にエラーが発生しました");
            model.addAttribute("username", username);
            return "logIn";
        }
    }
}