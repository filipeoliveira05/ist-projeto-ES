package pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.activity.domain.Activity;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.enrollment.domain.Enrollment;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.SHIFT_ACTIVITY_NOT_APPROVED;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.SHIFT_END_TIME_INVALID;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.SHIFT_LOCATION_INVALID;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.SHIFT_PARTICIPANTS_LIMIT_INVALID;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.SHIFT_START_TIME_AFTER_END_TIME;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.SHIFT_START_TIME_INVALID;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.SHIFT_TIMES_OUTSIDE_ACTIVITY_PERIOD;
import static pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.ErrorMessage.SHIFT_TOTAL_PARTICIPANTS_LIMIT_EXCEEDED;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.exceptions.HEException;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.participation.domain.Participation;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.shift.dto.ShiftDto;
import pt.ulisboa.tecnico.socialsoftware.humanaethica.utils.DateHandler;

@Entity
@Table(name = "shifts")
public class Shift {
    private static final int MIN_STRING_SIZE = 20;
    private static final int MAX_STRING_SIZE = 200;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "activity_id")
    private Activity activity;

    @Column(name = "participants_limit")
    private Integer participantsLimit;

    @Column(name = "start_time")
    private LocalDateTime startTime;

    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Column(name = "location")
    private String location;

    @ManyToMany(mappedBy = "shifts")
    private List<Enrollment> enrollments = new ArrayList<>();

    @OneToMany(mappedBy = "shift")
    private List<Participation> participations = new ArrayList<>();

    public Shift() {
    }

    public Shift(Activity activity, ShiftDto shiftDto) {
        setActivity(activity);
        setLocation(shiftDto.getLocation());
        setParticipantsLimit(shiftDto.getParticipantsLimit());
        setStartTime(DateHandler.toLocalDateTime(shiftDto.getStartTime()));
        setEndTime(DateHandler.toLocalDateTime(shiftDto.getEndTime()));

        verifyInvariants();
    }

    public Integer getId() {
        return id;
    }

    public Activity getActivity() {
        return activity;
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
        activity.addShift(this);
    }

    public Integer getParticipantsLimit() {
        return participantsLimit;
    }

    public void setParticipantsLimit(Integer participantsLimit) {
        this.participantsLimit = participantsLimit;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public List<Enrollment> getEnrollments() {
        return enrollments;
    }

    public void addEnrollment(Enrollment enrollment) {
        this.enrollments.add(enrollment);
    }

    public void removeEnrollment(Enrollment enrollment) {
        this.enrollments.remove(enrollment);
    }

    public List<Participation> getParticipations() {
        return participations;
    }

    public void addParticipation(Participation p) {
        this.participations.add(p);
    }

    public void removeParticipation(Participation p) {
        this.participations.remove(p);
    }

    public int getNumberOfParticipants() {
        return this.participations.size();
    }

    private void verifyInvariants() {
        activityIsApproved();
        locationIsValid();
        startTimeIsRequired();
        endTimeIsRequired();
        startTimeBeforeEndTime();
        shiftTimesWithinActivityPeriod();
        participantsLimitIsRequired();
        participantsLimitIsPositive();
        totalParticipantsLimitWithinActivityLimit();
    }

    private void locationIsValid() {
        if (this.location == null || this.location.trim().length() < MIN_STRING_SIZE || this.location.trim().length() > MAX_STRING_SIZE) {
            throw new HEException(SHIFT_LOCATION_INVALID);
        }
    }

    private void startTimeIsRequired() {
        if (this.startTime == null) {
            throw new HEException(SHIFT_START_TIME_INVALID);
        }
    }

    private void endTimeIsRequired() {
        if (this.endTime == null) {
            throw new HEException(SHIFT_END_TIME_INVALID);
        }
    }

    private void startTimeBeforeEndTime() {
        if (!this.startTime.isBefore(this.endTime)) {
            throw new HEException(SHIFT_START_TIME_AFTER_END_TIME);
        }
    }

    private void shiftTimesWithinActivityPeriod() {
        if (this.startTime.isBefore(this.activity.getStartingDate()) || this.endTime.isAfter(this.activity.getEndingDate())) {
            throw new HEException(SHIFT_TIMES_OUTSIDE_ACTIVITY_PERIOD);
        }
    }

    private void participantsLimitIsRequired() {
        if (this.participantsLimit == null) {
            throw new HEException(SHIFT_PARTICIPANTS_LIMIT_INVALID);
        }
    }

    private void participantsLimitIsPositive() {
        if (this.participantsLimit <= 0) {
            throw new HEException(SHIFT_PARTICIPANTS_LIMIT_INVALID);
        }
    }

    private void activityIsApproved() {
        if (this.activity.getState() != Activity.State.APPROVED) {
            throw new HEException(SHIFT_ACTIVITY_NOT_APPROVED);
        }
    }

    private void totalParticipantsLimitWithinActivityLimit() {
        int totalLimit = this.activity.getShifts().stream()
                .filter(shift -> shift != this)
                .mapToInt(Shift::getParticipantsLimit)
                .sum() + this.participantsLimit;
        if (totalLimit > this.activity.getParticipantsNumberLimit()) {
            throw new HEException(SHIFT_TOTAL_PARTICIPANTS_LIMIT_EXCEEDED);
        }
    }
}
