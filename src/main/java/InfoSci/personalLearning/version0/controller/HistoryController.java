package InfoSci.personalLearning.version0.controller;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import InfoSci.personalLearning.version0.dao.StudyGoalDao;
import InfoSci.personalLearning.version0.dao.StudySessionDao;
import InfoSci.personalLearning.version0.dto.StudySessionHistoryItem;
import InfoSci.personalLearning.version0.entity.StudyGoal;
import InfoSci.personalLearning.version0.entity.StudySession;
import InfoSci.personalLearning.version0.entity.User;

@Controller
public class HistoryController {

    private final StudyGoalDao studyGoalDao = new StudyGoalDao();
    private final StudySessionDao studySessionDao = new StudySessionDao();

    private static final DateTimeFormatter HISTORY_DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy/MM/dd HH:mm");
    private static final int MAX_RECENT_SESSIONS = 20;

    /** 学習履歴画面 */
    @GetMapping("/history")
    public String showHistory(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime weekStart = now.toLocalDate()
                .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                .atStartOfDay();
        LocalDateTime monthStart = now.toLocalDate()
                .withDayOfMonth(1).atStartOfDay();
        LocalDateTime lastMonthStart = monthStart.minusMonths(1);

        List<StudyGoal> goals = studyGoalDao.findByUser(user);
        if (goals == null) {
            goals = Collections.emptyList();
        }

        List<StudySession> sessions = studySessionDao.getSessionsByUser(user.getUserId());
        if (sessions == null) {
            sessions = Collections.emptyList();
        }

        long weekMinutes = minutesInPeriod(sessions, weekStart, now, now);
        long monthMinutes = minutesInPeriod(sessions, monthStart, now, now);
        long lastMonthMinutes = minutesInPeriod(sessions, lastMonthStart, monthStart, now);

        Map<Integer, Long> actualMinutesByGoal = new HashMap<Integer, Long>();
        List<StudySessionHistoryItem> recentSessions = new ArrayList<StudySessionHistoryItem>();

        for (StudySession studySession : sessions) {
            if (studySession == null || studySession.getStartTime() == null) {
                continue;
            }

            long durationMinutes = sessionDurationMinutes(studySession, now);
            StudyGoal goal = studySession.getGoal();
            if (goal != null) {
                Integer goalId = Integer.valueOf(goal.getGoalId());
                Long existing = actualMinutesByGoal.get(goalId);
                actualMinutesByGoal.put(goalId,
                        Long.valueOf((existing == null ? 0L : existing.longValue()) + durationMinutes));
            }

            if (recentSessions.size() < MAX_RECENT_SESSIONS) {
                String goalName = goal == null ? "目標未設定" : goal.getGoalName();
                String roomName = studySession.getRoom() == null
                        ? "部屋情報なし" : studySession.getRoom().getRoomName();
                String status = studySession.getEndTime() == null ? "学習中" : "完了";
                recentSessions.add(new StudySessionHistoryItem(
                        studySession.getStartTime().format(HISTORY_DATE_FORMAT),
                        goalName,
                        roomName,
                        formatDuration(durationMinutes),
                        status));
            }
        }

        Map<Integer, String> goalStudyTimeMap = new HashMap<Integer, String>();
        Map<Integer, Integer> goalProgressMap = new HashMap<Integer, Integer>();
        for (StudyGoal goal : goals) {
            long actual = actualMinutesByGoal.containsKey(Integer.valueOf(goal.getGoalId()))
                    ? actualMinutesByGoal.get(Integer.valueOf(goal.getGoalId())).longValue() : 0L;
            goalStudyTimeMap.put(Integer.valueOf(goal.getGoalId()), formatDuration(actual));

            int planned = goal.getStudyMinutes();
            int progress = planned <= 0 ? 0 : (int) Math.min(100L,
                    Math.round(actual * 100.0 / planned));
            goalProgressMap.put(Integer.valueOf(goal.getGoalId()), Integer.valueOf(progress));
        }

        model.addAttribute("activePage", "history");
        model.addAttribute("weekStudyTime", formatDuration(weekMinutes));
        model.addAttribute("monthStudyTime", formatDuration(monthMinutes));
        model.addAttribute("lastMonthStudyTime", formatDuration(lastMonthMinutes));
        model.addAttribute("goalList", goals);
        model.addAttribute("goalStudyTimeMap", goalStudyTimeMap);
        model.addAttribute("goalProgressMap", goalProgressMap);
        model.addAttribute("sessionHistory", recentSessions);
        return "history";
    }

