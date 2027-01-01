
package com.smartschool.timing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * نموذج البيانات الأساسي لتطبيق Smart School Timing.
 */
public final class SchoolModel {

    private SchoolModel() {}

    public enum YearLevel {
        FIRST, SECOND, THIRD
    }

    public enum LessonType {
        LECTURE, TP, TD, SPORT
    }

    public enum ResourceType {
        CLASSROOM, LABORATORY, SPORTS_FIELD, OTHER
    }

    public enum Session {
        MORNING, AFTERNOON, ANY
    }

    public enum Day {
        SUNDAY, MONDAY, TUESDAY, WEDNESDAY, THURSDAY
    }

    // الفصل الدراسي
    public static final class AcademicTerm {
        public final String id;
        public final String name;
        public final String academicYear;
        public final String startDate;
        public final String endDate;
        public final boolean active;

        public AcademicTerm(String id, String name,
                            String academicYear,
                            String startDate, String endDate,
                            boolean active) {
            this.id = required(id, "term id");
            this.name = required(name, "term name");
            this.academicYear = required(academicYear, "academic year");
            this.startDate = startDate;
            this.endDate = endDate;
            this.active = active;
        }
    }

    // السنة الدراسية
    public static final class SchoolYear {
        public final String id;
        public final YearLevel level;

        public SchoolYear(String id, YearLevel level) {
            this.id = required(id, "school year id");
            this.level = required(level, "school year level");
        }
    }

    // الشعبة
    public static final class Stream {
        public final String id;
        public final String name;
        public final String schoolYearId;

        public Stream(String id, String name, String schoolYearId) {
            this.id = required(id, "stream id");
            this.name = required(name, "stream name");
            this.schoolYearId = required(schoolYearId, "school year id");
        }
    }

    // القسم
    public static final class Section {
        public final String id;
        public final String name;
        public final String schoolYearId;
        public final String streamId;
        public final int weeklyMaximumHours;

        public Section(String id, String name,
                       String schoolYearId, String streamId) {
            this(id, name, schoolYearId, streamId, 36);
        }

        public Section(String id, String name,
                       String schoolYearId, String streamId,
                       int weeklyMaximumHours) {
            this.id = required(id, "section id");
            this.name = required(name, "section name");
            this.schoolYearId = required(schoolYearId, "school year id");
            this.streamId = required(streamId, "stream id");

            if (weeklyMaximumHours <= 0) {
                throw new IllegalArgumentException(
                    "Weekly maximum hours must be positive."
                );
            }

            this.weeklyMaximumHours = weeklyMaximumHours;
        }
    }

    // الأستاذ
    public static final class Teacher {
        public final String id;
        public final String fullName;
        public final String specialty;
        public final Set<YearLevel> assignedYears;
        public final Set<String> assignedSubjectIds;
        public final int weeklyMaximumHours;
        public final int dailyMaximumHours;
        public final Set<String> unavailableSlotIds;
        public final boolean active;

        public Teacher(String id, String fullName,
                       String specialty,
                       Set<YearLevel> assignedYears,
                       Set<String> assignedSubjectIds,
                       Set<String> unavailableSlotIds,
                       boolean active) {
            this(id, fullName, specialty, assignedYears,
                 assignedSubjectIds, 20, 5,
                 unavailableSlotIds, active);
        }

        public Teacher(String id, String fullName,
                       String specialty,
                       Set<YearLevel> assignedYears,
                       Set<String> assignedSubjectIds,
                       int weeklyMaximumHours,
                       int dailyMaximumHours,
                       Set<String> unavailableSlotIds,
                       boolean active) {

            this.id = required(id, "teacher id");
            this.fullName = required(fullName, "teacher name");
            this.specialty = specialty;

            if (weeklyMaximumHours <= 0 || dailyMaximumHours <= 0) {
                throw new IllegalArgumentException(
                    "Teacher limits must be positive."
                );
            }

            this.assignedYears = immutableSet(assignedYears);
            this.assignedSubjectIds = immutableSet(assignedSubjectIds);
            this.weeklyMaximumHours = weeklyMaximumHours;
            this.dailyMaximumHours = dailyMaximumHours;
            this.unavailableSlotIds = immutableSet(unavailableSlotIds);
            this.active = active;
        }
    }

    // المادة
    public static final class Subject {
        public final String id;
        public final String name;
        public final String schoolYearId;
        public final String streamId;
        public final int weeklyHours;
        public final Session preferredSession;
        public final boolean active;

        public Subject(String id, String name,
                       String schoolYearId, String streamId,
                       int weeklyHours, Session preferredSession,
                       boolean active) {

            this.id = required(id, "subject id");
            this.name = required(name, "subject name");
            this.schoolYearId = required(schoolYearId, "school year id");
            this.streamId = streamId;

            if (weeklyHours < 0) {
                throw new IllegalArgumentException(
                    "Weekly hours cannot be negative."
                );
            }

            this.weeklyHours = weeklyHours;
            this.preferredSession = preferredSession == null
                ? Session.ANY : preferredSession;
            this.active = active;
        }
    }

