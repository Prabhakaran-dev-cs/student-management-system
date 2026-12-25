package com.college.sms.model;

import com.college.sms.enums.UserRole;
import com.college.sms.enums.UserStatus;
import java.time.LocalDateTime;


public class User {

    private final Long userId ;
    private String userName ;
    private String passwordHash ;
    private String email ;
    private final UserRole role ;
    private LocalDateTime createAt ;
    private UserStatus userStatus ;
    private LocalDateTime lastLogin ;
    private final Student student ;
    private final Teacher teacher ;

    public User(String userName,
                String passwordHash,
                String email,
                UserRole role,
                Student student,
                Teacher teacher) {

        this( null , userName , passwordHash ,
                email , role , UserStatus.ACTIVE , LocalDateTime.now() ,
                null , student , teacher ) ;
    }

    public User(Long userId,
                String userName,
                String passwordHash,
                String email,
                UserRole role,
                UserStatus userStatus ,
                LocalDateTime createAt,
                LocalDateTime lastLogin,
                Student student,
                Teacher teacher) {

        this.userId = userId;
        this.userName = userName;
        this.passwordHash = passwordHash;
        this.email = email;
        this.role = role;
        this.userStatus = userStatus ;
        this.createAt = createAt;
        this.lastLogin = lastLogin;
        this.student = student;
        this.teacher = teacher;

        validateAccountAssociation() ;

    }

    private void validateAccountAssociation() {

        if( role == null ) {
            throw new IllegalArgumentException("User role is required") ;
        }
        switch ( role ) {

            case ADMIN -> {
                if( student != null || teacher != null ) {
                    throw new IllegalArgumentException(
                            "Admin cannot be associated with student or teacher"
                    ) ;
                }
            }

            case STUDENT -> {
                if( student == null || teacher != null ) {
                    throw new IllegalArgumentException(
                            "student role only require a student association"
                    ) ;
                }
            }

            case TEACHER -> {
                if( student != null || teacher == null ) {
                    throw new IllegalArgumentException(
                            "teacher role only requires a teacher association"
                    ) ;
                }
            }


        }
    }

    //Getters

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public UserRole getRole() {
        return role;
    }

    public LocalDateTime getCreateAt() {
        return createAt;
    }

    public UserStatus getUserStatus() {
        return userStatus;
    }

    public LocalDateTime getLastLogin() {
        return lastLogin;
    }

    public Student getStudent() {
        return student;
    }

    public Teacher getTeacher() {
        return teacher;
    }

    //update Methods

    public void updateUsername(String userName) {
        this.userName = userName;
    }

    public void updatePasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public void updateEmail(String email) {
        this.email = email;
    }

    public void updateLastLogin() {
        this.lastLogin = LocalDateTime.now();
    }

    public void activate() {
        userStatus = UserStatus.ACTIVE ;
    }

    public void deactivate() {
        userStatus = UserStatus.INACTIVE ;
    }

    public void lock() {
        userStatus = UserStatus.LOCKED ;
    }

    public boolean canLogin() {
        return userStatus == UserStatus.ACTIVE ;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + userName + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                ", status=" + userStatus +
                '}';
    }


}
