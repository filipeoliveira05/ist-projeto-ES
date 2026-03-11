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
import spock.lang.Unroll


@DataJpaTest
class DeleteParticipationServiceTest extends SpockTest {
    public static final String FIRST_PARTICIPATION = 'first'
    public static final String SECOND_PARTICIPATION = 'second'
    public static final Integer FIRST_PARTICIPATION_RATING = 5
    public static final Integer SECOND_PARTICIPATION_RATING = 2
    def activity
    def shift
    def participation
    def firstParticipation
    def volunteer
    def enrollment
    def secondParticipation

    def setup() {
        def institution = institutionService.getDemoInstitution()
        def activityDto = createActivityDto(ACTIVITY_NAME_1, ACTIVITY_REGION_1, 3, ACTIVITY_DESCRIPTION_1,
                IN_ONE_DAY, IN_TWO_DAYS, IN_THREE_DAYS, null)
        activity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(activity)

        def shiftDto = new ShiftDto()
        shiftDto.participantsLimit = 3
        shiftDto.startTime = DateHandler.toISOString(IN_TWO_DAYS.plusHours(1))
        shiftDto.endTime = DateHandler.toISOString(IN_THREE_DAYS.minusHours(1))
        shiftDto.location = SHIFT_LOCATION
        shift = shiftService.createShift(activity.id, shiftDto)

        volunteer = createVolunteer(USER_1_NAME, USER_1_PASSWORD, USER_1_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)

        def enrollmentDto = new EnrollmentDto()
        enrollmentDto.motivation = ENROLLMENT_MOTIVATION_1
        enrollmentDto.shiftIds = [shift.id]
        enrollment = enrollmentService.createEnrollment(volunteer.id, enrollmentDto)

        activity.setApplicationDeadline(TWO_DAYS_AGO)
        activity.setStartingDate(ONE_DAY_AGO)
        activity.setEndingDate(NOW)
        activityRepository.save(activity)

        def shiftEntity = shiftRepository.findById(shift.id).get()

        def participationDto = new ParticipationDto()
        participationDto.volunteerRating = 5
        participationDto.volunteerReview = VOLUNTEER_REVIEW
        participationDto.volunteerId = volunteer.id

        def enrollmentEntity = enrollmentRepository.findById(enrollment.id).get()
        participation = createParticipation(enrollmentEntity, volunteer, shiftEntity, participationDto)

    }

    def 'delete participation'() {
        given:
        firstParticipation = participationRepository.findAll().get(0)

        when:
        participationService.deleteParticipation(firstParticipation.id)

        then: "the participation was deleted"
        participationRepository.findAll().size() == 0
    }

    @Unroll
    def 'two participations exist and one is deleted: participationId=#participationId | deletedRating=#deletedRating | remainingRating=#remainingRating '() {
        given:
        def shiftEntity = shiftRepository.findById(shift.id).get()
        def volunteer2 = createVolunteer(USER_2_NAME, USER_2_PASSWORD, USER_2_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        activity.setApplicationDeadline(IN_ONE_DAY)
        activityRepository.save(activity)
        def enrollmentDto2 = new EnrollmentDto()
        enrollmentDto2.motivation = ENROLLMENT_MOTIVATION_2
        enrollmentDto2.shiftIds = [shift.id]
        def enrollment2 = enrollmentService.createEnrollment(volunteer2.id, enrollmentDto2)
        activity.setApplicationDeadline(TWO_DAYS_AGO)
        activityRepository.save(activity)
        def enrollment2Entity = enrollmentRepository.findById(enrollment2.id).get()
        def participationDto2 = new ParticipationDto()
        participationDto2.volunteerRating = 2
        participationDto2.volunteerReview = VOLUNTEER_REVIEW
        participationDto2.volunteerId = volunteer2.id
        createParticipation(enrollment2Entity, volunteer2, shiftEntity, participationDto2)
        firstParticipation = participationRepository.findAll().get(0)
        secondParticipation = participationRepository.findAll().get(1)

        when:
        def result = participationService.deleteParticipation(getFirstOrSecondParticipation(participationId))

        then: "the participation was deleted"
        participationRepository.findAll().size() == 1
        result.volunteerRating == deletedRating
        def remainingParticipation = participationRepository.findAll().get(0)
        remainingParticipation.volunteerRating == remainingRating

        where: "deletes the selected participation and checks the rating of the deleted participation and the remaining one"
        participationId                 || deletedRating                    || remainingRating
        FIRST_PARTICIPATION             || FIRST_PARTICIPATION_RATING       || SECOND_PARTICIPATION_RATING
        SECOND_PARTICIPATION            || SECOND_PARTICIPATION_RATING      || FIRST_PARTICIPATION_RATING
    }

    def getFirstOrSecondParticipation(participationId){
        if (participationId == FIRST_PARTICIPATION)
            return firstParticipation.id
        else if (participationId == SECOND_PARTICIPATION)
            return secondParticipation.id
        return null
    }

    def 'two participation exist and are both deleted'() {
        given:
        def shiftEntity = shiftRepository.findById(shift.id).get()
        def volunteer2 = createVolunteer(USER_2_NAME, USER_2_PASSWORD, USER_2_EMAIL, AuthUser.Type.NORMAL, User.State.APPROVED)
        activity.setApplicationDeadline(IN_ONE_DAY)
        activityRepository.save(activity)
        def enrollmentDto2 = new EnrollmentDto()
        enrollmentDto2.motivation = ENROLLMENT_MOTIVATION_2
        enrollmentDto2.shiftIds = [shift.id]
        def enrollment2 = enrollmentService.createEnrollment(volunteer2.id, enrollmentDto2)
        activity.setApplicationDeadline(TWO_DAYS_AGO)
        activityRepository.save(activity)
        def enrollment2Entity = enrollmentRepository.findById(enrollment2.id).get()
        def participationDto2 = new ParticipationDto()
        participationDto2.volunteerRating = 2
        participationDto2.volunteerReview = VOLUNTEER_REVIEW
        participationDto2.volunteerId = volunteer2.id
        createParticipation(enrollment2Entity, volunteer2, shiftEntity, participationDto2)
        firstParticipation = participationRepository.findAll().get(0)
        secondParticipation = participationRepository.findAll().get(1)

        when:
        participationService.deleteParticipation(firstParticipation.id)
        participationService.deleteParticipation(secondParticipation.id)

        then: "are the participation were deleted"
        participationRepository.findAll().size() == 0
    }

    @Unroll
    def 'invalid arguments: participationId:#participationId'() {

        when:
        participationService.deleteParticipation(participationId)

        then:
        def error = thrown(HEException)
        error.getErrorMessage() == errorMessage
        and: "the participation is in the database"
        participationRepository.findAll().size() == 1

        where:
        participationId     ||      errorMessage
                null        ||     ErrorMessage.PARTICIPATION_NOT_FOUND
                222         ||     ErrorMessage.PARTICIPATION_NOT_FOUND
    }

    @TestConfiguration
    static class LocalBeanConfiguration extends BeanConfiguration {}
}