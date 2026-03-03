package com.hotel.model.user;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class SurveySearch {
    List<Integer> surveyIds;
    List<Integer> questionIds;
}

