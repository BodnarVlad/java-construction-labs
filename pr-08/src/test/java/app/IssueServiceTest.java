package app;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IssueServiceTest {
    @Mock TeamDirectory directory;
    @Mock ChatNotifier chat;

    @Test void notifiesAssignedMember() {
        when(directory.assignee("APP-8")).thenReturn("demo");
        var service = new IssueService(new Sprint(), directory, chat);
        assertTrue(service.propose("APP-8", 8, 22));
        verify(chat).send("demo", "APP-8 accepted");
    }
}
