package com.hotel.analysis.core.rule;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SpecialEventMatchResult {

    public static final SpecialEventMatchResult NotMatched = new SpecialEventMatchResult(false, null, null);

    private boolean matched;
    private String matchedName;
    private Date time;
}
