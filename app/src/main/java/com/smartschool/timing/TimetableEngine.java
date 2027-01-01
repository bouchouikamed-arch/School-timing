
package com.smartschool.timing;

import java.util.*;

public class TimetableEngine {

    private static final int MAX_STUDENT_HOURS = 36;
    private static final int MAX_TEACHER_HOURS = 20;
    private static final int MAX_TEACHER_DAILY = 5;
    private static final long MAX_SEARCH_NODES = 1000000;

    public static class Lesson {
        public final String id;
        public final String section;
        public final String teacher;
        public final String room;
        public final String subject;
        public final int year;

        public Lesson(String id, String section, String teacher,
                      String room, String subject, int year) {
            this.id = id;
            this.section = section;
            this.teacher = teacher;
            this.room = room;
            this.subject = subject;
            this.year = year;
        }
    }

    public static class Assignment {
        public final Lesson lesson;
        public final String day;
        public final int period;

        Assignment(Lesson lesson, String day, int period) {
            this.lesson = lesson;
            this.day = day;
            this.period = period;
        }
    }

    public static class Result {
        public final boolean success;
        public final String message;
        public final List<Assignment> timetable;

        Result(boolean success, String message,
               List<Assignment> timetable) {
            this.success = success;
            this.message = message;
            this.timetable = timetable;
        }
    }

    private static class Slot {
        int day;
        int period;

        Slot(int day, int period) {
            this.day = day;
            this.period = period;
        }
    }

    private final String[] days = {
        "الأحد", "الإثنين", "الثلاثاء",
        "الأربعاء", "الخميس"
    };

    private final List<Slot> slots = new ArrayList<>();
    private Lesson[] lessons;
    private int[] assigned;
    private long searchNodes;
    private boolean searchLimitReached;

    public TimetableEngine() {
        for (int day = 0; day < 5; day++) {
            for (int period = 1; period <= 8; period++) {

                // الثلاثاء مساءً راحة
                if (day == 2 && period > 4) {
                    continue;
                }

                slots.add(new Slot(day, period));
            }
        }
    }

    public Result generate(List<Lesson> input) {

        if (input == null || input.isEmpty()) {
            return failure("لم يتم إدخال أي حصص.");
        }

        String validation = validateInput(input);

        if (validation != null) {
            return failure(validation);
        }

        lessons = input.toArray(new Lesson[0]);
        assigned = new int[lessons.length];
        Arrays.fill(assigned, -1);

        searchNodes = 0;
        searchLimitReached = false;

        if (!search(0)) {
            if (searchLimitReached) {
                return failure(
                    "تجاوز البحث الحد المسموح. نحتاج إلى تحسين توزيع القيود."
                );
            }

            return failure(
                "لم يتم العثور على جدول يحقق جميع القيود الحالية."
            );
        }

        List<Assignment> output = new ArrayList<>();

        for (int i = 0; i < lessons.length; i++) {
            Slot slot = slots.get(assigned[i]);

            output.add(new Assignment(
                lessons[i],
                days[slot.day],
                slot.period
            ));
        }

        return new Result(
            true,
            "تم إنشاء جدول دون تعارضات الموارد.",
            output
        );
    }

    private boolean search(int completed) {

        if (completed == lessons.length) {
            return true;
        }

        if (++searchNodes > MAX_SEARCH_NODES) {
            searchLimitReached = true;
            return false;
        }

        int selected = -1;
        List<Integer> bestCandidates = null;

        // اختيار الحصة الأقل في عدد الخيارات المتاحة
        for (int i = 0; i < lessons.length; i++) {

            if (assigned[i] != -1) {
                continue;
            }

            List<Integer> candidates = new ArrayList<>();

            for (int s = 0; s < slots.size(); s++) {
                if (canPlace(i, s)) {
                    candidates.add(s);
                }
            }

            if (candidates.isEmpty()) {
                return false;
            }

            if (bestCandidates == null ||
                candidates.size() < bestCandidates.size()) {

                selected = i;
                bestCandidates = candidates;
            }
        }

        for (int slot : bestCandidates) {

            assigned[selected] = slot;

            if (search(completed + 1)) {
                return true;
            }

            assigned[selected] = -1;

            if (searchLimitReached) {
                return false;
            }
        }

        return false;
    }

