package pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.dto.ParticipationDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.dto.ShiftDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler

@DataJpaTest
class GetVolunteerParticipationsServiceTest extends SpockTest {
    def activity
    def shift
    def volunteer

    def setup() {
        def institution = institutionService.getDemoInstitution()

        def activityDto = createActivityDto(ACTIVITY_NAME_1, ACTIVITY_REGION_1, 3, ACTIVITY_DESCRIPTION_1,
                TWO_DAYS_AGO, ONE_DAY_AGO, NOW, null)

        activity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(activity)

        def shiftDto = new ShiftDto()
        shiftDto.participantsLimit = 3
        shiftDto.startTime = DateHandler.toISOString(ONE_DAY_AGO.plusHours(1))
        shiftDto.endTime = DateHandler.toISOString(NOW.minusHours(1))
        shiftDto.location = SHIFT_LOCATION
        shift = shiftService.createShift(activity.id, shiftDto)

        volunteer = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
    }

    def "get participations for volunteer with one participation"() {
        given:
        def shiftEntity = shiftRepository.findById(shift.id).get()
        def participationDto = new ParticipationDto()
        participationDto.memberRating = 5
        participationDto.memberReview = MEMBER_REVIEW
        createParticipation(volunteer, shiftEntity, participationDto)

        when:
        def participations = participationService.getVolunteerParticipations(volunteer.id)

        then:
        participations.size() == 1
    }

    def "get participations for volunteer with no participations"() {
        when:
        def participations = participationService.getVolunteerParticipations(volunteer.id)

        then:
        participations.size() == 0
    }

    def "volunteer does not exist or is null: userId=#userId"() {
        when:
        participationService.getVolunteerParticipations(userId)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.USER_NOT_FOUND

        where:
        userId << [null]
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}
