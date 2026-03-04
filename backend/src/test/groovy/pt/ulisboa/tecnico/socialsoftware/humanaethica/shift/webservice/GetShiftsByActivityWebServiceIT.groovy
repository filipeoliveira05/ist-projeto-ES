package pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.webservice

import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.web.reactive.function.client.WebClient
import pt.ulisboa.tecnico.socialsoftware.humanaethica.SpockTest
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity
import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.dto.ShiftDto
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class GetShiftsByActivityWebServiceIT extends SpockTest {
    @LocalServerPort
    private int port

    def activity

    def setup() {
        deleteAll()

        webClient = WebClient.create("http://localhost:" + port)
        headers = new HttpHeaders()
        headers.setContentType(MediaType.APPLICATION_JSON)

        def institution = institutionService.getDemoInstitution()

        def activityDto = createActivityDto(ACTIVITY_NAME_1, ACTIVITY_REGION_1, 4,
                ACTIVITY_DESCRIPTION_1, IN_ONE_DAY, IN_TWO_DAYS, IN_THREE_DAYS, null)

        activity = new Activity(activityDto, institution, new ArrayList<>())
        activityRepository.save(activity)

        def shiftDto1 = new ShiftDto()
        shiftDto1.participantsLimit = 2
        shiftDto1.startTime = DateHandler.toISOString(IN_TWO_DAYS.plusHours(1))
        shiftDto1.endTime = DateHandler.toISOString(IN_TWO_DAYS.plusHours(2))
        shiftDto1.location = SHIFT_LOCATION

        def shiftDto2 = new ShiftDto()
        shiftDto2.participantsLimit = 2
        shiftDto2.startTime = DateHandler.toISOString(IN_TWO_DAYS.plusHours(3))
        shiftDto2.endTime = DateHandler.toISOString(IN_TWO_DAYS.plusHours(4))
        shiftDto2.location = SHIFT_LOCATION

        shiftService.createShift(activity.id, shiftDto1)
        shiftService.createShift(activity.id, shiftDto2)
    }

    def 'get shifts by activity without authentication'() {
        when:
        def response = webClient.get()
                .uri('/activities/' + activity.id + '/shifts')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToFlux(ShiftDto.class)
                .collectList()
                .block()

        then: "check response"
        response.size() == 2
        response.get(0).participantsLimit == 2
        response.get(0).location == SHIFT_LOCATION
        DateHandler.toLocalDateTime(response.get(0).startTime).withNano(0) == IN_TWO_DAYS.plusHours(1).withNano(0)
        DateHandler.toLocalDateTime(response.get(0).endTime).withNano(0) == IN_TWO_DAYS.plusHours(2).withNano(0)
        response.get(1).participantsLimit == 2
        response.get(1).location == SHIFT_LOCATION
        DateHandler.toLocalDateTime(response.get(1).startTime).withNano(0) == IN_TWO_DAYS.plusHours(3).withNano(0)
        DateHandler.toLocalDateTime(response.get(1).endTime).withNano(0) == IN_TWO_DAYS.plusHours(4).withNano(0)

        cleanup:
        deleteAll()
    }

    def 'get shifts by activity as volunteer'() {
        given:
        demoVolunteerLogin()

        when:
        def response = webClient.get()
                .uri('/activities/' + activity.id + '/shifts')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToFlux(ShiftDto.class)
                .collectList()
                .block()

        then:
        response.size() == 2

        cleanup:
        deleteAll()
    }

    def 'get shifts by activity as member'() {
        given:
        demoMemberLogin()

        when:
        def response = webClient.get()
                .uri('/activities/' + activity.id + '/shifts')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToFlux(ShiftDto.class)
                .collectList()
                .block()

        then:
        response.size() == 2

        cleanup:
        deleteAll()
    }

    def 'get shifts by activity as admin'() {
        given:
        demoAdminLogin()

        when:
        def response = webClient.get()
                .uri('/activities/' + activity.id + '/shifts')
                .headers(httpHeaders -> httpHeaders.putAll(headers))
                .retrieve()
                .bodyToFlux(ShiftDto.class)
                .collectList()
                .block()

        then:
        response.size() == 2

        cleanup:
        deleteAll()
    }
}
