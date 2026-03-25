describe('Shift', () => {
  beforeEach(() => {
    cy.deleteAllButArs();
    cy.createDemoEntities();
    cy.createDatabaseInfoForShifts();
  });

  afterEach(() => {
    cy.deleteAllButArs();
  });

  it('create shift', () => {
    const LOCATION = 'A valid location with at least twenty characters';
    const PARTICIPANTS_LIMIT = '3';

    cy.intercept('POST', '/activities/1/shift').as('createShift');
    cy.intercept('GET', '/users/*/getInstitution').as('getInstitution');
    cy.intercept('GET', '/activities/1/shifts').as('getShifts');

    // member login
    cy.demoMemberLogin();

    // navigate to activities
    cy.get('[data-cy="institution"]').click();
    cy.get('[data-cy="activities"]').click();
    cy.wait('@getInstitution');

    // click manage shifts for first activity
    cy.get('[data-cy="memberActivitiesTable"] tbody tr')
      .should('have.length', 1)
      .eq(0)
      .find('[data-cy="manageShifts"]').click();
    cy.wait('@getShifts');

    // click new shift
    cy.get('[data-cy="newShift"]').click();

    // fill location
    cy.get('[data-cy="locationInput"]').type(LOCATION);
    // fill participants limit
    cy.get('[data-cy="participantsLimitInput"]').type(PARTICIPANTS_LIMIT);

    // select start time (click first day in calendar)
    cy.get('#startTimeInput-input').click();
    cy.get('#startTimeInput-wrapper.date-time-picker')
      .find('.datepicker-day-text')
      .eq(0)
      .click({ force: true });

    // select end time (click second day in calendar)
    cy.get('#endTimeInput-input').click();
    cy.get('#endTimeInput-wrapper.date-time-picker')
      .find('.datepicker-day-text')
      .eq(1)
      .click({ force: true });

    // save
    cy.get('[data-cy="saveShift"]').click();
    cy.wait('@createShift');

    // verify shift appears in table with 4 columns
    cy.get('[data-cy="activityShiftsTable"] tbody tr')
      .should('have.length', 1)
      .eq(0)
      .children()
      .should('have.length', 4);

    // verify location (column 0)
    cy.get('[data-cy="activityShiftsTable"] tbody tr')
      .eq(0).children().eq(0).should('contain', LOCATION);

    // verify participants limit (column 3)
    cy.get('[data-cy="activityShiftsTable"] tbody tr')
      .eq(0).children().eq(3).should('contain', PARTICIPANTS_LIMIT);

    cy.logout();
  });

  it('location validation disables save button', () => {
    const SHORT_LOCATION = 'Short location 1234'; // 19 chars — below minimum
    const VALID_LOCATION = 'Short location 12345'; // 20 chars — exactly minimum
    const PARTICIPANTS_LIMIT = '3';

    cy.intercept('GET', '/users/*/getInstitution').as('getInstitution');
    cy.intercept('GET', '/activities/1/shifts').as('getShifts');

    // member login and navigate
    cy.demoMemberLogin();
    cy.get('[data-cy="institution"]').click();
    cy.get('[data-cy="activities"]').click();
    cy.wait('@getInstitution');
    cy.get('[data-cy="memberActivitiesTable"] tbody tr')
      .eq(0)
      .find('[data-cy="manageShifts"]').click();
    cy.wait('@getShifts');

    // open new shift dialog
    cy.get('[data-cy="newShift"]').click();

    // fill all fields except location with valid values
    cy.get('[data-cy="participantsLimitInput"]').type(PARTICIPANTS_LIMIT);
    cy.get('#startTimeInput-input').click();
    cy.get('#startTimeInput-wrapper.date-time-picker')
      .find('.datepicker-day-text')
      .eq(0)
      .click({ force: true });
    cy.get('#endTimeInput-input').click();
    cy.get('#endTimeInput-wrapper.date-time-picker')
      .find('.datepicker-day-text')
      .eq(1)
      .click({ force: true });

    // type short location (19 chars) — save button should be disabled
    cy.get('[data-cy="locationInput"]').type(SHORT_LOCATION);
    cy.get('[data-cy="saveShift"]').should('be.disabled');

    // clear and type valid location (20 chars) — save button should be enabled
    cy.get('[data-cy="locationInput"]').clear().type(VALID_LOCATION);
    cy.get('[data-cy="saveShift"]').should('not.be.disabled');

    cy.logout();
  });

  it('error when start time is after end time', () => {
    const LOCATION = 'A valid location with at least twenty characters';
    const PARTICIPANTS_LIMIT = '3';

    cy.intercept('POST', '/activities/1/shift').as('createShift');
    cy.intercept('GET', '/users/*/getInstitution').as('getInstitution');
    cy.intercept('GET', '/activities/1/shifts').as('getShifts');

    // member login and navigate
    cy.demoMemberLogin();
    cy.get('[data-cy="institution"]').click();
    cy.get('[data-cy="activities"]').click();
    cy.wait('@getInstitution');
    cy.get('[data-cy="memberActivitiesTable"] tbody tr')
      .eq(0)
      .find('[data-cy="manageShifts"]').click();
    cy.wait('@getShifts');

    // open new shift dialog
    cy.get('[data-cy="newShift"]').click();

    // fill valid fields
    cy.get('[data-cy="locationInput"]').type(LOCATION);
    cy.get('[data-cy="participantsLimitInput"]').type(PARTICIPANTS_LIMIT);

    // select start time with LATER date (.eq(5) — ~6th day in calendar)
    cy.get('#startTimeInput-input').click();
    cy.get('#startTimeInput-wrapper.date-time-picker')
      .find('.datepicker-day-text')
      .eq(5)
      .click({ force: true });

    // select end time with EARLIER date (.eq(0) — ~1st day in calendar)
    cy.get('#endTimeInput-input').click();
    cy.get('#endTimeInput-wrapper.date-time-picker')
      .find('.datepicker-day-text')
      .eq(0)
      .click({ force: true });

    // save - should fail
    cy.get('[data-cy="saveShift"]').click();

    // verify error alert appears (ErrorMessage.vue renders v-alert in v-dialog)
    cy.get('.v-alert').should('be.visible');

    cy.logout();
  });

  it('error when shift dates outside activity period', () => {
    const LOCATION = 'A valid location with at least twenty characters';
    const PARTICIPANTS_LIMIT = '3';

    // create past activity A2 (dayBeforeYesterday → yesterday)
    cy.createDatabaseInfoForShiftsPastActivity();

    cy.intercept('POST', '/activities/2/shift').as('createShift');
    cy.intercept('GET', '/users/*/getInstitution').as('getInstitution');
    cy.intercept('GET', '/activities/2/shifts').as('getShifts');

    // member login and navigate
    cy.demoMemberLogin();
    cy.get('[data-cy="institution"]').click();
    cy.get('[data-cy="activities"]').click();
    cy.wait('@getInstitution');

    // click manage shifts for second activity (A2 — past activity)
    cy.get('[data-cy="memberActivitiesTable"] tbody tr')
      .should('have.length', 2)
      .eq(1)
      .find('[data-cy="manageShifts"]').click();
    cy.wait('@getShifts');

    // open new shift dialog
    cy.get('[data-cy="newShift"]').click();

    // fill valid fields
    cy.get('[data-cy="locationInput"]').type(LOCATION);
    cy.get('[data-cy="participantsLimitInput"]').type(PARTICIPANTS_LIMIT);

    // select start time (pick a day in the calendar — current month, outside past activity period)
    cy.get('#startTimeInput-input').click();
    cy.get('#startTimeInput-wrapper.date-time-picker')
      .find('.datepicker-day-text')
      .eq(0)
      .click({ force: true });

    // select end time (pick next day in the calendar)
    cy.get('#endTimeInput-input').click();
    cy.get('#endTimeInput-wrapper.date-time-picker')
      .find('.datepicker-day-text')
      .eq(1)
      .click({ force: true });

    // save - should fail because dates are outside activity period
    cy.get('[data-cy="saveShift"]').click();

    // verify error alert appears
    cy.get('.v-alert').should('be.visible');

    cy.logout();
  });

  it('error when total shift participants exceeds activity limit', () => {
    const LOCATION = 'A valid location with at least twenty characters';
    const PARTICIPANTS_LIMIT = '2'; // total would be 2 + 2 = 4 > activity limit of 3

    // create Activity 2 with limit=3 and existing shift with limit=2
    cy.createDatabaseInfoForShiftsExceedLimit();

    cy.intercept('POST', '/activities/2/shift').as('createShift');
    cy.intercept('GET', '/users/*/getInstitution').as('getInstitution');
    cy.intercept('GET', '/activities/2/shifts').as('getShifts');

    // member login and navigate
    cy.demoMemberLogin();
    cy.get('[data-cy="institution"]').click();
    cy.get('[data-cy="activities"]').click();
    cy.wait('@getInstitution');

    // now there are 2 activities: A1 (row 0, limit=5), A2 (row 1, limit=3)
    // click manage shifts for A2
    cy.get('[data-cy="memberActivitiesTable"] tbody tr')
      .should('have.length', 2)
      .eq(1)
      .find('[data-cy="manageShifts"]').click();
    cy.wait('@getShifts');

    // verify the pre-existing shift is in the table
    cy.get('[data-cy="activityShiftsTable"] tbody tr')
      .should('have.length', 1);

    // open new shift dialog
    cy.get('[data-cy="newShift"]').click();

    // fill fields
    cy.get('[data-cy="locationInput"]').type(LOCATION);
    cy.get('[data-cy="participantsLimitInput"]').type(PARTICIPANTS_LIMIT);
    cy.get('#startTimeInput-input').click();
    cy.get('#startTimeInput-wrapper.date-time-picker')
      .find('.datepicker-day-text')
      .eq(0)
      .click({ force: true });
    cy.get('#endTimeInput-input').click();
    cy.get('#endTimeInput-wrapper.date-time-picker')
      .find('.datepicker-day-text')
      .eq(1)
      .click({ force: true });

    // save - should fail (total 2+2=4 > activity limit 3)
    cy.get('[data-cy="saveShift"]').click();

    // verify error alert appears
    cy.get('.v-alert').should('be.visible');

    cy.logout();
  });

  it('new shift button disabled if activity not approved', () => {
    // update Activity 1 to SUSPENDED (beforeEach already created it as APPROVED)
    cy.createDatabaseInfoForShiftsSuspended();

    cy.intercept('GET', '/users/*/getInstitution').as('getInstitution');
    cy.intercept('GET', '/activities/1/shifts').as('getShifts');

    // member login and navigate
    cy.demoMemberLogin();
    cy.get('[data-cy="institution"]').click();
    cy.get('[data-cy="activities"]').click();
    cy.wait('@getInstitution');

    // click manage shifts for the suspended activity
    cy.get('[data-cy="memberActivitiesTable"] tbody tr')
      .eq(0)
      .find('[data-cy="manageShifts"]').click();
    cy.wait('@getShifts');

    // verify new shift button is disabled
    cy.get('[data-cy="newShift"]').should('be.disabled');

    cy.logout();
  });
});
