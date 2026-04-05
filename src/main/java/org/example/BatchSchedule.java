package org.example;

import java.util.ArrayList;
import java.util.List;

public class BatchSchedule {
    private final int batchId;
    private final List<ExamSchedule> exams;

    public BatchSchedule(int batchId) {
        this.batchId = batchId;
        this.exams = new ArrayList<>();
    }

    public void addExam(ExamSchedule exam) {
        exams.add(exam);
    }

    public int getBatchId() {
        return batchId;
    }

    public List<ExamSchedule> getExams() {
        return exams;
    }
}