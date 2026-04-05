package org.example;

import java.util.*;

public class ExamRoutineGenerator {

    private static final int[] DEFAULT_GAPS = {1, 2, 2, 3, 4};
    private static int[] currentGaps = DEFAULT_GAPS.clone();

    private static int getGapDays(int difficulty) {
        return currentGaps[difficulty - 1];
    }

    public static List<BatchSchedule> generateExamSchedule(
            List<List<Subject>> batches, int batchesPerDay, DateUtility startDate, DateUtility endDate)
            throws RuntimeException {

        if (batches.isEmpty()) {
            throw new RuntimeException("No batches provided");
        }
        if (!startDate.isBefore(endDate)) {
            throw new RuntimeException("End date must be after start date");
        }

        currentGaps = DEFAULT_GAPS.clone();

        while (true) {
            try {
                return attemptScheduleGeneration(batches, batchesPerDay, startDate, endDate);
            } catch (RuntimeException e) {
                if (e.getMessage().contains("Cannot schedule all exams")) {
                    if (!reduceGaps()) {
                        throw new RuntimeException("Cannot schedule all exams even with minimum gaps!");
                    }
                } else
                    throw e;
            }
        }
    }

    private static List<BatchSchedule> attemptScheduleGeneration(
            List<List<Subject>> batches, int batchesPerDay, DateUtility startDate, DateUtility endDate)
            throws RuntimeException {

        DateUtility adjustedStartDate = DateUtility.skipToWeekday(startDate);
        List<BatchSchedule> batchSchedules = new ArrayList<>();
        Map<String, Integer> dailyBatchCount = new HashMap<>();

        for (int i = 0; i < batches.size(); i++) {
            batchSchedules.add(new BatchSchedule(i + 1));
        }

        // Create a list of all subjects with their batch info for global sorting
        List<SubjectWithBatch> allSubjects = new ArrayList<>();
        for (int batchIndex = 0; batchIndex < batches.size(); batchIndex++) {
            for (Subject subject : batches.get(batchIndex)) {
                allSubjects.add(new SubjectWithBatch(subject, batchIndex + 1));
            }
        }

        allSubjects.sort((a, b) -> Integer.compare(b.subject.getDifficulty(), a.subject.getDifficulty()));

        Map<Integer, DateUtility> lastExamDatePerBatch = new HashMap<>();
        for (int i = 1; i <= batches.size(); i++) {
            lastExamDatePerBatch.put(i, adjustedStartDate.addDays(-1));
        }

        boolean isFirstExam = true;

        for (SubjectWithBatch subjectWithBatch : allSubjects) {
            Subject subject = subjectWithBatch.subject;
            int batchId = subjectWithBatch.batchId;
            DateUtility lastExamDate = lastExamDatePerBatch.get(batchId);
            DateUtility nextDate;

            // Special handling for the very first exam (highest difficulty globally)
            if (isFirstExam) {
                nextDate = adjustedStartDate;
                isFirstExam = false;
                System.out.println("Scheduling first exam (highest difficulty) on start date: " +
                        subject.getName() + " (Difficulty " + subject.getDifficulty() +
                        ") from Batch " + batchId);
            } else {
                // For all subsequent exams, maintain minimum gap from the last exam in the same batch
                int gapNeeded = Math.max(1, getGapDays(subject.getDifficulty()));
                nextDate = DateUtility.addWorkingDays(lastExamDate, gapNeeded);

                // Ensure we don't go before the start date
                if (nextDate.isBefore(adjustedStartDate)) {
                    nextDate = adjustedStartDate;
                }
            }

            // Find available slot considering daily batch limits
            while (true) {
                if (nextDate.isWeekend()) {
                    nextDate = DateUtility.addWorkingDays(nextDate, 1);
                    continue;
                }

                if (!nextDate.isBeforeOrEqual(endDate)) {
                    throw new RuntimeException("Cannot schedule all exams within the given date range!");
                }

                String dateKey = nextDate.toString();
                int currentCount = dailyBatchCount.getOrDefault(dateKey, 0);
                if (currentCount < batchesPerDay) {
                    break;
                }

                nextDate = DateUtility.addWorkingDays(nextDate, 1);
            }

            // Schedule the exam
            String dateKey = nextDate.toString();
            dailyBatchCount.put(dateKey, dailyBatchCount.getOrDefault(dateKey, 0) + 1);
            batchSchedules.get(batchId - 1).addExam(new ExamSchedule(batchId, subject, nextDate));

            // Update last exam date for this batch
            lastExamDatePerBatch.put(batchId, nextDate);
        }

        return batchSchedules;
    }