    /** 学習目標の追加 */
    @PostMapping("/addGoal")
    public String addGoal(
            @RequestParam("goalName") String goalName,
            @RequestParam("studyDuration") int studyDuration,
            @RequestParam("studyDurationUnit") String studyDurationUnit,
            @RequestParam(value = "targetDate", required = false) String targetDateText,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        String cleanedName = goalName == null ? "" : goalName.trim();
        int multiplier;
        if ("minutes".equals(studyDurationUnit)) {
            multiplier = 1;
        } else if ("hours".equals(studyDurationUnit)) {
            multiplier = 60;
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "予定学習時間の単位を選択してください。");
            return "redirect:/history";
        }

        long studyMinutesLong = (long) studyDuration * multiplier;
        if (cleanedName.isEmpty() || cleanedName.length() > 255
                || studyDuration < 1 || studyMinutesLong > 1000000L) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "目標名と予定学習時間を正しく入力してください。予定学習時間は最大1,000,000分です。");
            return "redirect:/history";
        }

        LocalDate targetDate = null;
        if (targetDateText != null && !targetDateText.trim().isEmpty()) {
            try {
                targetDate = LocalDate.parse(targetDateText.trim());
            } catch (DateTimeParseException e) {
                redirectAttributes.addFlashAttribute(
                        "errorMessage", "目標期限の日付を正しく入力してください。");
                return "redirect:/history";
            }
        }

        StudyGoal goal = new StudyGoal(cleanedName, (int) studyMinutesLong, targetDate, user);
        if (studyGoalDao.save(goal)) {
            redirectAttributes.addFlashAttribute("successMessage", "学習目標を追加しました。");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "目標を保存できませんでした。時間をおいてもう一度お試しください。");
        }
        return "redirect:/history";
    }

    /** 学習目標の削除（本人の目標のみ） */
    @PostMapping("/deleteGoal")
    public String deleteGoal(
            @RequestParam("goalId") int goalId,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        User user = (User) session.getAttribute("user");
        if (user == null) {
            return "redirect:/login";
        }

        // Do not detach/delete a goal that historical sessions still reference.
        // This protects the history records and avoids foreign-key errors.
        if (!studyGoalDao.belongsToUser(goalId, user.getUserId())) {
            redirectAttributes.addFlashAttribute("errorMessage", "目標が見つからないか、削除する権限がありません。");
            return "redirect:/history";
        }

        List<StudySession> goalSessions = studySessionDao.getSessionsByGoal(goalId);
        if (goalSessions != null && !goalSessions.isEmpty()) {
            redirectAttributes.addFlashAttribute(
                    "errorMessage", "この目標には学習記録があるため削除できません。履歴を保護するため、目標はそのまま残してください。");
            return "redirect:/history";
        }

        boolean deleted = studyGoalDao.deleteGoal(goalId, user.getUserId());
        if (deleted) {
            redirectAttributes.addFlashAttribute("successMessage", "学習目標を削除しました。");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "目標を削除できませんでした。");
        }
        return "redirect:/history";
    }

    /** 指定期間と学習セッションが重なる時間を分単位で合計する */
    private long minutesInPeriod(
            List<StudySession> sessions,
            LocalDateTime from,
            LocalDateTime to,
            LocalDateTime now) {

        long total = 0L;
        for (StudySession studySession : sessions) {
            if (studySession == null || studySession.getStartTime() == null) {
                continue;
            }

            LocalDateTime start = studySession.getStartTime();
            LocalDateTime end = studySession.getEndTime() == null
                    ? now : studySession.getEndTime();
            LocalDateTime overlapStart = start.isAfter(from) ? start : from;
            LocalDateTime overlapEnd = end.isBefore(to) ? end : to;

            if (overlapEnd.isAfter(overlapStart)) {
                total += Duration.between(overlapStart, overlapEnd).toMinutes();
            }
        }
        return total;
    }

    private long sessionDurationMinutes(StudySession studySession, LocalDateTime now) {
        LocalDateTime start = studySession.getStartTime();
        LocalDateTime end = studySession.getEndTime() == null ? now : studySession.getEndTime();
        if (end.isBefore(start)) {
            return 0L;
        }
        return Math.max(0L, Duration.between(start, end).toMinutes());
    }

    private String formatDuration(long totalMinutes) {
        long safeMinutes = Math.max(0L, totalMinutes);
        long hours = safeMinutes / 60L;
        long minutes = safeMinutes % 60L;
        if (hours > 0L) {
            return hours + "時間" + minutes + "分";
        }
        return minutes + "分";
    }
}
