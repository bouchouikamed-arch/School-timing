
package com.smartschool.timing;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

public class TimetableEngineTest {

    @Test
    public void generatesTimetableWithoutConflicts() {

        List<TimetableEngine.Lesson> lessons = new ArrayList<>();

        lessons.add(new TimetableEngine.Lesson(
                "1", "1AS", "Ahmed", "R1", "رياضيات", 1));

        lessons.add(new TimetableEngine.Lesson(
                "2", "2AS", "Ahmed", "R2", "فيزياء", 2));

        lessons.add(new TimetableEngine.Lesson(
                "3", "1AS", "Karim", "R2", "علوم", 1));

        TimetableEngine engine = new TimetableEngine();
        TimetableEngine.Result result = engine.generate(lessons);

        assertTrue(result.message, result.success);
        assertEquals(3, result.timetable.size());

        for (int i = 0; i < result.timetable.size(); i++) {
            TimetableEngine.Assignment a = result.timetable.get(i);

            assertFalse(
                    a.day.equals("الثلاثاء") && a.period > 4
            );

            for (int j = i + 1; j < result.timetable.size(); j++) {
                TimetableEngine.Assignment b = result.timetable.get(j);

                if (a.day.equals(b.day) && a.period == b.period) {
                    assertNotEquals(a.lesson.section, b.lesson.section);
                    assertNotEquals(a.lesson.teacher, b.lesson.teacher);
                    assertNotEquals(a.lesson.room, b.lesson.room);
                }
            }
        }
    }
}
