backend/
├── Dockerfile
├── codecov.yml
├── pom.xml
├── src
│   ├── main
│   │   ├── java
│   │   │   └── pt
│   │   │       └── ulisboa
│   │   │           └── tecnico
│   │   │               └── socialsoftware
│   │   │                   └── humanaethica
│   │   │                       ├── HumanaEthicaApplication.java
│   │   │                       ├── activity
│   │   │                       │   ├── ActivityController.java
│   │   │                       │   ├── ActivityService.java
│   │   │                       │   ├── domain
│   │   │                       │   │   └── Activity.java
│   │   │                       │   ├── dto
│   │   │                       │   │   └── ActivityDto.java
│   │   │                       │   └── repository
│   │   │                       │       └── ActivityRepository.java
│   │   │                       ├── assessment
│   │   │                       │   ├── AssessmentController.java
│   │   │                       │   ├── AssessmentRepository.java
│   │   │                       │   ├── AssessmentService.java
│   │   │                       │   ├── domain
│   │   │                       │   │   └── Assessment.java
│   │   │                       │   └── dto
│   │   │                       │       └── AssessmentDto.java
│   │   │                       ├── auth
│   │   │                       │   ├── AuthConfiguration.java
│   │   │                       │   ├── AuthController.java
│   │   │                       │   ├── AuthUserService.java
│   │   │                       │   ├── JwtTokenFilter.java
│   │   │                       │   ├── JwtTokenProvider.java
│   │   │                       │   ├── domain
│   │   │                       │   │   ├── AuthDemoUser.java
│   │   │                       │   │   ├── AuthNormalUser.java
│   │   │                       │   │   └── AuthUser.java
│   │   │                       │   ├── dto
│   │   │                       │   │   ├── AuthDto.java
│   │   │                       │   │   ├── AuthPasswordDto.java
│   │   │                       │   │   └── AuthUserDto.java
│   │   │                       │   └── repository
│   │   │                       │       └── AuthUserRepository.java
│   │   │                       ├── config
│   │   │                       │   ├── HEPermissionEvaluator.java
│   │   │                       │   ├── SwaggerConfig.java
│   │   │                       │   ├── WebConfiguration.java
│   │   │                       │   └── WebSecurityConfig.java
│   │   │                       ├── demo
│   │   │                       │   ├── DemoService.java
│   │   │                       │   └── DemoUtils.java
│   │   │                       ├── enrollment
│   │   │                       │   ├── EnrollmentController.java
│   │   │                       │   ├── EnrollmentRepository.java
│   │   │                       │   ├── EnrollmentService.java
│   │   │                       │   ├── domain
│   │   │                       │   │   └── Enrollment.java
│   │   │                       │   └── dto
│   │   │                       │       └── EnrollmentDto.java
│   │   │                       ├── exceptions
│   │   │                       │   ├── CustomExceptionHandler.java
│   │   │                       │   ├── ErrorMessage.java
│   │   │                       │   ├── HEException.java
│   │   │                       │   ├── HEExceptionDto.java
│   │   │                       │   ├── Notification.java
│   │   │                       │   └── NotificationResponse.java
│   │   │                       ├── institution
│   │   │                       │   ├── InstitutionController.java
│   │   │                       │   ├── InstitutionService.java
│   │   │                       │   ├── domain
│   │   │                       │   │   ├── Institution.java
│   │   │                       │   │   └── InstitutionDocument.java
│   │   │                       │   ├── dto
│   │   │                       │   │   ├── DocumentDto.java
│   │   │                       │   │   ├── InstitutionDto.java
│   │   │                       │   │   └── RegisterInstitutionDto.java
│   │   │                       │   └── repository
│   │   │                       │       ├── DocumentRepository.java
│   │   │                       │       └── InstitutionRepository.java
│   │   │                       ├── participation
│   │   │                       │   ├── ParticipationController.java
│   │   │                       │   ├── ParticipationRepository.java
│   │   │                       │   ├── ParticipationService.java
│   │   │                       │   ├── domain
│   │   │                       │   │   └── Participation.java
│   │   │                       │   └── dto
│   │   │                       │       └── ParticipationDto.java
│   │   │                       ├── report
│   │   │                       │   ├── ReportController.java
│   │   │                       │   ├── ReportRepository.java
│   │   │                       │   ├── ReportService.java
│   │   │                       │   ├── domain
│   │   │                       │   │   └── Report.java
│   │   │                       │   └── dto
│   │   │                       │       └── ReportDto.java
│   │   │                       ├── theme
│   │   │                       │   ├── ThemeController.java
│   │   │                       │   ├── ThemeService.java
│   │   │                       │   ├── domain
│   │   │                       │   │   └── Theme.java
│   │   │                       │   ├── dto
│   │   │                       │   │   └── ThemeDto.java
│   │   │                       │   └── repository
│   │   │                       │       └── ThemeRepository.java
│   │   │                       ├── user
│   │   │                       │   ├── UserApplicationalService.java
│   │   │                       │   ├── UserController.java
│   │   │                       │   ├── UserService.java
│   │   │                       │   ├── domain
│   │   │                       │   │   ├── Admin.java
│   │   │                       │   │   ├── Member.java
│   │   │                       │   │   ├── User.java
│   │   │                       │   │   ├── UserDocument.java
│   │   │                       │   │   └── Volunteer.java
│   │   │                       │   ├── dto
│   │   │                       │   │   ├── RegisterUserDto.java
│   │   │                       │   │   └── UserDto.java
│   │   │                       │   └── repository
│   │   │                       │       ├── UserDocumentRepository.java
│   │   │                       │       └── UserRepository.java
│   │   │                       └── utils
│   │   │                           ├── DateHandler.java
│   │   │                           ├── LinkHandler.java
│   │   │                           └── Mailer.java
│   │   └── resources
│   │       ├── application-dev.properties
│   │       ├── application-prod.properties.example
│   │       ├── application-test-int.properties
│   │       ├── application-test.properties
│   │       ├── application.properties
│   │       └── termo_responsabildade.pdf
│   └── test
│       └── groovy
│           └── pt
│               └── ulisboa
│                   └── tecnico
│                       └── socialsoftware
│                           └── humanaethica
│                               ├── BeanConfiguration.groovy
│                               ├── SpockTest.groovy
│                               ├── activity
│                               │   ├── domain
│                               │   │   ├── CreateActivityMethodTest.groovy
│                               │   │   ├── ReportActivityMethodTest.groovy
│                               │   │   ├── SuspendActivityMethodTest.groovy
│                               │   │   ├── UpdateActivityMethodTest.groovy
│                               │   │   └── ValidateActivityMethodTest.groovy
│                               │   ├── service
│                               │   │   ├── GetActivitiesServiceTest.groovy
│                               │   │   ├── RegisterActivityServiceTest.groovy
│                               │   │   ├── ReportActivityServiceTest.groovy
│                               │   │   ├── SuspendActivityServiceTest.groovy
│                               │   │   ├── UpdateActivityServiceTest.groovy
│                               │   │   └── ValidateActivityServiceTest.groovy
│                               │   └── webservice
│                               │       ├── GetActivitiesWebServiceIT.groovy
│                               │       ├── RegisterActivityWebServiceIT.groovy
│                               │       ├── ReportActivityWebServiceIT.groovy
│                               │       ├── SuspendActivityWebServiceIT.groovy
│                               │       ├── UpdateActivityWebServiceIT.groovy
│                               │       └── ValidateActivityWebServiceIT.groovy
│                               ├── assessment
│                               │   ├── domain
│                               │   │   ├── CreateAssessmentMethodTest.groovy
│                               │   │   ├── DeleteAssessmentMethodTest.groovy
│                               │   │   └── UpdateAssessmentMethodTest.groovy
│                               │   ├── service
│                               │   │   ├── CreateAssessmentServiceTest.groovy
│                               │   │   ├── DeleteAssessmentServiceTest.groovy
│                               │   │   ├── GetAssessmentsByInstitutionServiceTest.groovy
│                               │   │   └── UpdateAssessmentServiceTest.groovy
│                               │   └── webservice
│                               │       ├── CreateAssessmentWebServiceIT.groovy
│                               │       ├── DeleteAssessmentWebServiceIT.groovy
│                               │       ├── GetAssessmentsByInstitutionWebServiceIT.groovy
│                               │       └── UpdateAssessmentWebServiceIT.groovy
│                               ├── auth
│                               │   ├── domain
│                               │   │   ├── CheckConfirmationTokenTest.groovy
│                               │   │   └── CreateAuthUserTest.groovy
│                               │   ├── service
│                               │   │   ├── DemoAuthTest.groovy
│                               │   │   └── UserAuthTest.groovy
│                               │   └── webservice
│                               │       ├── GetDemoAuthWebServiceIT.groovy
│                               │       └── GetUserAuthWebServiceIT.groovy
│                               ├── enrollment
│                               │   ├── domain
│                               │   │   ├── CreateEnrollmentMethodTest.groovy
│                               │   │   ├── DeleteEnrollmentMethodTest.groovy
│                               │   │   └── UpdateEnrollmentMethodTest.groovy
│                               │   ├── service
│                               │   │   ├── CreateEnrollmentServiceTest.groovy
│                               │   │   ├── DeleteEnrollmentServiceTest.groovy
│                               │   │   ├── GetEnrollmentsByActivityServiceTest.groovy
│                               │   │   └── UpdateEnrollmentServiceTest.groovy
│                               │   └── webservice
│                               │       ├── CreateEnrollmentWebServiceIT.groovy
│                               │       ├── DeleteEnrollmentWebServiceIT.groovy
│                               │       ├── GetEnrollmentsByActivityWebServiceIT.groovy
│                               │       └── UpdateEnrollmentWebServiceIT.groovy
│                               ├── institution
│                               │   ├── service
│                               │   │   ├── RegisterInstitutionTest.groovy
│                               │   │   └── ValidateInstitutionTest.groovy
│                               │   └── webservice
│                               │       ├── RegisterInstitutionWebServiceIT.groovy
│                               │       └── ValidateInstitutionWebServiceIT.groovy
│                               ├── participation
│                               │   ├── domain
│                               │   │   ├── CreateParticipationMethodTest.groovy
│                               │   │   ├── DeleteParticipationMethodTest.groovy
│                               │   │   ├── UpdateMemberRatingParticipationMethodTest.groovy
│                               │   │   └── UpdateVolunteerRatingParticipationMethodTest.groovy
│                               │   ├── service
│                               │   │   ├── CreateParticipationServiceTest.groovy
│                               │   │   ├── DeleteParticipationServiceTest.groovy
│                               │   │   ├── GetParticipationsByActivityServiceTest.groovy
│                               │   │   ├── UpdateMemberRatingParticipationServiceTest.groovy
│                               │   │   └── UpdateVolunteerRatingParticipationServiceTest.groovy
│                               │   └── webservice
│                               │       ├── CreateParticipationWebServiceIT.groovy
│                               │       ├── DeleteParticipationWebServiceIT.groovy
│                               │       ├── GetParticipationsByActivityWebServiceIT.groovy
│                               │       ├── UpdateMemberParticipationWebServiceIT.groovy
│                               │       └── UpdateVolunteerParticipationWebServiceIT.groovy
│                               ├── report
│                               │   ├── domain
│                               │   │   ├── CreateReportMethodTest.groovy
│                               │   │   └── DeleteReportMethodTest.groovy
│                               │   ├── service
│                               │   │   ├── CreateReportServiceTest.groovy
│                               │   │   ├── DeleteReportServiceTest.groovy
│                               │   │   ├── GetReportsByActivityServiceTest.groovy
│                               │   │   └── GetVolunteerReportsServiceTest.groovy
│                               │   └── webservice
│                               │       ├── CreateReportWebServiceIT.groovy
│                               │       ├── DeleteReportWebServiceIT.groovy
│                               │       ├── GetReportsByActivityWebServiceIT.groovy
│                               │       └── GetVolunteerReportsWebServiceIT.groovy
│                               ├── theme
│                               │   ├── domain
│                               │   │   └── CreateandRemoveThemeTest.groovy
│                               │   ├── service
│                               │   │   └── RegisterThemeTest.groovy
│                               │   └── webservice
│                               │       ├── RegisterThemeWebServiceIT.groovy
│                               │       └── ValidateThemeWebServiceTestIT.groovy
│                               └── user
│                                   ├── domain
│                                   │   ├── CreateUserTest.groovy
│                                   │   ├── GetAuthoritiesTest.groovy
│                                   │   └── RemoveUserTest.groovy
│                                   ├── service
│                                   │   ├── ConfirmRegistrationTest.groovy
│                                   │   ├── RegisterUserTest.groovy
│                                   │   └── ValidateUserTest.groovy
│                                   └── webservice
│                                       ├── ConfirmRegistrationWebServiceIT.groovy
│                                       └── RegisterUserWebServiceIT.groovy
└── target
    ├── classes
    │   ├── application-dev.properties
    │   ├── application-prod.properties.example
    │   ├── application-test-int.properties
    │   ├── application-test.properties
    │   ├── application.properties
    │   ├── pt
    │   │   └── ulisboa
    │   │       └── tecnico
    │   │           └── socialsoftware
    │   │               └── humanaethica
    │   │                   ├── HumanaEthicaApplication.class
    │   │                   ├── activity
    │   │                   │   ├── ActivityController.class
    │   │                   │   ├── ActivityService.class
    │   │                   │   ├── domain
    │   │                   │   │   ├── Activity$State.class
    │   │                   │   │   └── Activity.class
    │   │                   │   ├── dto
    │   │                   │   │   └── ActivityDto.class
    │   │                   │   └── repository
    │   │                   │       └── ActivityRepository.class
    │   │                   ├── assessment
    │   │                   │   ├── AssessmentController.class
    │   │                   │   ├── AssessmentRepository.class
    │   │                   │   ├── AssessmentService.class
    │   │                   │   ├── domain
    │   │                   │   │   └── Assessment.class
    │   │                   │   └── dto
    │   │                   │       └── AssessmentDto.class
    │   │                   ├── auth
    │   │                   │   ├── AuthConfiguration.class
    │   │                   │   ├── AuthController.class
    │   │                   │   ├── AuthUserService.class
    │   │                   │   ├── JwtTokenFilter.class
    │   │                   │   ├── JwtTokenProvider.class
    │   │                   │   ├── domain
    │   │                   │   │   ├── AuthDemoUser.class
    │   │                   │   │   ├── AuthNormalUser.class
    │   │                   │   │   ├── AuthUser$Type.class
    │   │                   │   │   └── AuthUser.class
    │   │                   │   ├── dto
    │   │                   │   │   ├── AuthDto.class
    │   │                   │   │   ├── AuthPasswordDto.class
    │   │                   │   │   └── AuthUserDto.class
    │   │                   │   └── repository
    │   │                   │       └── AuthUserRepository.class
    │   │                   ├── config
    │   │                   │   ├── HEPermissionEvaluator.class
    │   │                   │   ├── SwaggerConfig.class
    │   │                   │   ├── WebConfiguration.class
    │   │                   │   └── WebSecurityConfig.class
    │   │                   ├── demo
    │   │                   │   ├── DemoService.class
    │   │                   │   └── DemoUtils.class
    │   │                   ├── enrollment
    │   │                   │   ├── EnrollmentController.class
    │   │                   │   ├── EnrollmentRepository.class
    │   │                   │   ├── EnrollmentService.class
    │   │                   │   ├── domain
    │   │                   │   │   └── Enrollment.class
    │   │                   │   └── dto
    │   │                   │       └── EnrollmentDto.class
    │   │                   ├── exceptions
    │   │                   │   ├── CustomExceptionHandler.class
    │   │                   │   ├── ErrorMessage.class
    │   │                   │   ├── HEException.class
    │   │                   │   ├── HEExceptionDto.class
    │   │                   │   ├── HEExceptionSubError.class
    │   │                   │   ├── Notification$Error.class
    │   │                   │   ├── Notification.class
    │   │                   │   └── NotificationResponse.class
    │   │                   ├── institution
    │   │                   │   ├── InstitutionController.class
    │   │                   │   ├── InstitutionService.class
    │   │                   │   ├── domain
    │   │                   │   │   ├── Institution.class
    │   │                   │   │   └── InstitutionDocument.class
    │   │                   │   ├── dto
    │   │                   │   │   ├── DocumentDto.class
    │   │                   │   │   ├── InstitutionDto.class
    │   │                   │   │   └── RegisterInstitutionDto.class
    │   │                   │   └── repository
    │   │                   │       ├── DocumentRepository.class
    │   │                   │       └── InstitutionRepository.class
    │   │                   ├── participation
    │   │                   │   ├── ParticipationController.class
    │   │                   │   ├── ParticipationRepository.class
    │   │                   │   ├── ParticipationService.class
    │   │                   │   ├── domain
    │   │                   │   │   └── Participation.class
    │   │                   │   └── dto
    │   │                   │       └── ParticipationDto.class
    │   │                   ├── report
    │   │                   │   ├── ReportController.class
    │   │                   │   ├── ReportRepository.class
    │   │                   │   ├── ReportService.class
    │   │                   │   ├── domain
    │   │                   │   │   └── Report.class
    │   │                   │   └── dto
    │   │                   │       └── ReportDto.class
    │   │                   ├── theme
    │   │                   │   ├── ThemeController.class
    │   │                   │   ├── ThemeService.class
    │   │                   │   ├── domain
    │   │                   │   │   ├── Theme$State.class
    │   │                   │   │   └── Theme.class
    │   │                   │   ├── dto
    │   │                   │   │   └── ThemeDto.class
    │   │                   │   └── repository
    │   │                   │       └── ThemeRepository.class
    │   │                   ├── user
    │   │                   │   ├── UserApplicationalService.class
    │   │                   │   ├── UserController.class
    │   │                   │   ├── UserService.class
    │   │                   │   ├── domain
    │   │                   │   │   ├── Admin.class
    │   │                   │   │   ├── Member.class
    │   │                   │   │   ├── User$Role.class
    │   │                   │   │   ├── User$State.class
    │   │                   │   │   ├── User$UserTypes.class
    │   │                   │   │   ├── User.class
    │   │                   │   │   ├── UserDocument.class
    │   │                   │   │   └── Volunteer.class
    │   │                   │   ├── dto
    │   │                   │   │   ├── RegisterUserDto.class
    │   │                   │   │   └── UserDto.class
    │   │                   │   └── repository
    │   │                   │       ├── UserDocumentRepository.class
    │   │                   │       └── UserRepository.class
    │   │                   └── utils
    │   │                       ├── DateHandler.class
    │   │                       ├── LinkHandler.class
    │   │                       └── Mailer.class
    │   └── termo_responsabildade.pdf
    ├── generated-sources
    │   └── annotations
    ├── generated-test-sources
    │   └── test-annotations
    ├── maven-status
    │   └── maven-compiler-plugin
    │       └── compile
    │           └── default-compile
    │               ├── createdFiles.lst
    │               └── inputFiles.lst
    └── test-classes

139 directories, 270 files