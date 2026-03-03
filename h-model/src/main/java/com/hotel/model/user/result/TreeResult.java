package com.hotel.model.user.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class TreeResult {

    private Integer id;
    private Integer parentId;
    private String label;
    private boolean checked;
    private List<TreeResult> children;

    public static List<TreeResult> getChilds(Integer id, List<TreeResult> all){
        if (id == null) {
            return null;
        }

        List<TreeResult> list = new ArrayList<>();

        // 查出孩子
        for (TreeResult x : all) {
            if (id.equals(x.getParentId())){
                list.add(x);
            }
        }

        // 遍历子权限的子权限
        for (TreeResult x : list) {
            x.setChildren(getChilds(x.getId(), all));
        }

        return list;
    }
}
