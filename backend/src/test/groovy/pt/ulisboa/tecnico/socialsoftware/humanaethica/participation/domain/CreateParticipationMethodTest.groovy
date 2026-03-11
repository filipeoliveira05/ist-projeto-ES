package pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.enrollment.domain.Enrollment
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.dto.ParticipationDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.domain.Shift
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.Volunteer
import spock.lang.Unroll

import java.time.LocalDateTime


@DataJpaTest
class CreateParticipationMethodTest extends SpockTest {
    Activity activity = Mock()
    Enrollment enrollment = Mock()
    Volunteer volunteer = Mock()
    Volunteer otherVolunteer = Mock()
    Participation otherParticipation = Mock()
    Shift shift = Mock()
    def participationDto

    def setup() {
        given:
        participationDto = new ParticipationDto()
    }

    def "member creates a participation"() {
        given:
        participationDto.memberRating = 5
        participationDto.memberReview = MEMBER_REVIEW
        shift.getActivity() >> activity
        activity.getShifts() >> [shift]
        shift.getParticipations() >> [otherParticipation]
        activity.getApplicationDeadline() >> TWO_DAYS_AGO
        activity.getEndingDate() >> ONE_DAY_AGO
        otherParticipation.getVolunteer() >> otherVolunteer
        shift.getParticipantsLimit() >> 3
        enrollment.getShifts() >> [shift]
        enrollment.getVolunteer() >> volunteer

        when:
        def result = new Participation(enrollment, shift, participationDto)

        then: "checks results"
        result.memberRating == 5
        result.memberReview ==  MEMBER_REVIEW
        result.acceptanceDate.isBefore(LocalDateTime.now())
        result.activity == activity
        result.volunteer == volunteer
        result.shift == shift
        and: "check setId"
        result.setId(1)
        result.getId() == 1
        and: "check that it is added"
        1 * enrollment.setParticipation(_)
        1 * shift.addParticipation(_)
        and: "check setEnrollment"
        result.setEnrollment(enrollment)
        result.getEnrollment() == enrollment
    }

