package com.example.socialfeedapp;

public class Post {
    private int id;
    private String text;
    private String imagePath;
    private int likes;
    private int commentsCount;

    public Post(int id, String text, String imagePath, int likes) {
        this.id = id;
        this.text = text;
        this.imagePath = imagePath;
        this.likes = likes;
        this.commentsCount = 0;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }

    public int getLikes() { return likes; }
    public void setLikes(int likes) { this.likes = likes; }

    public int getCommentsCount() { return commentsCount; }
    public void setCommentsCount(int commentsCount) { this.commentsCount = commentsCount; }
}