    // متطلبات الحصة حسب البطاقة البيداغوجية
    public static final class LessonRequirement {
        public final String id;
        public final String termId;
        public final String sectionId;
        public final String subjectId;
        public final String teacherId;
        public final LessonType lessonType;
        public final int weeklyHours;
        public final List<List<Integer>> allowedBlockPatterns;
        public final Set<Day> preferredDays;
        public final Session preferredSession;
        public final boolean requiresGroup;
        public final ResourceType requiredResourceType;

        public LessonRequirement(
                String id,
                String termId,
                String sectionId,
                String subjectId,
                String teacherId,
                LessonType lessonType,
                int weeklyHours,
                List<List<Integer>> allowedBlockPatterns,
                Set<Day> preferredDays,
                Session preferredSession,
                boolean requiresGroup,
                ResourceType requiredResourceType) {

            this.id = required(id, "requirement id");
            this.termId = required(termId, "term id");
            this.sectionId = required(sectionId, "section id");
            this.subjectId = required(subjectId, "subject id");
            this.teacherId = required(teacherId, "teacher id");
            this.lessonType = required(lessonType, "lesson type");

            if (weeklyHours < 0) {
                throw new IllegalArgumentException(
                    "Weekly hours cannot be negative."
                );
            }

            this.weeklyHours = weeklyHours;
            this.allowedBlockPatterns =
                immutablePatterns(allowedBlockPatterns);
            this.preferredDays = immutableSet(preferredDays);
            this.preferredSession = preferredSession == null
                ? Session.ANY : preferredSession;
            this.requiresGroup = requiresGroup;
            this.requiredResourceType = requiredResourceType;
        }
    }

    // مجموعة التلاميذ
    public static final class StudentGroup {
        public final String id;
        public final String sectionId;
        public final String name;
        public final int groupNumber;
        public final int studentCount;

        public StudentGroup(String id, String sectionId,
                            String name, int groupNumber,
                            int studentCount) {

            this.id = required(id, "group id");
            this.sectionId = required(sectionId, "section id");
            this.name = required(name, "group name");

            if (groupNumber <= 0 || studentCount < 0) {
                throw new IllegalArgumentException(
                    "Invalid group number or student count."
                );
            }

            this.groupNumber = groupNumber;
            this.studentCount = studentCount;
        }
    }

    // تبادل المجموعات في TP
    public static final class GroupExchange {
        public final String id;
        public final String sectionId;
        public final String subjectId;
        public final String groupAId;
        public final String groupBId;
        public final boolean exchangeRequired;
        public final List<Integer> exchangePattern;

        public GroupExchange(String id, String sectionId,
                             String subjectId, String groupAId,
                             String groupBId, boolean exchangeRequired,
                             List<Integer> exchangePattern) {

            this.id = required(id, "exchange id");
            this.sectionId = required(sectionId, "section id");
            this.subjectId = required(subjectId, "subject id");
            this.groupAId = required(groupAId, "group A id");
            this.groupBId = required(groupBId, "group B id");

            if (groupAId.equals(groupBId)) {
                throw new IllegalArgumentException(
                    "The two groups must be different."
                );
            }

            this.exchangeRequired = exchangeRequired;

            this.exchangePattern = Collections.unmodifiableList(
                new ArrayList<>(
                    exchangePattern == null
                        ? Collections.<Integer>emptyList()
                        : exchangePattern
                )
            );
        }
    }

    // القاعة أو المخبر أو الملعب
    public static final class Resource {
        public final String id;
        public final String name;
        public final ResourceType type;
        public final int capacity;
        public final Set<String> unavailableSlotIds;
        public final boolean active;

        public Resource(String id, String name,
                        ResourceType type, int capacity,
                        Set<String> unavailableSlotIds,
                        boolean active) {

            this.id = required(id, "resource id");
            this.name = required(name, "resource name");
            this.type = required(type, "resource type");

            if (capacity < 0) {
                throw new IllegalArgumentException(
                    "Capacity cannot be negative."
                );
            }

            this.capacity = capacity;
            this.unavailableSlotIds = immutableSet(unavailableSlotIds);
            this.active = active;
        }
    }

    // الفترة الزمنية
    public static final class TimeSlot {
        public final String id;
        public final Day day;
        public final int periodNumber;
        public final String startTime;
        public final String endTime;
        public final Session session;
        public final boolean active;

