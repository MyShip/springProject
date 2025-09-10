package com.example.demo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Memo;
import com.example.demo.repository.MemoRepository;

@Service 
public class MemoService {
    
    @Autowired
    private MemoRepository memoRepository;
    
    /**
     * メモを保存
     */
    public void saveMemo(String title, String content, Long userId) {
        Memo memo = new Memo();
        memo.setTitle(title);
        memo.setContent(content);
        memo.setUserId(userId);
        // memo.setCreateAt(LocalDateTime.now()); // 必要に応じて
        memoRepository.save(memo);
    }
    /**
     * メモを更新
     */
    public boolean updateMemo(Long memoId, String title, String content, Long userId) {
        Optional<Memo> optionalMemo = memoRepository.findByIdAndUserId(memoId, userId);
        if (optionalMemo.isPresent()) {
            Memo memo = optionalMemo.get();
            memo.setTitle(title);
            memo.setContent(content);
            // updateAtがある場合は更新
            // memo.setUpdateAt(LocalDateTime.now());
            memoRepository.save(memo);
            return true;
        }
        return false;
    }
    /**
     * ユーザーIDに基づいてメモリストを取得
     */
    public List<Memo> getMemosByUserId(Long userId) {
        return memoRepository.findByUserIdOrderByCreateAtDesc(userId);
    }
    
    /**
     * メモIDとユーザーIDでメモを取得（セキュリティチェック付き）
     */
    public Memo getMemoById(Long memoId, Long userId) {
        Optional<Memo> memo = memoRepository.findByIdAndUserId(memoId, userId);
        return memo.orElse(null);
    }
    
    /**
     * メモを削除（セキュリティチェック付き）
     */
    public boolean deleteMemo(Long memoId, Long userId) {
        Optional<Memo> memo = memoRepository.findByIdAndUserId(memoId, userId);
        if (memo.isPresent()) {
            memoRepository.delete(memo.get());
            return true;
        }
        return false;
    }
}