    def "create participation and violate participate once invariant"() {
        given:
        shift.getActivity() >> activity
        activity.getShifts() >> [shift]
        shift.getParticipations() >> [otherParticipation]
        activity.getApplicationDeadline() >> TWO_DAYS_AGO
        activity.getEndingDate() >> ONE_DAY_AGO
        otherParticipation.getVolunteer() >> volunteer
        shift.getParticipantsLimit() >> 3
        enrollment.getShifts() >> [shift]
        enrollment.getVolunteer() >> volunteer

        when:
        new Participation(enrollment, shift, participationDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.PARTICIPATION_VOLUNTEER_IS_ALREADY_PARTICIPATING
    }

    def "create participation and violate acceptance after deadline invariant"() {
        given:
        shift.getActivity() >> activity
        activity.getShifts() >> [shift]
        shift.getParticipations() >> [otherParticipation]
        activity.getApplicationDeadline() >> IN_ONE_DAY
        activity.getEndingDate() >> IN_TWO_DAYS
        otherParticipation.getVolunteer() >> otherVolunteer
        shift.getParticipantsLimit() >> 3
        enrollment.getShifts() >> [shift]
        enrollment.getVolunteer() >> volunteer
        and:
        participationDto.memberRating = null

        when:
        new Participation(enrollment, shift, participationDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.PARTICIPATION_ACCEPTANCE_BEFORE_DEADLINE
    }

    def "create participation and violate rating before end invariant"() {
        given:
        participationDto.memberReview = MEMBER_REVIEW
        participationDto.memberRating = 5
        shift.getActivity() >> activity
        activity.getShifts() >> [shift]
        shift.getParticipations() >> [otherParticipation]
        activity.getApplicationDeadline() >> ONE_DAY_AGO
        activity.getEndingDate() >> IN_TWO_DAYS
        otherParticipation.getVolunteer() >> otherVolunteer
        shift.getParticipantsLimit() >> 3
        enrollment.getShifts() >> [shift]
        enrollment.getVolunteer() >> volunteer

        when:
        new Participation(enrollment, shift, participationDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.PARTICIPATION_RATING_BEFORE_END
    }

    def "create participant and violate number of participants less or equal limit invariant"() {
        given:
        shift.getActivity() >> activity
        activity.getShifts() >> [shift]
        shift.getParticipations() >> [otherParticipation, Mock(Participation)]
        activity.getApplicationDeadline() >> TWO_DAYS_AGO
        activity.getEndingDate() >> ONE_DAY_AGO
        otherParticipation.getVolunteer() >> otherVolunteer
        shift.getParticipantsLimit() >> 1
        enrollment.getShifts() >> [shift]
        enrollment.getVolunteer() >> volunteer

        when:
        new Participation(enrollment, shift, participationDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.PARTICIPATION_IS_FULL
    }

    @Unroll
    def "create participation and violate member rating in range 1..5: rating=#rating"() {
        given:
        shift.getActivity() >> activity
        activity.getShifts() >> [shift]
        shift.getParticipations() >> [otherParticipation]
        activity.getApplicationDeadline() >> TWO_DAYS_AGO
        activity.getEndingDate() >> ONE_DAY_AGO
        otherParticipation.getVolunteer() >> otherVolunteer
        shift.getParticipantsLimit() >> 3
        enrollment.getShifts() >> [shift]
        enrollment.getVolunteer() >> volunteer
        and:
        participationDto.memberRating = rating

        when:
        new Participation(enrollment, shift, participationDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.PARTICIPATION_RATING_BETWEEN_ONE_AND_FIVE

        where:
        rating << [-5,0,6,20]
    }

    @Unroll
    def "create participation and violate volunteer rating in range 1..5: rating=#rating"() {
        given:
        shift.getActivity() >> activity
        activity.getShifts() >> [shift]
        shift.getParticipations() >> [otherParticipation]
        activity.getApplicationDeadline() >> TWO_DAYS_AGO
        activity.getEndingDate() >> ONE_DAY_AGO
        otherParticipation.getVolunteer() >> otherVolunteer
        shift.getParticipantsLimit() >> 3
        enrollment.getShifts() >> [shift]
        enrollment.getVolunteer() >> volunteer
        and:
        participationDto.volunteerRating = rating

        when:
        new Participation(enrollment, shift, participationDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.PARTICIPATION_RATING_BETWEEN_ONE_AND_FIVE

        where:
        rating << [-5,0,6,20]
    }

    @Unroll
    def "create participation and violate volunteer review length: review=#review"() {
        given:
        shift.getActivity() >> activity
        activity.getShifts() >> [shift]
        shift.getParticipations() >> [otherParticipation]
        activity.getApplicationDeadline() >> TWO_DAYS_AGO
        activity.getEndingDate() >> ONE_DAY_AGO
        otherParticipation.getVolunteer() >> otherVolunteer
        shift.getParticipantsLimit() >> 3
        enrollment.getShifts() >> [shift]
        enrollment.getVolunteer() >> volunteer
        and:
        participationDto.volunteerReview = review

        when:
        new Participation(enrollment, shift, participationDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.PARTICIPATION_REVIEW_LENGTH_INVALID

        where:
        review << ["", "123456789","a".repeat(MAX_REVIEW_LENGTH + 1)]
    }

    @Unroll
    def "create participation and violate member review length: review=#review"() {
        given:
        shift.getActivity() >> activity
        activity.getShifts() >> [shift]
        shift.getParticipations() >> [otherParticipation]
        activity.getApplicationDeadline() >> TWO_DAYS_AGO
        activity.getEndingDate() >> ONE_DAY_AGO
        otherParticipation.getVolunteer() >> otherVolunteer
        shift.getParticipantsLimit() >> 3
        enrollment.getShifts() >> [shift]
        enrollment.getVolunteer() >> volunteer
        and:
        participationDto.memberReview = review

        when:
        new Participation(enrollment, shift, participationDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.PARTICIPATION_REVIEW_LENGTH_INVALID

        where:
        review << ["", "123456789","a".repeat(MAX_REVIEW_LENGTH + 1)]
    }

    def "create participation at exact shift participants limit boundary"() {
        given:
        shift.getActivity() >> activity
        activity.getShifts() >> [shift]
        shift.getParticipations() >> [otherParticipation]
        activity.getApplicationDeadline() >> TWO_DAYS_AGO
        activity.getEndingDate() >> ONE_DAY_AGO
        otherParticipation.getVolunteer() >> otherVolunteer
        shift.getParticipantsLimit() >> 2
        enrollment.getShifts() >> [shift]
        enrollment.getVolunteer() >> volunteer

        when:
        def result = new Participation(enrollment, shift, participationDto)

        then: "participation is created successfully because size (2) == limit (2) and invariant uses >"
        result.volunteer == volunteer
        result.shift == shift
    }

    def "create participation and violate enrollment contains shift invariant"() {
        given:
        def otherShift = Mock(Shift)
        enrollment.getShifts() >> [otherShift]
        shift.getActivity() >> activity
        activity.getShifts() >> [shift]
        shift.getParticipations() >> [otherParticipation]
        activity.getApplicationDeadline() >> TWO_DAYS_AGO
        activity.getEndingDate() >> ONE_DAY_AGO
        otherParticipation.getVolunteer() >> otherVolunteer
        shift.getParticipantsLimit() >> 3
        enrollment.getVolunteer() >> volunteer

        when:
        new Participation(enrollment, shift, participationDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.PARTICIPATION_ENROLLMENT_DOES_NOT_CONTAIN_SHIFT
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}