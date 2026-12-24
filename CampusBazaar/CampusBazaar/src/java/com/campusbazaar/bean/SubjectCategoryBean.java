package com.campusbazaar.bean;

import java.io.Serializable;

public class SubjectCategoryBean implements Serializable {
    private static final long serialVersionUID = 1L;

    private int subjectID;
    private String subjectName;
    private int typeID;

    public SubjectCategoryBean() { }

    public SubjectCategoryBean(int subjectID, String subjectName, int typeID) {
        this.subjectID = subjectID;
        this.subjectName = subjectName;
        this.typeID = typeID;
    }

    public int getSubjectID() {
        return subjectID;
    }

    public void setSubjectID(int subjectID) {
        this.subjectID = subjectID;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public int getTypeID() {
        return typeID;
    }

    public void setTypeID(int typeID) {
        this.typeID = typeID;
    }
}
