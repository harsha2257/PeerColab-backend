package com.peercolab.backend.dto;

public class AssignTeacherRequest {

    private String studentId;
    private String teacherId;

    public AssignTeacherRequest() {
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(String teacherId) {
        this.teacherId = teacherId;
    }
}