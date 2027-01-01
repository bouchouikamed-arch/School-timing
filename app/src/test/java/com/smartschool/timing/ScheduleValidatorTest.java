
package com.smartschool.timing;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class ScheduleValidatorTest {

    private SchoolModel.TimeSlot slot() {
        return new SchoolModel.TimeSlot(
            "S1",
            SchoolModel.Day.SUNDAY,
            1,
            "08:00",
            "09:00",
            SchoolModel.Session.MORNING,
            true
        );
    }

    private SchoolModel.ScheduledLesson lesson(
            String id,
            String section,
            String group,
            String subject,
            String teacher,
            String resource) {

        return new SchoolModel.ScheduledLesson(
            id,
            "TERM1",
            "REQ" + id,
            section,
            group,
            subject,
            teacher,
            resource,
            "S1",
            1,
            SchoolModel.LessonType.LECTURE
        );
    }

    private ScheduleValidator.ValidationResult validate(
            SchoolModel.ScheduledLesson first,
            SchoolModel.ScheduledLesson second) {

        List<SchoolModel.ScheduledLesson> lessons =
            Arrays.asList(first, second);

        return ScheduleValidator.validate(
            lessons,
            Collections.singletonList(slot())
        );
    }

    @Test
    public void rejectsSameSubjectInTwoGroupsOfSameSection() {
        ScheduleValidator.ValidationResult result = validate(
            lesson("1", "1AS", "G1", "MATH", "T1", "R1"),
            lesson("2", "1AS", "G2", "MATH", "T2", "R2")
        );

        assertFalse(result.isValid());
    }

    @Test
    public void rejectsSameTeacherAtSameTime() {
        ScheduleValidator.ValidationResult result = validate(
            lesson("1", "1AS", null, "MATH", "T1", "R1"),
            lesson("2", "2AS", null, "PHYSICS", "T1", "R2")
        );

        assertFalse(result.isValid());
    }

    @Test
    public void rejectsSameResourceAtSameTime() {
        ScheduleValidator.ValidationResult result = validate(
            lesson("1", "1AS", null, "MATH", "T1", "LAB1"),
            lesson("2", "2AS", null, "PHYSICS", "T2", "LAB1")
        );

        assertFalse(result.isValid());
    }

    @Test
    public void allowsSameSubjectInDifferentSections() {
        ScheduleValidator.ValidationResult result = validate(
            lesson("1", "1AS", null, "MATH", "T1", "R1"),
            lesson("2", "2AS", null, "MATH", "T2", "R2")
        );

        assertTrue(result.isValid());
    }

    @Test
    public void allowsDifferentSubjectsForSeparateGroups() {
        ScheduleValidator.ValidationResult result = validate(
            lesson("1", "1AS", "G1", "PHYSICS", "T1", "LAB1"),
            lesson("2", "1AS", "G2", "SCIENCE", "T2", "LAB2")
        );

        assertTrue(result.isValid());
    }
}
