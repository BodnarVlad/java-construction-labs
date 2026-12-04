package app;

final class IssueService {
    private final Sprint sprint;
    private final TeamDirectory directory;
    private final ChatNotifier chat;

    IssueService(Sprint sprint, TeamDirectory directory, ChatNotifier chat) {
        this.sprint = sprint;
        this.directory = directory;
        this.chat = chat;
    }

    boolean propose(String key, int points, int current) {
        String assignee = directory.assignee(key);
        boolean accepted = sprint.canAdd(points, current);
        chat.send(assignee, key + (accepted ? " accepted" : " over capacity"));
        return accepted;
    }
}
