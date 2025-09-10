package com.example.demo.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.example.demo.entity.Memo;

@Repository
public interface MemoRepository extends JpaRepository<Memo, Long> {
    
    // ユーザーIDで検索（作成日時の降順）
    List<Memo> findByUserIdOrderByCreateAtDesc(Long userId);
    
    // 特定のユーザーのメモ件数を取得
    Long countByUserId(Long userId);
    
    // 特定のユーザーのメモ存在確認
    boolean existsByUserId(Long userId);
    
    // タイトルで部分検索（特定ユーザー）
    List<Memo> findByUserIdAndTitleContainingIgnoreCaseOrderByCreateAtDesc(
        Long userId, String title);
    
    // 内容で部分検索（特定ユーザー）
    List<Memo> findByUserIdAndContentContainingIgnoreCaseOrderByCreateAtDesc(
        Long userId, String content);
    
    // タイトルまたは内容で検索（特定ユーザー）
    @Query("SELECT m FROM Memo m WHERE m.userId = :userId AND " +
           "(LOWER(m.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(m.content) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "ORDER BY m.createAt DESC")
    List<Memo> findByUserIdAndKeyword(@Param("userId") Long userId, 
                                     @Param("keyword") String keyword);
    
    // 最新のメモを指定件数取得（特定ユーザー）
    List<Memo> findTop10ByUserIdOrderByCreateAtDesc(Long userId);
    
    // メモIDとユーザーIDで検索（セキュリティ目的）
    Optional<Memo> findByIdAndUserId(Long id, Long userId);
    
    // ユーザーのメモを削除
    void deleteByUserId(Long userId);
}