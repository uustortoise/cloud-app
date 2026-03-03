package com.hotel.analysis.core.calculation;

import com.hotel.model.user.GroupEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class PersonCalculationAge extends BasePersonCalculation {

    PersonCalculationAge(int age, float roomSize) {
        super(age, roomSize);
    }

    @Override
    public int getIToilet(int toiletCount, int sleepToiletCount) {
        int score;
        if (toiletCount > 15) {
            score = 5;
        } else if (toiletCount <= 1) {
            score = linear(toiletCount, 0, 1, 0, 25);
            ;
        } else if (toiletCount >= 3 && toiletCount <= 12) {
            score = linear(toiletCount, 3, 12, 51, 100);
        } else if (toiletCount == 2) {
            score = 26;
        } else {
            score = linear(toiletCount, 13, 15, 50, 26);
        }
        return clamp(score);
    }

    @Override
    public int getISleep(int sleepTime, int sleepQuality) {
        int sleepTimeScore;
        // ≥12 小时：0 分
        if (sleepTime >= 720) {
            sleepTimeScore = 0;
        }
        // 0 ~ 5 小时 -> 0 ~ 25
        else if (sleepTime <= 300) {
            sleepTimeScore = linear(sleepTime, 0, 300, 0, 25);
        }
        // 5 ~ 6 小时 -> 25 ~ 26
        else if (sleepTime <= 360) {
            sleepTimeScore = linear(sleepTime, 300, 360, 25, 26);
        }
        // 6 ~ 6.5 小时 -> 26 ~ 40
        else if (sleepTime <= 390) {
            sleepTimeScore = linear(sleepTime, 360, 390, 26, 40);
        }
        // 6.5 ~ 7 小时 -> 40 ~ 54
        else if (sleepTime <= 420) {
            sleepTimeScore = linear(sleepTime, 390, 420, 40, 54);
        }
        // 7 ~ 8 小时 -> 54 ~ 100
        else if (sleepTime <= 480) {
            sleepTimeScore = linear(sleepTime, 420, 480, 54, 100);
        }
        // 8 ~ 9 小时 -> 100 ~ 51
        else if (sleepTime <= 540) {
            sleepTimeScore = linear(sleepTime, 480, 540, 100, 51);
        }
        // 9 ~ 12 小时 -> 51 ~ 0
        else {
            sleepTimeScore = linear(sleepTime, 540, 720, 51, 0);
        }
        int finalScore = (sleepTimeScore + sleepQuality) / 2;
        return clamp(finalScore);
    }

    @Override
    public int getVisionScore(int goOutCount, float sleepHour, int motionIndex, int lightIndex) {
        int score = motionIndex + lightIndex;
        if (goOutCount == 1 || goOutCount > 3) {
            score += 2;
        } else if (goOutCount >= 2) {
            score += 3;
        } else {
            score += 1;
        }
        if (sleepHour >= 7 && sleepHour <= 8) {
            score += 3;
        } else if (sleepHour >= 4 && sleepHour <= 6) {
            score += 2;
        } else {
            score += 1;
        }
        return score;
    }

    @Override
    public int getActiveScore(int goOutCount, int motionIndex, float homeTime) {
        int socre = motionIndex;
        if (homeTime < 1420) {
            socre += 3;
        } else if (homeTime >= 1420 && homeTime <= 1430) {
            socre += 2;
        } else {
            socre += 1;
        }
        if (goOutCount == 1 || goOutCount > 3) {
            socre += 2;
        } else if (goOutCount >= 2 && goOutCount <= 3) {
            socre += 3;
        } else {
            socre += 1;
        }
        return socre;
    }

    @Override
    public int getHearingScore(List<GroupEvent> goOutEvents, int hearingScore, float sleepHour) {
        if (goOutEvents.size() == 1 || goOutEvents.size() > 3) {
            hearingScore += 2;
        } else if (goOutEvents.size() >= 2 && goOutEvents.size() <= 3) {
            hearingScore += 3;
        } else {
            hearingScore += 1;
        }

        if (sleepHour >= 7 && sleepHour <= 8) {
            hearingScore += 3;
        } else if (sleepHour >= 4 && sleepHour <= 6) {
            hearingScore += 2;
        } else {
            hearingScore += 1;
        }
        return hearingScore;
    }

    @Override
    public int getCognitionScore(int goOutCount, int toiletCount, int kitchenMaxDuration, float sleepHour) {
        int cognitionScore = 0;
        if (kitchenMaxDuration < 90) {
            cognitionScore += 3;
        } else if (kitchenMaxDuration <= 120) {
            cognitionScore += 2;
        } else {
            cognitionScore += 1;
        }
        if (toiletCount >= 3 && toiletCount <= 13) {
            cognitionScore += 3;
        } else if (toiletCount == 2 || (toiletCount >= 14 && toiletCount <= 15)) {
            cognitionScore += 2;
        } else {
            cognitionScore += 1;
        }
        if (goOutCount == 1 || goOutCount > 3) {
            cognitionScore += 2;
        } else if (goOutCount >= 2 && goOutCount <= 3) {
            cognitionScore += 3;
        } else {
            cognitionScore += 1;
        }
        if (sleepHour >= 7 && sleepHour <= 8) {
            cognitionScore += 3;
        } else if (sleepHour >= 4 && sleepHour <= 6) {
            cognitionScore += 2;
        } else {
            cognitionScore += 1;
        }
        return cognitionScore;
    }

    @Override
    public int getPsychologyScore(int goOutCount, float sleepHour, int motionIndex) {
        int socre = motionIndex;
        if (goOutCount == 1 || goOutCount > 3) {
            socre += 2;
        } else if (goOutCount >= 2 && goOutCount <= 3) {
            socre += 3;
        } else {
            socre += 1;
        }
        if (sleepHour >= 7 && sleepHour <= 8) {
            socre += 3;
        } else if (sleepHour >= 4 && sleepHour <= 6) {
            socre += 2;
        } else {
            socre += 1;
        }
        return socre;
    }

    @Override
    public int getNutritionScore(int toiletLongDurationCount, float sleepHour, int toiletCount) {
        int socre = 0;
        if (toiletLongDurationCount >= 2) {
            socre += 3;
        } else if (toiletLongDurationCount == 1) {
            socre += 2;
        } else {
            socre += 1;
        }
        if (toiletCount >= 3 && toiletCount <= 13) {
            socre += 3;
        } else if (toiletCount == 2 || (toiletCount >= 14 && toiletCount <= 15)) {
            socre += 2;
        } else {
            socre += 1;
        }
        if (sleepHour >= 7 && sleepHour <= 8) {
            socre += 3;
        } else if (sleepHour >= 4 && sleepHour <= 6) {
            socre += 2;
        } else {
            socre += 1;
        }
        return socre;
    }

}
