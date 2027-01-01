
package com.smartschool.timing;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;

public class ScheduleValidatorTest {

    private SchoolModel.TimeSlot createSlot() {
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

    private SchoolModel.ScheduledLesson createLesson(
            String id,
            String group,
            String subject,
            String teacher,
            String resource,
            SchoolModel.LessonType type) {

        return new SchoolModel.ScheduledLesson(
            id,
            "TERM1",
            "REQ" + id,
            "1AS",
            group,
            subject,
            teacher,
            resource,
            "S1",
            1,
            type
        );
    }

    @Test
    public void allowsDifferentSubjectsForTwoTpGroups() {
        SchoolModel.ScheduledLesson physics =
            createLesson("1", "G1", "PHYSICS", "T1",
                "LAB1", SchoolModel.LessonType.TP);

        SchoolModel.ScheduledLesson science =
            createLesson("2", "G2", "SCIENCE", "T2",
                "LAB2", SchoolModel.LessonType.TP);

        ScheduleValidator.ValidationResult result =
            ScheduleValidator.validate(
                Arrays.asList(physics, science),
                Collections.singletonList(createSlot())
            );

        assertTrue(result.isValid());
    }

    @Test
    public void rejectsSameTeacherForTwoTpGroups() {
        SchoolModel.ScheduledLesson first =
            createLesson("1", "G1", "PHYSICS", "T1",
                "LAB1", SchoolModel.LessonType.TP);

        SchoolModel.ScheduledLesson second =
            createLesson("2", "G2", "SCIENCE", "T1",
                "LAB2", SchoolModel.LessonType.TP);

        ScheduleValidator.ValidationResult result =
            ScheduleValidator.validate(
                Arrays.asList(first, second),
                Collections.singletonList(createSlot())
            );

        assertFalse(result.isValid());
    }

    @Test
    public void rejectsSameGroupAtSameTime() {
        SchoolModel.ScheduledLesson first =
            createLesson("1", "G1", "PHYSICS", "T1",
                "LAB1", SchoolModel.LessonType.TP);

        SchoolModel.ScheduledLesson second =
            createLesson("2", "G1", "SCIENCE", "T2",
                "LAB2", SchoolModel.LessonType.TP);

        ScheduleValidator.ValidationResult result =
            ScheduleValidator.validate(
                Arrays.asList(first, second),
                Collections.singletonList(createSlot())
            );

        assertFalse(result.isValid());
    }

    @Test
    public void rejectsSameFacilityAtSameTime() {
        SchoolModel.ScheduledLesson first =
            createLesson("1", "G1", "PHYSICS", "T1",
                "LAB1", SchoolModel.LessonType.TP);

        SchoolModel.ScheduledLesson second =
            createLesson("2", "G2", "SCIENCE", "T2",
                "LAB1", SchoolModel.LessonType.TP);

        ScheduleValidator.ValidationResult result =
            ScheduleValidator.validate(
                Arrays.asList(first, second),
                Collections.singletonList(createSlot())
            );

        assertFalse(result.isValid());
    }

    @Test
    public void rejectsSameSubjectForTwoTpGroups() {
        SchoolModel.ScheduledLesson first =
            createLesson("1", "G1", "PHYSICS", "T1",
                "LAB1", SchoolModel.LessonType.TP);

        SchoolModel.ScheduledLesson second =
            createLesson("2", "G2", "PHYSICS", "T2",
                "LAB2", SchoolModel.LessonType.TP);

        ScheduleValidator.ValidationResult result =
            ScheduleValidator.validate(
                Arrays.asList(first, second),
                Collections.singletonList(createSlot())
            );

        assertFalse(result.isValid());
    }
}
