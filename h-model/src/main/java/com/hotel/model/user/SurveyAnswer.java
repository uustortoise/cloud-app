package com.hotel.model.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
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
@TableName(value = "surveys_answer", keepGlobalPrefix = true)
public class SurveyAnswer {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Integer userId;
    private Integer surveyId;
    private Integer questionId;
    @TableField("`key`")
    private Integer key;
    private String value;
    private Date createdAt;
}
