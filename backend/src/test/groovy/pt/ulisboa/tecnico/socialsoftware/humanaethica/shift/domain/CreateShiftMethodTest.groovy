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

        activity.getStartingDate() >> IN_ONE_DAY
        activity.getEndingDate() >> IN_THREE_DAYS
        activity.getState() >> Activity.State.APPROVED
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

    def "create shift with start time before activity starting date"() {
        given:
        shiftDto.setStartTime(DateHandler.toISOString(ONE_DAY_AGO))
        shiftDto.setEndTime(DateHandler.toISOString(IN_TWO_DAYS))

        when:
        new Shift(activity, shiftDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SHIFT_TIMES_OUTSIDE_ACTIVITY_PERIOD
        and:
        1 * activity.addShift(_)
    }

    def "create shift with end time after activity ending date"() {
        given: "activity ends at IN_THREE_DAYS"
        shiftDto.setStartTime(DateHandler.toISOString(IN_ONE_DAY))
        shiftDto.setEndTime(DateHandler.toISOString(IN_THREE_DAYS.plusDays(1)))

        when:
        new Shift(activity, shiftDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SHIFT_TIMES_OUTSIDE_ACTIVITY_PERIOD
        and:
        1 * activity.addShift(_)
    }

    def "create shift with both times outside activity period"() {
        given:
        shiftDto.setStartTime(DateHandler.toISOString(ONE_DAY_AGO))
        shiftDto.setEndTime(DateHandler.toISOString(IN_THREE_DAYS.plusDays(1)))

        when:
        new Shift(activity, shiftDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SHIFT_TIMES_OUTSIDE_ACTIVITY_PERIOD
        and:
        1 * activity.addShift(_)
    }

    def "create shift with times at activity boundaries"() {
        given: "shift starts at activity start and ends at activity end"
        shiftDto.setStartTime(DateHandler.toISOString(IN_ONE_DAY))
        shiftDto.setEndTime(DateHandler.toISOString(IN_THREE_DAYS))

        when:
        def result = new Shift(activity, shiftDto)

        then: "shift is created successfully"
        result.getStartTime() == IN_ONE_DAY
        result.getEndTime() == IN_THREE_DAYS
        and:
        1 * activity.addShift(_)
    }

    @Unroll
    def "create shift and violate participants limit positive invariant: limit=#limit"() {
        given:
        shiftDto.setParticipantsLimit(limit)

        when:
        new Shift(activity, shiftDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SHIFT_PARTICIPANTS_LIMIT_INVALID
        and:
        1 * activity.addShift(_)

        where:
        limit << [0, -1, -10]
    }

    @Unroll
    def "create shift and violate activity approved invariant: state=#state"() {
        given:
        def unapprovedActivity = Mock(Activity)
        unapprovedActivity.getStartingDate() >> IN_ONE_DAY
        unapprovedActivity.getEndingDate() >> IN_THREE_DAYS
        unapprovedActivity.getState() >> state

        when:
        new Shift(unapprovedActivity, shiftDto)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == ErrorMessage.SHIFT_ACTIVITY_NOT_APPROVED
        and:
        1 * unapprovedActivity.addShift(_)

        where:
        state << [Activity.State.REPORTED, Activity.State.SUSPENDED]
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}
