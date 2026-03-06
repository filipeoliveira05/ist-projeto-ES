package pt.ulisboa.tecnico.socialsoftware.humanaethica.enrollment.domain

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.enrollment.dto.EnrollmentDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.domain.Shift
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import spock.lang.Unroll

import java.time.LocalDateTime

@DataJpaTest
class CreateEnrollmentMethodTest extends SpockTest {
    Activity activity = Mock()
    Volunteer volunteer = Mock()
    Volunteer otherVolunteer = Mock()
    Enrollment otherEnrollment = Mock()
    def enrolmentDto

    def setup() {
        given: "enrolment info"
        enrolmentDto = new EnrollmentDto()
        enrolmentDto.motivation = ENROLLMENT_MOTIVATION_1
    }

    def "create enrollment"() {
        given:
        activity.getEnrollments() >> [otherEnrollment]
        activity.getApplicationDeadline() >> IN_ONE_DAY
        otherEnrollment.getVolunteer() >> otherVolunteer

        when:
        def result = new Enrollment(activity, volunteer, [], enrolmentDto)

        then: "checks results"
        result.motivation == ENROLLMENT_MOTIVATION_1
        result.enrollmentDateTime.isBefore(LocalDateTime.now())
        result.activity == activity
        result.volunteer == volunteer
        and: "id is not set before persistence"
        result.getId() == null
        and: "setId works"
        result.setId(1)
        result.getId() == 1
        and: "check that it is added"
        1 * activity.addEnrollment(_)
        1 * volunteer.addEnrollment(_)
    }