    // Helper class to store subject with its batch information
    private static class SubjectWithBatch {
        final Subject subject;
        final int batchId;

        SubjectWithBatch(Subject subject, int batchId) {
            this.subject = subject;
            this.batchId = batchId;
        }
    }

    /**
     * Reduces gaps in the order: 5 -> 4 -> 3 -> 2 -> repeat cycle
     * Returns false if all gaps are already at minimum (1)
     */
    private static boolean reduceGaps() {
        // Order of reduction: difficulty 5, 4, 3, 2 (skip 1 as it's already minimum)
        int[] reductionOrder = {4, 3, 2, 1}; // Array indices for difficulties 5, 4, 3, 2

        for (int diffIndex : reductionOrder) {
            if (currentGaps[diffIndex] > 1) {
                currentGaps[diffIndex]--;
                System.out.println("Reduced gap for difficulty " + (diffIndex + 1) +
                        " to " + currentGaps[diffIndex] + " days");
                return true;
            }
        }
        return false;
    }

    public static int[] getCurrentGaps() {
        return currentGaps.clone();
    }

    public static void resetGaps() {
        currentGaps = DEFAULT_GAPS.clone();
    }

    public static String generateDateSummary(List<BatchSchedule> batchSchedules) {
        Map<String, List<ExamSchedule>> summary = new TreeMap<>();

        for (BatchSchedule batch : batchSchedules) {
            for (ExamSchedule exam : batch.getExams()) {
                String dateKey = exam.getExamDate().toString();
                summary.computeIfAbsent(dateKey, k -> new ArrayList<>()).add(exam);
            }
        }

        StringBuilder result = new StringBuilder();
        result.append("SCHEDULE SUMMARY BY DATE\n");
        result.append("================================================================================\n");

        for (Map.Entry<String, List<ExamSchedule>> entry : summary.entrySet()) {
            result.append("\n").append(entry.getKey()).append(":\n");
            for (ExamSchedule exam : entry.getValue()) {
                result.append("  Batch ").append(exam.getBatchId()).append(": ")
                        .append(exam.getSubject().getName()).append(" (")
                        .append(exam.getSubject().getCode()).append(") - Level ")
                        .append(exam.getSubject().getDifficulty()).append("\n");
            }
        }

        // Add gap information
        result.append("\n\nGAP DAYS USED:\n");
        result.append("================================================================================\n");
        for (int i = 0; i < currentGaps.length; i++) {
            result.append("Difficulty Level ").append(i + 1).append(": ")
                    .append(currentGaps[i]).append(" day(s)\n");
        }

        return result.toString();
    }

    public static String generateBatchSchedules(List<BatchSchedule> batchSchedules) {
        StringBuilder result = new StringBuilder();
        result.append("DETAILED BATCH SCHEDULES\n");
        result.append("================================================================================\n");

        for (BatchSchedule batch : batchSchedules) {
            result.append("\nBATCH ").append(batch.getBatchId()).append(" SCHEDULE:\n");
            result.append("--------------------------------------------------------------------------------\n");
            result.append(String.format("%-25s %-12s %-15s %-12s %s\n",
                    "Subject", "Code", "Date", "Day", "Difficulty"));
            result.append("--------------------------------------------------------------------------------\n");

            for (ExamSchedule exam : batch.getExams()) {
                result.append(String.format("%-25s %-12s %-15s %-12s %d\n",
                        exam.getSubject().getName(),
                        exam.getSubject().getCode(),
                        exam.getExamDate().toString(),
                        exam.getExamDate().getDayOfWeek(),
                        exam.getSubject().getDifficulty()));
            }
        }

        return result.toString();
    }
}