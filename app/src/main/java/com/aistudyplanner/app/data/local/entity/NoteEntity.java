package com.aistudyplanner.app.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "notes")
public class NoteEntity {

    @PrimaryKey(autoGenerate = true)
    private long id;

    @ColumnInfo(name = "user_id") private long userId;
    @ColumnInfo(name = "title") private String title;
    @ColumnInfo(name = "content") private String content;
    @ColumnInfo(name = "summary") private String summary;
    @ColumnInfo(name = "subject") private String subject;
    @ColumnInfo(name = "is_voice") private boolean isVoiceNote;
    @ColumnInfo(name = "audio_path") private String audioFilePath;
    @ColumnInfo(name = "pdf_path") private String pdfFilePath;
    @ColumnInfo(name = "tags") private String tags;
    @ColumnInfo(name = "created_at") private long createdAt;
    @ColumnInfo(name = "updated_at") private long updatedAt;

    public NoteEntity(long userId, String title, String content, String subject) {
        this.userId = userId;
        this.title = title;
        this.content = content;
        this.subject = subject;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public boolean isVoiceNote() { return isVoiceNote; }
    public void setVoiceNote(boolean voiceNote) { isVoiceNote = voiceNote; }
    public String getAudioFilePath() { return audioFilePath; }
    public void setAudioFilePath(String audioFilePath) { this.audioFilePath = audioFilePath; }
    public String getPdfFilePath() { return pdfFilePath; }
    public void setPdfFilePath(String pdfFilePath) { this.pdfFilePath = pdfFilePath; }
    public String getTags() { return tags; }
    public void setTags(String tags) { this.tags = tags; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
