package com.example.demo.dto;

public class MemoRegistrationRequest {
    private String title;
    private String content;
    
    // ゲッターとセッター
    public String getTitle() { 
    	return title;
    }
    public void setTitle(String title) { 
    	this.title = title; 
    }
    
    public String getContent() { 
    	return content;
    }
    public void setContent(String content) { 
    	this.content = content;
    }
}
