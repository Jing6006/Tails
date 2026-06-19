package org.lj.tails.pojo;

import java.util.List;

public class jobOption {
    private List jobList;
    private List dataList;

    public jobOption(List jobList, List dataList) {
        this.jobList = jobList;
        this.dataList = dataList;
    }

    public jobOption() {
    }

    public List getJobList() {
        return jobList;
    }

    public void setJobList(List jobList) {
        this.jobList = jobList;
    }

    public List getDataList() {
        return dataList;
    }

    public void setDataList(List dataList) {
        this.dataList = dataList;
    }
}