    @Unroll
    def "create enrollment and violate motivation is required invariant: motivation=#motivation"() {
        given:
        activity.getEnrollments() >> [otherEnrollment]
        activity.getApplicationDeadline() >> IN_ONE_DAY
        otherEnrollment.getVolunteer() >> otherVolunteer
        and:
        enrolmentDto.motivation = motivation

        when:
        new Enrollment(activity, volunteer, [], enrolmentDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage

        where:
        motivation || errorMessage
        null       || ErrorMessage.ENROLLMENT_REQUIRES_MOTIVATION
        "   "      || ErrorMessage.ENROLLMENT_REQUIRES_MOTIVATION
        "< 10"     || ErrorMessage.ENROLLMENT_REQUIRES_MOTIVATION
    }

    def "create enrollment and violate enrollment before deadline invariant"() {
        given:
        activity.getEnrollments() >> [otherEnrollment]
        activity.getApplicationDeadline() >> ONE_DAY_AGO
        otherEnrollment.getVolunteer() >> otherVolunteer
        and:
        enrolmentDto.motivation = ENROLLMENT_MOTIVATION_1

        when:
        new Enrollment(activity, volunteer, [], enrolmentDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.ENROLLMENT_AFTER_DEADLINE
    }

    def "create enrollment and violate enroll once invariant"() {
        given:
        activity.getEnrollments() >> [otherEnrollment]
        activity.getApplicationDeadline() >> IN_ONE_DAY
        otherEnrollment.getVolunteer() >> volunteer
        and:
        enrolmentDto.motivation = ENROLLMENT_MOTIVATION_1

        when:
        new Enrollment(activity, volunteer, [], enrolmentDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.ENROLLMENT_VOLUNTEER_IS_ALREADY_ENROLLED
    }

    def "create enrollment with shifts"() {
        given:
        def shift1 = Mock(Shift)
        def shift2 = Mock(Shift)
        activity.getEnrollments() >> [otherEnrollment]
        activity.getApplicationDeadline() >> IN_ONE_DAY
        otherEnrollment.getVolunteer() >> otherVolunteer
        shift1.getActivity() >> activity
        shift2.getActivity() >> activity
        shift1.getStartTime() >> IN_ONE_DAY
        shift1.getEndTime() >> IN_TWO_DAYS
        shift2.getStartTime() >> IN_TWO_DAYS
        shift2.getEndTime() >> IN_THREE_DAYS

        when:
        def result = new Enrollment(activity, volunteer, [shift1, shift2], enrolmentDto)

        then: "checks results"
        result.motivation == ENROLLMENT_MOTIVATION_1
        result.enrollmentDateTime.isBefore(LocalDateTime.now())
        result.activity == activity
        result.volunteer == volunteer
        result.shifts.size() == 2
        result.shifts.contains(shift1)
        result.shifts.contains(shift2)
        and: "check that it is added"
        1 * activity.addEnrollment(_)
        1 * volunteer.addEnrollment(_)
        1 * shift1.addEnrollment(_)
        1 * shift2.addEnrollment(_)
    }

    def "create enrollment with no shifts does not violate shifts from same activity invariant"() {
        given:
        activity.getEnrollments() >> [otherEnrollment]
        activity.getApplicationDeadline() >> IN_ONE_DAY
        otherEnrollment.getVolunteer() >> otherVolunteer

        when:
        def result = new Enrollment(activity, volunteer, [], enrolmentDto)

        then:
        result.shifts.size() == 0
    }

    def "create enrollment with shifts from different activities violates invariant"() {
        given:
        def otherActivity = Mock(Activity)
        def shift1 = Mock(Shift)
        def shift2 = Mock(Shift)
        activity.getEnrollments() >> [otherEnrollment]
        activity.getApplicationDeadline() >> IN_ONE_DAY
        otherEnrollment.getVolunteer() >> otherVolunteer
        shift1.getActivity() >> activity
        shift2.getActivity() >> otherActivity

        when:
        new Enrollment(activity, volunteer, [shift1, shift2], enrolmentDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.ENROLLMENT_SHIFTS_DIFFERENT_ACTIVITIES
    }

    def "create enrollment with shifts from same activity succeeds"() {
        given:
        def shift1 = Mock(Shift)
        def shift2 = Mock(Shift)
        activity.getEnrollments() >> [otherEnrollment]
        activity.getApplicationDeadline() >> IN_ONE_DAY
        otherEnrollment.getVolunteer() >> otherVolunteer
        shift1.getActivity() >> activity
        shift2.getActivity() >> activity
        shift1.getStartTime() >> IN_ONE_DAY
        shift1.getEndTime() >> IN_TWO_DAYS
        shift2.getStartTime() >> IN_TWO_DAYS
        shift2.getEndTime() >> IN_THREE_DAYS

        when:
        def result = new Enrollment(activity, volunteer, [shift1, shift2], enrolmentDto)

        then:
        result.shifts.size() == 2
        result.shifts.contains(shift1)
        result.shifts.contains(shift2)
    }

    def "create enrollment with overlapping shifts violates invariant"() {
        given:
        def shift1 = Mock(Shift)
        def shift2 = Mock(Shift)
        activity.getEnrollments() >> [otherEnrollment]
        activity.getApplicationDeadline() >> IN_ONE_DAY
        otherEnrollment.getVolunteer() >> otherVolunteer
        shift1.getActivity() >> activity
        shift2.getActivity() >> activity
        and: 'shift1: 10:00-12:00, shift2: 11:00-13:00 (overlap)'
        shift1.getStartTime() >> IN_ONE_DAY
        shift1.getEndTime() >> IN_ONE_DAY.plusHours(2)
        shift2.getStartTime() >> IN_ONE_DAY.plusHours(1)
        shift2.getEndTime() >> IN_ONE_DAY.plusHours(3)

        when:
        new Enrollment(activity, volunteer, [shift1, shift2], enrolmentDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.ENROLLMENT_SHIFTS_OVERLAP
    }

    def "create enrollment with adjacent shifts succeeds"() {
        given:
        def shift1 = Mock(Shift)
        def shift2 = Mock(Shift)
        activity.getEnrollments() >> [otherEnrollment]
        activity.getApplicationDeadline() >> IN_ONE_DAY
        otherEnrollment.getVolunteer() >> otherVolunteer
        shift1.getActivity() >> activity
        shift2.getActivity() >> activity
        and: 'shift1 ends exactly when shift2 starts (not overlapping)'
        shift1.getStartTime() >> IN_ONE_DAY
        shift1.getEndTime() >> IN_TWO_DAYS
        shift2.getStartTime() >> IN_TWO_DAYS
        shift2.getEndTime() >> IN_THREE_DAYS

        when:
        def result = new Enrollment(activity, volunteer, [shift1, shift2], enrolmentDto)

        then:
        result.shifts.size() == 2
    }

    def "create enrollment with non-overlapping shifts where first starts after second ends succeeds"() {
        given:
        def shift1 = Mock(Shift)
        def shift2 = Mock(Shift)
        activity.getEnrollments() >> [otherEnrollment]
        activity.getApplicationDeadline() >> IN_ONE_DAY
        otherEnrollment.getVolunteer() >> otherVolunteer
        shift1.getActivity() >> activity
        shift2.getActivity() >> activity
        and: 'shift1 starts after shift2 ends (a.start >= b.end, short-circuits &&)'
        shift1.getStartTime() >> IN_TWO_DAYS
        shift1.getEndTime() >> IN_THREE_DAYS
        shift2.getStartTime() >> IN_ONE_DAY
        shift2.getEndTime() >> IN_ONE_DAY.plusHours(1)

        when:
        def result = new Enrollment(activity, volunteer, [shift1, shift2], enrolmentDto)

        then:
        result.shifts.size() == 2
    }

    def "create enrollment with three shifts where first and third overlap violates invariant"() {
        given:
        def shift1 = Mock(Shift)
        def shift2 = Mock(Shift)
        def shift3 = Mock(Shift)
        activity.getEnrollments() >> [otherEnrollment]
        activity.getApplicationDeadline() >> IN_ONE_DAY
        otherEnrollment.getVolunteer() >> otherVolunteer
        shift1.getActivity() >> activity
        shift2.getActivity() >> activity
        shift3.getActivity() >> activity
        and: 'shift1: 10:00-14:00, shift2: 14:00-16:00, shift3: 13:00-15:00 (shift1 and shift3 overlap)'
        shift1.getStartTime() >> IN_ONE_DAY
        shift1.getEndTime() >> IN_ONE_DAY.plusHours(4)
        shift2.getStartTime() >> IN_ONE_DAY.plusHours(4)
        shift2.getEndTime() >> IN_ONE_DAY.plusHours(6)
        shift3.getStartTime() >> IN_ONE_DAY.plusHours(3)
        shift3.getEndTime() >> IN_ONE_DAY.plusHours(5)

        when:
        new Enrollment(activity, volunteer, [shift1, shift2, shift3], enrolmentDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.ENROLLMENT_SHIFTS_OVERLAP
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}