    private boolean canPlace(int lessonIndex, int slotIndex) {

        Lesson lesson = lessons[lessonIndex];
        Slot slot = slots.get(slotIndex);

        int teacherWeekly = 0;
        int teacherDaily = 0;
        int sectionWeekly = 0;

        for (int i = 0; i < lessons.length; i++) {

            if (assigned[i] == -1) {
                continue;
            }

            Lesson other = lessons[i];
            Slot otherSlot = slots.get(assigned[i]);

            boolean sameSlot =
                otherSlot.day == slot.day &&
                otherSlot.period == slot.period;

            if (sameSlot) {

                if (lesson.section.equals(other.section)) {
                    return false;
                }

                if (lesson.teacher.equals(other.teacher)) {
                    return false;
                }

                if (lesson.room.equals(other.room)) {
                    return false;
                }
            }

            if (lesson.teacher.equals(other.teacher)) {
                teacherWeekly++;

                if (otherSlot.day == slot.day) {
                    teacherDaily++;
                }
            }

            if (lesson.section.equals(other.section)) {
                sectionWeekly++;
            }
        }

        if (teacherWeekly >= MAX_TEACHER_HOURS) {
            return false;
        }

        if (teacherDaily >= MAX_TEACHER_DAILY) {
            return false;
        }

        if (sectionWeekly >= MAX_STUDENT_HOURS) {
            return false;
        }

        return true;
    }

    private String validateInput(List<Lesson> input) {

        Set<String> ids = new HashSet<>();
        Map<String, Set<Integer>> teacherYears = new HashMap<>();

        Map<String, Integer> sectionHours = new HashMap<>();
        Map<String, Integer> teacherHours = new HashMap<>();

        for (Lesson lesson : input) {

            if (lesson == null ||
                empty(lesson.id) ||
                empty(lesson.section) ||
                empty(lesson.teacher) ||
                empty(lesson.room) ||
                empty(lesson.subject)) {

                return "هناك حصة تحتوي على بيانات ناقصة.";
            }

            if (!ids.add(lesson.id)) {
                return "يوجد رقم حصة مكرر: " + lesson.id;
            }

            if (lesson.year < 1 || lesson.year > 3) {
                return "السنة الدراسية يجب أن تكون 1 أو 2 أو 3.";
            }

            sectionHours.put(
                lesson.section,
                sectionHours.getOrDefault(lesson.section, 0) + 1
            );

            teacherHours.put(
                lesson.teacher,
                teacherHours.getOrDefault(lesson.teacher, 0) + 1
            );

            teacherYears
                .computeIfAbsent(
                    lesson.teacher,
                    k -> new HashSet<Integer>()
                )
                .add(lesson.year);
        }

        for (String section : sectionHours.keySet()) {
            if (sectionHours.get(section) > MAX_STUDENT_HOURS) {
                return "القسم " + section +
                    " يتجاوز 36 ساعة أسبوعياً.";
            }
        }

        for (String teacher : teacherHours.keySet()) {
            if (teacherHours.get(teacher) > MAX_TEACHER_HOURS) {
                return "الأستاذ " + teacher +
                    " يتجاوز 20 ساعة أسبوعياً.";
            }
        }

        for (String teacher : teacherYears.keySet()) {

            Set<Integer> years = teacherYears.get(teacher);

            if (years.size() > 2) {
                return "الأستاذ " + teacher +
                    " لا يمكنه التدريس في السنوات الثلاث معاً.";
            }
        }

        return null;
    }

    private boolean empty(String value) {
        return value == null || value.trim().isEmpty();
    }

    private Result failure(String message) {
        return new Result(
            false,
            message,
            new ArrayList<Assignment>()
        );
    }
}
