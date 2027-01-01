
# نموذج البيانات الرسمي لتطبيق Smart School Timing

## 1. الهدف

يحدد هذا المستند نموذج البيانات الذي يعتمد عليه التطبيق لإنشاء توقيت مدرسي حقيقي، قابل للحفظ والتعديل والتصدير.

يجب أن يدعم النموذج جميع السنوات والشعب والفصول والمجموعات والأساتذة والمواد والموارد.

## 2. الفصول الدراسية

AcademicTerm:
- id
- name: الفصل الأول أو الثاني أو الثالث
- academicYear
- startDate
- endDate
- active

يجب حفظ توقيت مستقل لكل فصل دراسي، مع إمكانية تغيير بعض المواد أو الأساتذة بين الفصول.

## 3. السنوات والشعب والأقسام

SchoolYear:
- id
- level: السنة الأولى أو الثانية أو الثالثة

Stream:
- id
- name
- schoolYearId

Section:
- id
- name
- schoolYearId
- streamId
- weeklyMaximumHours: 36

الشعب المدعومة تشمل:
- جذع مشترك علوم
- جذع مشترك آداب
- علوم تجريبية
- رياضيات
- تقني رياضي
- آداب وفلسفة
- لغات أجنبية
- تسيير واقتصاد

يجب السماح بإضافة شعب وأقسام أخرى من إعدادات التطبيق.

## 4. الأساتذة

Teacher:
- id
- fullName
- specialty
- assignedYears
- assignedSubjects
- weeklyMaximumHours: 20
- dailyMaximumHours: 5
- availability
- active

قواعد توزيع الأستاذ:
- لا يدرّس السنوات الثلاث كلها.
- التركيبات المسموحة: الأولى والثانية، الثانية والثالثة، الثالثة والأولى.
- يمنع تزامن حصتين للأستاذ نفسه.
- يجب مراعاة الحد الأسبوعي واليومي.

## 5. المواد

Subject:
- id
- name
- schoolYearId
- streamId
- weeklyHours
- preferredPeriod: morning أو afternoon أو any
- active

يجب أن تكون المواد مرتبطة بالسنة والشعبة والفصل الدراسي.

## 6. متطلبات الحصص

LessonRequirement:
- id
- termId
- sectionId
- subjectId
- teacherId
- lessonType: lecture أو TP أو TD أو sport
- weeklyHours
- allowedBlockPatterns
- preferredDays
- preferredPeriod
- requiresGroup
- requiredResourceType

يجب دعم حصص الساعة والساعتين والأربع ساعات وغيرها حسب البطاقة البيداغوجية.

لا يجوز افتراض أن كل حصة مدتها ساعة واحدة؛ مدة الحصة تحدد في إعدادات المؤسسة أو من البطاقة البيداغوجية.

## 7. المجموعات

StudentGroup:
- id
- sectionId
- name
- groupNumber
- studentCount

يجب دعم تقسيم القسم إلى مجموعتين أو أكثر.

GroupExchange:
- id
- sectionId
- subjectId
- groupAId
- groupBId
- exchangeRequired
- exchangePattern

يجب دعم تبادل المجموعتين في حصص الأعمال التطبيقية حسب التوزيع البيداغوجي.

## 8. القاعات والمخابر والملاعب

Resource:
- id
- name
- type: classroom أو laboratory أو sportsField أو other
- capacity
- availability
- active

قواعد الموارد:
- لا تستعمل القاعة لحصتين متزامنتين.
- لا يستعمل المخبر لحصتين متزامنتين.
- لا يستعمل الملعب لحصتين متزامنتين.
- عدد الملاعب لا يتجاوز العدد الذي تحدده المؤسسة، وبحد أقصى 3 وفق الشروط الحالية.
- يجب منع تداخل حصص TP التي تحتاج إلى المخبر نفسه، خصوصاً بين مجموعات السنة الأولى والثانية.

## 9. الفترات الزمنية

TimeSlot:
- id
- dayOfWeek
- periodNumber
- startTime
- endTime
- session: morning أو afternoon
- active

يجب أن تكون الفترات قابلة للضبط حسب توقيت المؤسسة.

الثلاثاء مساءً فترة راحة ولا يجوز جدولة حصص خلالها.

## 10. الحصص المجدولة

ScheduledLesson:
- id
- termId
- requirementId
- sectionId
- groupId
- subjectId
- teacherId
- resourceId
- dayOfWeek
- startSlotId
- duration
- lessonType

يجب أن تدعم الحصة مدة متصلة متعددة الفترات، مثل ساعتين أو أربع ساعات.

## 11. القيود الإلزامية

HardConstraint:
- منع تعارض القسم.
- منع تعارض الأستاذ.
- منع تعارض القاعة أو المخبر أو الملعب.
- احترام الحد الأسبوعي للقسم: 36 ساعة.
- احترام الحد الأسبوعي للأستاذ: 20 ساعة.
- احترام الحد اليومي للأستاذ: 5 ساعات.
- منع تدريس الأستاذ السنوات الثلاث كلها.
- منع الدراسة يوم الثلاثاء مساءً.
- احترام مدة الحصص ومتطلبات المجموعات والموارد.
- احترام التوزيع البيداغوجي للحصص.

## 12. التفضيلات

SchedulingPreference:
- id
- preferenceType
- priority
- enabled

التفضيلات تشمل:
- وضع المواد الأساسية صباحاً قدر الإمكان.
- وضع TP صباحاً قدر الإمكان.
- تجنب تدريس الأستاذ صباحاً ومساءً في اليوم نفسه.
- تقليل الفجوات الطويلة بين الحصص.
- تحقيق توزيع متوازن للحصص بين الأساتذة.

التفضيلات لا يجوز أن تتجاوز القيود الإلزامية.

## 13. إعدادات المؤسسة

SchoolSettings:
- schoolName
- academicYear
- workingDays
- periodsPerDay
- periodDuration
- morningPeriods
- afternoonPeriods
- tuesdayAfternoonClosed
- maximumSectionsAndResources: 40
- maximumSportsFields: 3

يجب أن تكون إعدادات عدد الأقسام والقاعات والمخابر قابلة للتعديل، مع احترام الحدود التي يحددها المستخدم.

## 14. الاستيراد والتصدير

يجب أن يدعم النظام:
- استيراد البطاقة البيداغوجية من PDF.
- مراجعة البيانات المستخرجة قبل اعتمادها.
- إدخال البيانات يدوياً عند الحاجة.
- تصدير توقيت الأقسام إلى PDF وExcel.
- تصدير توقيت الأساتذة إلى PDF وExcel.
- حفظ واسترجاع بيانات كل فصل دراسي.

## 15. قاعدة أساسية

لا يجوز لمحرك التوقيت إنشاء جدول نهائي إذا كان يحتوي على تعارضات إلزامية.

يجب أن يعرض التطبيق القيود التي تعذر تحقيقها بوضوح، وألا يخفي التعارضات أو يقدم جدولاً غير صالح على أنه جدول ناجح.