        public TimeSlot(String id, Day day, int periodNumber,
                        String startTime, String endTime,
                        Session session, boolean active) {

            this.id = required(id, "slot id");
            this.day = required(day, "day");

            if (periodNumber <= 0) {
                throw new IllegalArgumentException(
                    "Period number must be positive."
                );
            }

            this.periodNumber = periodNumber;
            this.startTime = required(startTime, "start time");
            this.endTime = required(endTime, "end time");
            this.session = required(session, "session");
            this.active = active;

            if (day == Day.TUESDAY && session == Session.AFTERNOON
                    && active) {
                throw new IllegalArgumentException(
                    "Tuesday afternoon is a rest period."
                );
            }
        }
    }

    // الحصة بعد وضعها في الجدول
    public static final class ScheduledLesson {
        public final String id;
        public final String termId;
        public final String requirementId;
        public final String sectionId;
        public final String groupId;
        public final String subjectId;
        public final String teacherId;
        public final String resourceId;
        public final String startSlotId;
        public final int duration;
        public final LessonType lessonType;

        public ScheduledLesson(
                String id,
                String termId,
                String requirementId,
                String sectionId,
                String groupId,
                String subjectId,
                String teacherId,
                String resourceId,
                String startSlotId,
                int duration,
                LessonType lessonType) {

            this.id = required(id, "scheduled lesson id");
            this.termId = required(termId, "term id");
            this.requirementId = required(requirementId, "requirement id");
            this.sectionId = required(sectionId, "section id");
            this.groupId = groupId;
            this.subjectId = required(subjectId, "subject id");
            this.teacherId = required(teacherId, "teacher id");
            this.resourceId = resourceId;
            this.startSlotId = required(startSlotId, "start slot id");

            if (duration <= 0) {
                throw new IllegalArgumentException(
                    "Lesson duration must be positive."
                );
            }

            this.duration = duration;
            this.lessonType = required(lessonType, "lesson type");
        }
    }

    // إعدادات المؤسسة
    public static final class SchoolSettings {
        public final String schoolName;
        public final String academicYear;
        public final List<Day> workingDays;
        public final int periodsPerDay;
        public final int periodDurationMinutes;
        public final int morningPeriods;
        public final int afternoonPeriods;
        public final boolean tuesdayAfternoonClosed;
        public final int maximumSectionsAndResources;
        public final int maximumSportsFields;

        public SchoolSettings(
                String schoolName,
                String academicYear,
                List<Day> workingDays,
                int periodsPerDay,
                int periodDurationMinutes,
                int morningPeriods,
                int afternoonPeriods,
                boolean tuesdayAfternoonClosed,
                int maximumSectionsAndResources,
                int maximumSportsFields) {

            this.schoolName = required(schoolName, "school name");
            this.academicYear = required(academicYear, "academic year");

            if (periodsPerDay <= 0 ||
                periodDurationMinutes <= 0 ||
                morningPeriods < 0 ||
                afternoonPeriods < 0 ||
                morningPeriods + afternoonPeriods > periodsPerDay ||
                maximumSectionsAndResources <= 0 ||
                maximumSportsFields < 0 ||
                maximumSportsFields > 3) {

                throw new IllegalArgumentException(
                    "Invalid school settings."
                );
            }

            this.workingDays = Collections.unmodifiableList(
                new ArrayList<>(
                    workingDays == null
                        ? Collections.<Day>emptyList()
                        : workingDays
                )
            );

            this.periodsPerDay = periodsPerDay;
            this.periodDurationMinutes = periodDurationMinutes;
            this.morningPeriods = morningPeriods;
            this.afternoonPeriods = afternoonPeriods;
            this.tuesdayAfternoonClosed = tuesdayAfternoonClosed;
            this.maximumSectionsAndResources =
                maximumSectionsAndResources;
            this.maximumSportsFields = maximumSportsFields;
        }
    }

    // التحقق من النصوص
    private static String required(String value, String field) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(
                field + " is required."
            );
        }
        return value.trim();
    }

    // التحقق من قيم enum مثل السنة ونوع الحصة واليوم
    private static <T> T required(T value, String field) {
        if (value == null) {
            throw new IllegalArgumentException(
                field + " is required."
            );
        }
        return value;
    }

    private static <T> Set<T> immutableSet(Set<T> source) {
        return Collections.unmodifiableSet(
            new HashSet<>(
                source == null ? Collections.<T>emptySet() : source
            )
        );
    }

    private static List<List<Integer>> immutablePatterns(
            List<List<Integer>> source) {

        List<List<Integer>> result = new ArrayList<>();

        if (source != null) {
            for (List<Integer> pattern : source) {
                if (pattern == null) {
                    throw new IllegalArgumentException(
                        "Block pattern cannot be null."
                    );
                }

                List<Integer> copy = new ArrayList<>();

                for (Integer duration : pattern) {
                    if (duration == null || duration <= 0) {
                        throw new IllegalArgumentException(
                            "Block duration must be positive."
                        );
                    }
                    copy.add(duration);
                }

                result.add(Collections.unmodifiableList(copy));
            }
        }

        return Collections.unmodifiableList(result);
    }
}
