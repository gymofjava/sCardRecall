package ir.hamedrostamkhani.backend.notification.preference;

public interface NotificationSettingsProvider {

    int getMaxAttempts();

    // todo: think about this
//    Duration getInitialRetryDelay();

    // todo: think about this
//    Duration getMaxRetryDelay();

    int getBatchSize();
}