package ir.hamedrostamkhani.backend.notification.template;

import ir.hamedrostamkhani.backend.notification.domain.model.NotificationChannel;
import ir.hamedrostamkhani.backend.notification.domain.model.NotificationTemplateKey;
import ir.hamedrostamkhani.backend.notification.dto.NotificationTemplate;
import ir.hamedrostamkhani.backend.notification.exception.NotificationTemplateException;

import org.springframework.stereotype.Component;

@Component
public class ThymeleafNotificationTemplateResolver implements NotificationTemplateResolver {

    @Override
    public NotificationTemplate resolve(
            NotificationTemplateKey key,
            NotificationChannel channel,
            int version
    ) {
        if (channel != NotificationChannel.EMAIL) {
            throw new NotificationTemplateException(
                    "Unsupported template channel: " + channel
            );
        }

        return switch (key) {

            case REGISTRATION ->
                    new NotificationTemplate(
                            key,
                            channel,
                            1,
                            "Welcome to SCardRecall",
                            "notification/user/welcome",
                            "notification/user/welcome-text"
                    );

            case ADD_NEW_USER ->
                    new NotificationTemplate(
                            key,
                            channel,
                            1,
                            "Welcome to SCardRecall",
                            "notification/user/add-new-user",
                            "notification/user/add-new-user-text"
                    );

            case ADD_NEW_ADMIN ->
                    new NotificationTemplate(
                            key,
                            channel,
                            1,
                            "Welcome to SCardRecall",
                            "notification/user/add-new-admin",
                            "notification/user/add-new-admin-text"
                    );

            case PASSWORD_CHANGE ->
                    new NotificationTemplate(
                            key,
                            channel,
                            1,
                            "Your SCardRecall password has been changed",
                            "notification/user/password-change",
                            "notification/user/password-change-text"
                    );

            case FORGET_PASSWORD ->
                    new NotificationTemplate(
                            key,
                            channel,
                            1,
                            "Reset your SCardRecall password",
                            "notification/user/forget-password",
                            "notification/user/forget-password-text"
                    );

            case PASSWORD_RESET ->
                    new NotificationTemplate(
                            key,
                            channel,
                            1,
                            "Your SCardRecall password has been reset",
                            "notification/user/password-reset",
                            "notification/user/password-reset-text"
                    );

            case ACCOUNT_LOCKED ->
                    new NotificationTemplate(
                            key,
                            channel,
                            1,
                            "Your SCardRecall account has been locked",
                            "notification/user/account-locked",
                            "notification/user/account-locked-text"
                    );

            case USER_APPROVAL ->
                    new NotificationTemplate(
                            key,
                            channel,
                            1,
                            "Your SCardRecall user account has been approved",
                            "notification/user/user-approval",
                            "notification/user/user-approval-text"
                    );

            case ACCOUNT_DISABLED ->
                    new NotificationTemplate(
                            key,
                            channel,
                            1,
                            "Your SCardRecall account has been disabled",
                            "notification/user/user-disabled",
                            "notification/user/user-disabled-text"
                    );

            case ACCOUNT_ENABLED ->
                    new NotificationTemplate(
                            key,
                            channel,
                            1,
                            "Your SCardRecall account has been enabled",
                            "notification/user/user-enabled",
                            "notification/user/user-enabled-text"
                    );

            case USER_PROMOTION ->
                    new NotificationTemplate(
                            key,
                            channel,
                            1,
                            "Your SCardRecall account has been promoted to an Admin",
                            "notification/user/user-promotion",
                            "notification/user/user-promotion-text"
                    );

            case ADMIN_DEMOTION ->
                    new NotificationTemplate(
                            key,
                            channel,
                            1,
                            "Your SCardRecall account has been demoted to a User",
                            "notification/user/user-demotion",
                            "notification/user/user-demotion-text"
                    );
        };
    }
}