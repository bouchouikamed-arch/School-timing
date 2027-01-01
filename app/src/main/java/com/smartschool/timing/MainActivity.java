
package com.smartschool.timing;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.text.InputType;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {

    private LinearLayout layout;
    private EditText sectionInput;
    private EditText teacherInput;
    private EditText roomInput;
    private EditText subjectInput;
    private EditText yearInput;
    private TextView resultView;

    private final List<TimetableEngine.Lesson> lessons =
            new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);

        layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(25, 25, 25, 25);
        layout.setBackgroundColor(Color.WHITE);

        scroll.addView(layout);

        TextView title = new TextView(this);
        title.setText("التوقيت المدرسي الذكي");
        title.setTextSize(25);
        title.setTextColor(Color.rgb(20, 70, 120));
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        sectionInput = addInput("اسم القسم");
        teacherInput = addInput("اسم الأستاذ");
        roomInput = addInput("اسم القاعة");
        subjectInput = addInput("اسم المادة");
        yearInput = addInput("السنة: 1 أو 2 أو 3");
        yearInput.setInputType(InputType.TYPE_CLASS_NUMBER);

        Button addButton = new Button(this);
        addButton.setText("إضافة حصة");
        layout.addView(addButton);

        addButton.setOnClickListener(v -> addLesson());

        Button generateButton = new Button(this);
        generateButton.setText("توليد التوقيت");
        layout.addView(generateButton);

        generateButton.setOnClickListener(v -> generateTimetable());

        resultView = new TextView(this);
        resultView.setTextSize(16);
        resultView.setTextColor(Color.BLACK);
        resultView.setPadding(10, 25, 10, 10);
        layout.addView(resultView);

        setContentView(scroll);
    }

    private EditText addInput(String hint) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setSingleLine(true);
        layout.addView(input);
        return input;
    }

    private void addLesson() {
        String section = sectionInput.getText().toString().trim();
        String teacher = teacherInput.getText().toString().trim();
        String room = roomInput.getText().toString().trim();
        String subject = subjectInput.getText().toString().trim();
        String yearText = yearInput.getText().toString().trim();

        if (section.isEmpty() || teacher.isEmpty() ||
                room.isEmpty() || subject.isEmpty() ||
                yearText.isEmpty()) {
            resultView.setText("يرجى ملء جميع الخانات.");
            return;
        }

        int year;

        try {
            year = Integer.parseInt(yearText);
        } catch (NumberFormatException e) {
            resultView.setText("السنة يجب أن تكون 1 أو 2 أو 3.");
            return;
        }

        if (year < 1 || year > 3) {
            resultView.setText("السنة يجب أن تكون 1 أو 2 أو 3.");
            return;
        }

        String id = "L" + (lessons.size() + 1);

        lessons.add(new TimetableEngine.Lesson(
                id, section, teacher, room, subject, year
        ));

        resultView.setText(
                "تمت إضافة الحصة. عدد الحصص: " + lessons.size()
        );

        sectionInput.setText("");
        teacherInput.setText("");
        roomInput.setText("");
        subjectInput.setText("");
        yearInput.setText("");
    }

    private void generateTimetable() {

        if (lessons.isEmpty()) {
            resultView.setText("أضف الحصص أولاً.");
            return;
        }

        TimetableEngine engine = new TimetableEngine();
        TimetableEngine.Result result = engine.generate(lessons);

        StringBuilder output = new StringBuilder();
        output.append(result.message).append("\n\n");

        if (result.success) {
            for (TimetableEngine.Assignment assignment :
                    result.timetable) {

                output.append(assignment.lesson.section)
                        .append(" | ")
                        .append(assignment.lesson.subject)
                        .append(" | الأستاذ: ")
                        .append(assignment.lesson.teacher)
                        .append(" | القاعة: ")
                        .append(assignment.lesson.room)
                        .append(" | ")
                        .append(assignment.day)
                        .append(" | الحصة ")
                        .append(assignment.period)
                        .append("\n");
            }
        }

        resultView.setText(output.toString());
    }
}
