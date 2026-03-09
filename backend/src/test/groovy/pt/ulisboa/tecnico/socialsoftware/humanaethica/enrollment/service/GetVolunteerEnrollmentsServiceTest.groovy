package pt.ulisboa.tecnico.socialsoftware.humanaethica.enrollment.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.dto.ShiftDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User

@DataJpaTest
class GetVolunteerEnrollmentsServiceTest extends SpockTest {
    def activity
    def shift
    def volunteer

    def setup() {
        def institution = institutionService.getDemoInstitution()

        def activityDto = createActivityDto(ACTIVITY_NAME_1, ACTIVITY_REGION_1, 2, ACTIVITY_DESCRIPTION_1,
                IN_ONE_DAY, IN_TWO_DAYS, IN_THREE_DAYS, null)

        activity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(activity)

        def shiftDto = new ShiftDto()
        shiftDto.participantsLimit = 2
        shiftDto.startTime = DateHandler.toISOString(IN_TWO_DAYS.plusHours(1))
        shiftDto.endTime = DateHandler.toISOString(IN_TWO_DAYS.plusHours(2))
        shiftDto.location = SHIFT_LOCATION
        def createdShift = shiftService.createShift(activity.id, shiftDto)
        shift = shiftRepository.findById(createdShift.id).get()

        volunteer = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
    }

    def "get enrollments for volunteer with enrollments"() {
        given:
        createEnrollment(volunteer, ENROLLMENT_MOTIVATION_1, [shift])

        when:
        def result = enrollmentService.getVolunteerEnrollments(volunteer.id)

        then:
        result.size() == 1
        result.get(0).motivation == ENROLLMENT_MOTIVATION_1
    }

    def "get enrollments for volunteer with no enrollments"() {
        when:
        def result = enrollmentService.getVolunteerEnrollments(volunteer.id)

        then:
        result.size() == 0
    }

    def "get enrollments with null userId"() {
        when:
        enrollmentService.getVolunteerEnrollments(null)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.USER_NOT_FOUND
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}
