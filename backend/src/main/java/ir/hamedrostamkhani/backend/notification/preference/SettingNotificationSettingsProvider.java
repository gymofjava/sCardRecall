package ir.hamedrostamkhani.backend.notification.preference;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SettingNotificationSettingsProvider implements NotificationSettingsProvider {

    // todo: this is where you connect notification to SettingDefinition
//    private final SettingService settingService;

    @Override
    public int getMaxAttempts() {
//        return settingService.getInt(
//                "notification.retry.max-attempts"
//        );
        return 5;
    }

    @Override
    public int getBatchSize() {
//        return settingService
//                .getInteger(
//                        "notification.retry.batch-size"
//                );
        return 50;
    }
}