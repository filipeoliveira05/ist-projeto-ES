package pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.dto.ActivityDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.institution.domain.Institution
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.dto.ParticipationDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.domain.Shift
import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.dto.ShiftDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.theme.domain.Theme
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler

import java.time.LocalDateTime

@DataJpaTest
class DeleteParticipationMethodTest extends SpockTest {
    Institution institution = Mock()
    Theme theme = Mock()
    Activity otherActivity = Mock()

    def activity
    def shift
    def volunteer
    def enrollment
    def participation
    def otherParticipation
    def participationDto

    def setup() {
        otherActivity.getName() >> ACTIVITY_NAME_2
        theme.getState() >> Theme.State.APPROVED
        institution.getActivities() >> [otherActivity]
        given: "an activity"
        def themes = [theme]
        def activityDto
        activityDto = new ActivityDto()
        activityDto.name = ACTIVITY_NAME_1
        activityDto.region = ACTIVITY_REGION_1
        activityDto.participantsNumberLimit = 2
        activityDto.description = ACTIVITY_DESCRIPTION_1
        activityDto.startingDate = DateHandler.toISOString(IN_TWO_DAYS)
        activityDto.endingDate = DateHandler.toISOString(IN_THREE_DAYS)
        activityDto.applicationDeadline = DateHandler.toISOString(IN_ONE_DAY)
        activity = new Activity(activityDto, institution, themes)
        and: "a shift"
        def shiftDto = new ShiftDto()
        shiftDto.location = SHIFT_LOCATION
        shiftDto.participantsLimit = 2
        shiftDto.startTime = DateHandler.toISOString(IN_TWO_DAYS.plusHours(1))
        shiftDto.endTime = DateHandler.toISOString(IN_THREE_DAYS.minusHours(1))
        shift = new Shift(activity, shiftDto)
        and: "a volunteer"
        volunteer = createVolunteer(USER_1_NAME, USER_1_PASSWORD, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        and: "an enrollment"
        enrollment = createEnrollment(volunteer, ENROLLMENT_MOTIVATION_1, [shift])
        and: "move dates to past"
        activity.setStartingDate(TWO_DAYS_AGO)
        activity.setEndingDate(ONE_DAY_AGO)
        activity.setApplicationDeadline(LocalDateTime.now().minusDays(3))
        and: "a participation"
        participationDto = new ParticipationDto()
        participationDto.memberRating = 4
        participationDto.memberReview= MEMBER_REVIEW
        participationDto.volunteerRating= 5
        participationDto.volunteerReview= VOLUNTEER_REVIEW

        participation = new Participation(enrollment, shift, participationDto)
    }

    def "delete participation"() {
        given: "shift has one participant"
        shift.getNumberOfParticipants() == 1

        when: "a participation is deleted"
        participation.delete()

        then: "checks results"
        activity.getParticipations().size() == 0
        activity.getNumberOfParticipatingVolunteers() == 0
        volunteer.getParticipations().size() == 0
        shift.getParticipations().size() == 0
        shift.getNumberOfParticipants() == 0
        and: "check setEnrollments"
        volunteer.setEnrollments(volunteer.getEnrollments())
        volunteer.getEnrollments().size() == 1
    }

    def "delete one of multiple participations in activity"() {
        given: "another participation for the same activity"
        activity.setApplicationDeadline(IN_ONE_DAY)
        def otherVolunteer = createVolunteer(USER_2_NAME, USER_2_PASSWORD, USER_2_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        def otherEnrollment = createEnrollment(otherVolunteer, ENROLLMENT_MOTIVATION_2, [shift])
        activity.setApplicationDeadline(LocalDateTime.now().minusDays(3))
        otherParticipation = new Participation(otherEnrollment, shift, participationDto)

        when: "one participation is deleted"
        participation.delete()

        then: "the other participation remains"
        activity.getParticipations().size() == 1
        activity.getNumberOfParticipatingVolunteers() == 1
        activity.getParticipations().contains(otherParticipation)
    }

    def "delete one of multiple participations in volunteer"() {
        given: "another participation for the same volunteer"
        def themes = [theme]
        def activityDto
        activityDto = new ActivityDto()
        activityDto.name = ACTIVITY_NAME_1
        activityDto.region = ACTIVITY_REGION_1
        activityDto.participantsNumberLimit = 2
        activityDto.description = ACTIVITY_DESCRIPTION_1
        activityDto.startingDate = DateHandler.toISOString(IN_TWO_DAYS)
        activityDto.endingDate = DateHandler.toISOString(IN_THREE_DAYS)
        activityDto.applicationDeadline = DateHandler.toISOString(IN_ONE_DAY)
        def otherActivity = new Activity(activityDto, institution, themes)
        def otherShiftDto = new ShiftDto()
        otherShiftDto.location = SHIFT_LOCATION
        otherShiftDto.participantsLimit = 2
        otherShiftDto.startTime = DateHandler.toISOString(IN_TWO_DAYS.plusHours(1))
        otherShiftDto.endTime = DateHandler.toISOString(IN_THREE_DAYS.minusHours(1))
        def otherShift = new Shift(otherActivity, otherShiftDto)
        def otherEnrollment = createEnrollment(volunteer, ENROLLMENT_MOTIVATION_2, [otherShift])
        otherActivity.setStartingDate(TWO_DAYS_AGO)
        otherActivity.setEndingDate(ONE_DAY_AGO)
        otherActivity.setApplicationDeadline(LocalDateTime.now().minusDays(3))
        participationDto = new ParticipationDto()
        participationDto.memberRating = 4
        participationDto.memberReview= MEMBER_REVIEW
        participationDto.volunteerRating= 5
        participationDto.volunteerReview= VOLUNTEER_REVIEW
        otherParticipation = new Participation(otherEnrollment, otherShift, participationDto)


        when: "one participation is deleted"
        participation.delete()

        then: "the other participation remains"
        volunteer.getParticipations().size() == 1
        volunteer.getParticipations().contains(otherParticipation)
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}