package com.example.demo.controller;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.demo.entity.Memo;
import com.example.demo.entity.User;
import com.example.demo.service.MemoService;

@Controller
public class MemoController {
    
    @Autowired(required = false)
    private MemoService memoService;
    
    @PostMapping("/MemoRegister")
    public String registerMemo(
        @RequestParam(required = false) Long id,
        @RequestParam(required = false) Long memoId, // 編集時のメモID
        @RequestParam String title,
        @RequestParam String content,
        HttpSession session,
        Model model
    ) {
        System.out.println("受信したパラメータ:");
        System.out.println("id: " + id);
        System.out.println("memoId: " + memoId);
        System.out.println("title: " + title);
        System.out.println("content: " + content);
        
        // セッションからユーザー情報を取得
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // 編集か新規作成かを判定
        if (memoId != null) {
            // 編集処理
            memoService.updateMemo(memoId, title, content, currentUser.getId());
        } else {
            // 新規作成処理
            memoService.saveMemo(title, content, currentUser.getId());
        }
        
        return "redirect:/userPage";
    }
    
    // メモ削除
    @PostMapping("/MemoDelete")
    public String deleteMemo(@RequestParam Long id, HttpSession session) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        memoService.deleteMemo(id, currentUser.getId());
        
        return "redirect:/userPage";
    }
    
    // メモ作成ページへの遷移
    @GetMapping("/MemoPage")
    public String memoPage(HttpSession session, Model model) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        model.addAttribute("user", currentUser);
        
        return "memoPage";
    }
    
    // メモ編集ページへの遷移
    @PostMapping("/MemoEdit")
    public String memoEdit(
        @RequestParam Long id,
        HttpSession session, 
        Model model
    ) {
        User currentUser = (User) session.getAttribute("user");
        if (currentUser == null) {
            return "redirect:/login";
        }
        
        // 編集対象のメモを取得
        Memo memo = memoService.getMemoById(id, currentUser.getId());
        if (memo == null) {
            // メモが見つからない場合はユーザーページにリダイレクト
            return "redirect:/userPage";
        }
        
        model.addAttribute("user", currentUser);
        model.addAttribute("memo", memo);
        
        return "memoPage";
    }
}