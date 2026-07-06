package ru.yandex.practicum.gym;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class Timetable {

    private Map<DayOfWeek, List<TrainingSession>> sessionsByDay;
    private Map<DayOfWeek, Map<TimeOfDay, List<TrainingSession>>> sessionsByDayAndTime;

    public Timetable() {
        sessionsByDay = new HashMap<>();
        sessionsByDayAndTime = new HashMap<>();
    }

    public void addNewTrainingSession(TrainingSession trainingSession) {
        DayOfWeek day = trainingSession.getDayOfWeek();
        TimeOfDay time = trainingSession.getTimeOfDay();

        sessionsByDayAndTime.putIfAbsent(day, new TreeMap<>());
        Map<TimeOfDay, List<TrainingSession>> timeMap = sessionsByDayAndTime.get(day);
        timeMap.putIfAbsent(time, new ArrayList<>());
        timeMap.get(time).add(trainingSession);

        sessionsByDay.putIfAbsent(day, new ArrayList<>());
        List<TrainingSession> daySessions = sessionsByDay.get(day);

        int insertPosition = findInsertPosition(daySessions, trainingSession);
        daySessions.add(insertPosition, trainingSession);
    }

    private int findInsertPosition(List<TrainingSession> sessions, TrainingSession newSession) {
        int left = 0;
        int right = sessions.size();

        while (left < right) {
            int mid = left + (right - left) / 2;
            TrainingSession current = sessions.get(mid);

            int cmp = current.getTimeOfDay().compareTo(newSession.getTimeOfDay());
            if (cmp < 0) {
                left = mid + 1;
            } else {
                right = mid;
            }
        }

        return left;
    }

    public List<TrainingSession> getTrainingSessionsForDay(DayOfWeek dayOfWeek) {
        List<TrainingSession> sessions = sessionsByDay.get(dayOfWeek);
        if (sessions == null) {
            return new ArrayList<>();
        }
        return sessions;
    }

    List<TrainingSession> getTrainingSessionsForDayAndTime(DayOfWeek dayOfWeek, TimeOfDay timeOfDay) {
        Map<TimeOfDay, List<TrainingSession>> timeMap = sessionsByDayAndTime.get(dayOfWeek);
        if (timeMap == null) {
            return new ArrayList<>();
        }

        List<TrainingSession> sessions = timeMap.get(timeOfDay);
        if (sessions == null) {
            return new ArrayList<>();
        }
        return sessions;
    }

    public List<CounterOfTrainings> getCountByCoaches() {
        HashMap<Coach, Integer> coachCounts = new HashMap<>();

            for (List<TrainingSession> sessions : sessionsByDay.values()) {
                for (TrainingSession session : sessions) {
                    coachCounts.merge(session.getCoach(), 1, Integer::sum);
            }
        }

        List<CounterOfTrainings> result = new ArrayList<>();
        for (Map.Entry<Coach, Integer> entry : coachCounts.entrySet()) {
            result.add(new CounterOfTrainings(entry.getKey(), entry.getValue()));
        }

        result.sort((a, b) -> b.getCount() - a.getCount());
        return result;
    }
}