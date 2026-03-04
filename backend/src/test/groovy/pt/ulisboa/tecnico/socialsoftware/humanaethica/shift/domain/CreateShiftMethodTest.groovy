package pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.domain

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.dto.ShiftDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler
import spock.lang.Unroll

@DataJpaTest
class CreateShiftMethodTest extends SpockTest {
    Activity activity = Mock()
    def shiftDto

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

    @Unroll
    def "create shift and violate location invariant: location=#location"() {
        given:
        shiftDto.setLocation(location)

        when:
        new Shift(activity, shiftDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SHIFT_LOCATION_INVALID
        and:
        1 * activity.addShift(_)

        where:
        location << [null, "", "   ", "short", "a".multiply(19), "a".multiply(201)]
    }

    def "create shift with location at minimum boundary"() {
        given:
        shiftDto.setLocation("a".multiply(20))

        when:
        def result = new Shift(activity, shiftDto)

        then:
        result.getLocation() == "a".multiply(20)
        and:
        1 * activity.addShift(_)
    }

    def "create shift with location at maximum boundary"() {
        given:
        shiftDto.setLocation("a".multiply(200))

        when:
        def result = new Shift(activity, shiftDto)

        then:
        result.getLocation() == "a".multiply(200)
        and:
        1 * activity.addShift(_)
    }

    def "create shift with null start time"() {
        given:
        shiftDto.setStartTime(null)

        when:
        new Shift(activity, shiftDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SHIFT_START_TIME_INVALID
        and:
        1 * activity.addShift(_)
    }

    def "create shift with null end time"() {
        given:
        shiftDto.setEndTime(null)

        when:
        new Shift(activity, shiftDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SHIFT_END_TIME_INVALID
        and:
        1 * activity.addShift(_)
    }

    def "create shift with null participants limit"() {
        given:
        shiftDto.setParticipantsLimit(null)

        when:
        new Shift(activity, shiftDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SHIFT_PARTICIPANTS_LIMIT_INVALID
        and:
        1 * activity.addShift(_)
    }

    @Unroll
    def "create shift and violate start time before end time invariant: start=#start, end=#end"() {
        given:
        shiftDto.setStartTime(DateHandler.toISOString(start))
        shiftDto.setEndTime(DateHandler.toISOString(end))

        when:
        new Shift(activity, shiftDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SHIFT_START_TIME_AFTER_END_TIME
        and:
        1 * activity.addShift(_)

        where:
        start       | end
        IN_TWO_DAYS | IN_ONE_DAY
        IN_ONE_DAY  | IN_ONE_DAY
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}
