package com.hotel.analysis.core.calculation;

import com.hotel.model.user.GroupEvent;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
public class PersonCalculationAge81 extends BasePersonCalculation {

    PersonCalculationAge81(int age, float roomSize) {
        super(age, roomSize);
    }

    @Override
    public int getIToilet(int toiletCount, int sleepToiletCount) {
        int score;
        if (toiletCount > 19) {
            score = 5;
        } else if (toiletCount <= 3) {
            score = linear(toiletCount, 0, 3, 0, 25);
            ;
        } else if (toiletCount >= 5 && toiletCount <= 16) {
            score = linear(toiletCount, 5, 16, 51, 100);
        } else if (toiletCount == 4) {
            score = 26;
        } else {
            score = linear(toiletCount, 17, 19, 50, 26);
        }
        return clamp(score);
    }

    @Override
    public int getISleep(int sleepTime, int sleepQuality) {
        int sleepTimeScore;
        // >12 小时：0 分
        if (sleepTime >= 720) {
            sleepTimeScore = 0;
        }
        // 0 ~ 4.5 小时 -> 0 ~ 25
        else if (sleepTime <= 270) {
            sleepTimeScore = linear(sleepTime, 0, 270, 0, 25);
        }
        // 4.5 ~ 5.5 小时 -> 25 ~ 26
        else if (sleepTime <= 330) {
            sleepTimeScore = linear(sleepTime, 270, 330, 25, 26);
        }
        // 5.5 ~ 6 小时 -> 26 ~ 40
        else if (sleepTime <= 360) {
            sleepTimeScore = linear(sleepTime, 330, 360, 26, 40);
        }
        // 6 ~ 6.5 小时 -> 40 ~ 54
        else if (sleepTime <= 390) {
            sleepTimeScore = linear(sleepTime, 360, 390, 40, 54);
        }
        // 6.5 ~ 7 小时 -> 54 ~ 100
        else if (sleepTime <= 420) {
            sleepTimeScore = linear(sleepTime, 390, 420, 54, 100);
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
        if (sleepHour >= 6 && sleepHour <= 7) {
            score += 3;
        } else if (sleepHour >= 3 && sleepHour <= 5) {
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

        if (sleepHour >= 6 && sleepHour <= 7) {
            hearingScore += 3;
        } else if (sleepHour >= 3 && sleepHour <= 5) {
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
        if (toiletCount >= 5 && toiletCount <= 16) {
            cognitionScore += 3;
        } else if (toiletCount == 4 || (toiletCount >= 17 && toiletCount <= 19)) {
            cognitionScore += 2;
        } else {
            cognitionScore += 1;
        }
        if (goOutCount >= 1) {
            cognitionScore += 3;
        } else {
            cognitionScore += 1;
        }
        if (sleepHour >= 6 && sleepHour <= 7) {
            cognitionScore += 3;
        } else if (sleepHour >= 3 && sleepHour <= 5) {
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
        if (sleepHour >= 6 && sleepHour <= 7) {
            socre += 3;
        } else if (sleepHour >= 3 && sleepHour <= 5) {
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
        if (toiletCount >= 5 && toiletCount <= 16) {
            socre += 3;
        } else if (toiletCount == 4 || (toiletCount >= 17 && toiletCount <= 19)) {
            socre += 2;
        } else {
            socre += 1;
        }
        if (sleepHour >= 6 && sleepHour <= 7) {
            socre += 3;
        } else if (sleepHour >= 3 && sleepHour <= 5) {
            socre += 2;
        } else {
            socre += 1;
        }
        return socre;
    }

}
