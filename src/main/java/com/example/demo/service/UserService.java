package com.example.demo.service;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    // Userオブジェクトを受け取るregisterUserメソッド
    public User registerUser(User user) {
        // ユーザー名の重複チェック
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("ユーザー名は既に使用されています");
        }
        
        // パスワードのハッシュ化（本番では必須）
        String hashedPassword = hashPassword(user.getPassword());
        user.setPassword(hashedPassword);
        
        // ユーザー保存
        return userRepository.save(user);
    }
    
    // String引数を受け取るregisterUserメソッド（オーバーロード）
    public User registerUser(String username, String password, String email) {
        // ユーザー名の重複チェック
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("ユーザー名は既に使用されています");
        }
        
        // パスワードのハッシュ化（本番では必須）
        String hashedPassword = hashPassword(password);
        
        // ユーザー作成と保存
        User user = new User(username, hashedPassword, email);
        return userRepository.save(user);
    }
    
    // existsByUsernameメソッドを追加
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    private String hashPassword(String password) {
        // 実際にはBCryptPasswordEncoderなどを使用
        return password; // 簡易版
    }
    
    public Optional<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

 // 認証メソッドを追加
    public User authenticateUser(String username, String password) {
        System.out.println("UserService.authenticateUser呼び出し");
        System.out.println("検索するユーザー名: " + username);
        
        Optional<User> userOptional = userRepository.findByUsername(username);
        
        if (userOptional.isPresent()) {
            User user = userOptional.get();
            System.out.println("ユーザーが見つかりました: " + user.getUsername());
            
            // パスワード検証（現在は平文比較）
            if (verifyPassword(password, user.getPassword())) {
                System.out.println("パスワード認証成功");
                return user;
            } else {
                System.out.println("パスワード認証失敗");
            }
        } else {
            System.out.println("ユーザーが見つかりません: " + username);
        }
        return null; // 認証失敗
    }
    
    // パスワード検証メソッド
    private boolean verifyPassword(String rawPassword, String hashedPassword) {
        // 現在は簡易版（平文比較）
        // 本番環境ではBCryptPasswordEncoderを使用
        boolean result = rawPassword.equals(hashedPassword);
        System.out.println("パスワード検証結果: " + result);
        return result;
    }
}