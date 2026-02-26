package pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.domain

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.dto.ShiftDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler

@DataJpaTest
class CreateShiftMethodTest extends SpockTest {
    Activity activity = Mock()
    def shiftDto

    def static final SHIFT_PARTICIPANTS_LIMIT = 5
    def static final SHIFT_LOCATION = "Online"

    def setup() {
        shiftDto = new ShiftDto()
        shiftDto.setParticipantsLimit(SHIFT_PARTICIPANTS_LIMIT)
        shiftDto.setLocation(SHIFT_LOCATION)
        shiftDto.setStartTime(DateHandler.toISOString(IN_ONE_DAY))
        shiftDto.setEndTime(DateHandler.toISOString(IN_TWO_DAYS))
    }

    def "create shift successfully"() {
        when:
        def result = new Shift(activity, shiftDto)

        then: "the shift is created with the correct values"
        result.getId() == null
        result.getActivity() == activity
        result.getParticipantsLimit() == SHIFT_PARTICIPANTS_LIMIT
        result.getLocation() == SHIFT_LOCATION
        result.getStartTime() == IN_ONE_DAY
        result.getEndTime() == IN_TWO_DAYS
        and: "the association is correctly set"
        1 * activity.addShift(_)
    }

    def "create shift with null values"() {
        given:
        shiftDto.setParticipantsLimit(null)
        shiftDto.setLocation(null)

        when:
        def result = new Shift(activity, shiftDto)

        then:
        result.getParticipantsLimit() == null
        result.getLocation() == null
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}
