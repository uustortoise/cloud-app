package com.hotel.model.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@TableName(value = "surveys_question", keepGlobalPrefix = true)
public class SurveyQuestion {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String surveyId;
    private String description;
    private Date createdAt;
}
