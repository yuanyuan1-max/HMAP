package com.hmap.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Student_Answer")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class StudentAnswer {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;
    
    @Column(name = "answer_content", columnDefinition = "TEXT")
    private String answerContent;
    
    @Column(name = "answer_time")
    private LocalDateTime answerTime;
    
    // 构造函数
    public StudentAnswer() {}
    
    public StudentAnswer(Student student, Question question, String answerContent) {
        this.student = student;
        this.question = question;
        this.answerContent = answerContent;
        this.answerTime = LocalDateTime.now();
    }
    
    // Getter和Setter方法
    public Integer getId() {
        return id;
    }
    
    public void setId(Integer id) {
        this.id = id;
    }
    
    public Student getStudent() {
        return student;
    }
    
    public void setStudent(Student student) {
        this.student = student;
    }
    
    public Question getQuestion() {
        return question;
    }
    
    public void setQuestion(Question question) {
        this.question = question;
    }
    
    public String getAnswerContent() {
        return answerContent;
    }
    
    public void setAnswerContent(String answerContent) {
        this.answerContent = answerContent;
    }
    
    public LocalDateTime getAnswerTime() {
        return answerTime;
    }
    
    public void setAnswerTime(LocalDateTime answerTime) {
        this.answerTime = answerTime;
    }
    
    @PrePersist
    protected void onCreate() {
        if (answerTime == null) {
            answerTime = LocalDateTime.now();
        }
    }
}
