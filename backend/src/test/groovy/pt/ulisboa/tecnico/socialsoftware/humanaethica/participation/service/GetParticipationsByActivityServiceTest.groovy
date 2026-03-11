package pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.service

import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.context.TestConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.BeanConfiguration
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.auth.domain.AuthUser
import pt.ulisboa.tecnico.socialsoftware.humanaethica.enrollment.dto.EnrollmentDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.dto.ParticipationDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.dto.ShiftDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.user.domain.User
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler

@DataJpaTest
class GetParticipationsByActivityServiceTest extends SpockTest {
    def activity
    def otherActivity
    def shift
    def otherShift
    def participationDto1
    def participationDto2


    def setup() {
        def institution = institutionService.getDemoInstitution()

        def activityDto = createActivityDto(ACTIVITY_NAME_1,ACTIVITY_REGION_1,3,ACTIVITY_DESCRIPTION_1,
                IN_ONE_DAY, IN_TWO_DAYS, IN_THREE_DAYS,null)

        activity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(activity)

        activityDto.name = ACTIVITY_NAME_2
        otherActivity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(otherActivity)

        def shiftDto = new ShiftDto()
        shiftDto.participantsLimit = 3
        shiftDto.startTime = DateHandler.toISOString(IN_TWO_DAYS.plusHours(1))
        shiftDto.endTime = DateHandler.toISOString(IN_THREE_DAYS.minusHours(1))
        shiftDto.location = SHIFT_LOCATION
        shift = shiftService.createShift(activity.id, shiftDto)
        otherShift = shiftService.createShift(otherActivity.id, shiftDto)

        participationDto1 = new ParticipationDto()
        participationDto1.memberRating = 1
        participationDto1.memberReview = MEMBER_REVIEW
        participationDto2 = new ParticipationDto()
        participationDto2.memberRating = 2
        participationDto2.memberReview  = MEMBER_REVIEW

        activity.setApplicationDeadline(TWO_DAYS_AGO)
        activity.setStartingDate(ONE_DAY_AGO)
        activity.setEndingDate(NOW)
        activityRepository.save(activity)

        otherActivity.setApplicationDeadline(TWO_DAYS_AGO)
        otherActivity.setStartingDate(ONE_DAY_AGO)
        otherActivity.setEndingDate(NOW)
        activityRepository.save(otherActivity)
    }

    def "get two participations of the same activity"() {
        given:
        def volunteerOne = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        def volunteerTwo = createVolunteer(USER_2_NAME, USER_2_USERNAME, USER_2_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        def shiftEntity = shiftRepository.findById(shift.id).get()
        activity.setApplicationDeadline(IN_ONE_DAY)
        activityRepository.save(activity)
        def enrollmentDto1 = new EnrollmentDto()
        enrollmentDto1.motivation = ENROLLMENT_MOTIVATION_1
        enrollmentDto1.shiftIds = [shift.id]
        def enrollment1 = enrollmentService.createEnrollment(volunteerOne.id, enrollmentDto1)
        def enrollmentDto2 = new EnrollmentDto()
        enrollmentDto2.motivation = ENROLLMENT_MOTIVATION_2
        enrollmentDto2.shiftIds = [shift.id]
        def enrollment2 = enrollmentService.createEnrollment(volunteerTwo.id, enrollmentDto2)
        activity.setApplicationDeadline(TWO_DAYS_AGO)
        activityRepository.save(activity)
        def enrollment1Entity = enrollmentRepository.findById(enrollment1.id).get()
        def enrollment2Entity = enrollmentRepository.findById(enrollment2.id).get()
        and:
        createParticipation(enrollment1Entity, volunteerOne, shiftEntity, participationDto1)
        createParticipation(enrollment2Entity, volunteerTwo, shiftEntity, participationDto2)

        when:
        def participations = participationService.getParticipationsByActivity(activity.id)

        then:
        participations.size() == 2
        participations.get(0).memberRating == 1
        participations.get(1).memberRating == 2
    }

    def "get one participation of an activity"() {
        given:
        def volunteer = createVolunteer(USER_1_NAME, USER_1_USERNAME, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        def shiftEntity = shiftRepository.findById(shift.id).get()
        def otherShiftEntity = shiftRepository.findById(otherShift.id).get()
        activity.setApplicationDeadline(IN_ONE_DAY)
        activityRepository.save(activity)
        def enrollmentDto1 = new EnrollmentDto()
        enrollmentDto1.motivation = ENROLLMENT_MOTIVATION_1
        enrollmentDto1.shiftIds = [shift.id]
        def enrollment1 = enrollmentService.createEnrollment(volunteer.id, enrollmentDto1)
        activity.setApplicationDeadline(TWO_DAYS_AGO)
        activityRepository.save(activity)
        otherActivity.setApplicationDeadline(IN_ONE_DAY)
        activityRepository.save(otherActivity)
        def enrollmentDto2 = new EnrollmentDto()
        enrollmentDto2.motivation = ENROLLMENT_MOTIVATION_2
        enrollmentDto2.shiftIds = [otherShift.id]
        def enrollment2 = enrollmentService.createEnrollment(volunteer.id, enrollmentDto2)
        otherActivity.setApplicationDeadline(TWO_DAYS_AGO)
        activityRepository.save(otherActivity)
        def enrollment1Entity = enrollmentRepository.findById(enrollment1.id).get()
        def enrollment2Entity = enrollmentRepository.findById(enrollment2.id).get()
        and:
        createParticipation(enrollment1Entity, volunteer, shiftEntity, participationDto1)
        createParticipation(enrollment2Entity, volunteer, otherShiftEntity, participationDto1)

        when:
        def participations = participationService.getParticipationsByActivity(activity.id)

        then:
        participations.size() == 1
        participations.get(0).memberRating == 1
    }

    def "activity does not exist or is null: activityId=#activityId"() {
        when:
        participationService.getParticipationsByActivity(activityId)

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
