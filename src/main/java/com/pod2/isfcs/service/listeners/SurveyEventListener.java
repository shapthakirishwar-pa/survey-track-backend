package com.pod2.isfcs.service.listeners;


import com.pod2.isfcs.entity.User;
import com.pod2.isfcs.helper.enums.Department;
import com.pod2.isfcs.repository.UserRepository;
import com.pod2.isfcs.service.NotificationService;
import com.pod2.isfcs.service.events.SurveyPublishedEvent;
import com.pod2.isfcs.service.events.SurveyRejectedEvent;
import com.pod2.isfcs.service.events.SurveySubmittedEvent;
import com.pod2.isfcs.util.ServiceUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Component
@RequiredArgsConstructor
public class SurveyEventListener {
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSurveyPublished(SurveyPublishedEvent event) {
        List<User> users = userRepository.findAll().stream()
                .filter(user -> !user.getId().equals(event.creatorId()))
                .toList();
        notificationService.sendNotificationToAll(
                users,
                "NEW_SURVEY",
                "New survey: " + event.title()
        );
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSurveySubmitted(SurveySubmittedEvent event) {
        List<User> admins = userRepository.findByDepartment(Department.ADMINISTRATION);
        notificationService.sendNotificationToAll(
                admins,
                "APPROVAL_REQUIRED",
                "Survey '" + event.title() + "' submitted by " + event.creatorName()
        );
    }

    @Async
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onSurveyRejected(SurveyRejectedEvent event) {
        notificationService.sendNotification(
                ServiceUtil.getUser(event.creatorId(), userRepository),
                "SURVEY_REJECTED",
                "Rejected: " + event.title() + ". Reason: " + event.reason()
        );
    }
}
