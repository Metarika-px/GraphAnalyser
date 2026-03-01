package com.example.logistics;

import java.util.ArrayList;
import java.util.List;

/**
 * Результаты работы алгоритмов, которые можно сохранить в JSON.
 */
public class GraphResult {
    private List<Integer> exactCenters = new ArrayList<>();
    private int exactRadius;

    private List<Integer> treeCenters = new ArrayList<>();
    private Integer treeRadius;
    private boolean treeModeUsed;

    public List<Integer> getExactCenters() {
        return exactCenters;
    }

    public void setExactCenters(List<Integer> exactCenters) {
        this.exactCenters = exactCenters;
    }

    public int getExactRadius() {
        return exactRadius;
    }

    public void setExactRadius(int exactRadius) {
        this.exactRadius = exactRadius;
    }

    public List<Integer> getTreeCenters() {
        return treeCenters;
    }

    public void setTreeCenters(List<Integer> treeCenters) {
        this.treeCenters = treeCenters;
    }

    public Integer getTreeRadius() {
        return treeRadius;
    }

    public void setTreeRadius(Integer treeRadius) {
        this.treeRadius = treeRadius;
    }

    public boolean isTreeModeUsed() {
        return treeModeUsed;
    }

    public void setTreeModeUsed(boolean treeModeUsed) {
        this.treeModeUsed = treeModeUsed;
    }
}
