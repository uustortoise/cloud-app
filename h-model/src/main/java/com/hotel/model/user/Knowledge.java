package com.hotel.model.user;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
@TableName(value = "disease_knowledge", keepGlobalPrefix = true)
public class Knowledge {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer diseaseId;
    private String name;
    private String content;
    private Integer sortIndex;
}


