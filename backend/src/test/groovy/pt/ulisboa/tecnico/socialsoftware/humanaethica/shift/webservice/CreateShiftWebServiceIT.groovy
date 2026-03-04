package pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.webservice

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.WebClientResponseException
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.dto.ShiftDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CreateShiftWebServiceIT extends SpockTest {
    @LocalServerPort
    private int port

    def activity
    def shiftDto

    def setup() {
        deleteAll()

        webClient = WebClient.create("http://localhost:" + port)
        headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)

        def institution = institutionService.getDemoInstitution()

        def activityDto = createActivityDto(ACTIVITY_NAME_1, ACTIVITY_REGION_1, SHIFT_PARTICIPANTS_LIMIT,
                ACTIVITY_DESCRIPTION_1, IN_ONE_DAY, IN_TWO_DAYS, IN_THREE_DAYS, null)

        activity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(activity)

        shiftDto = new ShiftDto()
        shiftDto.participantsLimit = SHIFT_PARTICIPANTS_LIMIT
        shiftDto.startTime = DateHandler.toISOString(IN_TWO_DAYS.plusHours(1))
        shiftDto.endTime = DateHandler.toISOString(IN_THREE_DAYS.minusHours(1))
        shiftDto.location = SHIFT_LOCATION
    }

    def 'member creates shift'() {
        given:
        demoMemberLogin()

        when:
        def response = webClient.post()
                .uri('/activities/' + activity.id + '/shifts')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(shiftDto)
                .retrieve()
                .bodyToMono(ShiftDto.class)
                .block()

        then: "check response data"
        response.participantsLimit == SHIFT_PARTICIPANTS_LIMIT
        response.startTime == DateHandler.toISOString(IN_TWO_DAYS.plusHours(1))
        response.endTime == DateHandler.toISOString(IN_THREE_DAYS.minusHours(1))
        response.location == SHIFT_LOCATION
        and: 'check database data'
        shiftRepository.count() == 1
        def storedShift = shiftRepository.findAll().get(0)
        storedShift.participantsLimit == SHIFT_PARTICIPANTS_LIMIT
        storedShift.startTime.withNano(0) == IN_TWO_DAYS.plusHours(1).withNano(0)
        storedShift.endTime.withNano(0) == IN_THREE_DAYS.minusHours(1).withNano(0)
        storedShift.location == SHIFT_LOCATION
        storedShift.activity.id == activity.id

        cleanup:
        deleteAll()
    }

    def 'member creates shift with error'() {
        given:
        demoMemberLogin()
        and: 'an invalid location'
        shiftDto.location = null

        when:
        webClient.post()
                .uri('/activities/' + activity.id + '/shifts')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(shiftDto)
                .retrieve()
                .bodyToMono(ShiftDto.class)
                .block()

        then: "check response status"
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.BAD_REQUEST
        shiftRepository.count() == 0

        cleanup:
        deleteAll()
    }

    def 'volunteer cannot create shift'() {
        given:
        demoVolunteerLogin()

        when:
        webClient.post()
                .uri('/activities/' + activity.id + '/shifts')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(shiftDto)
                .retrieve()
                .bodyToMono(ShiftDto.class)
                .block()

        then: "an error is returned"
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN
        shiftRepository.count() == 0

        cleanup:
        deleteAll()
    }

    def 'admin cannot create shift'() {
        given:
        demoAdminLogin()

        when:
        webClient.post()
                .uri('/activities/' + activity.id + '/shifts')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .bodyValue(shiftDto)
                .retrieve()
                .bodyToMono(ShiftDto.class)
                .block()

        then: "an error is returned"
        def error = thrown(WebClientResponseException)
        error.statusCode == HttpStatus.FORBIDDEN
        shiftRepository.count() == 0

        cleanup:
        deleteAll()
    }
}
