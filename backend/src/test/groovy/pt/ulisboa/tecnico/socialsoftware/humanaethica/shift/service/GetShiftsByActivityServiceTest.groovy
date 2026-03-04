package pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.dto.ShiftDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler

@DataJpaTest
class GetShiftsByActivityServiceTest extends SpockTest {
    def activity
    def otherActivity

    def setup() {
        def institution = institutionService.getDemoInstitution()

        def activityDto = createActivityDto(ACTIVITY_NAME_1, ACTIVITY_REGION_1, 5, ACTIVITY_DESCRIPTION_1,
                IN_ONE_DAY, IN_TWO_DAYS, IN_THREE_DAYS, null)

        activity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(activity)

        activityDto.name = ACTIVITY_NAME_2
        otherActivity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(otherActivity)
    }

    def createShiftDto(location, startTime, endTime, participantsLimit) {
        def shiftDto = new ShiftDto()
        shiftDto.setLocation(location)
        shiftDto.setStartTime(DateHandler.toISOString(startTime))
        shiftDto.setEndTime(DateHandler.toISOString(endTime))
        shiftDto.setParticipantsLimit(participantsLimit)
        return shiftDto
    }

    def 'get two shifts of the same activity, ordered by start time'() {
        given:
        def shiftDto1 = createShiftDto(SHIFT_LOCATION, IN_TWO_DAYS.plusHours(2), IN_TWO_DAYS.plusHours(4), 2)
        def shiftDto2 = createShiftDto(SHIFT_LOCATION, IN_TWO_DAYS, IN_TWO_DAYS.plusHours(1), 2)
        shiftService.createShift(activity.id, shiftDto1)
        shiftService.createShift(activity.id, shiftDto2)

        when:
        def result = shiftService.getShiftsByActivity(activity.id)

        then:
        result.size() == 2
        and: 'results are sorted by start time'
        result.get(0).startTime == DateHandler.toISOString(IN_TWO_DAYS)
        result.get(1).startTime == DateHandler.toISOString(IN_TWO_DAYS.plusHours(2))
    }

    def 'get one shift from correct activity when multiple activities have shifts'() {
        given:
        def shiftDto1 = createShiftDto(SHIFT_LOCATION, IN_TWO_DAYS, IN_TWO_DAYS.plusHours(1), 3)
        def shiftDto2 = createShiftDto(SHIFT_LOCATION, IN_TWO_DAYS, IN_TWO_DAYS.plusHours(1), 3)
        shiftService.createShift(activity.id, shiftDto1)
        shiftService.createShift(otherActivity.id, shiftDto2)

        when:
        def result = shiftService.getShiftsByActivity(activity.id)

        then:
        result.size() == 1
        result.get(0).location == SHIFT_LOCATION
    }

    def 'get shifts for activity with no shifts returns empty list'() {
        when:
        def result = shiftService.getShiftsByActivity(activity.id)

        then:
        result.size() == 0
    }

    def 'activity does not exist or is null: activityId=#activityId'() {
        when:
        shiftService.getShiftsByActivity(activityId)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage

        where:
        activityId || errorMessage
        null       || ErrorMessage.ACTIVITY_NOT_FOUND
        222        || ErrorMessage.ACTIVITY_NOT_FOUND
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}
