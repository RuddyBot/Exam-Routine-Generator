package org.example;

public class ExamSchedule {
    private final int batchId;
    private final Subject subject;
    private final DateUtility examDate;

    public ExamSchedule(int batchId, Subject subject, DateUtility examDate) {
        this.batchId = batchId;
        this.subject = subject;
        this.examDate = examDate;
    }

    public int getBatchId() {
        return batchId;
    }

    public Subject getSubject() {
        return subject;
    }

    public DateUtility getExamDate() {
        return examDate;
    }

    @Override
    public String toString() {
        return "Batch " + batchId + ": " + subject.toString() +
                " on " + examDate.toString() + " (" + examDate.getDayOfWeek() + ")";
    }
}