
package com.smartschool.timing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * التحقق من تعارضات الجدول المدرسي.
 * الأستاذ والمادة والقسم والموارد قواعد مستقلة.
 */
public final class ScheduleValidator {

    private ScheduleValidator() {}

    public static final class ValidationResult {
        public final List<String> errors;

        private ValidationResult(List<String> errors) {
            this.errors = Collections.unmodifiableList(
                new ArrayList<>(errors)
            );
        }

        public boolean isValid() {
            return errors.isEmpty();
        }
    }

    public static ValidationResult validate(
            List<SchoolModel.ScheduledLesson> lessons,
            List<SchoolModel.TimeSlot> slots) {

        List<String> errors = new ArrayList<>();

        if (lessons == null || slots == null) {
            errors.add("قائمة الحصص أو الفترات الزمنية غير موجودة.");
            return new ValidationResult(errors);
        }

        Set<String> slotIds = new HashSet<>();
        Set<String> lessonIds = new HashSet<>();

        for (SchoolModel.TimeSlot slot : slots) {
            if (slot == null) {
                errors.add("توجد فترة زمنية فارغة.");
                continue;
            }

            if (!slotIds.add(slot.id)) {
                errors.add("معرّف فترة مكرر: " + slot.id);
            }
        }

        for (SchoolModel.ScheduledLesson lesson : lessons) {
            if (lesson == null) {
                errors.add("توجد حصة فارغة.");
                continue;
            }

            if (!lessonIds.add(lesson.id)) {
                errors.add("معرّف حصة مكرر: " + lesson.id);
            }

            if (!slotIds.contains(lesson.startSlotId)) {
                errors.add("فترة بداية الحصة غير موجودة: " + lesson.id);
            }
        }

        for (int i = 0; i < lessons.size(); i++) {
            SchoolModel.ScheduledLesson first = lessons.get(i);
            if (first == null) continue;

            SchoolModel.TimeSlot firstSlot =
                findSlot(slots, first.startSlotId);

            if (firstSlot == null) continue;

            if (!firstSlot.active) {
                errors.add("الحصة في فترة غير نشطة: " + first.id);
            }

            if (firstSlot.day == SchoolModel.Day.TUESDAY
                    && firstSlot.session == SchoolModel.Session.AFTERNOON) {
                errors.add("حصة مبرمجة يوم الثلاثاء مساءً: " + first.id);
            }

            if (!fitsWithinDay(first, firstSlot, slots)) {
                errors.add("مدة الحصة تتجاوز الفترات المتاحة: " + first.id);
            }

            for (int j = i + 1; j < lessons.size(); j++) {
                SchoolModel.ScheduledLesson second = lessons.get(j);
                if (second == null) continue;

                // لا نفحص تعارض حصص فصلين دراسيين مختلفين.
                if (!first.termId.equals(second.termId)) continue;

                SchoolModel.TimeSlot secondSlot =
                    findSlot(slots, second.startSlotId);

                if (secondSlot == null) continue;

                if (!overlaps(first, firstSlot, second, secondSlot)) {
                    continue;
                }

                // 1. تعارض القسم والمجموعة.
                boolean sameSection =
                    first.sectionId.equals(second.sectionId);

                if (sameSection) {
                    boolean differentGroups =
                        first.groupId != null &&
                        second.groupId != null &&
                        !first.groupId.equals(second.groupId);

                    if (!differentGroups) {
                        errors.add(
                            "تعارض القسم أو المجموعة: " +
                            first.sectionId
                        );
                    }
                }

                // 2. تعارض المادة: قاعدة مستقلة عن الأستاذ والموارد.
                // تمنع تزامن المادة نفسها داخل القسم نفسه،
                // حتى لو كانت المجموعتان مختلفتين.
                if (sameSection &&
                    first.subjectId.equals(second.subjectId)) {

                    errors.add(
                        "تعارض المادة داخل القسم: " +
                        first.subjectId + " في القسم " +
                        first.sectionId
                    );
                }

                // 3. تعارض الأستاذ.
                if (first.teacherId.equals(second.teacherId)) {
                    errors.add(
                        "تعارض الأستاذ: " + first.teacherId
                    );
                }

                // 4. تعارض المورد: قاعة أو مخبر أو ملعب.
                if (first.resourceId != null &&
                    second.resourceId != null &&
                    first.resourceId.equals(second.resourceId)) {

                    errors.add(
                        "تعارض المورد: " + first.resourceId
                    );
                }
            }
        }

        return new ValidationResult(errors);
    }

    private static SchoolModel.TimeSlot findSlot(
            List<SchoolModel.TimeSlot> slots,
            String slotId) {

        for (SchoolModel.TimeSlot slot : slots) {
            if (slot != null && slot.id.equals(slotId)) {
                return slot;
            }
        }

        return null;
    }

    private static boolean overlaps(
            SchoolModel.ScheduledLesson first,
            SchoolModel.TimeSlot firstSlot,
            SchoolModel.ScheduledLesson second,
            SchoolModel.TimeSlot secondSlot) {

        if (firstSlot.day != secondSlot.day) {
            return false;
        }

        int firstStart = firstSlot.periodNumber;
        int firstEnd = firstStart + first.duration;

        int secondStart = secondSlot.periodNumber;
        int secondEnd = secondStart + second.duration;

        return firstStart < secondEnd &&
               secondStart < firstEnd;
    }

    private static boolean fitsWithinDay(
            SchoolModel.ScheduledLesson lesson,
            SchoolModel.TimeSlot start,
            List<SchoolModel.TimeSlot> slots) {

        for (int period = start.periodNumber;
             period < start.periodNumber + lesson.duration;
             period++) {

            boolean found = false;

            for (SchoolModel.TimeSlot slot : slots) {
                if (slot != null &&
                    slot.day == start.day &&
                    slot.periodNumber == period &&
                    slot.active) {

                    found = true;
                    break;
                }
            }

            if (!found) return false;
        }

        return true;
    }
}
