package com.hotel.analysis.core.calculation;

import com.hotel.model.user.GroupEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class PersonCalculationAge71 extends BasePersonCalculation {

    PersonCalculationAge71(int age, float roomSize) {
        super(age, roomSize);
    }

    @Override
    public int getIToilet(int toiletCount, int sleepToiletCount) {
        int score;
        if (toiletCount > 17) {
            score = 5;
        } else if (toiletCount <= 2) {
            score = linear(toiletCount, 0, 2, 0, 25);
            ;
        } else if (toiletCount >= 4 && toiletCount <= 14) {
            score = linear(toiletCount, 4, 14, 51, 100);
        } else if (toiletCount == 3) {
            score = 26;
        } else {
            score = linear(toiletCount, 15, 17, 50, 26);
        }
        return clamp(score);
    }

    public int getISleep(int sleepTime, int sleepQuality) {
        int sleepTimeScore;
        // >12 小时：直接 0
        if (sleepTime >= 720) {
            sleepTimeScore = 0;
        }
        // 0 ~ 4 小时 -> 0 ~ 25
        else if (sleepTime <= 240) {
            sleepTimeScore = linear(sleepTime, 0, 240, 0, 25);
        }
        // 4 ~ 5 小时 -> 25 ~ 26
        else if (sleepTime <= 300) {
            sleepTimeScore = linear(sleepTime, 240, 300, 25, 26);
        }
        // 5 ~ 5.5 小时 -> 26 ~ 40
        else if (sleepTime <= 330) {
            sleepTimeScore = linear(sleepTime, 300, 330, 26, 40);
        }
        // 5.5 ~ 6 小时 -> 40 ~ 54
        else if (sleepTime <= 360) {
            sleepTimeScore = linear(sleepTime, 330, 360, 40, 54);
        }
        // 6 ~ 7 小时 -> 54 ~ 100
        else if (sleepTime <= 420) {
            sleepTimeScore = linear(sleepTime, 360, 420, 54, 100);
        }
        // 7 ~ 9 小时 -> 100 ~ 51
        else if (sleepTime <= 540) {
            sleepTimeScore = linear(sleepTime, 420, 540, 100, 51);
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
        if (goOutCount >= 1) {
            score += 3;
        } else {
            score += 1;
        }
        if (sleepHour >= 5 && sleepHour <= 7) {
            score += 3;
        } else if (sleepHour >= 3 && sleepHour <= 4) {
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
        if (goOutCount >= 1) {
            socre += 3;
        } else {
            socre += 1;
        }
        return socre;
    }

    @Override
    public int getHearingScore(List<GroupEvent> goOutEvents, int hearingScore, float sleepHour) {
        //听力部分
        if (goOutEvents.isEmpty()) {
            hearingScore += 1;
        } else {
            hearingScore += 3;
        }

        if (sleepHour >= 5 && sleepHour <= 7) {
            hearingScore += 3;
        } else if (sleepHour >= 3 && sleepHour <= 4) {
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
        if (toiletCount >= 4 && toiletCount <= 14) {
            cognitionScore += 3;
        } else if (toiletCount == 3 || (toiletCount >= 15 && toiletCount <= 17)) {
            cognitionScore += 2;
        } else {
            cognitionScore += 1;
        }
        if (goOutCount >= 1) {
            cognitionScore += 3;
        } else {
            cognitionScore += 1;
        }
        if (sleepHour >= 5 && sleepHour <= 7) {
            cognitionScore += 3;
        } else if (sleepHour >= 3 && sleepHour <= 4) {
            cognitionScore += 2;
        } else {
            cognitionScore += 1;
        }

        return cognitionScore;
    }

    @Override
    public int getPsychologyScore(int goOutCount, float sleepHour, int motionIndex) {
        int socre = motionIndex;
        if (goOutCount >= 1) {
            socre += 3;
        } else {
            socre += 1;
        }
        if (sleepHour >= 5 && sleepHour <= 7) {
            socre += 3;
        } else if (sleepHour >= 3 && sleepHour <= 4) {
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
        if (toiletCount >= 4 && toiletCount <= 14) {
            socre += 3;
        } else if (toiletCount == 3 || (toiletCount >= 15 && toiletCount <= 17)) {
            socre += 2;
        } else {
            socre += 1;
        }
        if (sleepHour >= 5 && sleepHour <= 7) {
            socre += 3;
        } else if (sleepHour >= 3 && sleepHour <= 4) {
            socre += 2;
        } else {
            socre += 1;
        }
        return socre;
    }
}
